package com.more_recipes.even_more_recipes.fluids.blender;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * The Inline Fluid Mixer (Fluid Expansion B6): two 1000 mB inlet buffers and one 1000 mB outlet buffer. Every tick it
 * blends up to {@value #MAX_PER_TICK} mB of output from whatever the buffers hold, at the recipe's fixed ratio
 * (recipe type {@code createevenmorerecipes:blending}). Inlets are fill only (a fluid goes into the buffer already
 * holding it, else an empty one; only fluids some recipe takes), the outlet at the positive axis end is drain only.
 * The blend is limited by the scarcer input and by room in the outlet buffer, and in whole mB per ingredient, so the
 * ratio is exact.
 */
public class InlineFluidMixerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int BUFFER = 1000;
    public static final int MAX_PER_TICK = 100;

    public final FluidTank[] inlets = {tank(), tank()};
    public final FluidTank outlet = tank();
    private final IFluidHandler inletHandler = new Inlets();
    private final IFluidHandler outletHandler = new Outlet();
    private final IFluidHandler fullHandler = new Full();
    private boolean dirty;
    private boolean blending;
    private int perTick;

    public InlineFluidMixerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private FluidTank tank() {
        return new FluidTank(BUFFER) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** The fluid handler of one face: the outlet at the positive axis end, an inlet elsewhere, both for {@code null}. */
    public IFluidHandler fluidHandler(@Nullable Direction side) {
        if (side == null)
            return fullHandler;
        return side == InlineFluidMixerBlock.outlet(getBlockState()) ? outletHandler : inletHandler;
    }

    // ---- Recipes ------------------------------------------------------------------------------------------------

    private static @Nullable RecipeManager cachedManager;
    private static List<RecipeHolder<BlendingRecipe>> cachedRecipes = List.of();

    private List<RecipeHolder<BlendingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(Blender.BLENDING.<SingleRecipeInput, BlendingRecipe>getType());
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    /** True if some recipe takes this fluid. */
    private boolean isRecipeFluid(FluidStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<BlendingRecipe> holder : recipes())
            for (SizedFluidIngredient ing : holder.value().getFluidIngredients())
                if (ing.ingredient().test(stack))
                    return true;
        return false;
    }

    /** The inlet buffer index (0 or 1) that matches the ingredient, or -1; {@code not} is skipped. */
    private int bufferFor(SizedFluidIngredient ing, int not) {
        for (int i = 0; i < inlets.length; i++) {
            FluidStack fluid = inlets[i].getFluid();
            if (i != not && !fluid.isEmpty() && ing.ingredient().test(fluid))
                return i;
        }
        return -1;
    }

    // ---- Blending -----------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        int made = blend();
        boolean now = made > 0;
        if (now != blending || made != perTick) {
            blending = now;
            perTick = made;
            dirty = true;
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    /** Blends once; returns the mB of output made. */
    private int blend() {
        if (inlets[0].isEmpty() || inlets[1].isEmpty())
            return 0;
        for (RecipeHolder<BlendingRecipe> holder : recipes()) {
            BlendingRecipe recipe = holder.value();
            int a = bufferFor(recipe.first(), -1);
            if (a < 0)
                continue;
            int b = bufferFor(recipe.second(), a);
            if (b < 0)
                continue;
            FluidStack result = recipe.result();
            FluidStack out = outlet.getFluid();
            if (!out.isEmpty() && !FluidStack.isSameFluidSameComponents(out, result))
                continue;
            int room = outlet.getCapacity() - outlet.getFluidAmount();
            long res = recipe.resultPerRun();
            long limit = Math.min(MAX_PER_TICK, room);
            limit = Math.min(limit, inlets[a].getFluidAmount() * res / recipe.first().amount());
            limit = Math.min(limit, inlets[b].getFluidAmount() * res / recipe.second().amount());
            int step = recipe.step();
            int made = (int) (limit / step * step);
            if (made <= 0)
                continue;
            inlets[a].drain((int) (made * (long) recipe.first().amount() / res), IFluidHandler.FluidAction.EXECUTE);
            inlets[b].drain((int) (made * (long) recipe.second().amount() / res), IFluidHandler.FluidAction.EXECUTE);
            outlet.fill(result.copyWithAmount(made), IFluidHandler.FluidAction.EXECUTE);
            return made;
        }
        return 0;
    }

    public boolean isBlending() {
        return blending;
    }

    // ---- Block entity plumbing ----------------------------------------------------------------------------------

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("InletA", inlets[0].writeToNBT(registries, new CompoundTag()));
        compound.put("InletB", inlets[1].writeToNBT(registries, new CompoundTag()));
        compound.put("Outlet", outlet.writeToNBT(registries, new CompoundTag()));
        compound.putBoolean("Blending", blending);
        compound.putInt("PerTick", perTick);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        inlets[0].readFromNBT(registries, compound.getCompound("InletA"));
        inlets[1].readFromNBT(registries, compound.getCompound("InletB"));
        outlet.readFromNBT(registries, compound.getCompound("Outlet"));
        blending = compound.getBoolean("Blending");
        perTick = compound.getInt("PerTick");
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(blending
            ? Component.translatable("createevenmorerecipes.inline_fluid_mixer.blending", perTick).withStyle(ChatFormatting.GOLD)
            : Component.translatable("createevenmorerecipes.inline_fluid_mixer.idle").withStyle(ChatFormatting.GREEN)));
        containedFluidTooltip(tooltip, isPlayerSneaking, fullHandler);
        return true;
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------

    private FluidTank[] tanks() {
        return new FluidTank[] {inlets[0], inlets[1], outlet};
    }

    private abstract class Base implements IFluidHandler {

        @Override
        public int getTanks() {
            return 3;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tanks()[tank].getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return BUFFER;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank < 2 && isRecipeFluid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (!isRecipeFluid(resource))
                return 0;
            for (FluidTank inlet : inlets)
                if (!inlet.isEmpty() && FluidStack.isSameFluidSameComponents(inlet.getFluid(), resource))
                    return inlet.fill(resource, action);
            for (FluidTank inlet : inlets)
                if (inlet.isEmpty())
                    return inlet.fill(resource, action);
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return outlet.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return outlet.drain(maxDrain, action);
        }
    }

    /** Inlet faces: fill only. */
    private class Inlets extends Base {
        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }

    /** The outlet face: drain only. */
    private class Outlet extends Base {
        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return false;
        }
    }

    /** No face given (goggles, tools): both directions. */
    private class Full extends Base {}
}

package com.more_recipes.even_more_recipes.fluidindustry.plumbing;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;
import com.more_recipes.even_more_recipes.util.OutputOnlyItemHandler;
import com.more_recipes.even_more_recipes.util.SyncedItemHandler;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.fluid.CombinedTankWrapper;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Strains the input tank with {@code straining} recipes. A recipe's {@code processing_time} is at {@value #BASE_RPM}
 * RPM (speed scales with RPM; the Compressed one is twice as fast again). A run only finishes if the water and all
 * rolled items fit.
 */
public class StrainerBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 4;
    public static final int BASE_RPM = 32;
    public static final int CAPACITY = 4000;
    public static final int COMPRESSED_FACTOR = 8;
    public static final int SLOTS = 4;

    private final boolean compressed;
    public final FluidTank input;
    public final FluidTank output;
    public final ItemStackHandler items = new SyncedItemHandler(SLOTS, this);
    private final IFluidHandler fluidHandler;
    private final IItemHandler itemHandler;

    private float progress;
    private boolean dirty;
    private @Nullable StrainingRecipe recipe;

    public StrainerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        int capacity = compressed ? CAPACITY * COMPRESSED_FACTOR : CAPACITY;
        input = tank(capacity);
        output = tank(capacity);
        fluidHandler = new CombinedTankWrapper(
            OneTankFluidHandler.fillOnly(input, this::isRecipeFluid), OneTankFluidHandler.drainOnly(output));
        itemHandler = new OutputOnlyItemHandler(items);
    }

    private FluidTank tank(int capacity) {
        return new FluidTank(capacity) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    private List<RecipeHolder<StrainingRecipe>> recipes() {
        return level.getRecipeManager().getAllRecipesFor(BronzePlumbing.STRAINING.<SingleRecipeInput, StrainingRecipe>getType());
    }

    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null)
            return false;
        for (RecipeHolder<StrainingRecipe> holder : recipes())
            if (holder.value().matchesFluid(fluid))
                return true;
        return false;
    }

    private @Nullable StrainingRecipe findRecipe() {
        FluidStack fluid = input.getFluid();
        if (fluid.isEmpty())
            return recipe = null;
        if (recipe != null && recipe.matchesFluid(fluid))
            return recipe;
        for (RecipeHolder<StrainingRecipe> holder : recipes())
            if (holder.value().matchesFluid(fluid))
                return recipe = holder.value();
        return recipe = null;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (dirty && level.getGameTime() % 10 == 0) {
            dirty = false;
            sendData();
        }
        float speed = Math.abs(getSpeed());
        if (speed == 0 || isOverStressed())
            return;
        StrainingRecipe current = findRecipe();
        if (current == null || input.getFluidAmount() < current.fluidInput().amount()) {
            progress = 0;
            return;
        }
        if (progress < current.time()) {
            float step = speed / BASE_RPM * (compressed ? CompressedMachine.SPEED_MULTIPLIER : 1);
            progress = Math.min(current.time(), progress + step);
            if (progress < current.time())
                return;
        } else if (level.getGameTime() % 10 != 0)
            return; // blocked: retry twice a second instead of rolling every tick
        if (complete(current))
            progress = 0;
    }

    private boolean roomFor(StrainingRecipe current) {
        for (FluidStack result : current.getFluidResults())
            if (output.fill(result, IFluidHandler.FluidAction.SIMULATE) < result.getAmount())
                return false;
        return true;
    }

    private boolean complete(StrainingRecipe current) {
        if (!roomFor(current))
            return false;
        List<ItemStack> results = new ArrayList<>(current.rollResults(level.random));
        if (!ProcessingOutputs.itemsFit(items, results))
            return false;
        input.drain(current.fluidInput().amount(), IFluidHandler.FluidAction.EXECUTE);
        for (FluidStack result : current.getFluidResults())
            output.fill(result.copy(), IFluidHandler.FluidAction.EXECUTE);
        for (ItemStack stack : results)
            ItemHandlerHelper.insertItemStacked(items, stack, false);
        return true;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, items);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putFloat("Progress", progress);
        tag.put("Input", input.writeToNBT(registries, new CompoundTag()));
        tag.put("Output", output.writeToNBT(registries, new CompoundTag()));
        tag.put("Items", items.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progress = tag.getFloat("Progress");
        input.readFromNBT(registries, tag.getCompound("Input"));
        output.readFromNBT(registries, tag.getCompound("Output"));
        items.deserializeNBT(registries, tag.getCompound("Items"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PlumbingText.line(tooltip, getBlockState().getBlock().getName(), ChatFormatting.WHITE);
        PlumbingText.tank(tooltip, input);
        PlumbingText.tank(tooltip, output);
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}

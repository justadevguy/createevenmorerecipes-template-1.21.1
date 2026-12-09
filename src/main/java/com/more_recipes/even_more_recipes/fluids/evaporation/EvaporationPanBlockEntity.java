package com.more_recipes.even_more_recipes.fluids.evaporation;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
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
 * The Evaporation Pan: a passive pan that boils a fluid down in the sun. It works only with open sky straight above
 * it in daylight and no rain or snow; heat below (any Basin heat of Heated or better) doubles the speed. The 2000 mB
 * input tank is fill-only (fluids some {@code evaporating} recipe takes), the 1000 mB output tank (Maple Syrup) and the
 * nine output slots (Salt) are take-only.
 * <p>
 * A run needs {@code processing_time} ticks of sun (2 per tick heated); when it is done its input is consumed and its
 * outputs inserted only if ALL of them fit, otherwise the Pan stalls with full progress until something is taken out.
 */
public class EvaporationPanBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int INPUT_CAPACITY = 2000;
    public static final int OUTPUT_CAPACITY = 1000;
    public static final int OUTPUT_SLOTS = 9;
    /** Ticks between two looks at the sky and the heat below. */
    public static final int SCAN_INTERVAL = 10;

    /** What the Pan is doing, for goggles. */
    public enum State { IDLE, RUNNING, NO_SUN, STALLED }

    public final FluidTank input = new FluidTank(INPUT_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            recheck = true;
            markDirty();
        }
    };
    public final FluidTank outputFluid = new FluidTank(OUTPUT_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            markDirty();
        }
    };
    public final ItemStackHandler outputInv = new ItemStackHandler(OUTPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            saltDirty = true;
            markDirty();
        }
    };
    private final IFluidHandler fluidHandler = new PanFluids();
    private final IItemHandler itemHandler = new PanItems();

    private float progress;
    private int recipeTime;
    private boolean sunny;
    private boolean heated;
    private boolean stalled;
    /** A recipe matches the input (synced for goggles). */
    private boolean active;
    private boolean dirty;
    private boolean saltDirty = true;
    private boolean recheck = true;
    private int scan;
    private @Nullable EvaporatingRecipe recipe;

    public EvaporationPanBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public State state() {
        if (stalled)
            return State.STALLED;
        if (!active)
            return State.IDLE;
        return sunny ? State.RUNNING : State.NO_SUN;
    }

    public boolean sunny() {
        return sunny;
    }

    public boolean heated() {
        return heated;
    }

    public int progressPercent() {
        return !active || recipeTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / recipeTime));
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    // ---- Sky and heat ---------------------------------------------------------------------------------------------

    /** Open sky straight above, daylight, and no rain or snow falling. */
    public static boolean skyWorks(net.minecraft.world.level.Level level, BlockPos pos) {
        return level.canSeeSky(pos.above()) && level.isDay() && !level.isRaining();
    }

    private void scanSky() {
        scan = 0;
        boolean nowSunny = skyWorks(level, worldPosition);
        boolean nowHeated = AutoclaveHeat.of(level.getBlockState(worldPosition.below())).satisfies(HeatCondition.HEATED);
        if (nowSunny != sunny || nowHeated != heated) {
            sunny = nowSunny;
            heated = nowHeated;
            markDirty();
        }
    }

    // ---- Recipes --------------------------------------------------------------------------------------------------

    private List<RecipeHolder<EvaporatingRecipe>> recipes() {
        return level.getRecipeManager().getAllRecipesFor(EvaporationPans.EVAPORATING.<SingleRecipeInput, EvaporatingRecipe>getType());
    }

    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null || fluid.isEmpty())
            return false;
        for (RecipeHolder<EvaporatingRecipe> holder : recipes())
            if (holder.value().fluidInput().ingredient().test(fluid))
                return true;
        return false;
    }

    private void findRecipe() {
        recheck = false;
        FluidStack fluid = input.getFluid();
        if (recipe != null && recipe.matchesFluid(fluid))
            return;
        EvaporatingRecipe found = null;
        for (RecipeHolder<EvaporatingRecipe> holder : recipes())
            if (holder.value().matchesFluid(fluid)) {
                found = holder.value();
                break;
            }
        if (found != recipe) {
            // After a reload the recipe is null but the saved progress belongs to it: keep that.
            boolean restore = recipe == null && active && found != null;
            recipe = found;
            active = found != null;
            if (!restore)
                progress = 0;
            recipeTime = found == null ? 0 : found.time();
            stalled = false;
            markDirty();
        }
    }

    // ---- Processing -----------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (saltDirty)
            updateSalt();
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
        if (++scan >= SCAN_INTERVAL)
            scanSky();
        if (recheck)
            findRecipe();
        if (recipe == null || !sunny)
            return;
        if (progress < recipeTime)
            progress += heated ? 2 : 1;
        if (progress < recipeTime)
            return;
        boolean ok = complete(recipe);
        if (ok) {
            progress = 0;
            recheck = true;
        }
        if (stalled == ok) {
            stalled = !ok;
            markDirty();
        }
    }

    private boolean complete(EvaporatingRecipe recipe) {
        if (!recipe.matchesFluid(input.getFluid())) {
            recheck = true;
            return false;
        }
        List<ItemStack> items = new ArrayList<>(recipe.rollResults(level.random));
        FluidTank test = new FluidTank(OUTPUT_CAPACITY);
        test.setFluid(outputFluid.getFluid().copy());
        for (FluidStack result : recipe.getFluidResults())
            if (test.fill(result, IFluidHandler.FluidAction.EXECUTE) < result.getAmount())
                return false;
        if (!ProcessingOutputs.itemsFit(outputInv, items))
            return false;
        input.drain(recipe.fluidInput().amount(), IFluidHandler.FluidAction.EXECUTE);
        for (FluidStack result : recipe.getFluidResults())
            outputFluid.fill(result, IFluidHandler.FluidAction.EXECUTE);
        for (ItemStack stack : items)
            ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        markDirty();
        return true;
    }

    /** The salt layer's thickness in the blockstate: none, thin (1 to 15 items), thick (16 or more). */
    private void updateSalt() {
        saltDirty = false;
        int total = 0;
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            total += outputInv.getStackInSlot(slot).getCount();
        int layer = total == 0 ? 0 : total < 16 ? 1 : 2;
        BlockState state = getBlockState();
        if (state.getValue(EvaporationPanBlock.SALT) != layer)
            level.setBlock(worldPosition, state.setValue(EvaporationPanBlock.SALT, layer), 3);
    }

    // ---- Block entity plumbing ------------------------------------------------------------------------------------

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Progress", progress);
        compound.putInt("RecipeTime", recipeTime);
        compound.putBoolean("Sunny", sunny);
        compound.putBoolean("Heated", heated);
        compound.putBoolean("Stalled", stalled);
        compound.putBoolean("Active", active);
        compound.put("Input", input.writeToNBT(registries, new CompoundTag()));
        compound.put("OutputFluid", outputFluid.writeToNBT(registries, new CompoundTag()));
        compound.put("Items", outputInv.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getFloat("Progress");
        recipeTime = compound.getInt("RecipeTime");
        sunny = compound.getBoolean("Sunny");
        heated = compound.getBoolean("Heated");
        stalled = compound.getBoolean("Stalled");
        input.readFromNBT(registries, compound.getCompound("Input"));
        outputFluid.readFromNBT(registries, compound.getCompound("OutputFluid"));
        ItemStackHandler saved = new ItemStackHandler();
        saved.deserializeNBT(registries, compound.getCompound("Items"));
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            outputInv.setStackInSlot(slot, slot < saved.getSlots() ? saved.getStackInSlot(slot) : ItemStack.EMPTY);
        active = compound.getBoolean("Active");
        recheck = true;
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles --------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        State shown = state();
        ChatFormatting colour = switch (shown) {
            case RUNNING -> ChatFormatting.GOLD;
            case STALLED, NO_SUN -> ChatFormatting.RED;
            case IDLE -> ChatFormatting.GREEN;
        };
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.evaporation_pan.state",
            Component.translatable("createevenmorerecipes.evaporation_pan.state." + shown.name().toLowerCase())
                .withStyle(colour))).withStyle(ChatFormatting.GRAY));
        if (shown == State.RUNNING) {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.evaporation_pan.progress",
                progressPercent())).withStyle(ChatFormatting.GREEN));
            if (heated)
                tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.evaporation_pan.heated"))
                    .withStyle(ChatFormatting.GOLD));
        }
        if (stalled)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.evaporation_pan.stalled"))
                .withStyle(ChatFormatting.RED));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    // ---- Capabilities ---------------------------------------------------------------------------------------------

    /** Two tanks: [0] input (fill), [1] output (drain). */
    private class PanFluids implements IFluidHandler {

        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? input.getFluid() : outputFluid.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? INPUT_CAPACITY : OUTPUT_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && isRecipeFluid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (!isRecipeFluid(resource))
                return 0;
            if (!input.isEmpty() && !FluidStack.isSameFluidSameComponents(input.getFluid(), resource))
                return 0;
            return input.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return resource.isEmpty() ? FluidStack.EMPTY : outputFluid.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return outputFluid.drain(maxDrain, action);
        }
    }

    /** The output slots, extract only. */
    private class PanItems implements IItemHandler {

        @Override
        public int getSlots() {
            return outputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return outputInv.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return outputInv.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return outputInv.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }
}

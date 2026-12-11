package com.more_recipes.even_more_recipes.fluids2.cask;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * A Wooden Cask (and the base of the Large Cask): ages fluids by recipe ({@code createevenmorerecipes:aging}) with no
 * stress. Two 4000 mB input tanks, a 4000 mB output tank and two item slots (a recipe takes up to two fluids and two
 * different items), see {@link CaskCore}. Pipes fill the input tanks with fluids some recipe of this wood uses and drain
 * the output tank (and an input fluid no recipe uses, so it never jams); hoppers put recipe items in the slots.
 */
public class CaskBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, CaskCore.Host {

    public static final int AGING_SPEED_PERCENT = 100;

    private final CaskCore core;
    private final IFluidHandler fluidHandler = new CaskFluids();
    private final IItemHandler itemHandler = new CaskItems();
    protected boolean dirty;

    public CaskBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        core = new CaskCore(this, CaskCore.TANK_CAPACITY);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** The contents this block shows and serves: its own, or the whole Large Cask's. */
    public CaskCore core() {
        return core;
    }

    /** This block's own core (a Large Cask member keeps one but uses the controller's). */
    protected CaskCore ownCore() {
        return core;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    // ---- Host ----------------------------------------------------------------------------------------------------

    @Override
    public @Nullable Level level() {
        return level;
    }

    @Override
    public String wood() {
        return getBlockState().getBlock() instanceof CaskBlock cask ? cask.wood() : "oak";
    }

    @Override
    public float speed() {
        return 1f;
    }

    @Override
    public void changed() {
        dirty = true;
        setChanged();
    }

    // ---- Ticking -------------------------------------------------------------------------------------------------

    /** False for a Large Cask block that is not the controller (the controller ticks the shared core). */
    protected boolean ticksCore() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (ticksCore()) {
            core.restore();
            if (!level.isClientSide)
                core.tick();
        }
        if (!level.isClientSide && dirty && level.getGameTime() % 10 == Math.floorMod(worldPosition.hashCode(), 10)) {
            dirty = false;
            sendData();
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, core.items);
    }

    // ---- Persistence ---------------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        core.write(compound, registries);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        core.read(compound, registries);
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles -------------------------------------------------------------------------------------------------

    /** Ticks as in-game time: days (24000 ticks), hours and minutes. */
    public static Component duration(int ticks) {
        int days = ticks / 24000;
        int hours = (ticks % 24000) / 1000;
        int minutes = (ticks % 1000) * 60 / 1000;
        if (days > 0)
            return Component.translatable("createevenmorerecipes.cask.time.days", days, hours);
        if (hours > 0)
            return Component.translatable("createevenmorerecipes.cask.time.hours", hours, minutes);
        return Component.translatable("createevenmorerecipes.cask.time.minutes", Math.max(1, minutes));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        CaskCore shown = core();
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        AgingRecipe recipe = shown.recipe();
        if (recipe != null) {
            tooltip.add(line(Component.translatable("createevenmorerecipes.cask.aging", shown.percent()),
                ChatFormatting.GREEN));
            tooltip.add(line(Component.translatable("createevenmorerecipes.cask.remaining",
                duration(shown.remainingTicks())), ChatFormatting.GRAY));
            tooltip.add(line(Component.translatable("createevenmorerecipes.cask.batches", shown.batches(),
                recipe.result().getHoverName()), ChatFormatting.AQUA));
            if (shown.isStalled())
                tooltip.add(line(Component.translatable("createevenmorerecipes.cask.stalled"), ChatFormatting.RED));
        } else {
            tooltip.add(line(Component.translatable("createevenmorerecipes.cask.idle"), ChatFormatting.DARK_GRAY));
        }
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        for (int slot = 0; slot < shown.items.getSlots(); slot++) {
            ItemStack stack = shown.items.getStackInSlot(slot);
            if (!stack.isEmpty())
                tooltip.add(line(Component.literal(stack.getCount() + "x ").append(stack.getHoverName()),
                    ChatFormatting.GRAY));
        }
        return true;
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities --------------------------------------------------------------------------------------------

    /** Three tanks: [0-1] inputs (fill only), [2] the output (drain only). */
    private class CaskFluids implements IFluidHandler {

        private FluidTank tankAt(int index) {
            CaskCore c = core();
            return index < CaskCore.INPUT_TANKS ? c.inputs[index] : c.output;
        }

        private int inputFor(FluidStack stack) {
            CaskCore c = core();
            if (stack.isEmpty() || !c.isRecipeFluid(stack))
                return -1;
            for (int i = 0; i < CaskCore.INPUT_TANKS; i++)
                if (!c.inputs[i].isEmpty() && FluidStack.isSameFluidSameComponents(c.inputs[i].getFluid(), stack))
                    return i;
            for (int i = 0; i < CaskCore.INPUT_TANKS; i++)
                if (c.inputs[i].isEmpty())
                    return i;
            return -1;
        }

        private @Nullable FluidTank stuckInput(FluidStack wanted) {
            CaskCore c = core();
            for (FluidTank tank : c.inputs)
                if (!tank.isEmpty() && !c.isRecipeFluid(tank.getFluid())
                    && (wanted.isEmpty() || FluidStack.isSameFluidSameComponents(tank.getFluid(), wanted)))
                    return tank;
            return null;
        }

        @Override
        public int getTanks() {
            return CaskCore.INPUT_TANKS + 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tankAt(tank).getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tankAt(tank).getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank < CaskCore.INPUT_TANKS && inputFor(stack) == tank;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            int tank = inputFor(resource);
            return tank < 0 ? 0 : core().inputs[tank].fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty())
                return FluidStack.EMPTY;
            FluidStack drained = core().output.drain(resource, action);
            if (!drained.isEmpty())
                return drained;
            FluidTank stuck = stuckInput(resource);
            return stuck == null ? FluidStack.EMPTY : stuck.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            FluidStack drained = core().output.drain(maxDrain, action);
            if (!drained.isEmpty())
                return drained;
            FluidTank stuck = stuckInput(FluidStack.EMPTY);
            return stuck == null ? FluidStack.EMPTY : stuck.drain(maxDrain, action);
        }
    }

    /** The two slots take recipe items; only an item no recipe uses can be taken back out. */
    private class CaskItems implements IItemHandler {

        @Override
        public int getSlots() {
            return CaskCore.ITEM_SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return core().items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return core().items.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            CaskCore c = core();
            return c.isRecipeItem(c.items.getStackInSlot(slot)) ? ItemStack.EMPTY : c.items.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return core().items.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return core().items.isItemValid(slot, stack);
        }
    }
}

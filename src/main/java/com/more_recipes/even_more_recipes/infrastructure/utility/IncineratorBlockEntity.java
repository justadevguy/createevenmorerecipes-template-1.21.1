package com.more_recipes.even_more_recipes.infrastructure.utility;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Incinerator's logic. Item handler: insert only, one slot that is always empty; it takes one stack per tick and
 * destroys it. Fluid handler: any fluid, 1000 mB, {@value #VOID_PER_TICK} mB voided per tick. Items that burn
 * ({@code getBurnTime > 0}) and fluids with a burn value (lava, the Workshop's {@link BurnerFluidFuel}) add burn time
 * on the way, up to {@value #MAX_BURN} ticks. Burn time drops by 1 per tick while it is above 0.
 */
public class IncineratorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int MAX_BURN = 20000;
    public static final int TANK_CAPACITY = 1000;
    public static final int VOID_PER_TICK = 50;
    /** Burn ticks per mB of lava (a bucket of lava burns 20000 ticks, as in a furnace). */
    public static final int LAVA_TICKS_PER_MB = 20;

    private final FluidTank tank = new FluidTank(TANK_CAPACITY);
    private final IItemHandler itemHandler = new Destroyer();
    private final IFluidHandler fluidHandler = new FluidSink();

    private int burnTime;
    private long acceptedTick = Long.MIN_VALUE;
    private int windowTicks;
    private int itemsWindow;
    private int fluidWindow;
    /** Last full second's totals (synced to the client for the goggles). */
    private int itemsPerSecond;
    private int fluidPerSecond;

    public IncineratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    private void addBurn(long ticks) {
        if (ticks > 0)
            burnTime = (int) Math.min(MAX_BURN, burnTime + ticks);
    }

    /** Burn ticks a fluid gives per mB amount (0 if it does not burn). */
    static long fluidBurnTicks(FluidStack stack) {
        BurnerFluidFuel.Fuel fuel = BurnerFluidFuel.fuelFor(stack);
        if (fuel != null)
            return (long) stack.getAmount() * fuel.burnTicks() / fuel.amount();
        return stack.is(Fluids.LAVA) ? (long) stack.getAmount() * LAVA_TICKS_PER_MB : 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        if (!tank.isEmpty()) {
            FluidStack voided = tank.drain(VOID_PER_TICK, IFluidHandler.FluidAction.EXECUTE);
            fluidWindow += voided.getAmount();
            addBurn(fluidBurnTicks(voided));
            setChanged();
        }
        if (burnTime > 0)
            burnTime--;
        setHeat(burnTime > 0 ? HeatLevel.KINDLED : HeatLevel.NONE);

        if (++windowTicks >= 20) {
            windowTicks = 0;
            boolean changed = itemsPerSecond != itemsWindow || fluidPerSecond != fluidWindow;
            itemsPerSecond = itemsWindow;
            fluidPerSecond = fluidWindow;
            itemsWindow = 0;
            fluidWindow = 0;
            if (changed || burnTime > 0) {
                setChanged();
                sendData();
            }
        }
    }

    private void setHeat(HeatLevel heat) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof IncineratorBlock) || state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == heat)
            return;
        level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat), 3);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("BurnTime", burnTime);
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        if (clientPacket) {
            compound.putInt("ItemsPerSecond", itemsPerSecond);
            compound.putInt("FluidPerSecond", fluidPerSecond);
        }
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        burnTime = compound.getInt("BurnTime");
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        if (clientPacket) {
            itemsPerSecond = compound.getInt("ItemsPerSecond");
            fluidPerSecond = compound.getInt("FluidPerSecond");
        }
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.incinerator")));
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.incinerator.burn_time").withStyle(ChatFormatting.GRAY))
            .space()
            .add(Component.literal(burnTime > 0 ? formatTicks(burnTime) : "-")
                .withStyle(burnTime > 0 ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY))
            .forGoggles(tooltip, 1);
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.incinerator.items").withStyle(ChatFormatting.GRAY))
            .space()
            .add(Component.translatable("createevenmorerecipes.incinerator.per_second", itemsPerSecond)
                .withStyle(ChatFormatting.AQUA))
            .forGoggles(tooltip, 1);
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.incinerator.fluid").withStyle(ChatFormatting.GRAY))
            .space()
            .add(Component.translatable("createevenmorerecipes.incinerator.mb_per_second", fluidPerSecond)
                .withStyle(ChatFormatting.AQUA))
            .forGoggles(tooltip, 1);
        return true;
    }

    private static String formatTicks(int ticks) {
        int seconds = ticks / 20;
        return seconds >= 60 ? (seconds / 60) + "m " + (seconds % 60) + "s" : seconds + "s";
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /** One always-empty slot: a stack put in is destroyed, but only one stack per game tick. */
    private class Destroyer implements IItemHandler {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || level == null || level.getGameTime() == acceptedTick)
                return stack;
            if (!simulate) {
                acceptedTick = level.getGameTime();
                itemsWindow += stack.getCount();
                addBurn((long) stack.getBurnTime(null) * stack.getCount());
                setChanged();
            }
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return true;
        }
    }

    /** Fill only: the tank is voided each tick, nothing can be taken back out. */
    private class FluidSink implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return TANK_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return true;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return tank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}

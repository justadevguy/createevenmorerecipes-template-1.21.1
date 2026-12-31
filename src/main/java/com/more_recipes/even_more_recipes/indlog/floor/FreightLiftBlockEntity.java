package com.more_recipes.even_more_recipes.indlog.floor;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Carries ONE package (any Create package, a Cargo Crate, a Freight Container or a Pallet: Package Tubes refuse freight)
 * up or down a shaft to the nearest Freight Lift in its column, at {@value #BLOCKS_PER_SECOND_PER_RPM} blocks per second per RPM.
 * The package waits here ({@link Phase#WAITING}) until the lift above (below) is free, travels ({@link Phase#TRAVEL}, the
 * target is reserved), then leaves through the door ({@link Phase#ARRIVED}) into the inventory in front, or onto the floor
 * when the door opens on air. Work is event-driven: a scan of the column only while a package waits, once every 10 ticks.
 */
public class FreightLiftBlockEntity extends KineticBlockEntity {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final double BLOCKS_PER_SECOND_PER_RPM = 0.125;
    /** The farthest partner lift, in blocks. */
    public static final int MAX_RANGE = 64;

    public enum Phase { EMPTY, RESERVED, WAITING, TRAVEL, ARRIVED }

    private ItemStack stack = ItemStack.EMPTY;
    private Phase phase = Phase.EMPTY;
    private BlockPos target;
    private float progress;
    private int distance;

    private final IItemHandler handler = new LiftHandler();

    public FreightLiftBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler handler() {
        return handler;
    }

    public Phase phase() {
        return phase;
    }

    public Direction door() {
        return getBlockState().getValue(FreightLiftBlock.FACING);
    }

    public boolean sendsDown() {
        return getBlockState().getValue(FreightLiftBlock.SENDS_DOWN);
    }

    /** 0 empty, 5 waiting / travelling, 15 a package at the door. */
    public int comparator() {
        return switch (phase) {
            case ARRIVED -> 15;
            case WAITING, TRAVEL -> 5;
            default -> 0;
        };
    }

    private void set(Phase next) {
        phase = next;
        setChanged();
        notifyUpdate();
        if (level != null)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        switch (phase) {
            case WAITING -> {
                if (level.getGameTime() % 10 == 0 && getSpeed() != 0)
                    tryDepart();
            }
            case TRAVEL -> {
                if (getSpeed() == 0)
                    return;
                progress += (float) (Math.abs(getSpeed()) * BLOCKS_PER_SECOND_PER_RPM / 20 / Math.max(1, distance));
                if (progress >= 1)
                    deliver();
            }
            case ARRIVED -> {
                if (level.getGameTime() % 8 == 0)
                    pushOut();
            }
            case RESERVED -> {
                if (level.getGameTime() % 100 == 0 && !hasSender())
                    set(Phase.EMPTY);
            }
            default -> {}
        }
    }

    /** Finds the nearest lift in the column; departs only when it is empty and not reserved. */
    private void tryDepart() {
        Direction dir = sendsDown() ? Direction.DOWN : Direction.UP;
        for (int i = 1; i <= MAX_RANGE; i++) {
            BlockPos p = worldPosition.relative(dir, i);
            if (!level.isLoaded(p) || level.isOutsideBuildHeight(p))
                return;
            if (!(level.getBlockEntity(p) instanceof FreightLiftBlockEntity other))
                continue;
            if (other.phase != Phase.EMPTY)
                return;
            other.target = null;
            other.set(Phase.RESERVED);
            target = p;
            distance = i;
            progress = 0;
            set(Phase.TRAVEL);
            return;
        }
    }

    /** True while a lift above or below in the column is travelling towards this one. */
    private boolean hasSender() {
        for (Direction dir : new Direction[] {Direction.UP, Direction.DOWN})
            for (int i = 1; i <= MAX_RANGE; i++) {
                BlockPos p = worldPosition.relative(dir, i);
                if (!level.isLoaded(p) || level.isOutsideBuildHeight(p))
                    break;
                if (level.getBlockEntity(p) instanceof FreightLiftBlockEntity other && other.phase == Phase.TRAVEL
                    && worldPosition.equals(other.target))
                    return true;
            }
        return false;
    }

    private void deliver() {
        if (level.getBlockEntity(target) instanceof FreightLiftBlockEntity other && other.phase == Phase.RESERVED) {
            other.stack = stack;
            other.set(Phase.ARRIVED);
            stack = ItemStack.EMPTY;
            target = null;
            set(Phase.EMPTY);
        } else {
            // The partner was broken or replaced on the way: wait for another one.
            target = null;
            set(Phase.WAITING);
        }
    }

    private void pushOut() {
        Direction door = door();
        BlockPos front = worldPosition.relative(door);
        IItemHandler inv = level.getCapability(Capabilities.ItemHandler.BLOCK, front, door.getOpposite());
        if (inv != null) {
            ItemStack rest = ItemHandlerHelper.insertItemStacked(inv, stack, false);
            if (rest.getCount() != stack.getCount()) {
                stack = rest;
                if (rest.isEmpty())
                    set(Phase.EMPTY);
            }
            return;
        }
        if (level.getBlockState(front).getCollisionShape(level, front).isEmpty()) {
            Vec3 at = Vec3.atCenterOf(front);
            ItemEntity entity = new ItemEntity(level, at.x, at.y - 0.3, at.z, stack);
            entity.setDeltaMovement(Vec3.ZERO);
            level.addFreshEntity(entity);
            stack = ItemStack.EMPTY;
            set(Phase.EMPTY);
        }
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level != null && !stack.isEmpty())
            net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, stack);
        // A package travelling here from another lift loses its partner: that lift notices on arrival.
    }

    @Override
    public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Phase", phase.ordinal());
        tag.put("Package", stack.saveOptional(registries));
        tag.putFloat("Progress", progress);
        tag.putInt("Distance", distance);
        if (target != null)
            tag.putLong("Target", target.asLong());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        Phase[] all = Phase.values();
        phase = all[Math.max(0, Math.min(all.length - 1, tag.getInt("Phase")))];
        stack = ItemStack.parseOptional(registries, tag.getCompound("Package"));
        progress = tag.getFloat("Progress");
        distance = tag.getInt("Distance");
        target = tag.contains("Target") ? BlockPos.of(tag.getLong("Target")) : null;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.freight_lift.direction."
            + (sendsDown() ? "down" : "up"))).withStyle(ChatFormatting.GOLD));
        ChatFormatting colour = phase == Phase.EMPTY ? ChatFormatting.GRAY : ChatFormatting.GREEN;
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.freight_lift.status",
            Component.translatable("createevenmorerecipes.freight_lift.status." + phase.name().toLowerCase()).withStyle(colour)))
            .withStyle(ChatFormatting.GRAY));
        if (!stack.isEmpty())
            tooltip.add(Component.literal("    ").append(stack.getHoverName()).withStyle(ChatFormatting.AQUA));
        if (phase == Phase.TRAVEL)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.freight_lift.travel",
                distance, (int) (progress * 100))).withStyle(ChatFormatting.DARK_AQUA));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    /** One slot: accepts one package while empty; only the package that has ARRIVED can be taken out. */
    private final class LiftHandler implements IItemHandler {

        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return phase == Phase.ARRIVED ? stack : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack in, boolean simulate) {
            if (phase != Phase.EMPTY || in.isEmpty() || !isItemValid(slot, in))
                return in;
            if (!simulate) {
                stack = in.copyWithCount(1);
                set(Phase.WAITING);
            }
            return in.getCount() > 1 ? in.copyWithCount(in.getCount() - 1) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (phase != Phase.ARRIVED || amount < 1 || stack.isEmpty())
                return ItemStack.EMPTY;
            ItemStack out = stack.copy();
            if (!simulate) {
                stack = ItemStack.EMPTY;
                set(Phase.EMPTY);
            }
            return out;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack in) {
            return in.getItem() instanceof PackageItem;
        }
    }
}

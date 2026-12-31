package com.more_recipes.even_more_recipes.indlog.floor;

import java.util.List;

import javax.annotation.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Splits package traffic by address. It holds ONE package taken in at the back (the inserting side must not be FACING). The
 * address filter is the text of a sign on any side (as a Packager reads its sign; Create's wildcards work). A package that
 * matches (or any package when there is no sign) goes into the inventory in front, others into the left or right neighbour,
 * alternating, trying the other side when one refuses. Heavy packages (crates, Freight Containers) are packages too.
 */
public class CrossDockGateBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private ItemStack held = ItemStack.EMPTY;
    private boolean nextLeft;

    private final IItemHandler handler = new GateHandler();

    public CrossDockGateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IItemHandler handler(@Nullable Direction side) {
        return side == getBlockState().getValue(CrossDockGateBlock.FACING) ? null : handler;
    }

    public boolean isHolding() {
        return !held.isEmpty();
    }

    /** The sign text on any side, or null. */
    @Nullable
    public String filter() {
        if (level == null)
            return null;
        for (Direction side : Direction.values()) {
            BlockEntity be = level.getBlockEntity(worldPosition.relative(side));
            if (!(be instanceof SignBlockEntity sign))
                continue;
            for (boolean front : new boolean[] {true, false}) {
                SignText text = sign.getText(front);
                StringBuilder address = new StringBuilder();
                for (Component line : text.getMessages(false)) {
                    String s = line.getString();
                    if (!s.isBlank())
                        address.append(s.trim()).append(' ');
                }
                if (!address.toString().isBlank())
                    return address.toString().trim();
            }
        }
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || held.isEmpty() || level.getGameTime() % 2 != 0)
            return;
        Direction front = getBlockState().getValue(CrossDockGateBlock.FACING);
        String filter = filter();
        boolean match = filter == null || PackageItem.matchAddress(held, filter);
        boolean moved;
        if (match)
            moved = push(front);
        else {
            Direction first = nextLeft ? front.getCounterClockWise() : front.getClockWise();
            moved = push(first) || push(first.getOpposite());
            if (moved)
                nextLeft = !nextLeft;
        }
        if (moved && held.isEmpty()) {
            setChanged();
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    private boolean push(Direction side) {
        IItemHandler inv = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(side), side.getOpposite());
        if (inv == null)
            return false;
        ItemStack rest = ItemHandlerHelper.insertItemStacked(inv, held, false);
        boolean moved = rest.getCount() != held.getCount();
        held = rest;
        return moved;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level != null && !held.isEmpty())
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, held);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Held", held.saveOptional(registries));
        tag.putBoolean("NextLeft", nextLeft);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        held = ItemStack.parseOptional(registries, tag.getCompound("Held"));
        nextLeft = tag.getBoolean("NextLeft");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        String filter = filter();
        tooltip.add(Component.literal("    ").append(filter == null
            ? Component.translatable("createevenmorerecipes.cross_dock_gate.no_sign")
            : Component.translatable("createevenmorerecipes.cross_dock_gate.filter", filter)).withStyle(ChatFormatting.GOLD));
        return true;
    }

    private final class GateHandler implements IItemHandler {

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
            if (!held.isEmpty() || stack.isEmpty() || !isItemValid(slot, stack))
                return stack;
            if (!simulate) {
                held = stack.copyWithCount(1);
                setChanged();
            }
            return stack.getCount() > 1 ? stack.copyWithCount(stack.getCount() - 1) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getItem() instanceof PackageItem;
        }
    }
}

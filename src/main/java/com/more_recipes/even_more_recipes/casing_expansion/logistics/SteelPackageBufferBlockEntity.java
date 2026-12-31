package com.more_recipes.even_more_recipes.casing_expansion.logistics;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Stores up to {@link #SLOTS} packages/crates in FIFO order and forwards them out its front face on a short cooldown.
 */
public class SteelPackageBufferBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int SLOTS = 18;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return PackageItem.isPackage(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private int transferCooldown;

    public SteelPackageBufferBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<SteelPackageBufferBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.inventory);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int occupiedSlots() {
        int count = 0;
        for (int i = 0; i < SLOTS; i++)
            if (!inventory.getStackInSlot(i).isEmpty())
                count++;
        return count;
    }

    public int comparatorOutput() {
        return Math.round(15f * occupiedSlots() / SLOTS);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (transferCooldown > 0) {
            transferCooldown--;
            return;
        }
        transferCooldown = 6;
        Direction facing = getBlockState().getValue(SteelPackageBufferBlock.FACING);
        IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing), facing.getOpposite());
        if (target == null)
            return;
        // FIFO: move oldest non-empty slot forward
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack.isEmpty())
                continue;
            ItemStack remaining = stack.copy();
            for (int t = 0; t < target.getSlots() && !remaining.isEmpty(); t++)
                remaining = target.insertItem(t, remaining, false);
            if (remaining.getCount() != stack.getCount()) {
                inventory.setStackInSlot(i, remaining);
                compactQueue();
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
                break;
            }
        }
    }

    private void compactQueue() {
        int write = 0;
        for (int read = 0; read < SLOTS; read++) {
            ItemStack stack = inventory.getStackInSlot(read);
            if (!stack.isEmpty()) {
                if (write != read) {
                    inventory.setStackInSlot(write, stack);
                    inventory.setStackInSlot(read, ItemStack.EMPTY);
                }
                write++;
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.steel_package_buffer.title")
            .withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.steel_package_buffer.queued",
            occupiedSlots(), SLOTS).withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
        return true;
    }
}

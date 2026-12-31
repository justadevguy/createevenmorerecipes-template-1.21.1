package com.more_recipes.even_more_recipes.workshop.meshes;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Mesh Rack's six hooks: meshes only, one each; synced for the renderer. */
public class MeshRackBlockEntity extends SmartBlockEntity {

    public static final int SLOTS = 6;

    public final ItemStackHandler inventory = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(Sifters.MESHES);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (level != null && !level.isClientSide) {
                notifyUpdate();
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        }
    };

    public MeshRackBlockEntity(BlockPos pos, BlockState state) {
        this(MeshUpkeep.RACK_BE.get(), pos, state);
    }

    protected MeshRackBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int count() {
        int count = 0;
        for (int slot = 0; slot < SLOTS; slot++)
            if (!inventory.getStackInSlot(slot).isEmpty())
                count++;
        return count;
    }

    /** Hangs one mesh from the stack on the first free hook. */
    public void hang(ItemStack stack) {
        for (int slot = 0; slot < SLOTS; slot++)
            if (inventory.getStackInSlot(slot).isEmpty()) {
                inventory.setStackInSlot(slot, stack.split(1));
                level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1, 1);
                return;
            }
    }

    public void takeLast(Player player) {
        for (int slot = SLOTS - 1; slot >= 0; slot--) {
            ItemStack mesh = inventory.getStackInSlot(slot);
            if (mesh.isEmpty())
                continue;
            inventory.setStackInSlot(slot, ItemStack.EMPTY);
            player.getInventory().placeItemBackInInventory(mesh);
            return;
        }
    }

    /** Takes a mesh of this item from a rack touching {@code pos}, or empty. */
    public static ItemStack takeSpare(Level level, BlockPos pos, Item item) {
        for (Direction side : Direction.values()) {
            if (!(level.getBlockEntity(pos.relative(side)) instanceof MeshRackBlockEntity rack))
                continue;
            for (int slot = 0; slot < SLOTS; slot++) {
                ItemStack mesh = rack.inventory.getStackInSlot(slot);
                if (mesh.is(item)) {
                    rack.inventory.setStackInSlot(slot, ItemStack.EMPTY);
                    return mesh;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void destroy() {
        super.destroy();
        for (int slot = 0; slot < SLOTS; slot++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                inventory.getStackInSlot(slot));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Meshes", inventory.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inventory.deserializeNBT(registries, tag.getCompound("Meshes"));
    }
}

package com.more_recipes.even_more_recipes.revolution.power;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import com.more_recipes.even_more_recipes.revolution.ManualMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Optical Quality Scanner BE: inspects the slotted item against Create's FilteringBehaviour and emits redstone 15 on match.
 */
public class OpticalScannerBlockEntity extends SmartBlockEntity implements ManualMachine {

    private FilteringBehaviour filtering;
    private final ItemStackHandler buffer = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
            updatePower();
        }
    };

    public OpticalScannerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this,
            new CenteredSideValueBoxTransform((state, dir) -> dir.getAxis().isHorizontal()));
        behaviours.add(filtering);
    }

    public IItemHandler getItemHandler(Direction side) {
        return buffer;
    }

    private void updatePower() {
        if (level == null || level.isClientSide) {
            return;
        }
        ItemStack stack = buffer.getStackInSlot(0);
        boolean match = !stack.isEmpty() && (filtering == null || filtering.test(stack));
        if (getBlockState().getValue(OpticalScannerBlock.POWERED) != match) {
            level.setBlock(worldPosition, getBlockState().setValue(OpticalScannerBlock.POWERED, match), 3);
        }
    }

    public void insertFromPlayer(Player player, InteractionHand hand, ItemStack stack) {
        ItemStack rem = buffer.insertItem(0, stack.copy(), false);
        if (!player.isCreative()) {
            player.setItemInHand(hand, rem);
        }
    }

    public void extractToPlayer(Player player) {
        ItemStack extracted = buffer.extractItem(0, 64, false);
        if (!extracted.isEmpty()) {
            player.getInventory().placeItemBackInInventory(extracted);
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Buffer", buffer.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Buffer")) {
            buffer.deserializeNBT(registries, tag.getCompound("Buffer"));
        }
    }
}

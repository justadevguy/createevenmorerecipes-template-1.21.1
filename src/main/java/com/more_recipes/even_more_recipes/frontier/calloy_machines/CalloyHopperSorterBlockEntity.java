package com.more_recipes.even_more_recipes.frontier.calloy_machines;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Calloy Hopper-Sorter BE: 9-slot buffer, top filter slot, routes matching items forward and others down every 4 ticks.
 */
public class CalloyHopperSorterBlockEntity extends SmartBlockEntity {

    public final ItemStackHandler inv = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private FilteringBehaviour filtering;
    private int cooldown = 4;

    public CalloyHopperSorterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform.Sided() {
            @Override
            protected boolean isSideActive(BlockState state, Direction direction) {
                return direction == Direction.UP;
            }

            @Override
            protected net.minecraft.world.phys.Vec3 getSouthLocation() {
                return net.createmod.catnip.math.VecHelper.voxelSpace(8, 8, 15.5);
            }
        });
        behaviours.add(filtering);
    }

    public IItemHandler itemHandler() {
        return inv;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (--cooldown > 0)
            return;
        cooldown = 4;

        pullFromAbove();
        pushOut();
    }

    private void pullFromAbove() {
        if (level == null)
            return;
        IItemHandler above = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.above(), Direction.DOWN);
        if (above == null)
            return;
        for (int i = 0; i < above.getSlots(); i++) {
            ItemStack sim = above.extractItem(i, 16, true);
            if (sim.isEmpty())
                continue;
            ItemStack rem = ItemHandlerHelper.insertItemStacked(inv, sim, true);
            int fit = sim.getCount() - rem.getCount();
            if (fit > 0) {
                ItemStack pulled = above.extractItem(i, fit, false);
                ItemHandlerHelper.insertItemStacked(inv, pulled, false);
                return;
            }
        }
    }

    private void pushOut() {
        if (level == null)
            return;
        Direction facing = getBlockState().getValue(CalloyHopperSorterBlock.FACING);
        IItemHandler front = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing), facing.getOpposite());
        IItemHandler below = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.below(), Direction.UP);

        for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (s.isEmpty())
                continue;
            boolean matches = filtering.getFilter().isEmpty() || filtering.test(s);
            IItemHandler target = matches ? front : below;
            if (target == null)
                continue;
            ItemStack toSend = s.copyWithCount(Math.min(16, s.getCount()));
            ItemStack rem = ItemHandlerHelper.insertItemStacked(target, toSend, false);
            int sent = toSend.getCount() - rem.getCount();
            if (sent > 0) {
                inv.extractItem(i, sent, false);
                return;
            }
        }
    }

    public void dropContents() {
        if (level == null || level.isClientSide)
            return;
        for (int i = 0; i < inv.getSlots(); i++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), inv.getStackInSlot(i));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inv", inv.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inv.deserializeNBT(registries, tag.getCompound("Inv"));
    }
}

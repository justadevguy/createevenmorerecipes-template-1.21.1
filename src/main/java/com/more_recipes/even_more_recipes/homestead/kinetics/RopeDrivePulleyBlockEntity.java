package com.more_recipes.even_more_recipes.homestead.kinetics;

import java.util.List;

import javax.annotation.Nullable;

import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Propagates kinetic rotation across a linked Rope Drive Pulley up to 24 blocks away.
 */
public class RopeDrivePulleyBlockEntity extends KineticBlockEntity {

    @Nullable
    private BlockPos linkedPos;

    public RopeDrivePulleyBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void linkTo(@Nullable BlockPos target) {
        detachKinetics();
        this.linkedPos = target;
        setChanged();
        sendData();
        attachKinetics();
    }

    @Nullable
    public BlockPos getLinkedPos() {
        return linkedPos;
    }

    @Override
    public List<BlockPos> addPropagationLocations(IRotate block, BlockState state, List<BlockPos> neighbours) {
        super.addPropagationLocations(block, state, neighbours);
        if (linkedPos != null && level != null && level.isLoaded(linkedPos)
            && level.getBlockEntity(linkedPos) instanceof RopeDrivePulleyBlockEntity) {
            neighbours.add(linkedPos);
        }
        return neighbours;
    }

    @Override
    public void remove() {
        if (level != null && !level.isClientSide && linkedPos != null
            && level.getBlockEntity(linkedPos) instanceof RopeDrivePulleyBlockEntity other) {
            other.linkTo(null);
        }
        super.remove();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (linkedPos != null) {
            tag.putLong("LinkedPos", linkedPos.asLong());
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        linkedPos = tag.contains("LinkedPos") ? BlockPos.of(tag.getLong("LinkedPos")) : null;
    }
}

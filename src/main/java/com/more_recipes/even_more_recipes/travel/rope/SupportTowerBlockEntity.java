package com.more_recipes.even_more_recipes.travel.rope;

import com.more_recipes.even_more_recipes.travel.zip.CableAnchorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A cable anchor that remembers which Drive Station runs the ropeway through it. */
public class SupportTowerBlockEntity extends CableAnchorBlockEntity {

    /** Offset to the Drive Station, or null. */
    private BlockPos drive;

    public SupportTowerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    void setDrive(BlockPos station) {
        BlockPos offset = station.subtract(worldPosition);
        if (offset.equals(drive))
            return;
        drive = offset;
        setChanged();
    }

    RopewayDriveBlockEntity drive() {
        return drive != null && level.getBlockEntity(worldPosition.offset(drive)) instanceof RopewayDriveBlockEntity station
            ? station : null;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (drive != null)
            tag.putLong("Drive", drive.asLong());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        drive = tag.contains("Drive") ? BlockPos.of(tag.getLong("Drive")) : null;
    }
}

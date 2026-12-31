package com.more_recipes.even_more_recipes.travel.water;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Steers the boats between this buoy and the next one towards the next. The link is an offset, like a cable's. */
public class GuideBuoyBlockEntity extends SmartBlockEntity {

    private static final double SPEED = 0.35;

    private BlockPos next;

    public GuideBuoyBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    void link(BlockPos other) {
        next = other == null ? null : other.subtract(worldPosition);
        notifyUpdate();
    }

    @Override
    public void tick() {
        super.tick();
        if (next == null)
            return;
        BlockPos target = worldPosition.offset(next);
        if (!level.isLoaded(target) || !(level.getBlockState(target).getBlock() instanceof GuideBuoyBlock))
            return;
        Vec3 from = Vec3.atBottomCenterOf(worldPosition);
        Vec3 to = Vec3.atBottomCenterOf(target);
        for (Boat boat : Boating.along(level, worldPosition, from, to, 2.5, 1.5, 1.5))
            Boating.steer(level, worldPosition, boat, from, to, SPEED);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (next != null)
            tag.putLong("Next", next.asLong());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        next = tag.contains("Next") ? BlockPos.of(tag.getLong("Next")) : null;
    }
}

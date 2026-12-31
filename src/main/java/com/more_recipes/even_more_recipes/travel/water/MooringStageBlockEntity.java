package com.more_recipes.even_more_recipes.travel.water;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Holds the boats above the stage. A release (click, redstone or timer) sends them on for {@link #LAUNCH_TICKS}. */
public class MooringStageBlockEntity extends SmartBlockEntity {

    private static final int[] TIMERS = {0, 5, 10, 20};
    private static final int LAUNCH_TICKS = 40;
    private static final double LAUNCH_SPEED = 0.6;

    private int timer;
    /** Game time until which boats are launched instead of held. */
    private long launchUntil;
    private int waited;

    public MooringStageBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    int cycleTimer() {
        for (int i = 0; i < TIMERS.length; i++)
            if (TIMERS[i] == timer) {
                timer = TIMERS[(i + 1) % TIMERS.length];
                break;
            }
        waited = 0;
        notifyUpdate();
        return timer;
    }

    void release() {
        launchUntil = level.getGameTime() + LAUNCH_TICKS;
        waited = 0;
        notifyUpdate();
    }

    @Override
    public void tick() {
        super.tick();
        Direction facing = getBlockState().getValue(MooringStageBlock.FACING);
        Vec3 centre = Vec3.atCenterOf(worldPosition);
        Vec3 ahead = centre.add(Vec3.atLowerCornerOf(facing.getNormal()).scale(8));
        boolean launching = level.getGameTime() < launchUntil;
        // While launching the reach runs ahead of the stage, so the boat keeps the push as it leaves.
        List<Boat> boats = Boating.along(level, worldPosition, centre, launching ? ahead : centre, 1.3, 0.5, 3);
        for (Boat boat : boats) {
            if (launching)
                Boating.steer(level, worldPosition, boat, centre, ahead, LAUNCH_SPEED);
            else
                Boating.hold(level, worldPosition, boat, centre);
        }
        if (level.isClientSide || launching || timer == 0)
            return;
        waited = boats.isEmpty() ? 0 : waited + 1;
        if (waited >= timer * 20)
            release();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Timer", timer);
        tag.putLong("LaunchUntil", launchUntil);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        timer = tag.getInt("Timer");
        launchUntil = tag.getLong("LaunchUntil");
    }
}

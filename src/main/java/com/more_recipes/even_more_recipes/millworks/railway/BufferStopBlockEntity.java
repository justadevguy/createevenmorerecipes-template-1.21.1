package com.more_recipes.even_more_recipes.millworks.railway;

import java.util.List;

import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Looks for carriages in a 16-block box every {@link #IDLE_INTERVAL} ticks; while one is there it checks every
 * {@link #ACTIVE_INTERVAL} ticks and stops a train that is driving into the buffers (its carriage box, grown by
 * {@link #REACH} block, holds the buffer face). A train driving away is left alone, so it can leave again.
 */
public class BufferStopBlockEntity extends SmartBlockEntity {

    public static final int IDLE_INTERVAL = 20;
    public static final int ACTIVE_INTERVAL = 2;
    /** Half the width of the search box (16 blocks wide). */
    public static final int SEARCH_RADIUS = 8;
    public static final double REACH = 1;

    private int cooldown;

    public BufferStopBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --cooldown > 0)
            return;
        List<CarriageContraptionEntity> carriages =
            RailUtil.carriages(level, new AABB(worldPosition).inflate(SEARCH_RADIUS));
        cooldown = carriages.isEmpty() ? IDLE_INTERVAL : ACTIVE_INTERVAL;
        if (carriages.isEmpty())
            return;
        Direction facing = getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        Vec3 normal = Vec3.atLowerCornerOf(facing.getNormal());
        Vec3 face = Vec3.atCenterOf(worldPosition).add(normal.scale(0.5));
        for (CarriageContraptionEntity carriage : carriages) {
            Train train = RailUtil.train(carriage);
            if (train == null || Math.abs(train.speed) < 1e-4)
                continue;
            Vec3 movement = carriage.position().subtract(carriage.xo, carriage.yo, carriage.zo);
            if (movement.dot(normal) >= -1e-4 || !carriage.getBoundingBox().inflate(REACH).contains(face))
                continue;
            train.speed = 0;
            train.targetSpeed = 0;
            level.playSound(null, worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.6f, 0.5f);
        }
    }
}

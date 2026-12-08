package com.more_recipes.even_more_recipes.millworks.railway;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Every {@link #INTERVAL} ticks: closes while the gate gets redstone or a carriage is within {@link #RANGE} blocks (one AABB
 * query), and alternates the lamps while closed. While closed it rings the bell every {@link #BELL_INTERVAL} ticks and pushes
 * living entities standing under the arm back out, away from the arm's end, each tick (one tiny AABB query).
 */
public class RailwayCrossingGateBlockEntity extends SmartBlockEntity {

    public static final int INTERVAL = 10;
    public static final int BELL_INTERVAL = 20;
    public static final int RANGE = 16;
    /** Blocks the arm reaches past the gate's own block. */
    public static final int ARM_REACH = 1;
    public static final double PUSH_SPEED = 0.25;

    public RailwayCrossingGateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long time = level.getGameTime();
        BlockState state = getBlockState();
        boolean closed = state.getValue(RailwayCrossingGateBlock.CLOSED);
        if (time % INTERVAL == 0) {
            boolean want = level.hasNeighborSignal(worldPosition)
                || !RailUtil.carriages(level, new AABB(worldPosition).inflate(RANGE)).isEmpty();
            boolean lit = want && (want != closed || !state.getValue(RailwayCrossingGateBlock.LIT));
            if (want != closed || lit != state.getValue(RailwayCrossingGateBlock.LIT)) {
                state = state.setValue(RailwayCrossingGateBlock.CLOSED, want).setValue(RailwayCrossingGateBlock.LIT, lit);
                level.setBlock(worldPosition, state, Block.UPDATE_ALL);
                closed = want;
            }
        }
        if (!closed)
            return;
        if (time % BELL_INTERVAL == 0)
            level.playSound(null, worldPosition, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 0.7f, 1.6f);
        Direction facing = state.getValue(RailwayCrossingGateBlock.FACING);
        AABB under = AABB.encapsulatingFullBlocks(worldPosition, worldPosition.relative(facing, ARM_REACH)).expandTowards(0, 1, 0);
        Vec3 push = Vec3.atLowerCornerOf(facing.getOpposite().getNormal()).scale(PUSH_SPEED);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, under, e -> !e.isSpectator())) {
            Vec3 motion = entity.getDeltaMovement();
            entity.setDeltaMovement(push.x, motion.y, push.z);
            entity.hurtMarked = true;
        }
    }
}

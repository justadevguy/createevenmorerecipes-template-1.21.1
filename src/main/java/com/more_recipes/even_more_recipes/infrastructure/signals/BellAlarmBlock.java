package com.more_recipes.even_more_recipes.infrastructure.signals;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A bell on a bracket (floor, wall or ceiling). While powered it rings every {@link #RING_INTERVAL} ticks, driven by
 * scheduled block ticks (no block entity), and does what a vanilla bell does: villagers within {@link #HEARD_RANGE} hear it
 * (run inside), raiders within {@link #GLOW_RANGE} glow for {@link #GLOW_TICKS}.
 */
public class BellAlarmBlock extends FaceAttachedHorizontalDirectionalBlock {

    public static final MapCodec<BellAlarmBlock> CODEC = simpleCodec(BellAlarmBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public static final int RING_INTERVAL = 20;
    public static final double HEARD_RANGE = 32, GLOW_RANGE = 48;
    public static final int GLOW_TICKS = 60;
    public static final float VOLUME = 2.0f;

    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(3, 0, 3, 13, 10, 13), Direction.UP);

    public BellAlarmBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FACE, AttachFace.WALL)
            .setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FACE, POWERED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(getConnectedDirection(state));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide && !oldState.is(this))
            checkPower(state, level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide)
            checkPower(state, level, pos);
    }

    private void checkPower(BlockState state, Level level, BlockPos pos) {
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(POWERED))
            return;
        level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
        if (powered)
            level.scheduleTick(pos, this, 1);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(POWERED))
            return;
        ring(level, pos);
        level.scheduleTick(pos, this, RING_INTERVAL);
    }

    private static void ring(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, VOLUME, 1.0f);
        Vec3 center = Vec3.atCenterOf(pos);
        List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(GLOW_RANGE),
            entity -> entity.isAlive() && !entity.isRemoved());
        long time = level.getGameTime();
        for (LivingEntity entity : nearby) {
            double distance = SableCompat.distanceSqr(level, center, entity.position());
            if (distance <= HEARD_RANGE * HEARD_RANGE)
                entity.getBrain().setMemory(MemoryModuleType.HEARD_BELL_TIME, time);
            if (distance <= GLOW_RANGE * GLOW_RANGE && entity.getType().is(EntityTypeTags.RAIDERS))
                entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOW_TICKS));
        }
    }
}

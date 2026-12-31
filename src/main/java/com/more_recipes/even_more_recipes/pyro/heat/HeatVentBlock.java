package com.more_recipes.even_more_recipes.pyro.heat;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * The Heat Vent: sits on top of a Heat Conduit and shows the heat of the heater at the line's other end (Create's
 * {@link BlazeBurnerBlock#HEAT_LEVEL}, so a Basin, boiler or Stirling Engine on it reads it like a burner). Its block entity
 * looks the heater up every {@value HeatVentBlockEntity#CHECK_INTERVAL} ticks.
 */
public class HeatVentBlock extends Block implements IBE<HeatVentBlockEntity> {

    public static final MapCodec<HeatVentBlock> CODEC = simpleCodec(HeatVentBlock::new);

    public HeatVentBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    /** Superheat survives a line of this many conduits. */
    public int superheatReach() {
        return HeatConduits.SEETHING_REACH;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(BlazeBurnerBlock.HEAT_LEVEL));
    }

    public static int light(BlockState state) {
        HeatLevel heat = state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
        return heat == HeatLevel.SEETHING ? 12 : heat == HeatLevel.KINDLED ? 9 : 0;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        HeatLevel heat = state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
        if (heat != HeatLevel.KINDLED && heat != HeatLevel.SEETHING || random.nextInt(6) != 0)
            return;
        if (!level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty())
            return;
        level.addParticle(heat == HeatLevel.SEETHING ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMOKE,
            pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 1.0, pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0, 0.02, 0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<HeatVentBlockEntity> getBlockEntityClass() {
        return HeatVentBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HeatVentBlockEntity> getBlockEntityType() {
        return PyroHeat.VENT_BE.get();
    }
}

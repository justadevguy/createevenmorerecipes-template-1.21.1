package com.more_recipes.even_more_recipes.kinetic.heat;

import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * The Friction Heater: a shaft runs through it along {@code HORIZONTAL_AXIS}, and its top is a heating coil that
 * glows while the shaft turns fast enough. It carries Create's own {@link BlazeBurnerBlock#HEAT_LEVEL} property
 * ({@code blaze}), so a Basin above it reads its heat with no mixin at all, and a Fluid Tank boiler above it counts it
 * as a heater (see {@link KineticHeat#commonSetup()}). Only {@code NONE} and {@code KINDLED} are ever set: Heated,
 * never Superheated.
 */
public class FrictionHeaterBlock extends HorizontalAxisKineticBlock implements IBE<FrictionHeaterBlockEntity> {

    public FrictionHeaterBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    public static boolean isKindled(BlockState state) {
        return state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != HeatLevel.NONE;
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(BlazeBurnerBlock.HEAT_LEVEL);
        super.createBlockStateDefinition(builder);
    }

    /** The shaft goes through both ends (the block's rotation axis is its horizontal axis). */
    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_AXIS);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!isKindled(state))
            return;
        if (random.nextInt(12) == 0)
            level.playLocalSound(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, SoundEvents.FURNACE_FIRE_CRACKLE,
                SoundSource.BLOCKS, .6f, 1.2f, false);
        // Sparks and the odd wisp of smoke off the coil.
        if (random.nextInt(3) == 0)
            level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + .2 + random.nextDouble() * .6, pos.getY() + 1.02,
                pos.getZ() + .2 + random.nextDouble() * .6, 0, 0.01, 0);
        if (random.nextInt(8) == 0)
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + .2 + random.nextDouble() * .6, pos.getY() + 1.05,
                pos.getZ() + .2 + random.nextDouble() * .6, 0, 0.03, 0);
    }

    @Override
    public Class<FrictionHeaterBlockEntity> getBlockEntityClass() {
        return FrictionHeaterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FrictionHeaterBlockEntity> getBlockEntityType() {
        return KineticHeat.FRICTION_HEATER_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}

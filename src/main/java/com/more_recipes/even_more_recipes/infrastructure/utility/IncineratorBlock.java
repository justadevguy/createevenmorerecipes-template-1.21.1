package com.more_recipes.even_more_recipes.infrastructure.utility;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * The Incinerator: destroys the items and fluids put into it and burns what can burn. While it burns it is KINDLED
 * through Create's {@link BlazeBurnerBlock#HEAT_LEVEL} property (so a Basin above reads Heated, as for the Coke
 * Firebox), otherwise NONE.
 */
public class IncineratorBlock extends Block implements IBE<IncineratorBlockEntity> {

    public static final MapCodec<IncineratorBlock> CODEC = simpleCodec(IncineratorBlock::new);

    public IncineratorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(BlazeBurnerBlock.HEAT_LEVEL));
    }

    public static boolean isLit(BlockState state) {
        return state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == HeatLevel.KINDLED;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!isLit(state))
            return;
        if (random.nextInt(3) == 0 && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty())
            level.addParticle(random.nextInt(4) == 0 ? ParticleTypes.FLAME : ParticleTypes.SMOKE,
                pos.getX() + 0.25 + random.nextDouble() * 0.5, pos.getY() + 1.0,
                pos.getZ() + 0.25 + random.nextDouble() * 0.5, 0, 0.04, 0);
        if (random.nextInt(60) == 0)
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FURNACE_FIRE_CRACKLE,
                SoundSource.BLOCKS, 0.6f, 0.9f + random.nextFloat() * 0.3f, false);
    }

    @Override
    public Class<IncineratorBlockEntity> getBlockEntityClass() {
        return IncineratorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends IncineratorBlockEntity> getBlockEntityType() {
        return Utilities.INCINERATOR_BE.get();
    }
}

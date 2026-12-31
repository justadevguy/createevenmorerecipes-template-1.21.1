package com.more_recipes.even_more_recipes.steelvariants;

import java.util.function.Supplier;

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

/** A Silal firebox lining that stores the heat of the block below and gives it back to work above. */
public class ForgeHearthBlock extends Block implements IBE<ForgeHearthBlockEntity> {

    private final Supplier<BlockEntityType<ForgeHearthBlockEntity>> type;

    public ForgeHearthBlock(Properties properties, Supplier<BlockEntityType<ForgeHearthBlockEntity>> type) {
        super(properties);
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(p -> new ForgeHearthBlock(p, type));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(BlazeBurnerBlock.HEAT_LEVEL));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != HeatLevel.NONE && random.nextInt(8) == 0
            && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty())
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.25 + random.nextDouble() * 0.5, pos.getY() + 1.0,
                pos.getZ() + 0.25 + random.nextDouble() * 0.5, 0, 0.03, 0);
    }

    @Override
    public Class<ForgeHearthBlockEntity> getBlockEntityClass() {
        return ForgeHearthBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ForgeHearthBlockEntity> getBlockEntityType() {
        return type.get();
    }
}

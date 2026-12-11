package com.more_recipes.even_more_recipes.fluids2.coffee;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Coffee Bush: a four-stage crop on farmland that grows like beetroot (a third of the random ticks count). A ripe bush
 * drops 2 to 4 Coffee Cherries, an unripe one drops 1 (the loot table is generated), and the cherries are also its seed, so
 * Create's Mechanical Harvester and the Nature Crop Harvester / Planter treat it like any other crop.
 */
public class CoffeeBushBlock extends CropBlock {

    public static final MapCodec<CoffeeBushBlock> CODEC = simpleCodec(CoffeeBushBlock::new);
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    private static final VoxelShape[] SHAPE_BY_AGE = {
        net.minecraft.world.level.block.Block.box(2, 0, 2, 14, 4, 14), net.minecraft.world.level.block.Block.box(2, 0, 2, 14, 8, 14),
        net.minecraft.world.level.block.Block.box(1, 0, 1, 15, 12, 15), net.minecraft.world.level.block.Block.box(1, 0, 1, 15, 15, 15)};

    public CoffeeBushBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<CoffeeBushBlock> codec() {
        return CODEC;
    }

    @Override
    protected IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    public int getMaxAge() {
        return MAX_AGE;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return Coffee.COFFEE_CHERRIES.get();
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) != 0)
            super.randomTick(state, level, pos, random);
    }

    @Override
    protected int getBonemealAgeIncrease(Level level) {
        return super.getBonemealAgeIncrease(level) / 3;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_AGE[getAge(state)];
    }
}

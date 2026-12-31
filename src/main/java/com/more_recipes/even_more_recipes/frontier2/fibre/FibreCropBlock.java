package com.more_recipes.even_more_recipes.frontier2.fibre;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Flax or Hemp: a four-stage {@link CropBlock} on farmland. A plain {@code CropBlock}, so Create's Mechanical Harvester and the
 * Nature Crop Harvester / Planter treat it like wheat. {@link FibreCrops.Crop#slowdown()} counts how many random ticks it takes
 * (hemp is slower than flax); bone meal adds half the vanilla age.
 */
public class FibreCropBlock extends CropBlock {

    /** Only used by the registry-codec machinery, never at run time: a block built from it is the first crop. */
    public static final MapCodec<FibreCropBlock> CODEC = simpleCodec(p -> new FibreCropBlock(p, FibreCrops.CROPS.get(0)));
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

    private final FibreCrops.Crop crop;
    private final VoxelShape[] shapes = new VoxelShape[MAX_AGE + 1];

    public FibreCropBlock(Properties properties, FibreCrops.Crop crop) {
        super(properties);
        this.crop = crop;
        for (int age = 0; age <= MAX_AGE; age++)
            shapes[age] = Block.box(2, 0, 2, 14, Math.max(2, Math.round(crop.height() * (age + 1) / 4.0f)), 14);
    }

    @Override
    public MapCodec<FibreCropBlock> codec() {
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
        return crop.seed().get();
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (crop.slowdown() <= 1 || random.nextInt(crop.slowdown()) == 0)
            super.randomTick(state, level, pos, random);
    }

    @Override
    protected int getBonemealAgeIncrease(Level level) {
        return Math.max(1, super.getBonemealAgeIncrease(level) / 2);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes[getAge(state)];
    }
}

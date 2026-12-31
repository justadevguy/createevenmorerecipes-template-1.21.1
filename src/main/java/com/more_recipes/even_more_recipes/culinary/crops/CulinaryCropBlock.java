package com.more_recipes.even_more_recipes.culinary.crops;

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
 * One of the Culinary crops: a four-stage {@link CropBlock} on farmland (or Loam turned into farmland). A crop is described by
 * its {@link CulinaryCrops.Crop} row: how tall it grows and how many random ticks count (vanilla wheat is 1, Vanilla and Pepper
 * are slower). Because it is a plain {@code CropBlock}, Create's Mechanical Harvester and the Crop Harvester / Planter treat it
 * like any other crop (the planter replants from the stored seed, the harvester keeps one seed of the drops to replant).
 */
public class CulinaryCropBlock extends CropBlock {

    /** Only used by the registry-codec machinery, never at run time: a block built from it is the first crop. */
    public static final MapCodec<CulinaryCropBlock> CODEC = simpleCodec(p -> new CulinaryCropBlock(p, CulinaryCrops.CROPS.get(0)));
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

    private final CulinaryCrops.Crop crop;
    private final VoxelShape[] shapes = new VoxelShape[MAX_AGE + 1];

    public CulinaryCropBlock(Properties properties, CulinaryCrops.Crop crop) {
        super(properties);
        this.crop = crop;
        for (int age = 0; age <= MAX_AGE; age++)
            shapes[age] = Block.box(2, 0, 2, 14, Math.max(2, Math.round(crop.height() * (age + 1) / 4.0f)), 14);
    }

    @Override
    public MapCodec<CulinaryCropBlock> codec() {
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

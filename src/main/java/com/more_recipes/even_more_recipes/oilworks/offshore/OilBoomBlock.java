package com.more_recipes.even_more_recipes.oilworks.offshore;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Oil Boom: a floating barrier on the water surface. It is a real block in the surface layer, so a spreading Oil Slick
 * cannot enter it ({@link OilSlickFluid} checks for it explicitly), and a well with a Boom within 4 blocks never blows out.
 */
public class OilBoomBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 4, 16);

    public OilBoomBlock(Properties properties) {
        super(properties);
    }

    /** Floats on water (or on another floating block). */
    public static boolean floatsHere(LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getFluidState(below).is(FluidTags.WATER) && level.getFluidState(below).isSource()
            || level.getBlockState(below).getBlock() instanceof OilBoomBlock;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return floatsHere(level, pos);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos,
                                     BlockPos neighborPos) {
        return !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState()
            : super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}

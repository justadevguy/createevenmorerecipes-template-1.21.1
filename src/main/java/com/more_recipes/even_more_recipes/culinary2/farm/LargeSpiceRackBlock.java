package com.more_recipes.even_more_recipes.culinary2.farm;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.culinary.spices.SpiceRackBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Large Spice Rack: a full-height wall shelf with 18 slots. Interaction, comparator and drops are the Spice Rack's. */
public class LargeSpiceRackBlock extends SpiceRackBlock {

    private static final VoxelShape NORTH = Block.box(0, 0, 11, 16, 16, 16);
    private static final VoxelShape SOUTH = Block.box(0, 0, 0, 16, 16, 5);
    private static final VoxelShape EAST = Block.box(0, 0, 0, 5, 16, 16);
    private static final VoxelShape WEST = Block.box(11, 0, 0, 16, 16, 16);

    public LargeSpiceRackBlock(Properties properties) {
        super(properties);
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LargeSpiceRackBlockEntity(FarmSpices.LARGE_SPICE_RACK_BE.get(), pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
            default -> NORTH;
        };
    }
}

package com.more_recipes.even_more_recipes.culinary.chocolate;

import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.culinary.bakery.FlavorCakeBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A box of seven different chocolates, eaten (or lifted out with a Cake Knife) one column at a time. */
public class AssortmentBoxBlock extends FlavorCakeBlock {

    private static final VoxelShape SHAPE = Block.box(1, 0, 2, 15, 4, 14);
    private final List<Supplier<Item>> pieces;

    /** {@code pieces} has one entry for each of the {@code bites} states. */
    public AssortmentBoxBlock(Properties properties, List<Supplier<Item>> pieces) {
        super(properties, pieces.get(0));
        this.pieces = pieces;
    }

    @Override
    protected Item slice(BlockState state) {
        return pieces.get(state.getValue(BITES)).get();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}

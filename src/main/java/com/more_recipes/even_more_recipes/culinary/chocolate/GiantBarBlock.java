package com.more_recipes.even_more_recipes.culinary.chocolate;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.culinary.bakery.FlavorCakeBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A giant chocolate bar lying flat: seven squares ({@code bites} 0 to 6) that are eaten or cut off with a Cake Knife like a
 * {@link FlavorCakeBlock}; each square is the plain bar.
 */
public class GiantBarBlock extends FlavorCakeBlock {

    private static final VoxelShape[] BAR_SHAPES = new VoxelShape[MAX_BITES + 1];
    static {
        for (int bites = 0; bites <= MAX_BITES; bites++)
            BAR_SHAPES[bites] = Block.box(1 + 2 * bites, 0, 2, 15, 3, 14);
    }

    public GiantBarBlock(Properties properties, Supplier<Item> square) {
        super(properties, square);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return BAR_SHAPES[state.getValue(BITES)];
    }
}

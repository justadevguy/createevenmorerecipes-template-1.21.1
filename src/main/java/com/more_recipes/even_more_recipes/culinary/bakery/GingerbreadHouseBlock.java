package com.more_recipes.even_more_recipes.culinary.bakery;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Gingerbread House (Bakery chat 4): a placeable cake-like block of seven pieces ({@code bites} 0 to 6). Eating and cutting work
 * exactly like {@link FlavorCakeBlock} (an empty hand eats a piece when hungry, a Cake Knife cuts one into your inventory, Sugar Rush
 * for every piece); the model loses its roof first, then the chimney, the walls and the front. The shape stays the whole house.
 */
public class GingerbreadHouseBlock extends FlavorCakeBlock {

    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 15, 15);

    public GingerbreadHouseBlock(Properties properties, Supplier<Item> piece) {
        super(properties, piece);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}

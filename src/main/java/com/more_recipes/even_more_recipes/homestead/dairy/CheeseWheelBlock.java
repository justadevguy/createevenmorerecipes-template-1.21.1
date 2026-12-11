package com.more_recipes.even_more_recipes.homestead.dairy;

import com.more_recipes.even_more_recipes.homestead.materials.HomesteadMaterials;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Placeable 4-wedge Cheese Wheel. Right-click eats a wedge (or shift-right-click collects a cheese_wedge item).
 */
public class CheeseWheelBlock extends Block {

    public static final IntegerProperty BITES = IntegerProperty.create("bites", 0, 3);
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 6, 14);

    public CheeseWheelBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BITES, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BITES);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                player.getInventory().placeItemBackInInventory(new ItemStack(HomesteadMaterials.CHEESE_WEDGE.get()));
            } else if (player.canEat(false)) {
                player.getFoodData().eat(5, 0.7f);
            } else {
                return InteractionResult.PASS;
            }
            int bites = state.getValue(BITES);
            if (bites >= 3) {
                level.removeBlock(pos, false);
            } else {
                level.setBlock(pos, state.setValue(BITES, bites + 1), 3);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}

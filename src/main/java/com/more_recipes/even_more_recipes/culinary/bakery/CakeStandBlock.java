package com.more_recipes.even_more_recipes.culinary.bakery;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Cake Stand (Bakery chat 3): a porcelain pedestal a cake stands on (its plate is level with the top of the block, so a
 * cake placed on it sits flush). Right click it with a Cake Dome to put the glass dome over the cake; the model of a domed stand reaches up
 * into the block above. A domed cake cannot be eaten or cut ({@link CakeSupport#blockedByDome}); sneak with an empty hand to lift the
 * dome off again. Breaking the stand returns the dome.
 */
public class CakeStandBlock extends Block {

    public static final BooleanProperty DOMED = BooleanProperty.create("domed");

    private static final VoxelShape SHAPE = Shapes.or(Block.box(3, 0, 3, 13, 2, 13), Block.box(6.5, 2, 6.5, 9.5, 13, 9.5),
        Block.box(1, 13, 1, 15, 16, 15));

    public CakeStandBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(DOMED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DOMED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(BakeryShowpieces.CAKE_DOME.get()) || state.getValue(DOMED))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(DOMED, true), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 1.0f, 1.0f);
            if (!player.getAbilities().instabuild)
                stack.shrink(1);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(DOMED) || !player.isShiftKeyDown())
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(DOMED, false), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 1.0f, 1.3f);
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(BakeryShowpieces.CAKE_DOME.get()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && state.getValue(DOMED) && !level.isClientSide)
            popResource(level, pos, new ItemStack(BakeryShowpieces.CAKE_DOME.get()));
        super.onRemove(state, level, pos, newState, moving);
    }
}

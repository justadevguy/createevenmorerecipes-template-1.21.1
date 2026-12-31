package com.more_recipes.even_more_recipes.workshop.meshes;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Hand Sieve: click with a pre-Bronze mesh to fit it, with gravel (or any dry sifting material) to load it, then
 * with an empty hand to shake it. Sneak with an empty hand to take everything out.
 */
public class HandSieveBlock extends Block implements IBE<HandSieveBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 11, 16);

    public HandSieveBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        HandSieveBlockEntity sieve = getBlockEntity(level, pos);
        if (sieve == null || stack.isEmpty() || !sieve.accepts(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            sieve.insert(player, stack);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        HandSieveBlockEntity sieve = getBlockEntity(level, pos);
        if (sieve == null)
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            if (player.isShiftKeyDown())
                sieve.takeAll(player);
            else
                sieve.shake(player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<HandSieveBlockEntity> getBlockEntityClass() {
        return HandSieveBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HandSieveBlockEntity> getBlockEntityType() {
        return MeshUpkeep.SIEVE_BE.get();
    }
}

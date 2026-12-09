package com.more_recipes.even_more_recipes.fluids.leacher;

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
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** The Lye Leacher: a hopper-shaped vat. Click with an ingredient to load it, empty-handed to take it back. */
public class LeacherBlock extends Block implements IBE<LeacherBlockEntity> {

    private static final VoxelShape SHAPE = Shapes.or(Shapes.box(0, 0.625, 0, 1, 1, 1), Shapes.box(0.25, 0.25, 0.25, 0.75, 0.625, 0.75),
        Shapes.box(0.375, 0, 0.375, 0.625, 0.25, 0.625));

    public LeacherBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, leacher -> {
            ItemStack left = leacher.itemHandler().insertItem(0, stack.copy(), false);
            if (left.getCount() != stack.getCount() && !player.getAbilities().instabuild)
                stack.setCount(left.getCount());
        });
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, leacher -> {
            ItemStack inSlot = leacher.inputInv.getStackInSlot(0);
            if (inSlot.isEmpty())
                return;
            ItemHandlerHelper.giveItemToPlayer(player, inSlot.copy());
            leacher.inputInv.setStackInSlot(0, ItemStack.EMPTY);
        });
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<LeacherBlockEntity> getBlockEntityClass() {
        return LeacherBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LeacherBlockEntity> getBlockEntityType() {
        return Leachers.LEACHER_TYPE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}

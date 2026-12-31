package com.more_recipes.even_more_recipes.workshop.meshes;

import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Six meshes on a wall rack. Click with a mesh to hang it, with an empty hand to take the last one. */
public class MeshRackBlock extends HorizontalFacingBlock implements IBE<MeshRackBlockEntity> {


    public MeshRackBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    /** The rack is a panel 6 px deep at the back of its block. */
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> Shapes.box(0, 0, 0, 1, 1, 0.375);
            case WEST -> Shapes.box(0.625, 0, 0, 1, 1, 1);
            case EAST -> Shapes.box(0, 0, 0, 0.375, 1, 1);
            default -> Shapes.box(0, 0, 0.625, 1, 1, 1);
        };
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        MeshRackBlockEntity rack = getBlockEntity(level, pos);
        if (rack == null || !stack.is(com.more_recipes.even_more_recipes.workshop.sifter.Sifters.MESHES))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            rack.hang(stack);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        MeshRackBlockEntity rack = getBlockEntity(level, pos);
        if (rack == null)
            return InteractionResult.PASS;
        if (!level.isClientSide)
            rack.takeLast(player);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        MeshRackBlockEntity rack = getBlockEntity(level, pos);
        return rack == null ? 0 : rack.count() == 0 ? 0 : 1 + rack.count() * 14 / MeshRackBlockEntity.SLOTS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<MeshRackBlockEntity> getBlockEntityClass() {
        return MeshRackBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MeshRackBlockEntity> getBlockEntityType() {
        return MeshUpkeep.RACK_BE.get();
    }
}

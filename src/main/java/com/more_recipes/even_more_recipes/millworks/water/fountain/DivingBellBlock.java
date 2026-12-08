package com.more_recipes.even_more_recipes.millworks.water.fountain;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** The Diving Bell: stands on the floor, or hangs from the block above it when placed against a ceiling. */
public class DivingBellBlock extends Block implements IBE<DivingBellBlockEntity> {

    public static final BooleanProperty HANGING = BlockStateProperties.HANGING;
    private static final VoxelShape STANDING = Block.box(2, 0, 2, 14, 14, 14);
    private static final VoxelShape HANGING_SHAPE = Block.box(2, 3, 2, 14, 16, 14);

    public DivingBellBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HANGING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HANGING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HANGING, context.getClickedFace() == Direction.DOWN);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HANGING) ? HANGING_SHAPE : STANDING;
    }

    /** Right-click with a backtank puts it in the slot; an empty hand takes it out. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!DivingBellBlockEntity.isBacktank(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        DivingBellBlockEntity be = getBlockEntity(level, pos);
        if (be == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        ItemStack left = be.items().insertItem(0, stack.copy(), false);
        if (left.getCount() == stack.getCount())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!player.isCreative())
            player.setItemInHand(hand, left);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        DivingBellBlockEntity be = getBlockEntity(level, pos);
        if (be == null)
            return InteractionResult.PASS;
        ItemStack out = be.items().extractItem(0, 1, false);
        if (out.isEmpty())
            return InteractionResult.PASS;
        ItemHandlerHelper.giveItemToPlayer(player, out);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, be -> net.minecraft.world.Containers.dropItemStack(level, pos.getX() + .5,
                pos.getY() + .5, pos.getZ() + .5, be.items().getStackInSlot(0)));
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public Class<DivingBellBlockEntity> getBlockEntityClass() {
        return DivingBellBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DivingBellBlockEntity> getBlockEntityType() {
        return FountainWorks.DIVING_BELL.type().get();
    }
}

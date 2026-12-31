package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Dispatch Controller: a rail part that reads its whole line once a second, sends stored trolleys to the Demand
 * Stations that ask and brings idle empties home. An empty-hand click turns the auto return on and off; redstone pauses it.
 */
public class DispatchControllerBlock extends RailPartBlock<DispatchControllerBlockEntity> {

    private static final VoxelShape CORE = Block.box(3, 3, 3, 13, 13, 13);

    public DispatchControllerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
        return withConnections(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return CORE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !(level.getBlockEntity(pos) instanceof DispatchControllerBlockEntity controller))
            return InteractionResult.PASS;
        if (!level.isClientSide)
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.dispatch.return."
                + (controller.toggleReturn() ? "on" : "off")), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Comparator: unmet requests (capped at 15). */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(c -> Math.min(15, c.pending())).orElse(0);
    }

    @Override
    public Class<DispatchControllerBlockEntity> getBlockEntityClass() {
        return DispatchControllerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DispatchControllerBlockEntity> getBlockEntityType() {
        return Trolleys.DISPATCH_BE.get();
    }
}

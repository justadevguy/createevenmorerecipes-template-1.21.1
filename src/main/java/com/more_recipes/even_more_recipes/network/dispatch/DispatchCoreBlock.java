package com.more_recipes.even_more_recipes.network.dispatch;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllShapes;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Dispatch Core: a Stock Ticker-shaped desk tuned to a logistics network (click a Stock Link with the item before
 * placing it). Using it opens the goals screen ({@link DispatchCoreMenu}); a Display Link on it shows each goal
 * ({@link DispatchCoreDisplaySource}).
 */
public class DispatchCoreBlock extends HorizontalDirectionalBlock implements IBE<DispatchCoreBlockEntity> {

    public static final MapCodec<DispatchCoreBlock> CODEC = simpleCodec(DispatchCoreBlock::new);

    public DispatchCoreBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return AllShapes.STOCK_TICKER;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof DispatchCoreBlockEntity core) {
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inventory, p) -> new DispatchCoreMenu(id, inventory, pos, core.goals()),
                    Component.translatable("block.createevenmorerecipes.dispatch_core")),
                buf -> DispatchCoreMenu.writeData(buf, pos, core.goals()));
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public Class<DispatchCoreBlockEntity> getBlockEntityClass() {
        return DispatchCoreBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DispatchCoreBlockEntity> getBlockEntityType() {
        return Dispatch.CORE_BE.get();
    }
}

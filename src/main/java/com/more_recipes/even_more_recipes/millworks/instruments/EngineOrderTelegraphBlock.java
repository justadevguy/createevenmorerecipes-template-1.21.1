package com.more_recipes.even_more_recipes.millworks.instruments;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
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
 * The Engine Order Telegraph: a Bronze pedestal with a dial lever. FACING is the side the dial looks at (towards the player
 * who placed it). A Create wrench switches between send and receive; in send mode a right-click moves the lever one step ahead,
 * a sneaking right-click one step back.
 */
public class EngineOrderTelegraphBlock extends HorizontalDirectionalBlock implements IBE<EngineOrderTelegraphBlockEntity>, IWrenchable {

    public static final MapCodec<EngineOrderTelegraphBlock> CODEC = simpleCodec(EngineOrderTelegraphBlock::new);

    public EngineOrderTelegraphBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Block.box(2, 0, 2, 14, 16, 14);
    }

    @Override
    protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                                                   BlockHitResult hit) {
        if (player.isSpectator())
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, be -> be.step(player.isShiftKeyDown() ? -1 : 1, player));
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide)
            withBlockEntityDo(level, context.getClickedPos(), be -> be.toggleMode(context.getPlayer()));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (level.getBlockEntity(pos) instanceof EngineOrderTelegraphBlockEntity be)
            return be.redstoneOut();
        return 0;
    }

    @Override
    public Class<EngineOrderTelegraphBlockEntity> getBlockEntityClass() {
        return EngineOrderTelegraphBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends EngineOrderTelegraphBlockEntity> getBlockEntityType() {
        return MillInstruments.ENGINE_ORDER_TELEGRAPH_BE.get();
    }
}

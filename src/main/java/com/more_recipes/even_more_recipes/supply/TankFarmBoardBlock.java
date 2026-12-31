package com.more_recipes.even_more_recipes.supply;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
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

/** Tank Farm Board: lists the network's fluid totals (goggles, chat, Display Link); comparator = fill level. */
public class TankFarmBoardBlock extends HorizontalDirectionalBlock implements IBE<TankFarmBoardBlockEntity>, IWrenchable {

    public static final MapCodec<TankFarmBoardBlock> CODEC = simpleCodec(TankFarmBoardBlock::new);

    public TankFarmBoardBlock(Properties properties) {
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
        Direction clicked = context.getClickedFace();
        Direction facing = clicked.getAxis().isHorizontal() ? clicked : context.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case NORTH -> Block.box(0, 1, 13, 16, 15, 16);
            case SOUTH -> Block.box(0, 1, 0, 16, 15, 3);
            case WEST -> Block.box(13, 1, 0, 16, 15, 16);
            default -> Block.box(0, 1, 0, 3, 15, 16);
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TankFarmBoardBlockEntity board)
            board.report(player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TankFarmBoardBlockEntity board ? board.signal() : 0;
    }

    @Override
    public Class<TankFarmBoardBlockEntity> getBlockEntityClass() {
        return TankFarmBoardBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TankFarmBoardBlockEntity> getBlockEntityType() {
        return SupplyChain.TANK_FARM_BOARD_BE.get();
    }
}

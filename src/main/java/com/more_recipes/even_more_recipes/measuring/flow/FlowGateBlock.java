package com.more_recipes.even_more_recipes.measuring.flow;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/** A full block in a fluid line: the back fills it, the {@code FACING} side hands the fluid on. */
public class FlowGateBlock extends DirectionalBlock implements IBE<FlowGateBlockEntity>, IWrenchable {

    public static final MapCodec<FlowGateBlock> CODEC = simpleCodec(p -> new FlowGateBlock(p, () -> null));

    private final Supplier<BlockEntityType<? extends FlowGateBlockEntity>> type;

    public FlowGateBlock(Properties properties, Supplier<BlockEntityType<? extends FlowGateBlockEntity>> type) {
        super(properties);
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    /** The output faces away from the player: fluid flows the way they look. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction look = context.getNearestLookingDirection();
        return defaultBlockState().setValue(FACING,
            context.getPlayer() != null && context.getPlayer().isShiftKeyDown() ? look.getOpposite() : look);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        boolean handled = getBlockEntityOptional(level, pos).map(be -> be.onEmptyHandUse(player)).orElse(false);
        return handled ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos neighborPos,
                                   boolean isMoving) {
        if (!level.isClientSide)
            getBlockEntityOptional(level, pos).ifPresent(be -> be.onRedstone(level.hasNeighborSignal(pos)));
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(be -> be.reading().comparator()).orElse(0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<FlowGateBlockEntity> getBlockEntityClass() {
        return FlowGateBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FlowGateBlockEntity> getBlockEntityType() {
        return type.get();
    }
}

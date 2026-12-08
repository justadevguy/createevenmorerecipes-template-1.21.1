package com.more_recipes.even_more_recipes.redstone.gadget;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * FACING points to the input side (the back), like a repeater: the pulse leaves the opposite side, the front. The two other
 * horizontal sides are the discharge inputs. {@link #CHARGE} (0 to 4) is the fill-level texture. Logic in {@link CapacitorBankBlockEntity}.
 */
public class CapacitorBankBlock extends HorizontalDirectionalBlock implements IBE<CapacitorBankBlockEntity> {

    public static final MapCodec<CapacitorBankBlock> CODEC = simpleCodec(CapacitorBankBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, 4);

    public CapacitorBankBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(CHARGE, 0));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CHARGE);
    }

    /** The front faces away from the placer, so the back (input) is the side toward them. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, CapacitorBankBlockEntity::refreshInputs);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    /** Only the front side gets the pulse. */
    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return outputFor(state, level, pos, direction);
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    private static int outputFor(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        // direction points from the asking block toward this one, so the front (opposite of FACING) is asked with FACING.
        if (direction != state.getValue(FACING))
            return 0;
        return level.getBlockEntity(pos) instanceof CapacitorBankBlockEntity be && be.pulsing() ? 15 : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(CapacitorBankBlockEntity::comparator).orElse(0);
    }

    @Override
    public Class<CapacitorBankBlockEntity> getBlockEntityClass() {
        return CapacitorBankBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CapacitorBankBlockEntity> getBlockEntityType() {
        return RedstoneGadgets.CAPACITOR_BANK_BE.get();
    }
}

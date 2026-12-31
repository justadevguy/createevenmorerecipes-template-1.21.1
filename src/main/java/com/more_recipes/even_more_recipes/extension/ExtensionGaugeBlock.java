package com.more_recipes.even_more_recipes.extension;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Extension Gauge: a dial plate on a machine's face ({@code FACING} points away from the machine, like the Service
 * Gauge). It reads the extension boost the machine gets: comparator 1 to 15 from the factor (x1.5 = 5 up to x4.5 = 15),
 * 0 without an extension, and redstone ({@code POWERED}) while the machine's buffs would go past its speed cap, i.e. some
 * of the boost is wasted (see {@link ExtensionGaugeBlockEntity}).
 */
public class ExtensionGaugeBlock extends DirectionalBlock implements IBE<ExtensionGaugeBlockEntity> {

    public static final MapCodec<ExtensionGaugeBlock> CODEC = simpleCodec(ExtensionGaugeBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(2, 0, 2, 14, 3, 14), Direction.UP);

    public ExtensionGaugeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.UP).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        // direction is the side seen from the neighbour: never power the machine the gauge sits on.
        return state.getValue(POWERED) && direction != state.getValue(FACING) ? 15 : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ExtensionGaugeBlockEntity gauge ? gauge.comparatorSignal() : 0;
    }

    @Override
    public Class<ExtensionGaugeBlockEntity> getBlockEntityClass() {
        return ExtensionGaugeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ExtensionGaugeBlockEntity> getBlockEntityType() {
        return Extensions.GAUGE_BE.get();
    }
}

package com.more_recipes.even_more_recipes.pyro.heat;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Burner Gauge (ungated): a dial plate on the side of any heater ({@code facing} points away from it). No block entity: the
 * comparator reads the heater's heat on demand ({@link HeatWork#comparator}: none 0, smouldering 4, kindled 8, seething 12, ultra
 * 15) and the heater's block updates reach it as a neighbour change. Right-click tells the heat; a Display Link reads it through
 * {@link BurnerGaugeDisplaySource} (heat plus fuel or charge left of a Pyro heater).
 */
public class BurnerGaugeBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<BurnerGaugeBlock> CODEC = simpleCodec(BurnerGaugeBlock::new);
    private static final VoxelShape NORTH = Block.box(3, 3, 13, 13, 13, 16);
    private static final VoxelShape SOUTH = Block.box(3, 3, 0, 13, 13, 3);
    private static final VoxelShape WEST = Block.box(13, 3, 3, 16, 13, 13);
    private static final VoxelShape EAST = Block.box(0, 3, 3, 3, 13, 13);

    public BurnerGaugeBlock(Properties properties) {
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

    /** On a side face it faces out of that face; on a top or bottom face it faces the player. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        return defaultBlockState().setValue(FACING, face.getAxis().isHorizontal() ? face : context.getHorizontalDirection().getOpposite());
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
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case EAST -> EAST;
            default -> NORTH;
        };
    }

    /** The heater the gauge reads: the block behind the dial. */
    public static BlockPos heaterPos(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite());
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, level, pos, neighbour, fromPos, moving);
        if (fromPos.equals(heaterPos(state, pos)))
            level.updateNeighbourForOutputSignal(pos, this);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return HeatWork.comparator(level.getBlockState(heaterPos(state, pos)));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        List<MutableComponent> lines = readout(level, heaterPos(state, pos));
        MutableComponent message = Component.empty();
        for (int i = 0; i < lines.size(); i++)
            message.append(i == 0 ? lines.get(i) : Component.literal(" | ").append(lines.get(i)));
        player.displayClientMessage(message, true);
        return InteractionResult.SUCCESS;
    }

    /** What the gauge says about the heater at {@code heater}: its name and heat, then a Pyro heater's own lines. */
    public static List<MutableComponent> readout(Level level, BlockPos heater) {
        BlockState state = level.getBlockState(heater);
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable("createevenmorerecipes.pyro.gauge.reading", state.getBlock().getName(),
            Component.translatable("createevenmorerecipes.pyro.heat." + HeatWork.key(state))));
        if (level.getBlockEntity(heater) instanceof HeatReadout readout)
            lines.addAll(readout.heatReadout());
        return lines;
    }
}

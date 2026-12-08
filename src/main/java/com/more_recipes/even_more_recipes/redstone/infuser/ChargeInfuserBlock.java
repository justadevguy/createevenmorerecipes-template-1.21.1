package com.more_recipes.even_more_recipes.redstone.infuser;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.simibubi.create.content.kinetics.base.IRotate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * The Charge Infuser: a Workshop machine whose shaft runs through it sideways (a horizontal axis, like a motor), with a
 * {@code working} state that lights the coil. Comparator output is the progress of the current run (0 to 15).
 */
public class ChargeInfuserBlock extends WorkshopMachineBlock<ChargeInfuserBlockEntity> {

    public static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final BooleanProperty WORKING = BooleanProperty.create("working");

    private final Supplier<? extends BlockEntityType<? extends ChargeInfuserBlockEntity>> type;

    public ChargeInfuserBlock(Properties properties) {
        this(properties, false, () -> ChargeInfusers.INFUSER.type().get());
    }

    /** A tier (Compressed, Parallel, Routed and the lanes): the block entity type is passed in. */
    protected ChargeInfuserBlock(Properties properties, boolean compressed,
                                 Supplier<? extends BlockEntityType<? extends ChargeInfuserBlockEntity>> type) {
        super(properties, compressed);
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(AXIS, Axis.X).setValue(WORKING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(AXIS, WORKING);
    }

    /** The shaft lines up with a shaft already next to it; otherwise it runs left to right as the player sees it. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos neighbour = pos.relative(side);
            BlockState state = level.getBlockState(neighbour);
            if (state.getBlock() instanceof IRotate rotate && rotate.hasShaftTowards(level, neighbour, state, side.getOpposite()))
                return defaultBlockState().setValue(AXIS, side.getAxis());
        }
        return defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getClockWise().getAxis());
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(AXIS);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        if (rotation.ordinal() % 2 == 1)
            return state.setValue(AXIS, state.getValue(AXIS) == Axis.X ? Axis.Z : Axis.X);
        return state;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(ChargeInfuserBlockEntity::comparatorSignal).orElse(0);
    }

    @Override
    public Class<ChargeInfuserBlockEntity> getBlockEntityClass() {
        return ChargeInfuserBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ChargeInfuserBlockEntity> getBlockEntityType() {
        return type.get();
    }
}

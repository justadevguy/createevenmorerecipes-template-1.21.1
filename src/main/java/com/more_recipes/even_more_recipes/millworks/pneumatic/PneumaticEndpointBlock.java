package com.more_recipes.even_more_recipes.millworks.pneumatic;

import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Pneumatic Tube Endpoint: sits against an inventory ({@code facing} points at it) and either pulls stacks out of it
 * onto the network ({@code extract}) or takes the ones that arrive ({@code insert}). A wrench click toggles the mode.
 */
public class PneumaticEndpointBlock extends PneumaticBlock<PneumaticEndpointBlockEntity> {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final EnumProperty<EndpointMode> MODE = EnumProperty.create("mode", EndpointMode.class);
    private static final VoxelShape CORE = Block.box(4, 4, 4, 12, 12, 12);

    public PneumaticEndpointBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.DOWN).setValue(MODE, EndpointMode.INSERT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, MODE);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(super.rotate(state, rotation), FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(super.mirror(state, mirror), FACING, mirror);
    }

    /** Placed against an inventory, it faces it; the mode starts as insert. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
        return withConnections(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    protected boolean canConnect(BlockState state, Direction side) {
        return side != state.getValue(FACING);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, state.setValue(MODE, state.getValue(MODE).other()));
            withBlockEntityDo(level, pos, PneumaticNodeBlockEntity::invalidateNetwork);
            IWrenchable.playRotateSound(level, pos);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        Direction facing = state.getValue(FACING);
        return Shapes.or(CORE, arm(facing, 5, 11, 6), flange(facing));
    }

    @Override
    protected int coreKey(BlockState state) {
        return 1 + state.getValue(FACING).get3DDataValue();
    }

    private static VoxelShape flange(Direction dir) {
        return arm(dir, 3, 13, 2);
    }

    @Override
    public Class<PneumaticEndpointBlockEntity> getBlockEntityClass() {
        return PneumaticEndpointBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PneumaticEndpointBlockEntity> getBlockEntityType() {
        return Pneumatics.ENDPOINT_BE.get();
    }
}

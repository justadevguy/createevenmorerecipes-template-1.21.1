package com.more_recipes.even_more_recipes.logistics2.tube;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNodeBlockEntity;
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
 * The Tube Port: the end of a package tube line, placed against an inventory ({@code facing} points at it): a chest, a
 * Packager, a Frogport (hands packages to and from a chain line), a Postbox. A wrench click switches send / receive.
 */
public class TubePortBlock extends PackagePartBlock<TubePortBlockEntity> {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final EnumProperty<PortMode> MODE = EnumProperty.create("mode", PortMode.class);
    private static final VoxelShape CORE = Block.box(3, 3, 3, 13, 13, 13);

    public TubePortBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.DOWN).setValue(MODE, PortMode.RECEIVE));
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

    /** Placed against an inventory, it faces it; it starts as a receiving port. */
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
        return Shapes.or(CORE, arm(facing, 4, 12, 3), arm(facing, 2, 14, 2));
    }

    @Override
    protected int coreKey(BlockState state) {
        return 1 + state.getValue(FACING).get3DDataValue();
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Comparator: packages waiting in the port because the inventory was full (15 at {@value TubePortBlockEntity#MAX_PENDING}). */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(TubePortBlockEntity::comparatorOutput).orElse(0);
    }

    @Override
    public Class<TubePortBlockEntity> getBlockEntityClass() {
        return TubePortBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TubePortBlockEntity> getBlockEntityType() {
        return PackageTubes.PORT_BE.get();
    }
}

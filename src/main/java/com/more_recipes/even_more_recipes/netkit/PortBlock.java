package com.more_recipes.even_more_recipes.netkit;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.more_recipes.even_more_recipes.util.Rotations;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;

/** Where a network meets a block: placed against it, taking from it, or with a wrench giving to it. */
public class PortBlock extends Block implements IBE<PortBlockEntity>, IWrenchable {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final BooleanProperty OUT = BooleanProperty.create("out");
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final VoxelShape CORE = Block.box(4, 4, 4, 12, 12, 12);

    private final NetSpec spec;
    private final Supplier<? extends Block> conduit;
    private final Supplier<? extends BlockEntityType<? extends PortBlockEntity>> type;

    public PortBlock(Properties properties, NetSpec spec, Supplier<? extends Block> conduit,
                     Supplier<? extends BlockEntityType<? extends PortBlockEntity>> type) {
        super(properties);
        this.spec = spec;
        this.conduit = conduit;
        this.type = type;
        BlockState state = stateDefinition.any().setValue(FACING, Direction.DOWN).setValue(OUT, false).setValue(POWERED, false);
        for (BooleanProperty side : PneumaticBlock.CONNECTION)
            state = state.setValue(side, false);
        registerDefaultState(state);
    }

    public NetSpec spec() {
        return spec;
    }

    public Block conduit() {
        return conduit.get();
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(Rotations.connections(state, PneumaticBlock.CONNECTION, rotation::rotate), FACING, rotation);
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(Rotations.connections(state, PneumaticBlock.CONNECTION, mirror::mirror), FACING, mirror);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OUT, POWERED);
        for (BooleanProperty side : PneumaticBlock.CONNECTION)
            builder.add(side);
    }

    private BlockState connections(BlockState state, BlockGetter level, BlockPos pos) {
        for (Direction side : Direction.values())
            state = state.setValue(PneumaticBlock.CONNECTION[side.get3DDataValue()],
                side != state.getValue(FACING) && level.getBlockState(pos.relative(side)).is(conduit()));
        return state;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return connections(defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite()), context.getLevel(),
            context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos,
                                     BlockPos neighbourPos) {
        return state.setValue(PneumaticBlock.CONNECTION[side.get3DDataValue()],
            side != state.getValue(FACING) && neighbour.is(conduit()));
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, state.setValue(OUT, !state.getValue(OUT)).setValue(POWERED, false));
            NetKit.changed();
            IWrenchable.playRotateSound(level, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (!old.is(this))
            NetKit.changed();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moving) {
        if (!now.is(this))
            NetKit.changed();
        IBE.onRemove(state, level, pos, now);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return spec.carries() == NetSpec.Carries.REDSTONE;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(OUT) && level.getBlockEntity(pos) instanceof PortBlockEntity port ? port.signal() : 0;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = Shapes.or(CORE, ConduitBlock.arm(state.getValue(FACING)));
        for (Direction side : Direction.values())
            if (PneumaticBlock.connected(state, side))
                shape = Shapes.or(shape, ConduitBlock.arm(side));
        return shape;
    }

    @Override
    public Class<PortBlockEntity> getBlockEntityClass() {
        return PortBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PortBlockEntity> getBlockEntityType() {
        return type.get();
    }
}

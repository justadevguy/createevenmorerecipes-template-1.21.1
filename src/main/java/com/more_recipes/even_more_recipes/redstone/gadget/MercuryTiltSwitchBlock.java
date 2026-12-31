package com.more_recipes.even_more_recipes.redstone.gadget;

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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A capsule of mercury on a brass base. FACING is the block's up (the way the base points away from). {@link #TILT} is the bead's bucket. */
public class MercuryTiltSwitchBlock extends DirectionalBlock implements IBE<MercuryTiltSwitchBlockEntity> {

    public static final MapCodec<MercuryTiltSwitchBlock> CODEC = simpleCodec(MercuryTiltSwitchBlock::new);
    /** The signal / 4 (0 to 3), so the model can move the bead. */
    public static final IntegerProperty TILT = IntegerProperty.create("tilt", 0, 3);

    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(4, 0, 4, 12, 9, 12), Direction.UP);

    public MercuryTiltSwitchBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP).setValue(TILT, 0));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, TILT);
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
        return level.getBlockEntity(pos) instanceof MercuryTiltSwitchBlockEntity be ? be.signal() : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(MercuryTiltSwitchBlockEntity::signal).orElse(0);
    }

    @Override
    public Class<MercuryTiltSwitchBlockEntity> getBlockEntityClass() {
        return MercuryTiltSwitchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MercuryTiltSwitchBlockEntity> getBlockEntityType() {
        return RedstoneGadgets.TILT_SWITCH_BE.get();
    }
}

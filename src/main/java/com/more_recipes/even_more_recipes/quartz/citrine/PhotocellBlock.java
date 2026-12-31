package com.more_recipes.even_more_recipes.quartz.citrine;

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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A light sensor on any face. It reads the light at the block in front of its sensor face (the larger of block
 * light and sky light, with the sky darkened at night and in storms) and outputs it as a redstone signal of 0 to 15,
 * or 0 when it is below the scroll value threshold. The block entity rechecks every 20 ticks and only notifies its
 * neighbours when the output changes.
 */
public class PhotocellBlock extends DirectionalBlock implements IBE<PhotocellBlockEntity> {

    public static final MapCodec<PhotocellBlock> CODEC = simpleCodec(PhotocellBlock::new);

    /** A 6 pixel plate for facing UP, like the Daylight Detector. */
    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(0, 0, 0, 16, 6, 16), Direction.UP);

    public PhotocellBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP));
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
        return getBlockEntityOptional(level, pos).map(PhotocellBlockEntity::power).orElse(0);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(PhotocellBlockEntity::power).orElse(0);
    }

    @Override
    public Class<PhotocellBlockEntity> getBlockEntityClass() {
        return PhotocellBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PhotocellBlockEntity> getBlockEntityType() {
        return Citrine.PHOTOCELL_BE.get();
    }
}

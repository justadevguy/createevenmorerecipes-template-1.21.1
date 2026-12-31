package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Hot Item Conveyor: a drag chain in a Silal trough, driven from below. It drags dropped items the way it faces and
 * hands them into an inventory at its end.
 */
public class ChainConveyorBlock extends KineticBlock implements IBE<KineticBlockEntity> {

    public static final MapCodec<ChainConveyorBlock> CODEC = simpleCodec(ChainConveyorBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final double STRESS = 2;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 12, 16);

    public ChainConveyorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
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
        return SHAPE;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof ItemEntity item) || !item.isAlive()
            || !(level.getBlockEntity(pos) instanceof KineticBlockEntity be) || be.getSpeed() == 0)
            return;
        Direction facing = state.getValue(FACING);
        BlockPos ahead = pos.relative(facing);
        if (!level.isClientSide && !(level.getBlockState(ahead).getBlock() instanceof ChainConveyorBlock)) {
            IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, ahead, facing.getOpposite());
            if (target != null) {
                ItemStack left = ItemHandlerHelper.insertItem(target, item.getItem().copy(), false);
                if (left.isEmpty())
                    item.discard();
                else if (left.getCount() != item.getItem().getCount())
                    item.setItem(left);
                return;
            }
        }
        double speed = Math.clamp(Math.abs(be.getSpeed()) / 640.0, 0.025, 0.2);
        // On a Sable sub-level the item moves in the world's frame, so turn the facing into it.
        Vec3 centre = Vec3.atCenterOf(pos);
        Vec3 along = SableCompat.toGlobal(level, pos, centre.add(Vec3.atLowerCornerOf(facing.getNormal())))
            .subtract(SableCompat.toGlobal(level, pos, centre));
        item.setDeltaMovement(along.x * speed, item.getDeltaMovement().y, along.z * speed);
    }

    @Override
    public Class<KineticBlockEntity> getBlockEntityClass() {
        return KineticBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return Silal.CONVEYOR_BE.get();
    }
}

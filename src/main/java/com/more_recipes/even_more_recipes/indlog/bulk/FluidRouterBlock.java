package com.more_recipes.even_more_recipes.indlog.bulk;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;

/** The Fluid Router: input face = FACING (the clicked face on placement), five filterable output faces. */
public class FluidRouterBlock extends DirectionalBlock implements IBE<FluidRouterBlockEntity> {

    public static final MapCodec<FluidRouterBlock> CODEC = simpleCodec(FluidRouterBlock::new);
    private static final VoxelShape SHAPE = Block.box(1, 1, 1, 15, 15, 15);

    public FluidRouterBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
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
        return SHAPE;
    }

    /** A fluid-holding item sets the clicked output face's filter. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        Direction face = hit.getDirection();
        if (face == state.getValue(FACING) || stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        FluidStack fluid = FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY);
        if (fluid.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            FluidRouterBlockEntity be = getBlockEntity(level, pos);
            if (be != null) {
                be.setFilter(face, fluid);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.fluid_router.set",
                    face.getName(), fluid.getHoverName()), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** An empty sneaking hand clears the clicked face's filter. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        Direction face = hit.getDirection();
        if (!player.isShiftKeyDown() || face == state.getValue(FACING))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            FluidRouterBlockEntity be = getBlockEntity(level, pos);
            if (be != null && !be.filter(face).isEmpty()) {
                be.setFilter(face, FluidStack.EMPTY);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.fluid_router.cleared", face.getName()), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<FluidRouterBlockEntity> getBlockEntityClass() {
        return FluidRouterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FluidRouterBlockEntity> getBlockEntityType() {
        return IndBulk.FLUID_ROUTER.type().get();
    }
}

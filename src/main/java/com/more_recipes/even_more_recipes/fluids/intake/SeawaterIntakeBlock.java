package com.more_recipes.even_more_recipes.fluids.intake;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * The Seawater Intake: a grated casing with a shaft stub on its back. FACING is the way the grate points (so the shaft
 * is on the opposite face). Placing it against a shaft, or a Create block with a shaft on that face, turns the stub
 * towards it, otherwise the stub goes on the face it was placed against.
 */
public class SeawaterIntakeBlock extends DirectionalKineticBlock implements IBE<SeawaterIntakeBlockEntity> {

    public SeawaterIntakeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction preferred = getPreferredFacing(context);
        Direction shaft = preferred != null ? preferred : context.getClickedFace().getOpposite();
        return defaultBlockState().setValue(FACING, shaft.getOpposite());
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING).getOpposite();
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    /** A bucket or tank item takes the water out of the tank. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public Class<SeawaterIntakeBlockEntity> getBlockEntityClass() {
        return SeawaterIntakeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SeawaterIntakeBlockEntity> getBlockEntityType() {
        return SeawaterIntakes.INTAKE.type().get();
    }
}

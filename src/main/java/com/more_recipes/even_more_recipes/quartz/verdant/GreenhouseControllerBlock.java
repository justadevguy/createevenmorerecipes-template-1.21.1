package com.more_recipes.even_more_recipes.quartz.verdant;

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
 * The Greenhouse Controller (see {@link GreenhouseControllerBlockEntity}). FACING (horizontal) is the side the room
 * is on; the shaft input is on the opposite face, like the Bellows. Placed against the inside of a wall it faces
 * the player; placed next to a shaft it turns its back to it.
 */
public class GreenhouseControllerBlock extends DirectionalKineticBlock implements IBE<GreenhouseControllerBlockEntity> {

    public GreenhouseControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        Direction preferred = getPreferredFacing(context);
        if (preferred != null && preferred.getAxis().isHorizontal() && !sneaking)
            return defaultBlockState().setValue(FACING, preferred.getOpposite());
        Direction look = context.getHorizontalDirection();
        return defaultBlockState().setValue(FACING, sneaking ? look : look.getOpposite());
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING).getOpposite();
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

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
    public Class<GreenhouseControllerBlockEntity> getBlockEntityClass() {
        return GreenhouseControllerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GreenhouseControllerBlockEntity> getBlockEntityType() {
        return Verdant.GREENHOUSE.type().get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}

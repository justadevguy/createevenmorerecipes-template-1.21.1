package com.more_recipes.even_more_recipes.frontier.calloy_machines;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * Calloy Ore Washer: pre-Bronze washing tub that runs Create's {@code splashing} recipes with water at 1.5x speed.
 */
public class CalloyOreWasherBlock extends KineticBlock implements IBE<CalloyOreWasherBlockEntity> {

    public CalloyOreWasherBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        CalloyOreWasherBlockEntity be = getBlockEntity(level, pos);
        if (be != null)
            return be.interact(player, stack);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            CalloyOreWasherBlockEntity be = getBlockEntity(level, pos);
            if (be != null)
                be.dropContents();
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public Class<CalloyOreWasherBlockEntity> getBlockEntityClass() {
        return CalloyOreWasherBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CalloyOreWasherBlockEntity> getBlockEntityType() {
        return CalloyMachines.ORE_WASHER_BE.get();
    }
}

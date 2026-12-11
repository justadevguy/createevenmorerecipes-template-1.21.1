package com.more_recipes.even_more_recipes.fluids2.hydraulics;

import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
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
 * The Hydraulic Power Unit (Cast Iron or Steel): a shaft ({@code AXIS}) through a casing. It takes shaft power, and
 * while it holds Hydraulic Fluid and touches a Hydraulic Line it pumps the group's pressure
 * (see {@link PowerUnitBlockEntity}).
 */
public class PowerUnitBlock extends RotatedPillarKineticBlock implements IBE<PowerUnitBlockEntity>, HydraulicPort {

    private final HydraulicTier tier;

    public PowerUnitBlock(Properties properties, HydraulicTier tier) {
        super(properties);
        this.tier = tier;
    }

    public HydraulicTier tier() {
        return tier;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(AXIS);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    public Class<PowerUnitBlockEntity> getBlockEntityClass() {
        return PowerUnitBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PowerUnitBlockEntity> getBlockEntityType() {
        return Hydraulics.POWER_UNIT_BE.get();
    }

    /** Hydraulic Fluid buckets pour in with a click. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        HydraulicNetworks.invalidate(level, pos);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        super.onRemove(state, level, pos, newState, isMoving);
        HydraulicNetworks.invalidate(level, pos);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}

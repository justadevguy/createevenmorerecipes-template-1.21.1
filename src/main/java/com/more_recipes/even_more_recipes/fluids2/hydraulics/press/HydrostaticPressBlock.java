package com.more_recipes.even_more_recipes.fluids2.hydraulics.press;

import com.more_recipes.even_more_recipes.fluids2.hydraulics.HydraulicNetworks;
import com.more_recipes.even_more_recipes.fluids2.hydraulics.HydraulicPort;
import com.more_recipes.even_more_recipes.fluids2.hydraulics.Hydraulics;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Hydrostatic Press and its Compressed version: a Mechanical Press that takes no shaft power. It works from the
 * pressure of a Hydraulic network it touches ({@link HydrostaticPressBlockEntity}) at {@link #multiplier} times the
 * network's press speed, on everything the Mechanical Press presses (items on belts, in the world, compacting in a Basin).
 */
public class HydrostaticPressBlock extends MechanicalPressBlock implements HydraulicPort {

    private final int multiplier;

    public HydrostaticPressBlock(Properties properties, int multiplier) {
        super(properties);
        this.multiplier = multiplier;
    }

    public int multiplier() {
        return multiplier;
    }

    /** No shaft: it is not part of any kinetic network. */
    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return false;
    }

    @Override
    public BlockEntityType<? extends MechanicalPressBlockEntity> getBlockEntityType() {
        return Hydraulics.PRESS_BE.get();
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
}

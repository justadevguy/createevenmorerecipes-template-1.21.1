package com.more_recipes.even_more_recipes.nozzle;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * SKELETON (stage 1): the public API below is fixed; the core agent fills in the bodies and adds the rest.
 */
public class NozzleBlockEntity extends SmartBlockEntity {

    public NozzleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public NozzleTier tier() {
        return getBlockState().getBlock() instanceof NozzleBlock block ? block.tier : NozzleTier.EXTENSION;
    }

    /** Server: a current ends on this nozzle (called on every rebuild of that current). */
    public void offerFeed(NozzleFeed feed) {}

    /** The outlet on this side, or null if that side has none right now. */
    @Nullable
    public NozzleOutlet outlet(Direction side) {
        return null;
    }

    /** True if the outlet on this side should blow: fed, not powered, vent open, not a fed side. */
    public boolean isOutletActive(Direction side) {
        return false;
    }

    /** Speed of every outlet (always positive; 0 when idle). */
    public float outletSpeed() {
        return 0;
    }

    /** True while the active feed pushes; false makes the outlets pull (suction hub). */
    public boolean outletsPushing() {
        return true;
    }

    /** Range of every outlet (from the active feed and the tier). */
    public float outletRange() {
        return 0;
    }

    /** The processing type the active feed carries in, or null. */
    @Nullable
    public FanProcessingType carriedType() {
        return null;
    }

    /** The root fan's Fan Extension multiplier (1 when none). */
    public int boost() {
        return 1;
    }

    /** Hop count through the active feed (1 when fed straight from a fan; 0 when idle). */
    public int hop() {
        return 0;
    }
}

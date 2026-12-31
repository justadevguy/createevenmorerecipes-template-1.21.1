package com.more_recipes.even_more_recipes.bitsbobs;

import java.util.List;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Create "split shaft" with a ratio: power fed in at the worm end (the block's {@code FACING} side) leaves at the wheel
 * end {@value #RATIO} times slower. The drive is self-locking: when the network's source reaches it through the wheel
 * end it cannot turn backwards, so its stress impact becomes {@value #JAM_IMPACT} per RPM and the network overstresses
 * (the shaft is jammed). Create's propagator reads {@link #getRotationSpeedModifier} for both neighbours, so no mixin is
 * needed; Create's {@code SplitShaftVisual} / {@code SplitShaftRenderer} draw the shaft halves at those speeds.
 */
public class WormDriveBlockEntity extends SplitShaftBlockEntity {

    /** Reduction from the worm end to the wheel end (copied into lang text and the guide). */
    public static final float RATIO = 4f;
    /** Stress per RPM of a jammed drive: enough to overstress any network. */
    public static final float JAM_IMPACT = 1_000_000f;

    public WormDriveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The worm (input) end. */
    public Direction wormFace() {
        return getBlockState().getValue(DirectionalKineticBlock.FACING);
    }

    /** True when the network's power enters through the wheel end: the drive cannot be turned that way. */
    public boolean isJammed() {
        return hasSource() && getSourceFacing() != wormFace();
    }

    @Override
    public float getRotationSpeedModifier(Direction face) {
        if (!hasSource() || face == getSourceFacing())
            return 1;
        return face == wormFace() ? RATIO : 1 / RATIO;
    }

    @Override
    public float calculateStressApplied() {
        if (isJammed()) {
            lastStressApplied = JAM_IMPACT;
            return JAM_IMPACT;
        }
        return super.calculateStressApplied();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (!added)
            CreateLang.translate("gui.goggles.kinetic_stats").forGoggles(tooltip);
        boolean jammed = isJammed();
        CreateLang.builder().add(Component.translatable(
            jammed ? "createevenmorerecipes.worm_drive.jammed" : "createevenmorerecipes.worm_drive.locked")
            .withStyle(jammed ? ChatFormatting.RED : ChatFormatting.AQUA)).forGoggles(tooltip);
        return true;
    }
}

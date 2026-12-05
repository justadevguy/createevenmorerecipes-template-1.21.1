package com.more_recipes.even_more_recipes.kinetic.transmission;

import java.util.List;
import java.util.Locale;

import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared parts of the transmission block entities: the downstream face, the network's usage (its stress over its
 * capacity, from the fields Create's network pushes into every member) and goggle line helpers.
 */
public abstract class TransmissionBlockEntity extends SplitShaftBlockEntity {

    protected TransmissionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** True for the faces that are not the one the rotation comes in through, as Create's Clutch decides. */
    protected boolean isDownstream(Direction face) {
        return hasSource() && face != getSourceFacing();
    }

    /** The face that turns at the modified speed, or null while nothing powers this block. */
    protected Direction downstreamFace() {
        return hasSource() ? getSourceFacing().getOpposite() : null;
    }

    /** The speed of the downstream face, as shown on goggles. */
    protected float downstreamSpeed() {
        Direction face = downstreamFace();
        return face == null ? 0 : getTheoreticalSpeed() * getRotationSpeedModifier(face);
    }

    /** The network's stress divided by its capacity: 0 when idle, infinite when there is load but no capacity. */
    public float usage() {
        if (capacity > 0)
            return stress / capacity;
        return stress > 0 ? Float.POSITIVE_INFINITY : 0;
    }

    protected static String percent(float fraction) {
        return Float.isInfinite(fraction) ? "∞" : String.format(Locale.ROOT, "%.0f%%", fraction * 100);
    }

    protected static String rpm(float speed) {
        return String.format(Locale.ROOT, "%.0f", Math.abs(speed));
    }

    /** One indented goggle line: a translated label with its value. */
    protected static void line(List<Component> tooltip, String key, ChatFormatting valueColour, Object... args) {
        tooltip.add(Component.literal("    ").append(Component.translatable(key, args).withStyle(valueColour)));
    }

    /** The block's name as the goggle title. */
    protected void title(List<Component> tooltip) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
    }
}

package com.more_recipes.even_more_recipes.gasworks.pressure;

import java.util.Locale;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * How much pressure a machine gets, Gas Expansion's requirement beside heat and cold. A spinning
 * {@link PressureBoosterBlock} on one of the four horizontal sides gives it. A higher level satisfies every lower one.
 * Constants are only ever appended: NBT and network use the ordinal.
 */
public enum PressureLevel implements StringRepresentable {
    NONE, PRESSURISED, HIGH, EXTREME;

    public static final Codec<PressureLevel> CODEC = StringRepresentable.fromEnum(PressureLevel::values);

    /** True if this level is enough for a recipe that needs {@code required}. */
    public boolean satisfies(PressureLevel required) {
        return ordinal() >= required.ordinal();
    }

    /** Lang key suffix and JSON name: none, pressurised, high, extreme. */
    public String key() {
        return getSerializedName();
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** The level a block gives (active boosters only). */
    public static PressureLevel of(BlockState state) {
        return state.getBlock() instanceof PressureBoosterBlock booster && state.getValue(PressureBoosterBlock.ACTIVE)
            ? booster.pressure() : NONE;
    }

    /** The best booster on the 4 horizontal sides of {@code pos}. Cache the result, do not call per tick. */
    public static PressureLevel around(BlockGetter level, BlockPos pos) {
        PressureLevel best = NONE;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            PressureLevel found = of(level.getBlockState(pos.relative(side)));
            if (found.ordinal() > best.ordinal())
                best = found;
        }
        return best;
    }

    /** Looks a level up by its ordinal, clamped. */
    public static PressureLevel byOrdinal(int ordinal) {
        PressureLevel[] all = values();
        return all[Math.max(0, Math.min(all.length - 1, ordinal))];
    }
}

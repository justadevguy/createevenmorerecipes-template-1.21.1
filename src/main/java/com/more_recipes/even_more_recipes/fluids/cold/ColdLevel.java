package com.more_recipes.even_more_recipes.fluids.cold;

import java.util.Locale;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * How cold a machine's surroundings are, the Fluid Expansion's second requirement beside heat. A {@link ColdPlateBlock}
 * block gives it, from the fluid in its tank: Coolant chills, Chilled Brine freezes, Liquid Nitrogen makes it
 * cryogenic and Liquid Helium absolute (Cryosteel: the Cryo Forge needs it). A higher level satisfies every lower one.
 * Constants are only ever appended: NBT, network and blockstates use the ordinal / name.
 */
public enum ColdLevel implements StringRepresentable {
    NONE, CHILLED, FROZEN, CRYOGENIC, ABSOLUTE;

    public static final Codec<ColdLevel> CODEC = StringRepresentable.fromEnum(ColdLevel::values);

    /** True if this level is cold enough for a recipe that needs {@code required}. */
    public boolean satisfies(ColdLevel required) {
        return ordinal() >= required.ordinal();
    }

    /** Lang key suffix and JSON name: none, chilled, frozen, cryogenic, absolute. */
    public String key() {
        return getSerializedName();
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** The level a block gives (Cold Plates only; everything else NONE). */
    public static ColdLevel of(BlockState state) {
        return state.hasProperty(ColdPlateBlock.COLD) ? state.getValue(ColdPlateBlock.COLD) : NONE;
    }

    /** The best Cold Plate level on any of the 6 sides of {@code pos}. Cache the result, do not call per tick. */
    public static ColdLevel around(BlockGetter level, BlockPos pos) {
        return around(level, pos, Direction.values());
    }

    /** The best Cold Plate level on the listed sides of {@code pos}. */
    public static ColdLevel around(BlockGetter level, BlockPos pos, Direction... sides) {
        ColdLevel best = NONE;
        for (Direction side : sides) {
            ColdLevel found = of(level.getBlockState(pos.relative(side)));
            if (found.ordinal() > best.ordinal())
                best = found;
        }
        return best;
    }

    /** Looks a level up by its ordinal, clamped (network and NBT use it). */
    public static ColdLevel byOrdinal(int ordinal) {
        ColdLevel[] all = values();
        return all[Math.max(0, Math.min(all.length - 1, ordinal))];
    }
}

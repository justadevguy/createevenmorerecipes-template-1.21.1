package com.more_recipes.even_more_recipes.millworks.instruments;

import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Sable helper of the Instruments (kept here so the stage touches no shared file; a candidate for {@code SableCompat}): the
 * centre of a block in global world coordinates. A block on a Sable sub-level sits at far-away plot coordinates, so its height
 * (Anemometer) and the area around it (Feeding Trough) must be taken from the projected position.
 */
final class InstrumentSable {

    static Vec3 global(Level level, BlockPos pos) {
        return SableCompanion.INSTANCE.projectOutOfSubLevel(level, Vec3.atCenterOf(pos));
    }

    private InstrumentSable() {}
}

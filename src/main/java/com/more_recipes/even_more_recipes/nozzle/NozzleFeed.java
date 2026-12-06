package com.more_recipes.even_more_recipes.nozzle;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

import net.minecraft.core.Direction;

/**
 * One air current that ends on a nozzle, as {@link NozzleFeeds#offer} saw it on the current's last rebuild.
 *
 * @param source    the fan or nozzle outlet blowing (or pulling) at the nozzle
 * @param side      the nozzle's side the air arrives on (that side never gets an outlet)
 * @param pushing   true for a pushing current; false makes the nozzle a suction hub
 * @param speed     the source's speed, always positive
 * @param feedRange the source's full range ({@link IAirCurrentSource#getMaxDistance()}, absolute)
 * @param travelled blocks from the source to the nozzle
 * @param type      the processing type the current has where it reaches the nozzle (null when pulling or none)
 * @param boost     the Fan Extension multiplier of the root fan
 * @param hop       this nozzle's hop count through this feed (a fan feeds hop 1)
 */
public record NozzleFeed(IAirCurrentSource source, Direction side, boolean pushing, float speed, float feedRange,
                         int travelled, @Nullable FanProcessingType type, int boost, int hop) {

    /** The outlet range this feed gives a nozzle of the given tier. */
    public float outletRange(NozzleTier tier) {
        return tier.outletRange(feedRange, travelled);
    }
}

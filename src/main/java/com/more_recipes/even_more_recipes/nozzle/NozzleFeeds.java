package com.more_recipes.even_more_recipes.nozzle;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fan_extension.FanBoost;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Connects air currents to the nozzles they end on. */
public final class NozzleFeeds {
    private NozzleFeeds() {}

    /**
     * Called by AirCurrentMixin at the end of every {@link AirCurrent#rebuild} (server only). If the current is stopped
     * by a nozzle block (its full collision box ends the flow), hands the nozzle a {@link NozzleFeed}.
     * <p>
     * {@code getFlowLimit} returns {@code d - 1} for a full block {@code d} blocks out, but also returns the source's
     * range when the range runs out first; {@code maxDistance < range} tells the two apart.
     */
    public static void offer(AirCurrent current) {
        IAirCurrentSource source = current.source;
        Level level = source.getAirCurrentWorld();
        if (level == null || level.isClientSide || current.direction == null || source.getSpeed() == 0)
            return;
        float range = Math.abs(source.getMaxDistance());
        float reach = current.maxDistance;
        if (reach != (int) reach || reach >= range)
            return;
        int travelled = (int) reach + 1;
        BlockPos pos = source.getAirCurrentPos().relative(current.direction, travelled);
        if (!level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof NozzleBlockEntity nozzle))
            return;
        int hop = source instanceof NozzleOutlet outlet ? outlet.hop() + 1 : 1;
        nozzle.offerFeed(new NozzleFeed(source, current.direction.getOpposite(), current.pushing,
            Math.abs(source.getSpeed()), range, travelled, current.pushing ? current.getTypeAt(reach) : null,
            FanBoost.multiplierFor(level, source), hop));
    }

    /**
     * The air current source at this block that blows along {@code flow}: the block entity itself if it is a source
     * (an Encased Fan), or a nozzle's outlet on that side. Null if there is none. For machines that look for "a fan
     * pointing at me" (the Flotation Cell).
     */
    @Nullable
    public static IAirCurrentSource sourceAt(@Nullable BlockEntity be, Direction flow) {
        if (be instanceof IAirCurrentSource source)
            return source;
        if (be instanceof NozzleBlockEntity nozzle)
            return nozzle.outlet(flow);
        return null;
    }
}

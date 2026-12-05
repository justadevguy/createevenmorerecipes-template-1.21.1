package com.more_recipes.even_more_recipes.workshop.honey;

import com.more_recipes.even_more_recipes.fan_extension.FanBoost;
import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.sweetening.Sweetening;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Bulk Sweetening speeds up beehives and bee nests. Like {@code GrowingBlocks}, {@code AirCurrentHoneyMixin} scans each
 * air current when Create rebuilds it and ticks the result on every tick of that current, so a hive is only sped up
 * while its fan runs and keeps refreshing the scan (stop or remove the fan and it stops within one rebuild).
 * <p>
 * A hive counts when it sits in a Sweetening stretch of the current (the stretch a sugar cane starts and everything
 * downstream of it, up to where the current ends). A hive is a full block, so it is also where the air stops: the block
 * right behind the last open one counts when the stretch reaches it.
 * <p>
 * <b>Rate</b>: a hive with at least one bee inside and honey level below 5 gains one level every {@value #BASE_TICKS}
 * / (Fan Extension multiplier) ticks on average (rolled every {@value #INTERVAL} ticks: 400, 200, 100, ~67 ticks per
 * level at multiplier 1, 2, 4, 6), on top of whatever the bees do themselves. A bee-less hive does nothing.
 */
public final class HiveSweetening {

    public static final long[] NONE = new long[0];
    /** Average ticks per honey level at multiplier 1. */
    public static final int BASE_TICKS = 400;
    /** The roll happens every this many ticks. */
    private static final int INTERVAL = 10;

    private HiveSweetening() {}

    /** The hives in this current's Sweetening stretch (packed positions). Call right after a rebuild. */
    public static long[] scan(AirCurrent current) {
        Level level = current.source.getAirCurrentWorld();
        if (level == null || level.isClientSide || current.direction == null || current.maxDistance <= 0)
            return NONE;

        FanProcessingType sweetening = Sweetening.FAN_TYPE.get();
        BlockPos start = current.source.getAirCurrentPos();
        int limit = Mth.ceil(current.maxDistance);
        int from = current.pushing ? 1 : limit;
        int to = current.pushing ? limit : 1;
        int step = current.pushing ? 1 : -1;

        LongArrayList hives = new LongArrayList();
        FanProcessingType type = null;
        for (int i = from; i * step <= to * step; i += step) {
            BlockPos pos = start.relative(current.direction, i);
            FanProcessingType here = FanProcessingType.getAt(level, pos);
            if (here != null)
                type = here;
            if (type == sweetening && isHive(level.getBlockState(pos)))
                hives.add(pos.asLong());
        }
        // The full block that ends the current (only when the current really ended there, not at its full reach).
        if (current.pushing && type == sweetening && current.maxDistance < current.source.getMaxDistance()) {
            BlockPos end = start.relative(current.direction, limit + 1);
            if (level.isLoaded(end) && isHive(level.getBlockState(end)))
                hives.add(end.asLong());
        }
        return hives.isEmpty() ? NONE : hives.toLongArray();
    }

    /** Runs at the start of AirCurrent.tick: rolls honey for the scanned hives. */
    public static void tick(AirCurrent current, long[] hives) {
        if (hives.length == 0 || !(current.source.getAirCurrentWorld() instanceof ServerLevel level)
            || level.getGameTime() % INTERVAL != 0)
            return;
        int multiplier = current.source instanceof EncasedFanBlockEntity fan ? FanBoost.multiplierFor(level, fan) : 1;
        float chance = Math.min(1f, (float) multiplier * INTERVAL / BASE_TICKS);
        for (long packed : hives) {
            if (level.random.nextFloat() >= chance)
                continue;
            BlockPos pos = BlockPos.of(packed);
            if (!level.isLoaded(pos))
                continue;
            BlockState state = level.getBlockState(pos);
            if (!isHive(state) || !(level.getBlockEntity(pos) instanceof BeehiveBlockEntity hive) || hive.isEmpty())
                continue;
            int honey = state.getValue(BeehiveBlock.HONEY_LEVEL);
            if (honey >= 5)
                continue;
            level.setBlock(pos, state.setValue(BeehiveBlock.HONEY_LEVEL, honey + 1), 3);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + .5, pos.getY() + 1.05, pos.getZ() + .5, 2, .3, .2, .3, 0);
            FanAdvancements.awardNear(level, Vec3.atCenterOf(pos), "fan/sweet_hive");
        }
    }

    private static boolean isHive(BlockState state) {
        return state.is(BlockTags.BEEHIVES) && state.hasProperty(BeehiveBlock.HONEY_LEVEL);
    }
}

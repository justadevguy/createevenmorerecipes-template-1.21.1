package com.more_recipes.even_more_recipes.growing;

import java.util.Map;
import java.util.WeakHashMap;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fan_extension.FanBoost;
import com.more_recipes.even_more_recipes.workshop.composter.ComposterDrums;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * What Bulk Growing does to blocks. Create's air currents only touch items and entities, so AirCurrentMixin
 * {@linkplain #scan scans} each current when Create rebuilds it (every {@code fanBlockCheckRate} ticks) and
 * {@linkplain #tick ticks} the result every server tick:
 * <ul>
 * <li>The sapling that starts a Growing stretch of the current (the catalyst) is frozen: its random ticks are
 * cancelled ({@code BlockStateRandomTickMixin}), so it never grows into a tree. Bone meal still works on it.</li>
 * <li>Every other plant in a Growing stretch ({@link #GROWABLE}) gets extra random ticks at the world's random
 * tick rate, so it grows {@link Growing#growthMultiplier} times as fast (2x, up to 6x with a Fan Extension).</li>
 * </ul>
 * A potted sapling is a catalyst that never grows anyway, so nothing is frozen behind one.
 */
public final class GrowingBlocks {

    /** Blocks Bulk Growing speeds up. Sugar cane, kelp and dead bushes are left out: their own position
     *  turns the current into Sweetening, Splashing (water) or Sanding, so they are never in a Growing stretch. */
    public static final TagKey<Block> GROWABLE =
        BlockTags.create(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fan_growable"));

    /** How long a freeze lasts without being refreshed. A stopped or removed fan releases its sapling this fast. */
    private static final int FREEZE_TICKS = 20;
    /** Blocks per chunk section: vanilla random-ticks {@code randomTickSpeed} of them per section per tick. */
    private static final int SECTION_BLOCKS = 4096;

    /** Frozen catalyst positions per level, with the game time each freeze runs out. Server thread only. */
    private static final Map<Level, Long2LongOpenHashMap> FROZEN = new WeakHashMap<>();

    /** One air current's catalyst saplings and the growable blocks in its Growing stretches (packed BlockPos). */
    public record Scan(long[] frozen, long[] growing) {
        public static final Scan EMPTY = new Scan(new long[0], new long[0]);

        public boolean isEmpty() {
            return frozen.length == 0 && growing.length == 0;
        }
    }

    private GrowingBlocks() {}

    /**
     * Walks the current in flow order exactly as {@code AirCurrent.rebuild} builds its segments (a catalyst
     * switches the type for itself and everything downstream). Call right after a rebuild.
     */
    public static Scan scan(AirCurrent current) {
        Level level = current.source.getAirCurrentWorld();
        if (level == null || level.isClientSide || current.direction == null || current.maxDistance <= 0)
            return Scan.EMPTY;

        FanProcessingType growing = Growing.FAN_TYPE.get();
        BlockPos start = current.source.getAirCurrentPos();
        int limit = Mth.ceil(current.maxDistance);
        int from = current.pushing ? 1 : limit;
        int to = current.pushing ? limit : 1;
        int step = current.pushing ? 1 : -1;

        LongArrayList frozen = new LongArrayList();
        LongArrayList growable = new LongArrayList();
        FanProcessingType type = null;
        for (int i = from; i * step <= to * step; i += step) {
            BlockPos pos = start.relative(current.direction, i);
            FanProcessingType here = FanProcessingType.getAt(level, pos);
            FanProcessingType before = type;
            if (here != null)
                type = here;
            if (type != growing)
                continue;
            BlockState state = level.getBlockState(pos);
            if (before != growing && state.is(BlockTags.SAPLINGS))
                frozen.add(pos.asLong());
            else if (state.is(GROWABLE))
                growable.add(pos.asLong());
        }
        if (frozen.isEmpty() && growable.isEmpty())
            return Scan.EMPTY;
        return new Scan(frozen.toLongArray(), growable.toLongArray());
    }

    /** Refreshes the freezes and rolls the extra growth ticks. Runs inside AirCurrent.tick, so FanBoost is set. */
    public static void tick(AirCurrent current, Scan scan) {
        if (scan.isEmpty() || !(current.source.getAirCurrentWorld() instanceof ServerLevel level))
            return;

        if (scan.frozen().length > 0) {
            Long2LongOpenHashMap map = FROZEN.computeIfAbsent(level, l -> new Long2LongOpenHashMap());
            long until = level.getGameTime() + FREEZE_TICKS;
            for (long pos : scan.frozen())
                map.put(pos, until);
        }

        int extraRolls = Growing.growthMultiplier(FanBoost.current()) - 1;
        int randomTickSpeed = level.getGameRules().getInt(GameRules.RULE_RANDOMTICKING);
        if (extraRolls <= 0 || randomTickSpeed <= 0)
            return;

        // Composted Soil under a plant counts as one Fan Extension tier higher (workshop/composter).
        int soilRolls = Growing.growthMultiplier(Growing.nextBoost(FanBoost.current())) - 1;
        RandomSource random = level.random;
        for (long packed : scan.growing()) {
            BlockPos pos = BlockPos.of(packed);
            boolean soil = soilRolls > extraRolls && ComposterDrums.isOverCompostedSoil(level, pos);
            int rolls = soil ? soilRolls : extraRolls;
            for (int roll = 0; roll < rolls; roll++)
                if (random.nextInt(SECTION_BLOCKS) < randomTickSpeed && growOnce(level, pos, random) && soil && roll >= extraRolls)
                    FanAdvancements.awardNear(level, Vec3.atCenterOf(pos), "workshop/composted_soil");
        }
    }

    private static boolean growOnce(ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isLoaded(pos))
            return false;
        BlockState state = level.getBlockState(pos);
        if (!state.is(GROWABLE) || !state.isRandomlyTicking())
            return false;

        boolean sapling = state.is(BlockTags.SAPLINGS);
        state.randomTick(level, pos, random);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5,
            2, .25, .25, .25, 0);

        if (sapling && !level.getBlockState(pos).is(BlockTags.SAPLINGS))
            FanAdvancements.awardNear(level, Vec3.atCenterOf(pos), "fan/grow_tree");
        return true;
    }

    /** Whether this random tick should be skipped: the block is a sapling a Growing fan uses as its catalyst. */
    public static boolean isFrozen(ServerLevel level, BlockPos pos, BlockState state) {
        if (FROZEN.isEmpty())
            return false;
        Long2LongOpenHashMap map = FROZEN.get(level);
        if (map == null)
            return false;
        long key = pos.asLong();
        long until = map.get(key); // 0 when absent
        if (until == 0)
            return false;
        if (until < level.getGameTime()) {
            map.remove(key);
            return false;
        }
        return state.is(BlockTags.SAPLINGS);
    }
}

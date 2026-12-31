package com.more_recipes.even_more_recipes.quartz.boost;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids.utility.CryoDiffuserBlock;
import com.more_recipes.even_more_recipes.fluids.utility.FluidUtilities;
import com.more_recipes.even_more_recipes.fluids.utility.GreenhouseDiffuserBlock;
import com.more_recipes.even_more_recipes.freezing.Freezing;
import com.more_recipes.even_more_recipes.growing.Growing;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Quartz fan boosters: a block of {@link #FREEZING} (Frost Quartz Block) touching a catalyst of a Bulk Freezing segment,
 * or of {@link #GROWING} (Verdant Quartz Block) touching one of a Bulk Growing segment, adds +1 to that segment's
 * processing multiplier (on top of the Fan Extension's; Growing's half rule applies to the total). One booster or
 * several: +1 at most per segment. A Cold Plate at CRYOGENIC also counts as a Freezing booster ({@link #isBooster}).
 * <p>
 * The work is done once per {@code AirCurrent.rebuild} ({@code AirCurrentBoosterMixin}): {@link #scan} samples the
 * current's segment type at every whole offset and marks the offsets of boosted segments. Each tick the mixin only
 * {@linkplain #select selects} the boosted type for the entity or belt it is about to process (an array read), and
 * {@code FanProcessingMixin} adds {@link #bonusFor}. Nothing here scans blocks per tick. Server thread only.
 */
public final class FanBoosters {

    public static final TagKey<Block> FREEZING = tag("fan_boosters/freezing");
    public static final TagKey<Block> GROWING = tag("fan_boosters/growing");

    /** The processing type that gets +1 right now (set around one entity / one belt's processing), or null. */
    private static @Nullable FanProcessingType active;

    /**
     * One current's boosted segments, indexed by whole offset 0..limit: the type {@code getTypeAt} gives there and
     * whether its segment is boosted.
     */
    public record Scan(FanProcessingType[] types, boolean[] boosted) {
        public static final Scan EMPTY = new Scan(new FanProcessingType[0], new boolean[0]);

        public boolean isEmpty() {
            return types.length == 0;
        }
    }

    private FanBoosters() {}

    private static TagKey<Block> tag(String path) {
        return BlockTags.create(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path));
    }

    /** Call right after a rebuild. Returns {@link Scan#EMPTY} (no allocation) unless a segment is boosted. */
    public static Scan scan(AirCurrent current) {
        Level level = current.source.getAirCurrentWorld();
        if (level == null || level.isClientSide || current.direction == null || current.maxDistance <= 0
            || current.segments.isEmpty())
            return Scan.EMPTY;

        FanProcessingType freezing = Freezing.FAN_TYPE.get();
        FanProcessingType growing = Growing.FAN_TYPE.get();
        int limit = Mth.ceil(current.maxDistance);
        FanProcessingType[] types = new FanProcessingType[limit + 1];
        boolean relevant = false;
        for (int offset = 0; offset <= limit; offset++) {
            FanProcessingType type = current.getTypeAt(offset);
            types[offset] = type;
            relevant |= type == freezing || type == growing;
        }
        if (!relevant)
            return Scan.EMPTY;

        boolean[] boosted = null;
        for (int from = 0; from <= limit; ) {
            FanProcessingType type = types[from];
            int to = from;
            while (to < limit && types[to + 1] == type)
                to++;
            if ((type == freezing || type == growing) && hasBooster(level, current, type, from, to, limit,
                type == freezing ? FREEZING : GROWING)) {
                if (boosted == null)
                    boosted = new boolean[limit + 1];
                for (int i = from; i <= to; i++)
                    boosted[i] = true;
            }
            from = to + 1;
        }
        return boosted == null ? Scan.EMPTY : new Scan(types, boosted);
    }

    /**
     * Whether any catalyst block of the segment covering offsets {@code from..to} has a booster on one of its six
     * faces. Block {@code i} of the current is at offset {@code i} when pushing and {@code i - 1} when pulling
     * (the segment boundaries of {@code AirCurrent.rebuild}).
     */
    private static boolean hasBooster(Level level, AirCurrent current, FanProcessingType type, int from, int to,
                                      int limit, TagKey<Block> booster) {
        BlockPos start = current.source.getAirCurrentPos();
        int first = current.pushing ? Math.max(1, from) : from + 1;
        int last = Math.min(limit, current.pushing ? to : to + 1);
        for (int i = first; i <= last; i++) {
            BlockPos pos = start.relative(current.direction, i);
            if (!level.isLoaded(pos) || FanProcessingType.getAt(level, pos) != type)
                continue;
            for (Direction face : Direction.values()) {
                BlockPos side = pos.relative(face);
                if (level.isLoaded(side) && isBooster(level.getBlockState(side), booster))
                    return true;
            }
        }
        return false;
    }

    /**
     * A block of the booster tag, or (Freezing only) a Cold Plate at CRYOGENIC: Liquid Nitrogen in a plate doubles
     * Bulk Freezing like a Frost Quartz Block (Fluid Expansion F8b). Not stacked: +1 at most per segment.
     */
    public static boolean isBooster(BlockState state, TagKey<Block> booster) {
        if (state.is(booster))
            return true;
        if (booster == FREEZING) {
            if (ColdLevel.of(state).satisfies(ColdLevel.CRYOGENIC))
                return true;
            return state.is(FluidUtilities.CRYO_DIFFUSER.get()) && state.getValue(CryoDiffuserBlock.LIT);
        }
        if (booster == GROWING)
            return state.is(FluidUtilities.GREENHOUSE_DIFFUSER.get()) && state.getValue(GreenhouseDiffuserBlock.LIT);
        return false;
    }

    /** Before an entity at {@code offset} blocks from the source is processed. */
    public static void select(Scan scan, AirCurrent current, float offset) {
        if (scan.isEmpty())
            return;
        int index = current.pushing ? Mth.ceil(offset) : Mth.floor(offset);
        pick(scan, index);
    }

    /** Before the items on the belt or depot at {@code pos} are processed (Create reads its type at offset {@code distance - 1}). */
    public static void select(Scan scan, AirCurrent current, BlockPos pos) {
        if (scan.isEmpty())
            return;
        BlockPos start = current.source.getAirCurrentPos();
        int distance = Math.abs(pos.get(current.direction.getAxis()) - start.get(current.direction.getAxis()));
        pick(scan, distance - 1);
    }

    private static void pick(Scan scan, int index) {
        index = Mth.clamp(index, 0, scan.types().length - 1);
        active = scan.boosted()[index] ? scan.types()[index] : null;
    }

    public static void clear() {
        active = null;
    }

    /** +1 if {@code type} is the boosted segment type being processed right now, else 0. */
    public static int bonusFor(FanProcessingType type) {
        return type != null && type == active ? 1 : 0;
    }
}

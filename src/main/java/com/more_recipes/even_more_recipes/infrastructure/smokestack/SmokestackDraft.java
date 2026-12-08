package com.more_recipes.even_more_recipes.infrastructure.smokestack;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import com.more_recipes.even_more_recipes.foundry.heat.Temperature;

/**
 * The draft a column of Smokestacks gives a host (Blast Furnace, Hot Blast Stove, Coke Oven, Coke Firebox, Steel
 * Crucible). Hosts call {@link #of} / {@link #best} on their own 20 tick check and cache the {@link Draft}.
 * <ul>
 * <li>Smokestack: N = min(count, {@value #PLAIN_CAP}); heat-up x (1 + 0.05 N), fuel use x (1 - 0.05 N).</li>
 * <li>Compressed Smokestack, counted only by Compressed hosts: N = min(count, {@value #COMPRESSED_CAP}); heat-up
 * x (1 + 0.05 N), fuel use x (1 - 0.03 N). A plain column on a Compressed host works at the plain rates.</li>
 * </ul>
 * The column is counted only for blocks of the same kind as its bottom block. Numbers are copied by hand into lang,
 * JEI info and the guide.
 */
public final class SmokestackDraft {

    public static final int PLAIN_CAP = 8;
    public static final int COMPRESSED_CAP = 16;
    public static final float HEAT_PER_SEGMENT = 0.05f;
    public static final float FUEL_PER_SEGMENT = 0.05f;
    public static final float COMPRESSED_FUEL_PER_SEGMENT = 0.03f;
    /** Boiler bonus: +1 heat per this many plain segments, at most {@link #BOILER_CAP}. */
    public static final int BOILER_SEGMENTS_PER_HEAT = 4;
    public static final int BOILER_CAP = 2;

    private SmokestackDraft() {}

    public static float heatMultiplier(int n) {
        return 1 + HEAT_PER_SEGMENT * n;
    }

    public static float fuelMultiplier(int n) {
        return 1 - FUEL_PER_SEGMENT * n;
    }

    public static float compressedHeatMultiplier(int n) {
        return 1 + HEAT_PER_SEGMENT * n;
    }

    public static float compressedFuelMultiplier(int n) {
        return 1 - COMPRESSED_FUEL_PER_SEGMENT * n;
    }

    /** Counts the contiguous {@code type} blocks straight up from {@code firstAbove} (included), at most {@code cap}. */
    public static int segments(Level level, BlockPos firstAbove, Block type, int cap) {
        int n = 0;
        BlockPos.MutableBlockPos pos = firstAbove.mutable();
        while (n < cap && level.isLoaded(pos) && level.getBlockState(pos).is(type)) {
            n++;
            pos.move(Direction.UP);
        }
        return n;
    }

    /** What a host cached: the segment count and which kind of column it is. */
    public record Draft(int segments, boolean compressed) {
        public static final Draft NONE = new Draft(0, false);

        public float heat() {
            return compressed ? compressedHeatMultiplier(segments) : heatMultiplier(segments);
        }

        public float fuel() {
            return compressed ? compressedFuelMultiplier(segments) : fuelMultiplier(segments);
        }

        public int heatPercent() {
            return Math.round((heat() - 1) * 100);
        }

        public int fuelPercent() {
            return Math.round((1 - fuel()) * 100);
        }

        /** For saving and syncing in one int. */
        public int pack() {
            return segments + (compressed ? 100 : 0);
        }

        public static Draft unpack(int packed) {
            return packed >= 100 ? new Draft(packed - 100, true) : packed <= 0 ? NONE : new Draft(packed, false);
        }

        /** The goggles line "Draft: N segments (+X% heat, -Y% fuel)"; nothing if there is no draft. */
        public void addGoggles(List<Component> tooltip, boolean showHeat, boolean showFuel) {
            if (segments <= 0)
                return;
            String key = "createevenmorerecipes.infrastructure.draft" + (showHeat && showFuel ? "" : showHeat ? ".heat" : ".fuel");
            Component line = showHeat && showFuel ? Component.translatable(key, segments, heatPercent(), fuelPercent())
                : Component.translatable(key, segments, showHeat ? heatPercent() : fuelPercent());
            tooltip.add(Component.literal("    ").append(line).withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    }

    /** The draft of the column starting at {@code firstAbove}, for a (Compressed or plain) host. */
    public static Draft of(Level level, BlockPos firstAbove, boolean compressedHost) {
        if (!level.isLoaded(firstAbove))
            return Draft.NONE;
        // F4a: a Flue Gas Scrubber between the host and the column is transparent (the column starts above it).
        if (level.getBlockState(firstAbove).is(com.more_recipes.even_more_recipes.fluids.scrubber.Scrubbers.SCRUBBER.get())) {
            firstAbove = firstAbove.above();
            if (!level.isLoaded(firstAbove))
                return Draft.NONE;
        }
        Block bottom = level.getBlockState(firstAbove).getBlock();
        if (compressedHost && bottom == Smokestacks.COMPRESSED_SMOKESTACK.get())
            return new Draft(segments(level, firstAbove, bottom, COMPRESSED_CAP), true);
        if (bottom == Smokestacks.SMOKESTACK.get()) {
            int n = segments(level, firstAbove, bottom, PLAIN_CAP);
            // Advancement "Up in Smoke": a host counted a full plain column (players within 16 blocks)
            if (n >= PLAIN_CAP && !level.isClientSide)
                com.more_recipes.even_more_recipes.infrastructure.InfrastructureAdvancements.UP_IN_SMOKE.get()
                    .triggerNear(level, firstAbove);
            return new Draft(n, false);
        }
        return Draft.NONE;
    }

    /** The best draft over several column starts (a multiblock's top layer, a Firebox's sides). */
    public static Draft best(Level level, Iterable<BlockPos> firstAboves, boolean compressedHost) {
        Draft best = Draft.NONE;
        for (BlockPos pos : firstAboves) {
            Draft draft = of(level, pos, compressedHost);
            if (draft.heat() > best.heat() || draft.heat() == best.heat() && draft.fuel() < best.fuel())
                best = draft;
        }
        return best;
    }

    /**
     * The positions just above one layer of a square multiblock whose controller is in the middle of its front face:
     * the layer {@code layerUp} blocks above the controller, {@code size} x {@code size}, extending behind it.
     */
    public static List<BlockPos> above(BlockPos controller, Direction front, int size, int layerUp) {
        List<BlockPos> list = new ArrayList<>(size * size);
        int half = size / 2;
        Direction back = front.getOpposite();
        Direction side = front.getClockWise();
        for (int d = 0; d < size; d++)
            for (int u = -half; u <= half; u++)
                list.add(controller.relative(back, d).relative(side, u).above(layerUp + 1));
        return list;
    }

    /** Heat-up speed for a temperature: like {@link Temperature#step} but the 5% gap step is multiplied while heating. */
    public static int stepTemperature(int current, int target, float heat) {
        if (heat <= 1f || target <= current)
            return Temperature.step(current, target);
        int gap = target - current;
        int move = Math.max(1, (int) (gap * 5 * heat / 100));
        return Math.min(target, current + move);
    }

    /**
     * Create boiler bonus: +1 heat per {@value #BOILER_SEGMENTS_PER_HEAT} plain Smokestack segments, at most
     * +{@value #BOILER_CAP}, on the best column that starts directly above the boiler's top layer. The tank controller
     * is the lowest corner of a {@code width} x {@code width} x {@code height} tank.
     */
    public static int boilerBonus(Level level, BlockPos tankControllerPos, int width, int height) {
        int best = 0;
        for (int x = 0; x < width; x++)
            for (int z = 0; z < width; z++) {
                BlockPos start = tankControllerPos.offset(x, height, z);
                best = Math.max(best, segments(level, start, Smokestacks.SMOKESTACK.get(), PLAIN_CAP));
            }
        return Math.min(BOILER_CAP, best / BOILER_SEGMENTS_PER_HEAT);
    }

    /**
     * A Smokestack was placed or removed at {@code pos}: if its column stands on a Create tank, the boiler recomputes
     * its heat (the I14 mixin adds {@link #boilerBonus} there).
     */
    public static void notifyBoiler(Level level, BlockPos pos, Block type) {
        if (level.isClientSide)
            return;
        BlockPos.MutableBlockPos bottom = pos.mutable();
        int guard = 0;
        while (guard++ < 64 && level.getBlockState(bottom.below()).is(type))
            bottom.move(Direction.DOWN);
        if (level.getBlockEntity(bottom.below()) instanceof FluidTankBlockEntity tank) {
            FluidTankBlockEntity controller = tank.getControllerBE();
            if (controller != null && controller.boiler != null)
                controller.boiler.needsHeatLevelUpdate = true;
        }
    }
}

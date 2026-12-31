package com.more_recipes.even_more_recipes.fluids.mechanics;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import java.util.Set;

import net.createmod.catnip.math.BlockFace;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Fluid Expansion F1, viscosity and leaks on Create pipe networks (called from
 * {@code mixin/FluidNetworkViscosityMixin} on the transfer speed {@code FluidNetwork.tick} reads).
 * <ul>
 *   <li>A viscous fluid (divisor d &gt; 1, see {@link FluidHazards#viscosityDivisor}) moves at speed / d.</li>
 *   <li>Lit {@link HeatedPipe}s on the path each cover {@link HeatedPipe#HEATED_LENGTH} blocks; coverage c (0-1) of
 *       the path brings the divisor down linearly: 1 + (d - 1)(1 - c). A fully covered path flows normally.</li>
 *   <li>A leaking (corrosion stage 2) block on the path halves the speed.</li>
 * </ul>
 * The path ({@code visited} + {@code start}) is scanned at most every {@link #RESCAN_TICKS} ticks or when it grows,
 * and only when it matters (a viscous fluid, or some corrosion in the level).
 */
public final class FluidViscosity {

    /** Fluids a Stainless network moves at full speed (tags/fluid/food_grade). */
    public static final TagKey<Fluid> FOOD_GRADE = TagKey.create(Registries.FLUID,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "food_grade"));

    public static final int RESCAN_TICKS = 20;

    private FluidViscosity() {}

    /** Per-network scan cache (one per {@code FluidNetwork}, held by the mixin). */
    public static final class Cache {
        int scannedSize = -1;
        long scannedAt = Long.MIN_VALUE;
        int heaters;
        boolean leaking;
        boolean scrubbed;
    }

    public static int scale(int speed, Level level, FluidStack fluid, Set<BlockPos> visited, BlockFace start,
                            Cache cache) {
        if (!(level instanceof ServerLevel server) || fluid == null || fluid.isEmpty())
            return speed;
        int divisor = FluidHazards.viscosityDivisor(fluid);
        // Steel Variants: food-grade fluids run at full speed through Stainless networks (tiers never mix).
        if (divisor > 1 && start != null && fluid.is(FOOD_GRADE)
            && FluidTier.of(server.getBlockState(start.getPos())) == FluidTier.STAINLESS)
            divisor = 1;
        CorrosionData corrosion = CorrosionData.get(server);
        boolean anyCorrosion = !corrosion.isEmpty();
        if (divisor <= 1 && !anyCorrosion)
            return speed;

        int size = visited.size() + 1;
        long now = server.getGameTime();
        if (size != cache.scannedSize || now - cache.scannedAt >= RESCAN_TICKS)
            scan(server, visited, start, corrosion, anyCorrosion, divisor > 1, cache, size, now);

        if (cache.scrubbed)
            return speed; // a Pipeline Pig ran through this network recently (Oil Works)
        double effective = 1;
        if (divisor > 1) {
            double coverage = Math.min(1, cache.heaters * (double) HeatedPipe.HEATED_LENGTH / size);
            effective = 1 + (divisor - 1) * (1 - coverage);
        }
        int scaled = (int) Math.max(1, Math.round(speed / effective));
        return cache.leaking ? Math.max(1, scaled / 2) : scaled;
    }

    private static void scan(ServerLevel level, Set<BlockPos> visited, BlockFace start, CorrosionData corrosion,
                             boolean checkLeaks, boolean countHeaters, Cache cache, int size, long now) {
        int heaters = 0;
        boolean leaking = false;
        if (start != null) {
            BlockPos pos = start.getPos();
            if (countHeaters && isLitHeater(level, pos))
                heaters++;
            if (checkLeaks && corrosion.isLeaking(pos))
                leaking = true;
        }
        for (BlockPos pos : visited) {
            if (countHeaters && isLitHeater(level, pos))
                heaters++;
            if (checkLeaks && !leaking && corrosion.isLeaking(pos))
                leaking = true;
        }
        cache.scrubbed = com.more_recipes.even_more_recipes.oilworks.pig.PigScrub.anyScrubbed(level, start, visited);
        cache.heaters = heaters;
        cache.leaking = leaking;
        cache.scannedSize = size;
        cache.scannedAt = now;
    }

    private static boolean isLitHeater(ServerLevel level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof HeatedPipe heater
            && heater.isHeatingPipes();
    }
}

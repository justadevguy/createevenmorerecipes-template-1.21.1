package com.more_recipes.even_more_recipes.thermal.monitor;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidSet;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.more_recipes.even_more_recipes.tiered_fluids.TieredBoiler;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.fluids.tank.BoilerData;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What a Boiler Monitor shows about the boiler it is stuck to, computed from the tank controller's
 * {@link BoilerData} (which is synced to clients, so goggles can compute it client side too).
 *
 * <ul>
 * <li>{@code level} = min(heat, water limit, size limit), Create's boiler level out of {@link #MAX_LEVEL}; 0 with no
 *     engines (an idle boiler isn't measured).</li>
 * <li>{@code stress} = what the engines really deliver: efficiency x 16 x engines x the tier's engine capacity.
 *     With more engines than levels the efficiency drops so that this is level x 16 x capacity. Create's own
 *     goggle line uses max(level, engines) and so overstates it when there are fewer engines than levels.</li>
 * </ul>
 *
 * The {@link Limit} is whatever stops the boiler from producing more, picked in this order:
 * <ol>
 * <li>no attached engine: {@link Limit#NO_ENGINES} (an idle boiler doesn't even measure its water);</li>
 * <li>no active heat: {@link Limit#HEAT}, or {@link Limit#ULTRA_HEAT} when the tier needs Ultra heat and something
 *     is heating it that isn't an Ultra-heated Extreme Blaze Burner;</li>
 * <li>fewer engines than levels: {@link Limit#ENGINES} (each level beyond the engine count adds nothing);</li>
 * <li>level at {@link #MAX_LEVEL}: {@link Limit#NONE};</li>
 * <li>otherwise the smallest of heat, water and size ({@link Limit#HEAT}, then {@link Limit#WATER}, then
 *     {@link Limit#SIZE} win a tie, turned into {@link Limit#ULTRA_HEAT} as above).</li>
 * </ol>
 */
public record BoilerReport(@Nullable FluidTier tier, Block tank, int tankSize, int heat, boolean passive,
                           int waterLimit, int sizeLimit, int level, int engines, float efficiency, double stress,
                           float waterSupply, Limit limit) {

    public static final int MAX_LEVEL = 18;

    public enum Limit {
        NONE, NO_ENGINES, HEAT, ULTRA_HEAT, WATER, SIZE, ENGINES;

        public String key() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** The report for a tank controller. */
    public static BoilerReport of(FluidTankBlockEntity controller) {
        Level level = controller.getLevel();
        BoilerData boiler = controller.boiler;
        FluidTier tier = ((TieredBoiler) boiler).createevenmorerecipes$getTier();
        int size = controller.getTotalTankSize();
        int heat = boiler.activeHeat;
        int water = boiler.getMaxHeatLevelForWaterSupply();
        int sizeLimit = boiler.getMaxHeatLevelForBoilerSize(size);
        int engines = boiler.attachedEngines;
        // Without engines the boiler is idle: Create stops measuring its water and heat, so there is no level.
        int boilerLevel = engines == 0 ? 0 : Math.min(heat, Math.min(water, sizeLimit));
        boolean passive = boiler.isPassive(size);

        float efficiency = engines == 0 ? 0 : Math.max(0, Math.min(1, boiler.getEngineEfficiency(size)));
        Block engine = tier == null ? AllBlocks.STEAM_ENGINE.get() : FluidSet.of(tier).engineBlock();
        double stress = efficiency * 16 * engines * BlockStressValues.getCapacity(engine);

        Limit limit;
        if (engines == 0)
            limit = Limit.NO_ENGINES;
        else if (heat == 0)
            limit = heatLimit(level, controller.getBlockPos(), tier, controller.getWidth());
        else if (engines < boilerLevel)
            limit = Limit.ENGINES;
        else if (boilerLevel >= MAX_LEVEL)
            limit = Limit.NONE;
        else if (heat == boilerLevel)
            limit = heatLimit(level, controller.getBlockPos(), tier, controller.getWidth());
        else if (water == boilerLevel)
            limit = Limit.WATER;
        else
            limit = Limit.SIZE;

        return new BoilerReport(tier, controller.getBlockState().getBlock(), size, heat, passive, water, sizeLimit,
            boilerLevel, engines, efficiency, stress, boiler.waterSupply, limit);
    }

    /** Comparator strength: the boiler level scaled from 0-18 to 0-15, rounded. */
    public int signal() {
        return (level * 15 + MAX_LEVEL / 2) / MAX_LEVEL;
    }

    /** HEAT, or ULTRA_HEAT when the tier needs Ultra heat and some heater under the tank is not Ultra. */
    private static Limit heatLimit(Level level, BlockPos controllerPos, @Nullable FluidTier tier, int width) {
        if (tier == null || !tier.needsUltraHeat() || level == null)
            return Limit.HEAT;
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < width; z++) {
                BlockPos pos = controllerPos.offset(x, -1, z);
                BlockState state = level.getBlockState(pos);
                if (BoilerHeater.findHeat(level, pos, state) > 0 && !ExtremeBlazeBurnerBlock.isUltra(state))
                    return Limit.ULTRA_HEAT;
            }
        }
        return Limit.HEAT;
    }
}

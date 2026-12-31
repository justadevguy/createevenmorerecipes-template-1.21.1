package com.more_recipes.even_more_recipes.pyro.heat;

import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.thermal.HeatDemand;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.more_recipes.even_more_recipes.tiered_fluids.TieredBoiler;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Pyro chat 6: what the heat above a heater is wanted for, shared by the Pellet / Gas / Oil Burner, the Storage Heater and the Heat
 * Vent (the same rules as the Coke Firebox and the Lava Heater): a boiler with engines, a {@link HeatDemander} machine, else the
 * Basin probe of {@link HeatDemand#required} (which also follows a Heat Conduit, see {@link HeatConduits}).
 */
public final class HeatWork {

    /** What a heater is working on, for the burn rate and the goggles. */
    public enum Need { IDLE, HEATED, SUPERHEATED, BOILER, BLOCKED }

    private HeatWork() {}

    /** The work above {@code heaterPos}. Server side; costs a Basin probe, so callers cache it (10 ticks). */
    public static Need find(Level level, BlockPos heaterPos) {
        BlockEntity above = level.getBlockEntity(heaterPos.above());
        if (above instanceof FluidTankBlockEntity tank) {
            FluidTankBlockEntity controller = tank.getControllerBE();
            if (controller != null && controller.boiler != null && controller.boiler.attachedEngines > 0) {
                // Boilers of the compressed and Blazesteel tiers ignore every heat but Ultra: burn nothing for them.
                FluidTier tier = ((TieredBoiler) controller.boiler).createevenmorerecipes$getTier();
                return tier != null && tier.needsUltraHeat() ? Need.BLOCKED : Need.BOILER;
            }
            return Need.IDLE;
        }
        HeatCondition demand = above instanceof HeatDemander machine ? machine.heatDemand() : HeatDemand.required(level, heaterPos);
        return demand == HeatCondition.HEATED ? Need.HEATED : demand == HeatCondition.SUPERHEATED ? Need.SUPERHEATED : Need.IDLE;
    }

    /** The heat condition a need stands for (a boiler counts as Heated). */
    public static HeatCondition condition(Need need) {
        return switch (need) {
            case HEATED, BOILER -> HeatCondition.HEATED;
            case SUPERHEATED -> HeatCondition.SUPERHEATED;
            default -> HeatCondition.NONE;
        };
    }

    /** Burner Gauge comparator: none 0, smouldering / fading 4, kindled 8, seething 12, ultra (Extreme Blaze Burner) 15. */
    public static int comparator(BlockState state) {
        if (ExtremeBlazeBurnerBlock.isUltra(state))
            return 15;
        return switch (BasinBlockEntity.getHeatLevelOf(state)) {
            case SMOULDERING, FADING -> 4;
            case KINDLED -> 8;
            case SEETHING -> 12;
            default -> 0;
        };
    }

    /** Lang key part of a heat ({@code createevenmorerecipes.pyro.heat.<key>}). */
    public static String key(BlockState state) {
        if (ExtremeBlazeBurnerBlock.isUltra(state))
            return "ultra";
        return key(BasinBlockEntity.getHeatLevelOf(state));
    }

    public static String key(HeatLevel heat) {
        return switch (heat) {
            case SMOULDERING, FADING -> "smouldering";
            case KINDLED -> "kindled";
            case SEETHING -> "seething";
            default -> "none";
        };
    }
}

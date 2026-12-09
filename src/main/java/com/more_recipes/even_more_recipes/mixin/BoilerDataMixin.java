package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidSet;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.more_recipes.even_more_recipes.tiered_fluids.TieredBoiler;
import com.more_recipes.even_more_recipes.tiered_fluids.TieredSteamEngineBlock;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.more_recipes.even_more_recipes.millworks.api.SteamConsumers;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.content.fluids.tank.BoilerData;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The boiler of a tiered tank (see FluidTier):
 * - only counts Steam Engines of its own tier as attached (Create's tanks keep counting only Create's engines); Millworks
 *   steam consumers count on every boiler,
 * - shows that engine's stress capacity in its goggle tooltip,
 * - needs the tier's water multiplier per level (a compressed tier 10x its material's: Compressed Copper 100 mB/t
 *   instead of 10 mB/t),
 * - for the compressed and Blazesteel tiers, only takes heat from Ultra-heated Extreme Blaze Burners.
 */
@Mixin(BoilerData.class)
public abstract class BoilerDataMixin implements TieredBoiler {

    @Unique
    private FluidTier createevenmorerecipes$tier;

    @Override
    public FluidTier createevenmorerecipes$getTier() {
        return createevenmorerecipes$tier;
    }

    @Override
    public void createevenmorerecipes$setTier(FluidTier tier) {
        createevenmorerecipes$tier = tier;
    }

    @Unique
    private boolean createevenmorerecipes$needsUltraHeat() {
        return createevenmorerecipes$tier != null && createevenmorerecipes$tier.needsUltraHeat();
    }

    /** Create's waterSupplyPerLevel (10) is compiled into this method as a plain number. */
    @ModifyConstant(method = "getMaxHeatLevelForWaterSupply", constant = @Constant(intValue = 10), remap = false)
    private int createevenmorerecipes$waterPerLevel(int waterPerLevel) {
        return createevenmorerecipes$tier != null ? (int) Math.round(waterPerLevel * createevenmorerecipes$tier.boilerWaterMultiplier()) : waterPerLevel;
    }

    /** The "needs X mB per tick per level" hint in the goggle tooltip. */
    @ModifyConstant(method = "addToGoggleTooltip", constant = @Constant(doubleValue = 10.0), remap = false)
    private double createevenmorerecipes$waterPerLevelTooltip(double waterPerLevel) {
        return createevenmorerecipes$tier != null ? waterPerLevel * createevenmorerecipes$tier.boilerWaterMultiplier() : waterPerLevel;
    }

    /** Counting engines attached to the tank (the first has() check; the second is for whistles). */
    @WrapOperation(method = "evaluate",
        at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            ordinal = 0),
        remap = false)
    private boolean createevenmorerecipes$countMatchingEngines(BlockEntry<?> steamEngine, BlockState attached,
                                                               Operation<Boolean> original) {
        // Millworks steam consumers (Steam Hammer, Steam Turbine) attach to any boiler and share it like engines
        if (SteamConsumers.isConsumer(attached))
            return true;
        if (createevenmorerecipes$tier != null)
            return attached.getBlock() instanceof TieredSteamEngineBlock engine && engine.tier() == createevenmorerecipes$tier;
        return original.call(steamEngine, attached);
    }

    /**
     * Heat under a compressed or Blazesteel boiler (FluidTier#needsUltraHeat): only Ultra-heated Extreme Blaze
     * Burners count (2 levels each, like a superheated burner under a normal boiler). Any other heat source there is
     * only passive heat.
     */
    @WrapOperation(method = "updateTemperature",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/api/boiler/BoilerHeater;findHeat(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)F"),
        remap = false)
    private float createevenmorerecipes$ultraOnlyHeat(Level level, BlockPos pos, BlockState state, Operation<Float> original) {
        float heat = original.call(level, pos, state);
        if (createevenmorerecipes$needsUltraHeat() && heat > 0 && !ExtremeBlazeBurnerBlock.isUltra(state))
            return BoilerHeater.PASSIVE_HEAT;
        return heat;
    }

    /** The tooltip works out total stress from the engine's capacity; use the tier's engine. */
    @WrapOperation(method = "addToGoggleTooltip",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/api/stress/BlockStressValues;getCapacity(Lnet/minecraft/world/level/block/Block;)D"),
        remap = false)
    private double createevenmorerecipes$engineCapacity(Block engine, Operation<Double> original) {
        if (createevenmorerecipes$tier != null)
            return original.call(FluidSet.of(createevenmorerecipes$tier).engineBlock());
        return original.call(engine);
    }
}

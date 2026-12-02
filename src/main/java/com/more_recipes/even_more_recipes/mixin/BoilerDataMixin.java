package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_engine.CompressedSteamEngineBlock;
import com.more_recipes.even_more_recipes.compressed_tank.CompressedBoiler;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.content.fluids.tank.BoilerData;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The boiler of a Compressed Fluid Tank:
 * - needs 10x the water per level (100 mB/t instead of 10 mB/t),
 * - only counts Compressed Steam Engines as attached (normal tanks keep counting only normal engines),
 * - shows the compressed engine's stress capacity in its goggle tooltip.
 */
@Mixin(BoilerData.class)
public abstract class BoilerDataMixin implements CompressedBoiler {

    @Unique
    private boolean createevenmorerecipes$compressed;

    @Override
    public boolean createevenmorerecipes$isCompressed() {
        return createevenmorerecipes$compressed;
    }

    @Override
    public void createevenmorerecipes$setCompressed(boolean compressed) {
        createevenmorerecipes$compressed = compressed;
    }

    /** Create's waterSupplyPerLevel (10) is compiled into this method as a plain number. */
    @ModifyConstant(method = "getMaxHeatLevelForWaterSupply", constant = @Constant(intValue = 10), remap = false)
    private int createevenmorerecipes$waterPerLevel(int waterPerLevel) {
        return createevenmorerecipes$compressed ? waterPerLevel * WATER_MULTIPLIER : waterPerLevel;
    }

    /** The "needs X mB per tick per level" hint in the goggle tooltip. */
    @ModifyConstant(method = "addToGoggleTooltip", constant = @Constant(doubleValue = 10.0), remap = false)
    private double createevenmorerecipes$waterPerLevelTooltip(double waterPerLevel) {
        return createevenmorerecipes$compressed ? waterPerLevel * WATER_MULTIPLIER : waterPerLevel;
    }

    /** Counting engines attached to the tank (the first has() check; the second is for whistles). */
    @WrapOperation(method = "evaluate",
        at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z",
            ordinal = 0),
        remap = false)
    private boolean createevenmorerecipes$countMatchingEngines(BlockEntry<?> steamEngine, BlockState attached,
                                                               Operation<Boolean> original) {
        if (createevenmorerecipes$compressed)
            return attached.getBlock() instanceof CompressedSteamEngineBlock;
        return original.call(steamEngine, attached);
    }

    /**
     * Heat under a compressed boiler: only Ultra-heated Extreme Blaze Burners count (2 levels each, like a
     * superheated burner under a normal boiler). Any other heat source there is only passive heat.
     */
    @WrapOperation(method = "updateTemperature",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/api/boiler/BoilerHeater;findHeat(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)F"),
        remap = false)
    private float createevenmorerecipes$compressedHeat(Level level, BlockPos pos, BlockState state, Operation<Float> original) {
        float heat = original.call(level, pos, state);
        if (createevenmorerecipes$compressed && heat > 0 && !ExtremeBlazeBurnerBlock.isUltra(state))
            return BoilerHeater.PASSIVE_HEAT;
        return heat;
    }

    /** The tooltip works out total stress from the engine's capacity; use the compressed engine's. */
    @WrapOperation(method = "addToGoggleTooltip",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/api/stress/BlockStressValues;getCapacity(Lnet/minecraft/world/level/block/Block;)D"),
        remap = false)
    private double createevenmorerecipes$engineCapacity(Block engine, Operation<Double> original) {
        if (createevenmorerecipes$compressed)
            return original.call(CreateEvenMoreRecipes.COMPRESSED_STEAM_ENGINE.get());
        return original.call(engine);
    }
}

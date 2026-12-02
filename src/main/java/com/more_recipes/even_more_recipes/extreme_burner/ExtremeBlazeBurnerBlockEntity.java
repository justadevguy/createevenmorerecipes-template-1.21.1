package com.more_recipes.even_more_recipes.extreme_burner;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create's burner logic (fuel insertion, burn time, Blaze Cakes) with every heat step moved up one:
 *   no fuel     -> Heated (forever)
 *   normal fuel -> Superheated, for the fuel's burn time
 *   Blaze Cake  -> Ultra-heated, for the cake's burn time
 * When fuel or a cake runs out it goes straight back to Heated.
 * A Creative Blaze Cake cycles Heated -> Superheated -> Ultra-heated, permanently.
 */
public class ExtremeBlazeBurnerBlockEntity extends BlazeBurnerBlockEntity {

    public ExtremeBlazeBurnerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        // When a cake runs out, Create's burner drops to normal fuel for a while; ours drops straight to Heated.
        boolean cakeRunningOut = level != null && !level.isClientSide && !isCreative
            && activeFuel == FuelType.SPECIAL && remainingBurnTime <= 1;
        super.tick();
        if (cakeRunningOut && activeFuel == FuelType.NORMAL) {
            activeFuel = FuelType.NONE;
            remainingBurnTime = 0;
            updateBlockState();
        }
    }

    @Override
    protected HeatLevel getHeatLevel() {
        return activeFuel == FuelType.NONE ? HeatLevel.KINDLED : HeatLevel.SEETHING;
    }

    /** Sets both the heat level and the Ultra flag (Create's version only knows the heat level). */
    @Override
    public void updateBlockState() {
        setHeat(getHeatLevel(), activeFuel == FuelType.SPECIAL);
    }

    @Override
    protected void setBlockHeat(HeatLevel heat) {
        setHeat(heat, false);
    }

    /**
     * Creative Blaze Cake: cycles Heated -> Superheated -> Ultra-heated -> Heated and keeps that heat forever
     * (Create's cycles through its own levels, including "off", which an Extreme Blaze Burner doesn't have).
     */
    @Override
    protected void applyCreativeFuel() {
        activeFuel = FuelType.NONE;
        remainingBurnTime = 0;
        isCreative = true;

        BlockState state = getBlockState();
        boolean superheated = BlazeBurnerBlock.getHeatLevelOf(state) == HeatLevel.SEETHING;
        boolean ultra = ExtremeBlazeBurnerBlock.isUltra(state);
        HeatLevel nextHeat = ultra ? HeatLevel.KINDLED : HeatLevel.SEETHING;
        boolean nextUltra = superheated && !ultra;

        if (level.isClientSide) {
            spawnParticleBurst(nextHeat == HeatLevel.SEETHING);
            return;
        }
        playSound();
        setHeat(nextHeat, nextUltra);
    }

    private void setHeat(HeatLevel heat, boolean ultra) {
        BlockState state = getBlockState();
        BlockState updated = state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat).setValue(ExtremeBlazeBurnerBlock.ULTRA, ultra);
        if (updated == state)
            return;
        level.setBlockAndUpdate(worldPosition, updated);
        notifyUpdate();
    }
}

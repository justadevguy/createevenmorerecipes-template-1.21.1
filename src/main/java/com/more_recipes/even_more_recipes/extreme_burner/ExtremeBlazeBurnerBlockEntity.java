package com.more_recipes.even_more_recipes.extreme_burner;

import java.util.List;

import com.more_recipes.even_more_recipes.quartz.ember.Ember;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
public class ExtremeBlazeBurnerBlockEntity extends BlazeBurnerBlockEntity implements IHaveGoggleInformation {

    /** Quartz Q11: a fitted Ember Core halves the fuel this burner uses while Ultra-heated (see {@code EmberLining}). */
    private boolean emberCore;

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

    public boolean hasEmberCore() {
        return emberCore;
    }

    public void setEmberCore(boolean fitted) {
        if (emberCore == fitted)
            return;
        emberCore = fitted;
        setChanged();
        notifyUpdate();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (emberCore)
            compound.putBoolean("EmberCore", true);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        emberCore = compound.getBoolean("EmberCore");
        super.read(compound, registries, clientPacket);
    }

    /** Goggles: a line while an Ember Core is fitted. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        if (!emberCore)
            return false;
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.extreme_blaze_burner")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.quartz.ember.core_goggle")
            .withStyle(ChatFormatting.GOLD)));
        return true;
    }
}

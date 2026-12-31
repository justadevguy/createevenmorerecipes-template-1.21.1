package com.more_recipes.even_more_recipes.fluidindustry.foundry;

import java.util.List;

import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/**
 * Turns at {@value #RPM} RPM with water below, in an ocean or beach biome. The tide sets the capacity: spring tides (full
 * and new moon) give the most, neap tides (the quarter moons) the least. Checked once a second.
 */
public class TideMillBlockEntity extends GeneratingKineticBlockEntity {

    public static final int RPM = 8;
    public static final double NEAP_CAPACITY = 32;
    /** Capacity per RPM by moon phase: full, gibbous, quarter, crescent, new, crescent, quarter, gibbous. */
    private static final float[] CAPACITY = { 64, 48, 32, 48, 64, 48, 32, 48 };

    private boolean wet;
    private int phase;

    public TideMillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(20);
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        var biome = level.getBiome(worldPosition);
        boolean nowWet = level.getFluidState(worldPosition.below()).getType().isSame(Fluids.WATER)
            && (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_BEACH));
        int nowPhase = level.getMoonPhase();
        if (nowWet != wet) {
            wet = nowWet;
            phase = nowPhase;
            updateGeneratedRotation();
            sendData();
        } else if (nowPhase != phase) {
            phase = nowPhase;
            if (hasNetwork())
                notifyStressCapacityChange(calculateAddedStressCapacity());
            sendData();
        }
    }

    @Override
    public float getGeneratedSpeed() {
        return wet ? RPM : 0;
    }

    @Override
    public float calculateAddedStressCapacity() {
        float capacity = CAPACITY[phase & 7];
        lastCapacityProvided = capacity;
        return capacity;
    }

    @Override
    protected void write(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries,
        boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Wet", wet);
        tag.putInt("Phase", phase);
    }

    @Override
    protected void read(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries,
        boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        wet = tag.getBoolean("Wet");
        phase = tag.getInt("Phase");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable(wet
            ? "createevenmorerecipes.tide_mill.turning" : "createevenmorerecipes.tide_mill.dry")
            .withStyle(wet ? ChatFormatting.AQUA : ChatFormatting.RED)));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}

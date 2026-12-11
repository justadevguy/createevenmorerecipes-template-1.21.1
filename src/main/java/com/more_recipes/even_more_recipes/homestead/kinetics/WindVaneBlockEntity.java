package com.more_recipes.even_more_recipes.homestead.kinetics;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Computes local wind strength (0-15) based on altitude, weather, and sky access.
 * Updates every 40 ticks (no per-tick world scans).
 */
public class WindVaneBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    private int windStrength = 0;
    private int tickCounter = 0;

    public WindVaneBlockEntity(BlockPos pos, BlockState state) {
        super(HomesteadKinetics.WIND_VANE_BE.get(), pos, state);
    }

    public void serverTick() {
        if (level == null || level.isClientSide) return;
        if (tickCounter++ % 40 != 0) return;

        int next = 0;
        if (level.canSeeSky(worldPosition.above())) {
            int y = worldPosition.getY();
            next = Math.clamp(3 + (y - 60) / 12, 2, 12);
            if (level.isThundering()) next = Math.min(15, next + 3);
            else if (level.isRaining()) next = Math.min(15, next + 1);
        }
        if (next != windStrength) {
            windStrength = next;
            setChanged();
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    public int getWindStrength() {
        return windStrength;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("WindStrength", windStrength);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        windStrength = tag.getInt("WindStrength");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(
            Component.translatable("createevenmorerecipes.homestead.wind_vane.strength", windStrength)
                .withStyle(ChatFormatting.AQUA)));
        return true;
    }
}

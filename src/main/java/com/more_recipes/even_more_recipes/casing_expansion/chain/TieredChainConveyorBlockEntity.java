package com.more_recipes.even_more_recipes.casing_expansion.chain;

import java.util.List;

import com.more_recipes.even_more_recipes.casing_expansion.CasingTier;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Tiered Chain Conveyor block entity. Supports incremental cross-tier linking: link range is the shorter of the
 * two hubs, and package travel speed uses the lower tier hub of the link.
 */
public class TieredChainConveyorBlockEntity extends ChainConveyorBlockEntity {

    private final CasingTier tier;
    private int packageCount;
    private int windowTicks;
    private int lastPackagesPerMinute;

    public TieredChainConveyorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, CasingTier tier) {
        super(type, pos, state);
        this.tier = tier;
    }

    public CasingTier tier() {
        return tier;
    }

    public int packagesPerMinute() {
        return lastPackagesPerMinute;
    }

    public void recordPackagePass() {
        packageCount++;
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide) {
            windowTicks++;
            if (windowTicks >= 1200) {
                lastPackagesPerMinute = packageCount;
                packageCount = 0;
                windowTicks = 0;
            }
        }
    }

    public boolean canAcceptMoreConnections() {
        return connections.size() < tier.maxConnections;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.chain_conveyor.tier",
            tier.displayName).withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.chain_conveyor.stats",
            tier.chainRange, String.format("%.1f", tier.chainSpeedMultiplier), connections.size(), tier.maxConnections)
            .withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
        if (lastPackagesPerMinute > 0)
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.chain_conveyor.throughput",
                lastPackagesPerMinute).withStyle(ChatFormatting.GREEN)).forGoggles(tooltip);
        return true;
    }
}

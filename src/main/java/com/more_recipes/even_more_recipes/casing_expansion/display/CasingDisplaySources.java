package com.more_recipes.even_more_recipes.casing_expansion.display;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.casing_expansion.chain.ChainBoosterBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.chain.TieredChainConveyorBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.gauge.SteelGaugeAggregatorBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.gauge.TitaniumGaugeControllerBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.logistics.SteelPackageBufferBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.machine.TitaniumCryoVaultBlock;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Display Link sources for Casing Expansion logistics blocks and vaults. */
public final class CasingDisplaySources {

    public static class ChainConveyorSource extends DisplaySource {
        @Override
        public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
            if (context.getSourceBlockEntity() instanceof TieredChainConveyorBlockEntity be) {
                return List.of(
                    Component.literal(be.tier().displayName + " Hub"),
                    Component.literal("Links: " + be.connections.size() + "/" + be.tier().maxConnections),
                    Component.literal("Rate: " + be.packagesPerMinute() + " pkg/min"));
            }
            if (context.getSourceBlockEntity() instanceof ChainBoosterBlockEntity booster) {
                return List.of(
                    Component.literal(booster.tier().displayName + " Booster"),
                    Component.literal("Links: " + booster.activeConnections()),
                    Component.literal("Rate: " + booster.packagesPerMinute() + " pkg/min"));
            }
            return EMPTY;
        }
    }

    public static class GaugeAggregatorSource extends DisplaySource {
        @Override
        public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
            if (!(context.getSourceBlockEntity() instanceof SteelGaugeAggregatorBlockEntity be))
                return EMPTY;
            return List.of(
                Component.literal("Gauges OK: " + be.satisfiedPanels() + "/" + be.totalPanels()),
                Component.literal("Stalled: " + be.stalledPanels() + (be.isPaused() ? " (PAUSED)" : "")));
        }
    }

    public static class GaugeControllerSource extends DisplaySource {
        @Override
        public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
            if (!(context.getSourceBlockEntity() instanceof TitaniumGaugeControllerBlockEntity be))
                return EMPTY;
            List<MutableComponent> lines = new ArrayList<>();
            List<String> bottlenecks = be.topBottlenecks();
            if (bottlenecks.isEmpty()) {
                lines.add(Component.literal("All gauges healthy"));
            } else {
                lines.add(Component.literal("Bottlenecks:"));
                for (String name : bottlenecks)
                    lines.add(Component.literal("- " + name));
            }
            return lines;
        }
    }

    public static class PackageBufferSource extends DisplaySource {
        @Override
        public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
            if (!(context.getSourceBlockEntity() instanceof SteelPackageBufferBlockEntity be))
                return EMPTY;
            return List.of(Component.literal("Queued: " + be.occupiedSlots() + "/" + SteelPackageBufferBlockEntity.SLOTS));
        }
    }

    public static class CryoVaultSource extends DisplaySource {
        @Override
        public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
            if (!(context.getSourceBlockEntity() instanceof TitaniumCryoVaultBlock.BE be))
                return EMPTY;
            if (be.storedItem().isEmpty() || be.count() <= 0)
                return List.of(Component.literal("Cryo Vault: Empty"));
            int pct = Math.round(100f * be.count() / TitaniumCryoVaultBlock.BE.MAX_ITEMS);
            return List.of(
                be.storedItem().getHoverName().copy(),
                Component.literal(be.count() + "/" + TitaniumCryoVaultBlock.BE.MAX_ITEMS + " (" + pct + "%)"));
        }
    }

    private CasingDisplaySources() {}
}

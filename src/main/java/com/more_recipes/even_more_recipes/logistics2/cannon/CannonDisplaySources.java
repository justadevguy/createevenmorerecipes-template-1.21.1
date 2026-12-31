package com.more_recipes.even_more_recipes.logistics2.cannon;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Display Sources of a Package Cannon (shots fired) and a Landing Net (packages caught), with the last address. */
public final class CannonDisplaySources {

    private CannonDisplaySources() {}

    private static List<MutableComponent> lines(DisplayTargetStats stats, MutableComponent count, String last) {
        if (stats.maxRows() < 2 || last.isEmpty())
            return List.of(count);
        return List.of(count, Component.translatable("createevenmorerecipes.package_cannon.last", PackageCannons.shown(last)));
    }

    public static class Fired extends DisplaySource {
        @Override
        public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
            if (!(context.getSourceBlockEntity() instanceof PackageCannonBlockEntity cannon))
                return EMPTY;
            return lines(stats, Component.translatable("createevenmorerecipes.package_cannon.fired", cannon.fired()), cannon.lastAddress());
        }

        @Override
        public int getPassiveRefreshTicks() {
            return 20;
        }
    }

    public static class Caught extends DisplaySource {
        @Override
        public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
            if (!(context.getSourceBlockEntity() instanceof LandingNetBlockEntity net))
                return EMPTY;
            return lines(stats, Component.translatable("createevenmorerecipes.package_cannon.caught", net.caught()), net.lastAddress());
        }

        @Override
        public int getPassiveRefreshTicks() {
            return 20;
        }
    }
}

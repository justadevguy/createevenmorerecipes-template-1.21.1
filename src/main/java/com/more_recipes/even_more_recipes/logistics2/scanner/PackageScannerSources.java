package com.more_recipes.even_more_recipes.logistics2.scanner;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.NumericSingleLineDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** The two Display Link sources of the Package Scanner. */
public final class PackageScannerSources {

    /** The address of the last matching package. */
    public static class LastAddress extends SingleLineDisplaySource {

        @Override
        protected MutableComponent provideLine(DisplayLinkContext context, DisplayTargetStats stats) {
            if (!(context.getSourceBlockEntity() instanceof PackageScannerBlockEntity scanner) || scanner.lastAddress().isBlank())
                return Component.literal("-");
            return Component.literal(scanner.lastAddress());
        }

        @Override
        protected boolean allowsLabeling(DisplayLinkContext context) {
            return true;
        }

        @Override
        public int getPassiveRefreshTicks() {
            return 10;
        }
    }

    /** How many matching packages have passed. */
    public static class Count extends NumericSingleLineDisplaySource {

        @Override
        protected MutableComponent provideLine(DisplayLinkContext context, DisplayTargetStats stats) {
            if (!(context.getSourceBlockEntity() instanceof PackageScannerBlockEntity scanner))
                return ZERO.copy();
            return Component.literal(String.valueOf(scanner.count()));
        }

        @Override
        protected boolean allowsLabeling(DisplayLinkContext context) {
            return true;
        }

        @Override
        public int getPassiveRefreshTicks() {
            return 10;
        }
    }

    private PackageScannerSources() {}
}

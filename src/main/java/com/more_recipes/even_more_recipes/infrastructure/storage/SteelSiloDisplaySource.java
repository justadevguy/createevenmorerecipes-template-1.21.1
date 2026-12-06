package com.more_recipes.even_more_recipes.infrastructure.storage;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** What a Display Link on a Steel Silo shows: filled slots out of all slots and the percentage, or either alone. */
public class SteelSiloDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.steel_silo.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof SteelSiloBlockEntity part))
            return EMPTY;
        SteelSiloBlockEntity silo = part.getControllerBE();
        if (silo == null)
            return EMPTY;
        int mode = context.sourceConfig().getInt("Mode");
        return switch (mode) {
            case 1 -> List.of(Component.translatable(KEY + "percent", silo.percentFull()));
            case 2 -> List.of(Component.translatable(KEY + "slots", silo.usedSlots(), silo.totalSlots()));
            default -> List.of(Component.translatable(KEY + "both", silo.usedSlots(), silo.totalSlots(), silo.percentFull()));
        };
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        if (isFirstLine)
            return;
        builder.addSelectionScrollInput(0, 120, (si, label) -> si
            .forOptions(List.of(Component.translatable(KEY + "mode.both"), Component.translatable(KEY + "mode.percent"),
                Component.translatable(KEY + "mode.slots")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}

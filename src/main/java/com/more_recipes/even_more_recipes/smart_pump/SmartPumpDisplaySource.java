package com.more_recipes.even_more_recipes.smart_pump;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** What a Display Link on a Smart Mechanical Pump shows: the fluid filter, the rate in mB/t, the mode or the metered remainder. */
public class SmartPumpDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.smart_pump.display_source.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof SmartPumpBlockEntity pump))
            return EMPTY;
        return switch (context.sourceConfig().getInt("Show")) {
            case 1 -> List.of(pump.isPumping()
                ? Component.translatable("createevenmorerecipes.smart_pump.rate", pump.getDisplayedRate())
                : Component.translatable("createevenmorerecipes.smart_pump.label.stopped"));
            case 2 -> List.of(Component.translatable(pump.getMode().getTranslationKey()));
            case 3 -> List.of(Component.translatable(KEY + "remaining", pump.getMeterRemaining()));
            default -> List.of(SmartPumpBlockEntity.filterName(pump.getFluidFilter()).copy());
        };
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }

    @Override
    protected String getTranslationKey() {
        return KEY.substring(0, KEY.length() - 1);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        if (isFirstLine)
            return;
        builder.addSelectionScrollInput(0, 120, (si, label) -> si
            .forOptions(List.of(Component.translatable(KEY + "show.filter"), Component.translatable(KEY + "show.rate"),
                Component.translatable(KEY + "show.mode"), Component.translatable(KEY + "show.remaining")))
            .titled(Component.translatable(KEY + "show")), "Show");
    }
}

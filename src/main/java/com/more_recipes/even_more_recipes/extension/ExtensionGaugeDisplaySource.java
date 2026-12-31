package com.more_recipes.even_more_recipes.extension;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.util.DisplayModes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * What a Display Link on an Extension Gauge shows. Show: Everything (host, boost and speed against the cap), Boost only
 * ("Boost x2") or Speed only ("Speed x3.5 / x4").
 */
public class ExtensionGaugeDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.extension_gauge.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof ExtensionGaugeBlockEntity gauge))
            return EMPTY;
        int mode = context.sourceConfig().getInt("Mode");
        List<MutableComponent> lines = new ArrayList<>();
        BlockEntity machine = gauge.machine();
        if (machine == null || !gauge.onMachine()) {
            lines.add(Component.translatable(KEY + "idle"));
            return lines;
        }
        if (mode == 0)
            lines.add(Component.translatable(KEY + "host", machine.getBlockState().getBlock().getName()));
        if (mode != 2)
            lines.add(Component.translatable(KEY + "boost", Lubrications.formatFactor(gauge.effect(machine))));
        if (mode != 1)
            lines.add(Component.translatable(KEY + "speed", Lubrications.formatFactor(Math.min(gauge.speed(), gauge.cap())),
                Lubrications.formatFactor(gauge.cap())));
        return lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        DisplayModes.addModeInput(builder, isFirstLine, KEY, "all", "boost", "speed");
    }
}

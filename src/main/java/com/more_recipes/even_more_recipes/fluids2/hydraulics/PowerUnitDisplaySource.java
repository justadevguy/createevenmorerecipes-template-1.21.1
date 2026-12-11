package com.more_recipes.even_more_recipes.fluids2.hydraulics;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** What a Display Link on a Hydraulic Power Unit shows: the network's efficiency, its fluid, its size or its state. */
public class PowerUnitDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.hydraulic_power_unit.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof PowerUnitBlockEntity unit))
            return EMPTY;
        return switch (context.sourceConfig().getInt("Mode")) {
            case 1 -> List.of(Component.translatable(KEY + "fluid", unit.tank().getFluidAmount(), PowerUnitBlockEntity.TANK_CAPACITY));
            case 2 -> List.of(Component.translatable(KEY + "network", unit.networkSize(), unit.networkMax()));
            case 3 -> List.of(Component.translatable(KEY + "state." + unit.state().name().toLowerCase(java.util.Locale.ROOT)));
            default -> List.of(Component.translatable(KEY + "efficiency", unit.tier().baseEfficiency));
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
            .forOptions(List.of(Component.translatable(KEY + "mode.efficiency"), Component.translatable(KEY + "mode.fluid"),
                Component.translatable(KEY + "mode.network"), Component.translatable(KEY + "mode.state")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}

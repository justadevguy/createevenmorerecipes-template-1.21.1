package com.more_recipes.even_more_recipes.fluids.thermal_store;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** What a Display Link on a Thermal Store shows: Everything (stored, status, heat), only the stored Molten Salt, or only the status. */
public class ThermalStoreDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.thermal_store.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof ThermalStoreBlockEntity part))
            return EMPTY;
        ThermalStoreBlockEntity ctrl = part.getControllerBE();
        if (ctrl == null)
            return EMPTY;
        int mode = context.sourceConfig().getInt("Mode");
        List<MutableComponent> lines = new ArrayList<>();
        if (mode != 2)
            lines.add(Component.translatable(KEY + "stored", ctrl.amount(), ctrl.totalCapacity(), ctrl.percent()));
        if (mode != 1) {
            String state = ctrl.isServing() ? "discharging" : ctrl.isCharging() ? "charging" : "idle";
            lines.add(Component.translatable(KEY + "status", Component.translatable("createevenmorerecipes.thermal_store.status." + state)));
        }
        if (mode == 0)
            lines.add(Component.translatable(KEY + "heat", Component.translatable(
                "createevenmorerecipes.crucible.heat." + (ctrl.isServing() ? "superheated" : "none"))));
        return lines;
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
            .forOptions(List.of(Component.translatable(KEY + "mode.all"), Component.translatable(KEY + "mode.stored"),
                Component.translatable(KEY + "mode.status")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}

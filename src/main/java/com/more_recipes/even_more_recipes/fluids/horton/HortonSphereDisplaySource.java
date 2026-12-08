package com.more_recipes.even_more_recipes.fluids.horton;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** What a Display Link on a Horton Sphere shows: the gas amount and the percentage, or either alone. */
public class HortonSphereDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.horton_sphere.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof HortonSphereBlockEntity part))
            return EMPTY;
        HortonSphereBlockEntity ctrl = part.getControllerBE();
        if (ctrl == null)
            return EMPTY;
        return switch (context.sourceConfig().getInt("Mode")) {
            case 1 -> List.of(Component.translatable(KEY + "percent", ctrl.percent()));
            case 2 -> List.of(Component.translatable(KEY + "amount", ctrl.amount(), ctrl.totalCapacity()));
            default -> List.of(Component.translatable(KEY + "both", ctrl.amount(), ctrl.totalCapacity(), ctrl.percent()));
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
                Component.translatable(KEY + "mode.amount")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}

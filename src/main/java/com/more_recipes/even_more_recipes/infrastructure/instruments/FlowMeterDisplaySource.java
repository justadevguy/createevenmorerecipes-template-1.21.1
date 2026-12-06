package com.more_recipes.even_more_recipes.infrastructure.instruments;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** What a Display Link on a Flow Meter shows: the flow in mB/t, in mB/s, or with the fluid. */
public class FlowMeterDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.flow_meter.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof FlowMeterBlockEntity meter))
            return EMPTY;
        int perTick = Math.round(meter.rate());
        return switch (context.sourceConfig().getInt("Mode")) {
            case 1 -> List.of(Component.translatable(KEY + "per_second", perTick * 20));
            case 2 -> List.of(Component.translatable(KEY + "with_fluid", perTick,
                meter.fluid() == net.minecraft.world.level.material.Fluids.EMPTY ? Component.translatable(KEY + "none")
                    : new net.neoforged.neoforge.fluids.FluidStack(meter.fluid(), 1).getHoverName()));
            default -> List.of(Component.translatable(KEY + "per_tick", perTick));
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
            .forOptions(List.of(Component.translatable(KEY + "mode.per_tick"), Component.translatable(KEY + "mode.per_second"),
                Component.translatable(KEY + "mode.with_fluid")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}

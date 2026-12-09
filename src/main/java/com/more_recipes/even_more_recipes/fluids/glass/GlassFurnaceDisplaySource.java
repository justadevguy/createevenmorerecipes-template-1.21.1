package com.more_recipes.even_more_recipes.fluids.glass;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.utility.FluidFormatter;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.fluids.FluidStack;

/** What a Display Link on a Glass Tank Furnace shows: Everything (status, heat, tank), Status only, or the Tank only. */
public class GlassFurnaceDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.glass_tank_furnace.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof GlassTankFurnaceBlockEntity furnace))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        if (mode != 2)
            lines.add(switch (furnace.state()) {
                case RUNNING -> Component.translatable(KEY + "running", furnace.progressPercent());
                case STALLED -> Component.translatable(KEY + "stalled");
                case NEEDS_HEAT -> Component.translatable(KEY + "needs_heat");
                case IDLE -> Component.translatable(KEY + "idle");
            });
        if (mode == 0)
            lines.add(Component.translatable(KEY + "heat", Component.translatable(
                "createevenmorerecipes.autoclave.heat." + furnace.heat().key())));
        if (mode != 1) {
            FluidStack fluid = furnace.tank.getFluid();
            MutableComponent line = Component.translatable(KEY + "tank").append(" ");
            lines.add(fluid.isEmpty() ? line.append(Component.translatable(KEY + "empty"))
                : line.append(fluid.getHoverName()).append(" " + FluidFormatter.asString(fluid.getAmount(), false)));
        }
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
            .forOptions(List.of(Component.translatable(KEY + "mode.all"), Component.translatable(KEY + "mode.status"),
                Component.translatable(KEY + "mode.tank")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}

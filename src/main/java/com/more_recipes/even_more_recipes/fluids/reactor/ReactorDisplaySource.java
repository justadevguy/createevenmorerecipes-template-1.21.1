package com.more_recipes.even_more_recipes.fluids.reactor;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.utility.FluidFormatter;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * What a Display Link on a Chemical Reactor shows. Its Show setting picks one of: Everything (status, heat, catalyst,
 * then the filled tanks), Status (one line) or Fluids (the filled tanks).
 */
public class ReactorDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.chemical_reactor.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof ReactorBlockEntity reactor))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        if (mode != 2)
            lines.add(status(reactor));
        if (mode == 0) {
            lines.add(Component.translatable(KEY + "heat", Component.translatable(
                "createevenmorerecipes.autoclave.heat." + reactor.heat().key())));
            ItemStack catalyst = reactor.catalystInv.getStackInSlot(0);
            lines.add(Component.translatable(KEY + "catalyst").append(" ")
                .append(catalyst.isEmpty() ? Component.translatable(KEY + "empty") : catalyst.getHoverName()));
        }
        if (mode != 1) {
            for (FluidTank tank : reactor.inputs)
                if (!tank.isEmpty())
                    lines.add(tank("input", tank.getFluid()));
            for (FluidTank tank : List.of(reactor.outputA, reactor.outputB))
                if (!tank.isEmpty())
                    lines.add(tank("output", tank.getFluid()));
        }
        return lines;
    }

    private static MutableComponent status(ReactorBlockEntity reactor) {
        return switch (reactor.state()) {
            case RUNNING -> Component.translatable(KEY + "running", reactor.progressPercent());
            case STALLED -> Component.translatable(KEY + "stalled");
            case TOO_SLOW -> Component.translatable(KEY + "too_slow", ReactorBlockEntity.MIN_RPM);
            case NEEDS_HEAT -> Component.translatable(KEY + (reactor.needsUltra() ? "needs_ultra" : "needs_heat"));
            case NEEDS_CATALYST -> Component.translatable(KEY + "needs_catalyst");
            case IDLE -> Component.translatable(KEY + "idle");
        };
    }

    private static MutableComponent tank(String label, FluidStack fluid) {
        return Component.translatable(KEY + label).append(" ").append(fluid.getHoverName())
            .append(" " + FluidFormatter.asString(fluid.getAmount(), false));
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
                Component.translatable(KEY + "mode.fluids")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}

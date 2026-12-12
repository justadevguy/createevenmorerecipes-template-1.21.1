package com.more_recipes.even_more_recipes.industry3.frame;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.utility.FluidFormatter;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.neoforge.fluids.FluidStack;

/** What a Display Link on a framework controller shows: status with progress, the structure size, and the three tanks. */
public class FrameDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.frame_controller.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof FrameControllerBlockEntity controller))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        var s = controller.structure();
        lines.add(switch (controller.state()) {
            case RUNNING -> Component.translatable(KEY + "running", controller.progressPercent());
            case STALLED -> Component.translatable(KEY + "stalled");
            case NEEDS_HEAT -> Component.translatable(KEY + "needs_heat");
            case NEEDS_STRUCTURE -> Component.translatable(KEY + "needs_structure");
            case PAUSED -> Component.translatable(KEY + "paused");
            case IDLE -> Component.translatable(KEY + "idle");
        });
        lines.add(Component.translatable(KEY + "structure", s.bodies(), s.specials(), s.weight()));
        lines.add(tank("input", controller.input.getFluid()));
        lines.add(tank("output", controller.outputA.getFluid()));
        lines.add(tank("output", controller.outputB.getFluid()));
        return lines;
    }

    private static MutableComponent tank(String label, FluidStack fluid) {
        MutableComponent line = Component.translatable(KEY + label).append(" ");
        if (fluid.isEmpty())
            return line.append(Component.translatable(KEY + "empty"));
        return line.append(fluid.getHoverName()).append(" " + FluidFormatter.asString(fluid.getAmount(), false));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}

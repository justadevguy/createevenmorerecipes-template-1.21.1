package com.more_recipes.even_more_recipes.foundry.blast_furnace;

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

/**
 * What a Display Link on a Blast Furnace controller shows. Its Show setting picks one of:
 * <ul>
 * <li>Everything: status, temperature, fuel and the molten tank;</li>
 * <li>Temperature: a single line, "1234 C (Blasting)";</li>
 * <li>Status: a single line, "Smelting 40%", "Too cold: needs 1400 C", "Stalled: output full", "Not formed" or "Idle".</li>
 * </ul>
 */
public class BlastFurnaceDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.blast_furnace.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof BlastFurnaceBlockEntity furnace))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        if (mode != 1)
            lines.add(status(furnace));
        if (mode != 2)
            lines.add(Component.translatable(KEY + "temperature", furnace.temperature(), Component.translatable(furnace.band().langKey())));
        if (mode == 0) {
            lines.add(Component.translatable(KEY + (furnace.isBurning() ? "burning" : "not_burning")));
            FluidStack fluid = furnace.moltenTank.getFluid();
            MutableComponent tank = Component.translatable(KEY + "molten").append(" ");
            lines.add(fluid.isEmpty() ? tank.append(Component.translatable(KEY + "empty"))
                : tank.append(fluid.getHoverName()).append(" " + FluidFormatter.asString(fluid.getAmount(), false)));
        }
        return lines;
    }

    private static MutableComponent status(BlastFurnaceBlockEntity furnace) {
        return switch (furnace.state()) {
            case UNFORMED -> Component.translatable(KEY + "unformed");
            case SMELTING -> Component.translatable(KEY + "smelting", furnace.progressPercent());
            case TOO_COLD -> Component.translatable(KEY + "too_cold", furnace.neededTemperature());
            case STALLED -> Component.translatable(KEY + "stalled");
            case IDLE -> Component.translatable(KEY + "idle");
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
            .forOptions(List.of(Component.translatable(KEY + "mode.all"), Component.translatable(KEY + "mode.status"),
                Component.translatable(KEY + "mode.temperature")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}

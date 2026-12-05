package com.more_recipes.even_more_recipes.industry.exchanger;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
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
 * What a Display Link on a Heat Exchanger shows. Its Show setting picks one of:
 * <ul>
 * <li>Everything: the status, the heat it gives and the fuel with its amount;</li>
 * <li>Status: "Burning", "Ready" or "Empty", then the heat it gives;</li>
 * <li>Tanks: the fuel and its amount only.</li>
 * </ul>
 */
public class HeatExchangerDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.heat_exchanger.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof HeatExchangerBlockEntity exchanger))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        FluidStack fluid = exchanger.fuel().getFluid();
        if (mode != 2) {
            String status = fluid.isEmpty() ? "empty"
                : exchanger.work() == HeatExchangerBlockEntity.Work.MACHINE
                    || exchanger.work() == HeatExchangerBlockEntity.Work.BOILER ? "burning" : "ready";
            lines.add(Component.translatable(KEY + "status." + status));
            HeatLevel heat = HeatExchangerBlock.heatOf(exchanger.getBlockState());
            String key = heat == HeatLevel.SEETHING ? "superheated"
                : HeatExchangerBlock.isLit(exchanger.getBlockState()) ? "heated" : "none";
            lines.add(Component.translatable(KEY + "heat", Component.translatable("createevenmorerecipes.crucible.heat." + key)));
        }
        if (mode != 1) {
            MutableComponent line = Component.translatable(KEY + "fuel").append(" ");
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
                Component.translatable(KEY + "mode.tanks")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}

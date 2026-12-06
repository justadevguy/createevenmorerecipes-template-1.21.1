package com.more_recipes.even_more_recipes.workshop.coke_oven;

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

/**
 * What a Display Link on a Coke Oven controller shows. Its Show setting picks one of:
 * <ul>
 * <li>Everything: status, the item being baked, the Creosote tank, the Plant Oil tank and (when not empty) the gas tank;</li>
 * <li>Status: a single line, "Baking 40%", "Stalled: output full", "Not formed" or "Idle";</li>
 * <li>Tanks: the Creosote and Plant Oil tanks, and the gas tank when not empty.</li>
 * </ul>
 */
public class CokeOvenDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.coke_oven.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof CokeOvenBlockEntity oven))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        if (mode != 2)
            lines.add(status(oven));
        if (mode == 0) {
            ItemStack input = oven.inputInv.getStackInSlot(0);
            MutableComponent line = Component.translatable(KEY + "input").append(" ");
            lines.add(input.isEmpty() ? line.append(Component.translatable(KEY + "empty"))
                : line.append(input.getHoverName()).append(" x" + input.getCount()));
        }
        if (mode != 1) {
            lines.add(tank("creosote", oven.creosoteTank.getFluid()));
            lines.add(tank("oil", oven.oilTank.getFluid()));
            if (!oven.gasTank.isEmpty())
                lines.add(tank("gas", oven.gasTank.getFluid()));
        }
        return lines;
    }

    private static MutableComponent status(CokeOvenBlockEntity oven) {
        return switch (oven.state()) {
            case UNFORMED -> Component.translatable(KEY + "unformed");
            case BAKING -> Component.translatable(KEY + "baking", oven.progressPercent());
            case STALLED -> Component.translatable(KEY + "stalled");
            case IDLE -> Component.translatable(KEY + "idle");
        };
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

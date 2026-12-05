package com.more_recipes.even_more_recipes.workshop.fisher;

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

/**
 * What a Display Link on a Mechanical Fisher shows. Its Show setting picks one of:
 * <ul>
 * <li>Everything: status, catches since placed, the last catch, the bait left and the Molten Blaze tank;</li>
 * <li>Status: a single line ("Fishing 40%", "Output full", "Bad area", "Needs Molten Blaze", "Not turning");</li>
 * <li>Catches: the catch count and the last catch.</li>
 * </ul>
 */
public class FisherDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.fisher.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof FisherBlockEntity fisher))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        if (mode != 2)
            lines.add(status(fisher));
        if (mode != 1) {
            lines.add(Component.translatable(KEY + "catches", fisher.catches()));
            ItemStack last = fisher.lastCatch();
            MutableComponent line = Component.translatable(KEY + "last").append(" ");
            lines.add(last.isEmpty() ? line.append(Component.translatable(KEY + "none"))
                : line.append(last.getHoverName()).append(" x" + last.getCount()));
        }
        if (mode == 0) {
            ItemStack bait = fisher.baitInv.getStackInSlot(0);
            MutableComponent line = Component.translatable(KEY + "bait").append(" ");
            lines.add(bait.isEmpty() ? line.append(Component.translatable(KEY + "none"))
                : line.append(bait.getHoverName()).append(" x" + bait.getCount()));
            MutableComponent blaze = Component.translatable(KEY + "blaze").append(" ");
            lines.add(fisher.tank.isEmpty() ? blaze.append(Component.translatable(KEY + "none"))
                : blaze.append(FluidFormatter.asString(fisher.tank.getFluidAmount(), false)));
        }
        return lines;
    }

    private static MutableComponent status(FisherBlockEntity fisher) {
        return switch (fisher.status(fisher.currentArea())) {
            case NO_POWER -> Component.translatable(KEY + "no_power");
            case BAD_AREA -> Component.translatable(KEY + "bad_area");
            case NEEDS_BLAZE -> Component.translatable(KEY + "needs_blaze");
            case FULL -> Component.translatable(KEY + "full");
            case FISHING -> Component.translatable(KEY + "fishing", fisher.progressPercent());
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
                Component.translatable(KEY + "mode.catches")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}

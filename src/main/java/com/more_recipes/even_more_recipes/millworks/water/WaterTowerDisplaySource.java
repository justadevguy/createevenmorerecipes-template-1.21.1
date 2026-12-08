package com.more_recipes.even_more_recipes.millworks.water;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** What a Display Link on a Water Tower shows: the water in mB out of the capacity, the percentage, or both. */
public class WaterTowerDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.water_tower.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof WaterTowerBlockEntity part))
            return EMPTY;
        WaterTowerBlockEntity tower = part.getControllerBE();
        if (tower == null)
            return EMPTY;
        int mode = context.sourceConfig().getInt("Mode");
        return switch (mode) {
            case 1 -> List.of(Component.translatable(KEY + "percent", tower.percentFull()));
            case 2 -> List.of(Component.translatable(KEY + "amount", tower.amount(), tower.capacity()));
            default -> List.of(Component.translatable(KEY + "both", tower.amount(), tower.capacity(), tower.percentFull()));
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

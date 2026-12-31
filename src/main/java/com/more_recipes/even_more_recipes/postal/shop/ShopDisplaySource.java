package com.more_recipes.even_more_recipes.postal.shop;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.util.DisplayModes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * What a Display Link on a Shop Counter, Vending Machine or Price Board shows. Show: everything (the goods, the price and the
 * sales left), the trade only, or the stock only.
 */
public class ShopDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.shop.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        BlockEntity source = context.getSourceBlockEntity();
        ShopBlockEntity shop = source instanceof ShopBlockEntity s ? s : source instanceof PriceBoardBlockEntity board ? board.shop() : null;
        if (shop == null)
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        if (!shop.hasTrade()) {
            lines.add(Component.translatable(KEY + "none"));
            return lines;
        }
        if (mode != 2) {
            lines.add(Component.translatable(KEY + "sells").append(" ").append(ReceiptItem.describe(shop.goods())));
            lines.add(Component.translatable(KEY + "price").append(" ").append(ReceiptItem.describe(shop.price())));
        }
        if (mode != 1)
            lines.add(Component.translatable(KEY + "left", shop.salesLeft()));
        return lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        DisplayModes.addModeInput(builder, isFirstLine, KEY, "all", "trade", "stock");
    }
}

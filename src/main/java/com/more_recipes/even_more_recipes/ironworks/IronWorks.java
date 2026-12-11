package com.more_recipes.even_more_recipes.ironworks;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.ironworks.cupola.Cupolas;
import com.more_recipes.even_more_recipes.ironworks.ladle.Ladles;
import com.more_recipes.even_more_recipes.ironworks.mold.MoldRows;
import com.more_recipes.even_more_recipes.ironworks.rolling.RollingMills;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Aggregator for the Iron Works update (Cast Iron expansion).
 */
public final class IronWorks {

    private IronWorks() {}

    public static void init() {
        Cupolas.init();
        Ladles.init();
        MoldRows.init();
        RollingMills.init();
    }

    public static void register(IEventBus modEventBus) {
        Cupolas.register(modEventBus);
        Ladles.register(modEventBus);
        MoldRows.register(modEventBus);
        RollingMills.register(modEventBus);
    }

    public static void commonSetup() {
        Cupolas.commonSetup();
        Ladles.commonSetup();
        MoldRows.commonSetup();
        RollingMills.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Cupolas.registerCapabilities(event);
        Ladles.registerCapabilities(event);
        MoldRows.registerCapabilities(event);
        RollingMills.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(Cupolas.tabItems());
        items.addAll(Ladles.tabItems());
        items.addAll(MoldRows.tabItems());
        items.addAll(RollingMills.tabItems());
        return items;
    }
}

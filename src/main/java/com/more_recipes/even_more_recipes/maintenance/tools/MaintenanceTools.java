package com.more_recipes.even_more_recipes.maintenance.tools;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Maintenance B8a: the Maintenance Kit and Maintenance Tablet. One line per hook in {@code Maintenance}. */
public final class MaintenanceTools {

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<KitMenu>> KIT_MENU =
        MENUS.register("maintenance_kit", () -> IMenuTypeExtension.create(KitMenu::client));

    public static final DeferredItem<MaintenanceKitItem> MAINTENANCE_KIT = CreateEvenMoreRecipes.ITEMS.registerItem(
        "maintenance_kit", MaintenanceKitItem::new,
        new Item.Properties().stacksTo(1).component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
    public static final DeferredItem<MaintenanceTabletItem> MAINTENANCE_TABLET = CreateEvenMoreRecipes.ITEMS.registerItem(
        "maintenance_tablet", MaintenanceTabletItem::new, new Item.Properties().stacksTo(1));

    private MaintenanceTools() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
        modEventBus.addListener(TabletScan::register);
    }

    public static List<ItemStack> tabItems() {
        return List.of(MAINTENANCE_KIT.toStack(), MAINTENANCE_TABLET.toStack());
    }
}

package com.more_recipes.even_more_recipes.travel.wear;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.more_recipes.even_more_recipes.homestead.traversal.GrapplingHookItem;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredItem;

/** Fast Travel wearables: skates, rail grinders, magnet boots and the higher Grappling Hook tiers. */
public final class Wearables {

    public static final DeferredItem<SkatesItem> ROLLER_SKATES = ITEMS.registerItem("roller_skates",
        p -> new SkatesItem(SkatesItem.Tier.ROLLER, p), new Item.Properties().durability(240));
    public static final DeferredItem<SkatesItem> STEEL_SKATES = ITEMS.registerItem("steel_skates",
        p -> new SkatesItem(SkatesItem.Tier.STEEL, p), new Item.Properties().durability(420));
    public static final DeferredItem<ArmorItem> RAIL_GRINDERS = ITEMS.registerItem("rail_grinders",
        p -> new ArmorItem(ArmorMaterials.IRON, ArmorItem.Type.BOOTS, p), new Item.Properties().durability(420));
    public static final DeferredItem<ArmorItem> MAGNET_BOOTS = ITEMS.registerItem("magnet_boots",
        p -> new ArmorItem(ArmorMaterials.IRON, ArmorItem.Type.BOOTS, p), new Item.Properties().durability(420));
    public static final DeferredItem<GrapplingHookItem> STEEL_GRAPPLE = ITEMS.registerItem("steel_grappling_hook",
        p -> new GrapplingHookItem(p, GrapplingHookItem.Tier.STEEL), new Item.Properties().durability(384));
    public static final DeferredItem<GrapplingHookItem> TITANIUM_GRAPPLE = ITEMS.registerItem("titanium_grappling_hook",
        p -> new GrapplingHookItem(p, GrapplingHookItem.Tier.TITANIUM), new Item.Properties().durability(768));

    private Wearables() {}

    /** Loading the class adds the items to our register. */
    public static void init() {
        NeoForge.EVENT_BUS.addListener(WearableTicks::before);
        NeoForge.EVENT_BUS.addListener(WearableTicks::after);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(ROLLER_SKATES, STEEL_SKATES, RAIL_GRINDERS, MAGNET_BOOTS, STEEL_GRAPPLE, TITANIUM_GRAPPLE);
    }
}

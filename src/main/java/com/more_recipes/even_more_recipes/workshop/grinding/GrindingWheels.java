package com.more_recipes.even_more_recipes.workshop.grinding;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.HammerHeads;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Grinding Wheel (Brass tier): an item that turns a Trip Hammer into a grindstone ({@link GrindingHead}). Loading
 * this class (from {@code Workshop.init()}) registers the item and the head, so the head exists before any hammer's
 * NBT is read.
 */
public final class GrindingWheels {

    public static final DeferredItem<GrindingWheelItem> GRINDING_WHEEL = CreateEvenMoreRecipes.ITEMS.register(
        "grinding_wheel", () -> new GrindingWheelItem(new Item.Properties().stacksTo(16)));

    /** The head a hammer carries once a wheel is fitted. */
    public static final GrindingHead HEAD = (GrindingHead) HammerHeads.register(new GrindingHead());

    private GrindingWheels() {}

    /** Called from {@code Workshop.init()}: loading the class registers everything above. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(GRINDING_WHEEL.toStack());
    }
}

package com.more_recipes.even_more_recipes.redstone;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.redstone.recipe.AmalgamatingRecipe;
import com.more_recipes.even_more_recipes.redstone.recipe.ChargeInfusingRecipe;
import com.more_recipes.even_more_recipes.redstone.recipe.QuicksilverRefiningRecipe;
import com.more_recipes.even_more_recipes.redstone.recipe.RetortingRecipe;
import com.more_recipes.even_more_recipes.redstone.recipe.StabilizingRecipe;
import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Redstone Synthesis update's foundation (R0a): items, fluids and recipe types shared by every later stage.
 * Ids are fixed by {@code guide/systems/redstone.md}. Fluids are bucketless slurries drawn by
 * {@code RedstoneSynthesisClient}; recipe types ride on the Workshop's registers ({@link WorkshopRecipeType}).
 */
public final class RedstoneSynthesis {

    // ---- Items --------------------------------------------------------------------------------------------------

    public static final DeferredItem<Item> RED_ROCK_GRIT = item("red_rock_grit");
    public static final DeferredItem<Item> CINNABAR_FLAKES = item("cinnabar_flakes");
    public static final DeferredItem<Item> VERMILION_POWDER = item("vermilion_powder");
    public static final DeferredItem<Item> WASHED_VERMILION = item("washed_vermilion");
    public static final DeferredItem<Item> VERMILION_CAKE = item("vermilion_cake");
    public static final DeferredItem<Item> FINE_VERMILION = item("fine_vermilion");
    public static final DeferredItem<Item> CINNABAR_CONCENTRATE = item("cinnabar_concentrate");
    public static final DeferredItem<Item> PURIFIED_CINNABAR = item("purified_cinnabar");
    public static final DeferredItem<Item> SULFUR = item("sulfur");
    public static final DeferredItem<Item> RED_SILT = item("red_silt");
    public static final DeferredItem<Item> RED_SILT_BRICK = item("red_silt_brick");
    public static final DeferredItem<Item> SIGNAL_AMALGAM = item("signal_amalgam");
    public static final DeferredItem<Item> REDSTONE_SEED_CRYSTAL = item("redstone_seed_crystal");
    public static final DeferredItem<Item> RAW_REDSTONE_CRYSTAL = item("raw_redstone_crystal");
    public static final DeferredItem<Item> FACETED_REDSTONE_LATTICE = item("faceted_redstone_lattice");
    public static final DeferredItem<Item> CHARGED_REDSTONE_LATTICE = foil("charged_redstone_lattice");
    public static final DeferredItem<Item> SUPERCHARGED_REDSTONE_LATTICE = foil("supercharged_redstone_lattice");
    public static final DeferredItem<Item> STABILIZED_REDSTONE_LATTICE = foil("stabilized_redstone_lattice");
    public static final DeferredItem<Item> REDSTONE_LATTICE_SHARD = item("redstone_lattice_shard");

    // ---- Fluids -------------------------------------------------------------------------------------------------

    public static final OreProcessing.Slurry CINNABAR_SLURRY = OreProcessing.slurry("cinnabar_slurry", 0xFFB8323A, true);
    public static final OreProcessing.Slurry QUICKSILVER = OreProcessing.slurry("quicksilver", 0xFFC9CCD1, false);
    public static final OreProcessing.Slurry REFINED_QUICKSILVER = OreProcessing.slurry("refined_quicksilver", 0xFFEDEFF3, false);
    public static final OreProcessing.Slurry SPENT_QUICKSILVER = OreProcessing.slurry("spent_quicksilver", 0xFF7D7A80, false);
    public static final OreProcessing.Slurry MOLTEN_AMALGAM = OreProcessing.molten("molten_amalgam", 0xFFD4504A);
    public static final OreProcessing.Slurry CHARGE_DISTILLATE = OreProcessing.slurry("charge_distillate", 0xFFFF3B3B, false);
    public static final OreProcessing.Slurry RED_VAPOR = OreProcessing.slurry("red_vapor", 0xFFE07070, false);

    /** Red Vapor burns like Fuel Gas in a Blaze Burner: {@value #RED_VAPOR_BURNER_AMOUNT} mB for this many ticks. */
    public static final int RED_VAPOR_BURNER_AMOUNT = 100;
    public static final int RED_VAPOR_BURNER_TICKS = 800;

    // ---- Recipe types (public accessors for later machine stages) -----------------------------------------------

    /** {@code createevenmorerecipes:retorting}: items + {@code min_temperature} in, items and a fluid out. */
    public static final WorkshopRecipeType RETORTING = WorkshopRecipeType.create("retorting", RetortingRecipe.Serializer::new);
    /** {@code createevenmorerecipes:quicksilver_refining}: one fluid in, one fluid out, heated. */
    public static final WorkshopRecipeType QUICKSILVER_REFINING =
        WorkshopRecipeType.create("quicksilver_refining", QuicksilverRefiningRecipe::new);
    /** {@code createevenmorerecipes:amalgamating}: items + one fluid in, items out. */
    public static final WorkshopRecipeType AMALGAMATING = WorkshopRecipeType.create("amalgamating", AmalgamatingRecipe::new);
    /** {@code createevenmorerecipes:charge_infusing}: one item in, one item out, {@code min_speed}. */
    public static final WorkshopRecipeType CHARGE_INFUSING =
        WorkshopRecipeType.create("charge_infusing", ChargeInfusingRecipe.Serializer::new);
    /** {@code createevenmorerecipes:stabilizing}: one item + 1 to 2 fluids in, one item and a fluid out. */
    public static final WorkshopRecipeType STABILIZING = WorkshopRecipeType.create("stabilizing", StabilizingRecipe::new);

    private RedstoneSynthesis() {}

    private static DeferredItem<Item> item(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id);
    }

    private static DeferredItem<Item> foil(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id, FoilItem::new, new Item.Properties());
    }

    /** Called from the mod constructor: loading the class registers the items, fluids and recipe types. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        BurnerFluidFuel.register(RED_VAPOR.source(), RED_VAPOR_BURNER_AMOUNT, RED_VAPOR_BURNER_TICKS);
    }

    /** The fluids, for the client's tinted rendering (the molten one is drawn by OreProcessingClient already). */
    public static List<OreProcessing.Slurry> slurries() {
        return List.of(CINNABAR_SLURRY, QUICKSILVER, REFINED_QUICKSILVER, SPENT_QUICKSILVER, CHARGE_DISTILLATE, RED_VAPOR);
    }

    /** Creative tab entries, in ladder order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<Item> item : List.of(RED_ROCK_GRIT, CINNABAR_FLAKES, VERMILION_POWDER, WASHED_VERMILION,
            VERMILION_CAKE, FINE_VERMILION, CINNABAR_CONCENTRATE, PURIFIED_CINNABAR, SULFUR, RED_SILT, RED_SILT_BRICK,
            SIGNAL_AMALGAM, REDSTONE_SEED_CRYSTAL, RAW_REDSTONE_CRYSTAL, FACETED_REDSTONE_LATTICE,
            CHARGED_REDSTONE_LATTICE, SUPERCHARGED_REDSTONE_LATTICE, STABILIZED_REDSTONE_LATTICE, REDSTONE_LATTICE_SHARD))
            items.add(item.toStack());
        return items;
    }
}

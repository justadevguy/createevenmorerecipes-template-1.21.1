package com.more_recipes.even_more_recipes.culinary.kitchen;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.culinary.chocolate.Chocolate;
import com.more_recipes.even_more_recipes.culinary.bakery.Bakery;
import com.more_recipes.even_more_recipes.culinary.bakery.BakeryChocolatier;
import com.more_recipes.even_more_recipes.culinary.bakery.BakeryPastry;
import com.more_recipes.even_more_recipes.culinary.candy.Candy;
import com.more_recipes.even_more_recipes.culinary.drinks.Drinks;
import com.more_recipes.even_more_recipes.culinary.frozen.Frozen;
import com.more_recipes.even_more_recipes.culinary.larder.Larder;
import com.more_recipes.even_more_recipes.culinary.mithai.Mithai;
import com.more_recipes.even_more_recipes.culinary2.industrial.Industrial;
import com.more_recipes.even_more_recipes.culinary2.meat.Meat;
import com.more_recipes.even_more_recipes.culinary2.pressing.Pressing;
import com.more_recipes.even_more_recipes.culinary.custard.Custard;
import com.more_recipes.even_more_recipes.culinary.worldsweets.WorldSweets;
import com.more_recipes.even_more_recipes.culinary2.world.World;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.MapColor;

/**
 * The kitchen machines of Culinary chats 2, 3 and 4, the Bakery's Decorating Station, Pastry Sheeter, Glazing Rack and Sourdough Crock and Culinary II's pressing and meat machines: id, stress per RPM, layout, recipe type, map colour and whether the
 * recipes need heat (read from the block at the back or above, as the Pressure Cooker does). Mirrored by
 * {@code STATIONS} in {@code tools/culinary/culinary_table.py}; {@code check_food.py} compares the ids and layouts.
 */
public enum Station {
    PROOFING_CABINET("proofing_cabinet", false, 2, MachineLayout.items(2, 4), () -> Kitchen.PROOFING, MapColor.WOOD),
    BRICK_OVEN("brick_oven", true, 4, MachineLayout.items(3, 4), () -> Kitchen.BAKING, MapColor.TERRACOTTA_RED),
    DEEP_FRYER("deep_fryer", true, 4, MachineLayout.items(3, 4).withInputTank(2000), () -> Kitchen.FRYING, MapColor.COLOR_GRAY),
    NOODLE_PRESS("noodle_press", false, 4, MachineLayout.items(2, 4), () -> Kitchen.NOODLE_PRESSING, MapColor.STONE),
    PLATING_STATION("plating_station", false, 2, MachineLayout.items(5, 2), () -> Kitchen.PLATING, MapColor.GOLD),
    // chat 3, the larder (sweets, dairy, preserves); the Ice Cream Churn needs a Cold Plate instead of heat
    CONFECTIONERY_KETTLE("confectionery_kettle", true, 4, MachineLayout.items(3, 3), () -> Larder.CONFECTIONERY, MapColor.COLOR_ORANGE),
    ICE_CREAM_CHURN("ice_cream_churn", false, 4, MachineLayout.items(3, 3).withInputTank(2000), () -> Larder.ICE_CREAM_CHURNING, MapColor.SNOW),
    CHEESE_CAVE("cheese_cave", false, 1, MachineLayout.items(3, 3), () -> Larder.CHEESE_AGING, MapColor.DEEPSLATE),
    PICKLING_CROCK("pickling_crock", false, 2, MachineLayout.items(3, 3).withInputTank(2000), () -> Larder.PICKLING, MapColor.TERRACOTTA_ORANGE),
    CANNING_LINE("canning_line", true, 6, MachineLayout.items(3, 3), () -> Larder.CANNING, MapColor.METAL),
    // Gulab jamun: the Syrup Vat soaks in syrup from its tank, heated like the Brick Oven
    SYRUP_VAT("syrup_vat", true, 4, MachineLayout.items(3, 3).withInputTank(2000), () -> Mithai.SYRUP_SOAKING, MapColor.COLOR_ORANGE),
    // Dessert Expansion chat 1, bean to bar: the Tempering Table pours tempered chocolate, the Moulder takes it from its tank
    COCOA_CONCHE("cocoa_conche", false, 3, MachineLayout.items(2, 3), () -> Chocolate.CONCHING, MapColor.COLOR_BROWN),
    TEMPERING_TABLE("tempering_table", true, 2, MachineLayout.items(3, 0).withInputTank(2000).withOutputTanks(1, 2000), () -> Chocolate.TEMPERING, MapColor.QUARTZ),
    CHOCOLATE_MOULDER("chocolate_moulder", false, 2, MachineLayout.items(2, 3).withInputTank(2000), () -> Chocolate.MOULDING, MapColor.TERRACOTTA_BROWN),
    // chat 4, the drinks; four of them pour a drink into a 2000 mB output tank, the Soda Fountain needs a Cold Plate instead of heat
    TEA_PRESS("tea_press", true, 2, MachineLayout.items(3, 0).withInputTank(2000).withOutputTanks(1, 2000), () -> Drinks.TEA_PRESSING, MapColor.COLOR_GREEN),
    WITHERING_RACK("withering_rack", false, 1, MachineLayout.items(3, 3), () -> Drinks.WITHERING, MapColor.WOOD),
    COFFEE_ROASTER("coffee_roaster", true, 4, MachineLayout.items(3, 3), () -> Drinks.ROASTING, MapColor.COLOR_BROWN),
    ESPRESSO_MACHINE("espresso_machine", true, 4, MachineLayout.items(3, 0).withInputTank(2000).withOutputTanks(1, 2000), () -> Drinks.ESPRESSO, MapColor.GOLD),
    COCKTAIL_SHAKER("cocktail_shaker", false, 2, MachineLayout.items(3, 0).withInputTank(2000).withOutputTanks(1, 2000), () -> Drinks.SHAKING, MapColor.COLOR_LIGHT_GRAY),
    SODA_FOUNTAIN("soda_fountain", false, 2, MachineLayout.items(2, 0).withInputTank(2000).withOutputTanks(1, 2000), () -> Drinks.SODA_DISPENSING, MapColor.COLOR_RED),
    // Bakery chat 1: the Decorating Station takes a frosting (input tank) and up to 4 item entries and makes one cake or topping
    DECORATING_STATION("decorating_station", false, 2, MachineLayout.items(4, 1).withInputTank(2000), () -> Bakery.CAKE_DECORATING, MapColor.COLOR_PINK),
    // Bakery chat 2: three Frontier machines, no heat. The Glazing Rack takes a frosting, the Sourdough Crock Water or Plant Oil
    PASTRY_SHEETER("pastry_sheeter", false, 2, MachineLayout.items(3, 2), () -> BakeryPastry.LAMINATING, MapColor.COLOR_YELLOW),
    GLAZING_RACK("glazing_rack", false, 1, MachineLayout.items(2, 3).withInputTank(2000), () -> BakeryPastry.GLAZING, MapColor.COLOR_LIGHT_BLUE),
    SOURDOUGH_CROCK("sourdough_crock", false, 1, MachineLayout.items(3, 3).withInputTank(2000), () -> BakeryPastry.SOURDOUGH, MapColor.TERRACOTTA_YELLOW),
    // Bakery chat 4: the Cooling Rack (Frontier) and the Chocolate Fountain (Brass), no heat, a frosting in the tank, up to 4 item entries
    COOLING_RACK("cooling_rack", false, 1, MachineLayout.items(4, 3).withInputTank(2000), () -> BakeryChocolatier.COOLING, MapColor.TERRACOTTA_WHITE),
    CHOCOLATE_FOUNTAIN("chocolate_fountain", false, 2, MachineLayout.items(4, 3).withInputTank(2000), () -> BakeryChocolatier.DIPPING, MapColor.COLOR_BROWN),
    // Dessert Expansion chat 2: the Enrober coats one item in tempered chocolate
    ENROBER("enrober", false, 2, MachineLayout.items(2, 3).withInputTank(2000), () -> Chocolate.ENROBING, MapColor.COLOR_BROWN),
    // Dessert Expansion chat 3, the frozen parlour: all but the heated Cone Iron need a Cold Plate
    GELATO_FREEZER("gelato_freezer", false, 4, MachineLayout.items(3, 3).withInputTank(2000), () -> Frozen.GELATO, MapColor.SNOW),
    SOFT_SERVE_MACHINE("soft_serve_machine", false, 3, MachineLayout.items(3, 3).withInputTank(2000), () -> Frozen.SOFT_SERVE, MapColor.COLOR_PINK),
    CONE_IRON("cone_iron", true, 2, MachineLayout.items(2, 3), () -> Frozen.CONE_BAKING, MapColor.COLOR_BROWN),
    ICE_SHAVER("ice_shaver", false, 2, MachineLayout.items(2, 3), () -> Frozen.SHAVING, MapColor.COLOR_LIGHT_BLUE),
    // Dessert Expansion chat 5, the candy works
    COTTON_CANDY_SPINNER("cotton_candy_spinner", true, 2, MachineLayout.items(3, 3), () -> Candy.SPINNING, MapColor.COLOR_PINK),
    TAFFY_PULLER("taffy_puller", false, 3, MachineLayout.items(3, 3), () -> Candy.PULLING, MapColor.COLOR_YELLOW),
    ROCK_CANDY_CRYSTALLIZER("rock_candy_crystallizer", false, 2, MachineLayout.items(3, 3).withInputTank(2000), () -> Candy.CRYSTALLIZING, MapColor.COLOR_LIGHT_BLUE),
    JAWBREAKER_DRUM("jawbreaker_drum", false, 4, MachineLayout.items(3, 3), () -> Candy.COATING, MapColor.COLOR_RED),
    // Dessert Expansion chat 6: the Custard Pot takes Milk
    CUSTARD_POT("custard_pot", true, 2, MachineLayout.items(3, 3).withInputTank(2000), () -> Custard.COOKING, MapColor.COLOR_YELLOW),
    // Dessert Expansion chat 7, world desserts: the Crepe Griddle takes Milk, the Mochi Mortar Water
    WAFFLE_IRON("waffle_iron", true, 2, MachineLayout.items(3, 3), () -> WorldSweets.WAFFLE, MapColor.COLOR_GRAY),
    CREPE_GRIDDLE("crepe_griddle", true, 2, MachineLayout.items(3, 3).withInputTank(2000), () -> WorldSweets.CREPE, MapColor.COLOR_BLACK),
    MOCHI_MORTAR("mochi_mortar", false, 3, MachineLayout.items(3, 3).withInputTank(2000), () -> WorldSweets.MOCHI, MapColor.WOOD),
    // Culinary II chat 2: the Cold Press pours a pressed oil or juice into a 2000 mB output tank, the Culturing Crock takes an optional fluid
    COLD_PRESS("cold_press", false, 3, MachineLayout.items(3, 1).withInputTank(2000).withOutputTanks(1, 2000), () -> Pressing.COLD_PRESSING, MapColor.COLOR_LIGHT_GREEN),
    CULTURING_CROCK("culturing_crock", false, 2, MachineLayout.items(3, 3).withInputTank(2000), () -> Pressing.CULTURING, MapColor.TERRACOTTA_YELLOW),
    // Culinary II chat 3: the meat line. The Butcher's Block takes Water and pours Bone Broth; the heated ones (smoker, wok, pot, griddle) read heat like the Brick Oven
    BUTCHERS_BLOCK("butchers_block", false, 3, MachineLayout.items(3, 3).withInputTank(2000).withOutputTanks(1, 2000), () -> Meat.BUTCHERING, MapColor.COLOR_RED),
    SAUSAGE_STUFFER("sausage_stuffer", false, 3, MachineLayout.items(3, 3), () -> Meat.STUFFING, MapColor.COLOR_PINK),
    BBQ_SMOKER("bbq_smoker", true, 4, MachineLayout.items(3, 2), () -> Meat.BBQ_SMOKING, MapColor.COLOR_BROWN),
    WOK_STATION("wok_station", true, 4, MachineLayout.items(3, 2).withInputTank(2000), () -> Meat.STIR_FRYING, MapColor.COLOR_GRAY),
    SOUP_POT("soup_pot", true, 3, MachineLayout.items(3, 1).withInputTank(2000), () -> Meat.SIMMERING, MapColor.COLOR_ORANGE),
    GRIDDLE("griddle", true, 3, MachineLayout.items(3, 2), () -> Meat.GRIDDLING, MapColor.COLOR_BLACK),
    // Culinary II chat 4: world cuisines. The Tandoor Oven and the Steamer are heated; the Steamer takes Water into a 2000 mB tank
    TORTILLA_PRESS("tortilla_press", false, 3, MachineLayout.items(3, 2), () -> World.TORTILLA_PRESSING, MapColor.COLOR_YELLOW),
    TANDOOR_OVEN("tandoor_oven", true, 4, MachineLayout.items(3, 2), () -> World.TANDOOR, MapColor.TERRACOTTA_ORANGE),
    SUSHI_COUNTER("sushi_counter", false, 2, MachineLayout.items(4, 2), () -> World.SUSHI_ROLLING, MapColor.SNOW),
    SANDWICH_STATION("sandwich_station", false, 2, MachineLayout.items(4, 2), () -> World.STACKING, MapColor.SAND),
    STEAMER("steamer", true, 3, MachineLayout.items(3, 2).withInputTank(2000), () -> World.STEAMING, MapColor.QUARTZ),
    // Culinary II chat 6: the Dishwasher takes Water into a 2000 mB tank
    DISHWASHER("dishwasher", false, 3, MachineLayout.items(2, 2).withInputTank(2000), () -> Industrial.DISHWASHING, MapColor.METAL);

    public final String id;
    public final boolean heated;
    /** Stress impact per RPM. */
    public final double stress;
    public final MachineLayout layout;
    public final MapColor colour;
    private final Supplier<WorkshopRecipeType> recipeType;

    Station(String id, boolean heated, double stress, MachineLayout layout, Supplier<WorkshopRecipeType> recipeType, MapColor colour) {
        this.id = id;
        this.heated = heated;
        this.stress = stress;
        this.layout = layout;
        this.recipeType = recipeType;
        this.colour = colour;
    }

    /** Works only beside a Cold Plate ({@code ChilledStationBlockEntity}) and has twins that do too. */
    public boolean chilled() {
        return this == ICE_CREAM_CHURN || this == GELATO_FREEZER || this == SOFT_SERVE_MACHINE || this == ICE_SHAVER;
    }

    public WorkshopRecipeType recipeType() {
        return recipeType.get();
    }

    /**
     * The recipes with more ingredients first (then by id): the machine takes the first recipe that matches, so a recipe
     * that needs {@code dough + sugar} is tried before one that only needs {@code dough}, whatever the load order.
     */
    public static <R extends ProcessingRecipe<?, ?>> List<RecipeHolder<R>> mostSpecificFirst(List<RecipeHolder<R>> recipes) {
        List<RecipeHolder<R>> sorted = new ArrayList<>(recipes);
        sorted.sort(Comparator
            .comparingInt((RecipeHolder<R> holder) -> -(holder.value().getIngredients().size() + holder.value().getFluidIngredients().size()))
            .thenComparing(holder -> holder.id().toString()));
        return sorted;
    }
}

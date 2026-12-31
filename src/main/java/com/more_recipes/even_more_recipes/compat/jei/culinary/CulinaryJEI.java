package com.more_recipes.even_more_recipes.compat.jei.culinary;

import com.more_recipes.even_more_recipes.culinary2.pressing.PressRecipes;
import com.more_recipes.even_more_recipes.culinary2.industrial.Industrial;
import com.more_recipes.even_more_recipes.culinary2.industrial.IndustrialRecipes;
import com.more_recipes.even_more_recipes.culinary2.meat.Meat;
import com.more_recipes.even_more_recipes.culinary2.meat.MeatRecipes;
import com.more_recipes.even_more_recipes.culinary2.pressing.Pressing;
import com.more_recipes.even_more_recipes.culinary2.world.World;
import com.more_recipes.even_more_recipes.culinary2.world.WorldRecipes;
import java.util.List;

import com.more_recipes.even_more_recipes.compat.jei.KitchenCategory;
import com.more_recipes.even_more_recipes.culinary.frozen.ConeBakingRecipe;
import com.more_recipes.even_more_recipes.culinary.frozen.Frozen;
import com.more_recipes.even_more_recipes.culinary.candy.Candy;
import com.more_recipes.even_more_recipes.culinary.custard.Custard;
import com.more_recipes.even_more_recipes.culinary.custard.CustardCookingRecipe;
import com.more_recipes.even_more_recipes.culinary.worldsweets.CrepeGriddlingRecipe;
import com.more_recipes.even_more_recipes.culinary.worldsweets.MochiPoundingRecipe;
import com.more_recipes.even_more_recipes.culinary.worldsweets.WaffleIroningRecipe;
import com.more_recipes.even_more_recipes.culinary.worldsweets.WorldSweets;
import com.more_recipes.even_more_recipes.culinary.candy.CottonSpinningRecipe;
import com.more_recipes.even_more_recipes.culinary.candy.TaffyPullingRecipe;
import com.more_recipes.even_more_recipes.culinary.candy.SugarCrystallizingRecipe;
import com.more_recipes.even_more_recipes.culinary.candy.CandyCoatingRecipe;
import com.more_recipes.even_more_recipes.culinary.frozen.FrozenFoods;
import com.more_recipes.even_more_recipes.culinary.frozen.GelatoRecipe;
import com.more_recipes.even_more_recipes.culinary.frozen.IceShavingRecipe;
import com.more_recipes.even_more_recipes.culinary.frozen.SoftServeRecipe;
import com.more_recipes.even_more_recipes.culinary.bakery.Bakery;
import com.more_recipes.even_more_recipes.culinary.bakery.BakeryCakes;
import com.more_recipes.even_more_recipes.culinary.bakery.BakeryFoods;
import com.more_recipes.even_more_recipes.culinary.bakery.BakeryChocolatier;
import com.more_recipes.even_more_recipes.culinary.bakery.BakeryChocolatierFoods;
import com.more_recipes.even_more_recipes.culinary.bakery.BakeryPastry;
import com.more_recipes.even_more_recipes.culinary.bakery.BakeryPastryFoods;
import com.more_recipes.even_more_recipes.culinary.bakery.BakeryRecipes;
import com.more_recipes.even_more_recipes.culinary.bakery.BakeryShowpieceFoods;
import com.more_recipes.even_more_recipes.culinary.bakery.BakeryShowpieces;
import com.more_recipes.even_more_recipes.culinary.crops.CulinaryCrops;
import com.more_recipes.even_more_recipes.culinary.decor.DiningDecor;
import com.more_recipes.even_more_recipes.culinary.pantry.Pantry;
import com.more_recipes.even_more_recipes.culinary.crops.Perennials;
import com.more_recipes.even_more_recipes.culinary.drinks.DrinkRecipes;
import com.more_recipes.even_more_recipes.culinary.drinks.Drinks;
import com.more_recipes.even_more_recipes.culinary.kitchen.Dishes;
import com.more_recipes.even_more_recipes.culinary.kitchen.Kitchen;
import com.more_recipes.even_more_recipes.culinary.kitchen.KitchenRecipes;
import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.culinary.twins.CulinaryTwins;
import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines9;
import com.more_recipes.even_more_recipes.culinary.larder.Larder;
import com.more_recipes.even_more_recipes.culinary.larder.LarderFoods;
import com.more_recipes.even_more_recipes.culinary.larder.LarderRecipes;
import com.more_recipes.even_more_recipes.culinary.chocolate.Chocolate;
import com.more_recipes.even_more_recipes.culinary.chocolate.ConchingRecipe;
import com.more_recipes.even_more_recipes.culinary.chocolate.EnrobingRecipe;
import com.more_recipes.even_more_recipes.culinary.chocolate.ChocolateTemperingRecipe;
import com.more_recipes.even_more_recipes.culinary.chocolate.MouldingRecipe;
import com.more_recipes.even_more_recipes.culinary.mithai.Mithai;
import com.more_recipes.even_more_recipes.culinary.mithai.MithaiFoods;
import com.more_recipes.even_more_recipes.culinary.mithai.SyrupSoakingRecipe;
import com.more_recipes.even_more_recipes.culinary.spices.Spices;
import com.more_recipes.even_more_recipes.fluids2.drinks.Fluids2Drinks;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI of the Culinary update: info pages ({@code createevenmorerecipes.info.culinary.<id>}) for the crops (one shared page for
 * every seed, one for every edible produce), the Tea Bush, the Grape Trellis, the spices and the Spice Rack. Hooked from
 * {@code FluidExpansionJEI.register}. Chat 2 adds the five kitchen categories (the Pressure Cooker's page: ingredients, an
 * arrow over the machine, results, and the heat bar for the Brick Oven and the Deep Fryer) and the info pages of the machines
 * and dishes. Chat 3 adds the five larder categories (the Ice Cream Churn's shows no bar: its page says it needs a Cold Plate) and info pages.
 * Chat 4 adds the six drink categories (fluid results are drawn as fluid slots) and info pages for the machines, ingredients and the 36 drinks.
 * Later chats add their machines' categories here.
 */
public final class CulinaryJEI {

    private CulinaryJEI() {}

    /** The kitchen stations' categories, from {@code CreateEvenMoreRecipesJEI.registerCategories}. */
    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(KitchenCategory.station(KitchenRecipes.Proofing.class, Kitchen.PROOFING, "proofing",
            Kitchen.PROOFING_CABINET.block(), Kitchen.PROOFING_CABINET::stack, false));
        categories.add(KitchenCategory.station(KitchenRecipes.Baking.class, Kitchen.BAKING, "baking",
            Kitchen.BRICK_OVEN.block(), Kitchen.BRICK_OVEN::stack, true,
            twin(Station.BRICK_OVEN), supertwin(Station.BRICK_OVEN)));
        categories.add(KitchenCategory.station(KitchenRecipes.Frying.class, Kitchen.FRYING, "frying",
            Kitchen.DEEP_FRYER.block(), Kitchen.DEEP_FRYER::stack, true,
            twin(Station.DEEP_FRYER), supertwin(Station.DEEP_FRYER)));
        categories.add(KitchenCategory.station(KitchenRecipes.NoodlePressing.class, Kitchen.NOODLE_PRESSING, "noodle_pressing",
            Kitchen.NOODLE_PRESS.block(), Kitchen.NOODLE_PRESS::stack, false,
            twin(Station.NOODLE_PRESS), supertwin(Station.NOODLE_PRESS)));
        categories.add(KitchenCategory.station(KitchenRecipes.Plating.class, Kitchen.PLATING, "dish_plating",
            Kitchen.PLATING_STATION.block(), Kitchen.PLATING_STATION::stack, false));
        categories.add(KitchenCategory.station(LarderRecipes.Confectionery.class, Larder.CONFECTIONERY, "confectionery",
            Larder.CONFECTIONERY_KETTLE.block(), Larder.CONFECTIONERY_KETTLE::stack, true,
            twin(Station.CONFECTIONERY_KETTLE), supertwin(Station.CONFECTIONERY_KETTLE)));
        categories.add(KitchenCategory.station(LarderRecipes.IceCreamChurning.class, Larder.ICE_CREAM_CHURNING, "ice_cream_churning",
            Larder.ICE_CREAM_CHURN.block(), Larder.ICE_CREAM_CHURN::stack, false,
            twin(Station.ICE_CREAM_CHURN), supertwin(Station.ICE_CREAM_CHURN)));
        categories.add(KitchenCategory.station(LarderRecipes.CheeseAging.class, Larder.CHEESE_AGING, "cheese_aging",
            Larder.CHEESE_CAVE.block(), Larder.CHEESE_CAVE::stack, false));
        categories.add(KitchenCategory.station(LarderRecipes.Pickling.class, Larder.PICKLING, "pickling",
            Larder.PICKLING_CROCK.block(), Larder.PICKLING_CROCK::stack, false));
        categories.add(KitchenCategory.station(LarderRecipes.Canning.class, Larder.CANNING, "canning",
            Larder.CANNING_LINE.block(), Larder.CANNING_LINE::stack, true));
        categories.add(KitchenCategory.station(SyrupSoakingRecipe.class, Mithai.SYRUP_SOAKING, "syrup_soaking",
            Mithai.SYRUP_VAT.block(), Mithai.SYRUP_VAT::stack, true,
            twin(Station.SYRUP_VAT), supertwin(Station.SYRUP_VAT)));
        categories.add(KitchenCategory.station(ConchingRecipe.class, Chocolate.CONCHING, "conching",
            Chocolate.CONCHE.block(), Chocolate.CONCHE::stack, false,
            twin(Station.COCOA_CONCHE), supertwin(Station.COCOA_CONCHE)));
        categories.add(KitchenCategory.station(ChocolateTemperingRecipe.class, Chocolate.TEMPERING, "chocolate_tempering",
            Chocolate.TEMPERING_TABLE.block(), Chocolate.TEMPERING_TABLE::stack, true,
            twin(Station.TEMPERING_TABLE), supertwin(Station.TEMPERING_TABLE)));
        categories.add(KitchenCategory.station(MouldingRecipe.class, Chocolate.MOULDING, "chocolate_moulding",
            Chocolate.MOULDER.block(), Chocolate.MOULDER::stack, false,
            twin(Station.CHOCOLATE_MOULDER), supertwin(Station.CHOCOLATE_MOULDER)));
        categories.add(KitchenCategory.station(EnrobingRecipe.class, Chocolate.ENROBING, "enrobing",
            Chocolate.ENROBER.block(), Chocolate.ENROBER::stack, false,
            twin(Station.ENROBER), supertwin(Station.ENROBER)));
        categories.add(KitchenCategory.station(GelatoRecipe.class, Frozen.GELATO, "gelato_freezing",
            Frozen.GELATO_FREEZER.block(), Frozen.GELATO_FREEZER::stack, false,
            twin(Station.GELATO_FREEZER), supertwin(Station.GELATO_FREEZER)));
        categories.add(KitchenCategory.station(SoftServeRecipe.class, Frozen.SOFT_SERVE, "soft_serve",
            Frozen.SOFT_SERVE_MACHINE.block(), Frozen.SOFT_SERVE_MACHINE::stack, false,
            twin(Station.SOFT_SERVE_MACHINE), supertwin(Station.SOFT_SERVE_MACHINE)));
        categories.add(KitchenCategory.station(ConeBakingRecipe.class, Frozen.CONE_BAKING, "cone_baking",
            Frozen.CONE_IRON.block(), Frozen.CONE_IRON::stack, true,
            twin(Station.CONE_IRON), supertwin(Station.CONE_IRON)));
        categories.add(KitchenCategory.station(IceShavingRecipe.class, Frozen.SHAVING, "ice_shaving",
            Frozen.ICE_SHAVER.block(), Frozen.ICE_SHAVER::stack, false,
            twin(Station.ICE_SHAVER), supertwin(Station.ICE_SHAVER)));
        categories.add(KitchenCategory.station(CottonSpinningRecipe.class, Candy.SPINNING, "cotton_spinning",
            Candy.COTTON_CANDY_SPINNER.block(), Candy.COTTON_CANDY_SPINNER::stack, true,
            twin(Station.COTTON_CANDY_SPINNER), supertwin(Station.COTTON_CANDY_SPINNER)));
        categories.add(KitchenCategory.station(TaffyPullingRecipe.class, Candy.PULLING, "taffy_pulling",
            Candy.TAFFY_PULLER.block(), Candy.TAFFY_PULLER::stack, false,
            twin(Station.TAFFY_PULLER), supertwin(Station.TAFFY_PULLER)));
        categories.add(KitchenCategory.station(SugarCrystallizingRecipe.class, Candy.CRYSTALLIZING, "sugar_crystallizing",
            Candy.ROCK_CANDY_CRYSTALLIZER.block(), Candy.ROCK_CANDY_CRYSTALLIZER::stack, false,
            twin(Station.ROCK_CANDY_CRYSTALLIZER), supertwin(Station.ROCK_CANDY_CRYSTALLIZER)));
        categories.add(KitchenCategory.station(CandyCoatingRecipe.class, Candy.COATING, "candy_coating",
            Candy.JAWBREAKER_DRUM.block(), Candy.JAWBREAKER_DRUM::stack, false,
            twin(Station.JAWBREAKER_DRUM), supertwin(Station.JAWBREAKER_DRUM)));
        categories.add(KitchenCategory.station(CustardCookingRecipe.class, Custard.COOKING, "custard_cooking",
            Custard.CUSTARD_POT.block(), Custard.CUSTARD_POT::stack, true,
            twin(Station.CUSTARD_POT), supertwin(Station.CUSTARD_POT)));
        categories.add(KitchenCategory.station(WaffleIroningRecipe.class, WorldSweets.WAFFLE, "waffle_ironing",
            WorldSweets.WAFFLE_IRON.block(), WorldSweets.WAFFLE_IRON::stack, true,
            twin(Station.WAFFLE_IRON), supertwin(Station.WAFFLE_IRON)));
        categories.add(KitchenCategory.station(CrepeGriddlingRecipe.class, WorldSweets.CREPE, "crepe_griddling",
            WorldSweets.CREPE_GRIDDLE.block(), WorldSweets.CREPE_GRIDDLE::stack, true,
            twin(Station.CREPE_GRIDDLE), supertwin(Station.CREPE_GRIDDLE)));
        categories.add(KitchenCategory.station(MochiPoundingRecipe.class, WorldSweets.MOCHI, "mochi_pounding",
            WorldSweets.MOCHI_MORTAR.block(), WorldSweets.MOCHI_MORTAR::stack, false,
            twin(Station.MOCHI_MORTAR), supertwin(Station.MOCHI_MORTAR)));
        categories.add(KitchenCategory.station(DrinkRecipes.TeaPressing.class, Drinks.TEA_PRESSING, "tea_pressing",
            Drinks.TEA_PRESS.block(), Drinks.TEA_PRESS::stack, true,
            twin(Station.TEA_PRESS), supertwin(Station.TEA_PRESS)));
        categories.add(KitchenCategory.station(DrinkRecipes.Withering.class, Drinks.WITHERING, "withering",
            Drinks.WITHERING_RACK.block(), Drinks.WITHERING_RACK::stack, false));
        categories.add(KitchenCategory.station(DrinkRecipes.Roasting.class, Drinks.ROASTING, "roasting",
            Drinks.COFFEE_ROASTER.block(), Drinks.COFFEE_ROASTER::stack, true,
            twin(Station.COFFEE_ROASTER), supertwin(Station.COFFEE_ROASTER)));
        categories.add(KitchenCategory.station(DrinkRecipes.Espresso.class, Drinks.ESPRESSO, "espresso",
            Drinks.ESPRESSO_MACHINE.block(), Drinks.ESPRESSO_MACHINE::stack, true));
        categories.add(KitchenCategory.station(DrinkRecipes.Shaking.class, Drinks.SHAKING, "shaking",
            Drinks.COCKTAIL_SHAKER.block(), Drinks.COCKTAIL_SHAKER::stack, false));
        categories.add(KitchenCategory.station(DrinkRecipes.SodaDispensing.class, Drinks.SODA_DISPENSING, "soda_dispensing",
            Drinks.SODA_FOUNTAIN.block(), Drinks.SODA_FOUNTAIN::stack, false));
        categories.add(KitchenCategory.station(PressRecipes.ColdPressing.class, Pressing.COLD_PRESSING, "cold_pressing",
            Pressing.COLD_PRESS.block(), Pressing.COLD_PRESS::stack, false,
            twin(Station.COLD_PRESS), supertwin(Station.COLD_PRESS)));
        categories.add(KitchenCategory.station(PressRecipes.Culturing.class, Pressing.CULTURING, "culturing",
            Pressing.CULTURING_CROCK.block(), Pressing.CULTURING_CROCK::stack, false,
            twin(Station.CULTURING_CROCK), supertwin(Station.CULTURING_CROCK)));
        categories.add(KitchenCategory.station(MeatRecipes.Butchering.class, Meat.BUTCHERING, "butchering",
            Meat.BUTCHERS_BLOCK.block(), Meat.BUTCHERS_BLOCK::stack, false,
            twin(Station.BUTCHERS_BLOCK), supertwin(Station.BUTCHERS_BLOCK)));
        categories.add(KitchenCategory.station(MeatRecipes.Stuffing.class, Meat.STUFFING, "stuffing",
            Meat.SAUSAGE_STUFFER.block(), Meat.SAUSAGE_STUFFER::stack, false,
            twin(Station.SAUSAGE_STUFFER), supertwin(Station.SAUSAGE_STUFFER)));
        categories.add(KitchenCategory.station(MeatRecipes.BbqSmoking.class, Meat.BBQ_SMOKING, "bbq_smoking",
            Meat.BBQ_SMOKER.block(), Meat.BBQ_SMOKER::stack, true,
            twin(Station.BBQ_SMOKER), supertwin(Station.BBQ_SMOKER)));
        categories.add(KitchenCategory.station(MeatRecipes.StirFrying.class, Meat.STIR_FRYING, "stir_frying",
            Meat.WOK_STATION.block(), Meat.WOK_STATION::stack, true,
            twin(Station.WOK_STATION), supertwin(Station.WOK_STATION)));
        categories.add(KitchenCategory.station(MeatRecipes.Simmering.class, Meat.SIMMERING, "simmering",
            Meat.SOUP_POT.block(), Meat.SOUP_POT::stack, true,
            twin(Station.SOUP_POT), supertwin(Station.SOUP_POT)));
        categories.add(KitchenCategory.station(MeatRecipes.Griddling.class, Meat.GRIDDLING, "griddling",
            Meat.GRIDDLE.block(), Meat.GRIDDLE::stack, true,
            twin(Station.GRIDDLE), supertwin(Station.GRIDDLE)));
        categories.add(KitchenCategory.station(WorldRecipes.TortillaPressing.class, World.TORTILLA_PRESSING, "tortilla_pressing",
            World.TORTILLA_PRESS.block(), World.TORTILLA_PRESS::stack, false,
            twin(Station.TORTILLA_PRESS), supertwin(Station.TORTILLA_PRESS)));
        categories.add(KitchenCategory.station(WorldRecipes.Tandoor.class, World.TANDOOR, "tandoor",
            World.TANDOOR_OVEN.block(), World.TANDOOR_OVEN::stack, true,
            twin(Station.TANDOOR_OVEN), supertwin(Station.TANDOOR_OVEN)));
        categories.add(KitchenCategory.station(WorldRecipes.SushiRolling.class, World.SUSHI_ROLLING, "sushi_rolling",
            World.SUSHI_COUNTER.block(), World.SUSHI_COUNTER::stack, false,
            twin(Station.SUSHI_COUNTER), supertwin(Station.SUSHI_COUNTER)));
        categories.add(KitchenCategory.station(WorldRecipes.Stacking.class, World.STACKING, "stacking",
            World.SANDWICH_STATION.block(), World.SANDWICH_STATION::stack, false,
            twin(Station.SANDWICH_STATION), supertwin(Station.SANDWICH_STATION)));
        categories.add(KitchenCategory.station(WorldRecipes.Steaming.class, World.STEAMING, "steaming",
            World.STEAMER.block(), World.STEAMER::stack, true,
            twin(Station.STEAMER), supertwin(Station.STEAMER)));
        categories.add(KitchenCategory.station(IndustrialRecipes.Dishwashing.class, Industrial.DISHWASHING, "dishwashing",
            Industrial.DISHWASHER.block(), Industrial.DISHWASHER::stack, false));
        categories.add(KitchenCategory.station(BakeryRecipes.CakeDecorating.class, Bakery.CAKE_DECORATING, "cake_decorating",
            Bakery.DECORATING_STATION.block(), Bakery.DECORATING_STATION::stack, false,
            twin(Station.DECORATING_STATION), supertwin(Station.DECORATING_STATION)));
        categories.add(KitchenCategory.station(BakeryRecipes.Laminating.class, BakeryPastry.LAMINATING, "laminating",
            BakeryPastry.PASTRY_SHEETER.block(), BakeryPastry.PASTRY_SHEETER::stack, false,
            twin(Station.PASTRY_SHEETER), supertwin(Station.PASTRY_SHEETER)));
        categories.add(KitchenCategory.station(BakeryRecipes.Glazing.class, BakeryPastry.GLAZING, "glazing",
            BakeryPastry.GLAZING_RACK.block(), BakeryPastry.GLAZING_RACK::stack, false,
            twin(Station.GLAZING_RACK), supertwin(Station.GLAZING_RACK)));
        categories.add(KitchenCategory.station(BakeryRecipes.Sourdough.class, BakeryPastry.SOURDOUGH, "sourdough",
            BakeryPastry.SOURDOUGH_CROCK.block(), BakeryPastry.SOURDOUGH_CROCK::stack, false,
            twin(Station.SOURDOUGH_CROCK), supertwin(Station.SOURDOUGH_CROCK)));
        categories.add(KitchenCategory.station(BakeryRecipes.Cooling.class, BakeryChocolatier.COOLING, "bakery_cooling",
            BakeryChocolatier.COOLING_RACK.block(), BakeryChocolatier.COOLING_RACK::stack, false,
            twin(Station.COOLING_RACK), supertwin(Station.COOLING_RACK)));
        categories.add(KitchenCategory.station(BakeryRecipes.Dipping.class, BakeryChocolatier.DIPPING, "chocolate_dipping",
            BakeryChocolatier.CHOCOLATE_FOUNTAIN.block(), BakeryChocolatier.CHOCOLATE_FOUNTAIN::stack, false,
            twin(Station.CHOCOLATE_FOUNTAIN), supertwin(Station.CHOCOLATE_FOUNTAIN)));
    }

    private static java.util.function.Supplier<net.minecraft.world.level.block.Block> twin(Station station) {
        return () -> CulinaryTwins.of(station).block().get();
    }

    private static java.util.function.Supplier<net.minecraft.world.level.block.Block> supertwin(Station station) {
        return () -> SupercompressedMachines9.of(station).block().get();
    }

    public static void register(IRecipeRegistration registration) {
        Culinary2JEI.register(registration);
        for (CulinaryCrops.Crop crop : CulinaryCrops.CROPS) {
            if (!crop.selfSeeded())
                info(registration, crop.seed().get().getDefaultInstance(), "seeds");
            else
                info(registration, crop.produce().toStack(), "seeds");
            if (crop.produce().get().components().has(net.minecraft.core.component.DataComponents.FOOD))
                info(registration, crop.produce().toStack(), "food");
        }
        info(registration, Perennials.TEA_CUTTINGS.toStack(), "tea_bush");
        info(registration, Perennials.GRAPE_CUTTINGS.toStack(), "grape_trellis");
        info(registration, Perennials.GRAPES.toStack(), "food");
        info(registration, Spices.SPICE_RACK_ITEM.toStack(), "spice_rack");
        for (ItemStack spice : Spices.tabItems())
            if (!spice.is(Spices.SPICE_RACK_ITEM.get()))
                info(registration, spice, "spices");
        info(registration, Kitchen.PROOFING_CABINET.stack(), "proofing_cabinet");
        info(registration, Kitchen.BRICK_OVEN.stack(), "brick_oven");
        info(registration, Kitchen.DEEP_FRYER.stack(), "deep_fryer");
        info(registration, Kitchen.NOODLE_PRESS.stack(), "noodle_press");
        info(registration, Kitchen.PLATING_STATION.stack(), "plating_station");
        info(registration, Dishes.DINNER_PLATE.toStack(), "dinner_plate");
        for (ItemStack stack : Dishes.tabItems())
            if (!stack.is(Dishes.DINNER_PLATE.get()))
                info(registration, stack, stack.has(net.minecraft.core.component.DataComponents.FOOD) ? "dishes" : "dough");
        info(registration, Larder.CONFECTIONERY_KETTLE.stack(), "confectionery_kettle");
        info(registration, Larder.ICE_CREAM_CHURN.stack(), "ice_cream_churn");
        info(registration, Frozen.GELATO_FREEZER.stack(), "gelato_freezer");
        info(registration, Frozen.SOFT_SERVE_MACHINE.stack(), "soft_serve_machine");
        info(registration, Frozen.CONE_IRON.stack(), "cone_iron");
        info(registration, Frozen.ICE_SHAVER.stack(), "ice_shaver");
        for (ItemStack stack : FrozenFoods.tabItems())
            info(registration, stack, "frozen_treats");
        var parlour = com.more_recipes.even_more_recipes.culinary.parlour.Parlour.tabItems();
        for (ItemStack stack : parlour)
            info(registration, stack, net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath());
        info(registration, com.more_recipes.even_more_recipes.culinary.FoodTable.BANANA.get().getDefaultInstance(), "banana");
        info(registration, Custard.CUSTARD_POT.stack(), "custard_pot");
        info(registration, WorldSweets.WAFFLE_IRON.stack(), "waffle_iron");
        info(registration, WorldSweets.CREPE_GRIDDLE.stack(), "crepe_griddle");
        info(registration, WorldSweets.MOCHI_MORTAR.stack(), "mochi_mortar");
        info(registration, Custard.KITCHEN_TORCH.toStack(), "kitchen_torch");
        for (ItemStack stack : java.util.List.of(Custard.FLAN.toStack(), Custard.CHOCOLATE_PUDDING.toStack(), Custard.PANNA_COTTA.toStack()))
            info(registration, stack, "wobble_desserts");
        info(registration, Candy.COTTON_CANDY_SPINNER.stack(), "cotton_candy_spinner");
        info(registration, Candy.TAFFY_PULLER.stack(), "taffy_puller");
        info(registration, Candy.ROCK_CANDY_CRYSTALLIZER.stack(), "rock_candy_crystallizer");
        info(registration, Candy.JAWBREAKER_DRUM.stack(), "jawbreaker_drum");
        for (ItemStack stack : com.more_recipes.even_more_recipes.culinary.candy.CandyFoods.tabItems())
            info(registration, stack, "candy_sweets");
        info(registration, Candy.GUMMY_WORM_MOULD.toStack(), "gummy_worm_mould");
        info(registration, Candy.JELLY_MOULD.toStack(), "jelly_mould");
        info(registration, Larder.CHEESE_CAVE.stack(), "cheese_cave");
        info(registration, Larder.PICKLING_CROCK.stack(), "pickling_crock");
        info(registration, Larder.CANNING_LINE.stack(), "canning_line");
        for (ItemStack stack : LarderFoods.tabItems())
            info(registration, stack, stack.has(net.minecraft.core.component.DataComponents.FOOD) ? "dishes" : "larder");
        info(registration, Perennials.CARDAMOM_CUTTINGS.toStack(), "cardamom_bush");
        info(registration, Mithai.SYRUP_VAT.stack(), "syrup_vat");
        info(registration, Mithai.BOWL_ITEM.toStack(), "gulab_jamun_bowl");
        for (ItemStack stack : MithaiFoods.tabItems())
            info(registration, stack, "mithai");
        for (var machine : Chocolate.machines())
            info(registration, machine.stack(), net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(machine.block().get()).getPath());
        for (ItemStack stack : Chocolate.tabItems().subList(Chocolate.machines().size(), Chocolate.tabItems().size())) {
            String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            String page = id.endsWith("_praline") || id.startsWith("enrobed_") || id.equals("chocolate_assortment_box")
                    || id.equals("praline_mould") ? "pralines"
                : id.equals("chocolate_surprise_egg") || id.equals("egg_mould") ? "chocolate_surprise_egg"
                : id.equals("chocolate_fondue_pot") ? "chocolate_fondue_pot"
                : id.equals("sculpture_mould") || id.matches("chocolate_(bunny|swan|castle|heart)") ? "chocolate_sculptures"
                : "bean_to_bar";
            info(registration, stack, page);
        }
        info(registration, Drinks.TEA_PRESS.stack(), "tea_press");
        info(registration, Drinks.WITHERING_RACK.stack(), "withering_rack");
        info(registration, Drinks.COFFEE_ROASTER.stack(), "coffee_roaster");
        info(registration, Drinks.ESPRESSO_MACHINE.stack(), "espresso_machine");
        info(registration, Drinks.COCKTAIL_SHAKER.stack(), "cocktail_shaker");
        info(registration, Drinks.SODA_FOUNTAIN.stack(), "soda_fountain");
        info(registration, Drinks.WITHERED_TEA_LEAVES.toStack(), "tea");
        info(registration, Drinks.BLACK_TEA_LEAVES.toStack(), "tea");
        info(registration, Drinks.DRIED_HERBS.toStack(), "tea");
        info(registration, Drinks.MATCHA_POWDER.toStack(), "tea");
        info(registration, Drinks.LIGHT_ROAST_BEANS.toStack(), "coffee");
        info(registration, Drinks.DARK_ROAST_BEANS.toStack(), "coffee");
        info(registration, Drinks.COCOA_NIBS.toStack(), "coffee");
        for (Fluids2Drinks.Drink drink : Drinks.drinks())
            info(registration, Fluids2Drinks.ITEMS.get(drink.item()).toStack(), "drinks");
        info(registration, Bakery.DECORATING_STATION.stack(), "decorating_station");
        for (ItemStack stack : BakeryCakes.tabItems())
            info(registration, stack, "cakes");
        for (ItemStack stack : BakeryFoods.tabItems())
            info(registration, stack, stack.has(net.minecraft.core.component.DataComponents.FOOD) ? "dishes" : "bakery");
        for (var machine : BakeryPastry.machines())
            info(registration, machine.stack(), machine.block().getId().getPath());
        for (ItemStack stack : BakeryPastryFoods.tabItems())
            info(registration, stack, stack.has(net.minecraft.core.component.DataComponents.FOOD) ? "dishes" : "pastry");
        for (var machine : BakeryChocolatier.machines())
            info(registration, machine.stack(), machine.block().getId().getPath());
        info(registration, BakeryChocolatier.GINGERBREAD_HOUSE_ITEM.toStack(), "gingerbread_house");
        info(registration, BakeryChocolatier.PINATA_ITEM.toStack(), "pinata");
        for (ItemStack stack : BakeryChocolatierFoods.tabItems())
            info(registration, stack, "dishes");
        info(registration, BakeryShowpieces.WEDDING_CAKE_ITEM.toStack(), "showpieces");
        info(registration, BakeryShowpieces.BIRTHDAY_CAKE_ITEM.toStack(), "showpieces");
        info(registration, BakeryShowpieces.CAKE_STAND_ITEM.toStack(), "cake_stand");
        info(registration, BakeryShowpieces.CAKE_DOME.toStack(), "cake_stand");
        info(registration, BakeryShowpieces.CUPCAKE_TOWER_ITEM.toStack(), "cupcake_tower");
        for (ItemStack stack : BakeryShowpieceFoods.tabItems())
            info(registration, stack, stack.has(net.minecraft.core.component.DataComponents.FOOD) ? "dishes" : "number_candles");
        info(registration, BakeryShowpieceFoods.WEDDING_CAKE_SLICE.toStack(), "sugar_rush");
        info(registration, BakeryShowpieceFoods.BIRTHDAY_CAKE_SLICE.toStack(), "sugar_rush");
        info(registration, BakeryFoods.VANILLA_CAKE_SLICE.toStack(), "sugar_rush");
        for (Station station : CulinaryTwins.STATIONS) {
            info(registration, CulinaryTwins.of(station).stack(), "twins");
            info(registration, SupercompressedMachines9.of(station).stack(), "twins");
        }
        info(registration, DiningDecor.stack("dining_table"), "dining_decor");
        for (String id : DiningDecor.ids())
            if (!id.equals("dining_table"))
                info(registration, DiningDecor.stack(id), "dining_decor");
        info(registration, Pantry.PANTRY_CABINET_ITEM.toStack(), "pantry_cabinet");
        info(registration, Pantry.FOOD_DISPLAY_CASE_ITEM.toStack(), "food_display_case");
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.culinary." + id));
    }
}

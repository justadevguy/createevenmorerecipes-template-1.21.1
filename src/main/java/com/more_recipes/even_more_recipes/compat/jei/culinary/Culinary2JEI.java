package com.more_recipes.even_more_recipes.compat.jei.culinary;

import com.more_recipes.even_more_recipes.culinary2.industrial.Industrial;
import com.more_recipes.even_more_recipes.culinary2.industrial.IndustrialDecor;
import com.more_recipes.even_more_recipes.culinary2.farm.FarmBushes;
import com.more_recipes.even_more_recipes.culinary2.farm.FarmDecor;
import com.more_recipes.even_more_recipes.culinary2.farm.FarmFoods;
import com.more_recipes.even_more_recipes.culinary2.farm.FarmSpices;
import com.more_recipes.even_more_recipes.culinary2.meat.Meat;
import com.more_recipes.even_more_recipes.culinary2.world.World;
import com.more_recipes.even_more_recipes.culinary2.world.WorldFoods;
import com.more_recipes.even_more_recipes.culinary2.meat.MeatFoods;
import com.more_recipes.even_more_recipes.culinary2.orchard.OrchardDecor;
import com.more_recipes.even_more_recipes.culinary2.orchard.OrchardFoods;
import com.more_recipes.even_more_recipes.culinary2.orchard.OrchardTrees;
import com.more_recipes.even_more_recipes.culinary2.dining.Dining;
import com.more_recipes.even_more_recipes.culinary2.dining.FeastBlock;
import com.more_recipes.even_more_recipes.culinary2.dining.FoodJournal;
import com.more_recipes.even_more_recipes.culinary2.pressing.Pressing;
import com.more_recipes.even_more_recipes.fluids2.drinks.Fluids2Drinks;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI of the Culinary II update: info pages ({@code createevenmorerecipes.info.culinary2.<id>}). The crops are covered by
 * {@link CulinaryJEI}'s loop over {@code CulinaryCrops.CROPS} (the Culinary II crops join that list). Called from {@code CulinaryJEI.register}.
 */
public final class Culinary2JEI {

    private Culinary2JEI() {}

    public static void register(IRecipeRegistration registration) {
        for (FarmBushes.Bush bush : FarmBushes.BUSHES) {
            boolean berry = bush.produce().get().components().has(net.minecraft.core.component.DataComponents.FOOD);
            info(registration, bush.cuttings().toStack(), berry ? "berry_bush" : "herb_bush");
            if (berry)
                registration.addItemStackInfo(bush.produce().toStack(), Component.translatable("createevenmorerecipes.info.culinary.food"));
        }
        info(registration, FarmSpices.LARGE_SPICE_RACK_ITEM.toStack(), "large_spice_rack");
        for (ItemStack stack : FarmSpices.tabItems())
            if (!stack.is(FarmSpices.LARGE_SPICE_RACK_ITEM.get()))
                info(registration, stack, "spices");
        for (ItemStack stack : FarmFoods.tabItems())
            info(registration, stack, "staples");
        for (ItemStack stack : FarmDecor.tabItems())
            info(registration, stack, "farm_decor");
        for (ItemStack stack : OrchardTrees.tabItems())
            info(registration, stack, "fruit_tree");
        for (ItemStack stack : OrchardDecor.tabItems())
            info(registration, stack, "orchard_decor");
        info(registration, Pressing.COLD_PRESS.stack(), "cold_press");
        info(registration, Pressing.CULTURING_CROCK.stack(), "culturing_crock");
        for (Fluids2Drinks.Drink drink : Pressing.drinks())
            info(registration, Fluids2Drinks.ITEMS.get(drink.item()).toStack(), "pressed_fluid");
        for (ItemStack stack : OrchardFoods.tabItems()) {
            if (stack.has(net.minecraft.core.component.DataComponents.FOOD))
                registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.culinary.dishes"));
            else
                info(registration, stack, "culture");
        }
        info(registration, Meat.BUTCHERS_BLOCK.stack(), "butchers_block");
        info(registration, Meat.SAUSAGE_STUFFER.stack(), "sausage_stuffer");
        info(registration, Meat.BBQ_SMOKER.stack(), "bbq_smoker");
        info(registration, Meat.WOK_STATION.stack(), "wok_station");
        info(registration, Meat.SOUP_POT.stack(), "soup_pot");
        info(registration, Meat.GRIDDLE.stack(), "griddle");
        for (ItemStack stack : MeatFoods.tabItems()) {
            if (stack.has(net.minecraft.core.component.DataComponents.FOOD))
                registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.culinary.dishes"));
            else
                info(registration, stack, "meat_cut");
        }
        info(registration, World.TORTILLA_PRESS.stack(), "tortilla_press");
        info(registration, World.TANDOOR_OVEN.stack(), "tandoor_oven");
        info(registration, World.SUSHI_COUNTER.stack(), "sushi_counter");
        info(registration, World.SANDWICH_STATION.stack(), "sandwich_station");
        info(registration, World.STEAMER.stack(), "steamer");
        for (ItemStack stack : WorldFoods.tabItems()) {
            if (stack.has(net.minecraft.core.component.DataComponents.FOOD))
                registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.culinary.dishes"));
            else
                info(registration, stack, "world_ingredient");
        }
        for (ItemStack stack : Dining.tabItems()) {
            String path = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            if (stack.getItem() instanceof net.minecraft.world.item.BlockItem block && block.getBlock() instanceof FeastBlock) info(registration, stack, "feast");
            else if (stack.has(net.minecraft.core.component.DataComponents.FOOD)) info(registration, stack, "feast_serving");
            else info(registration, stack, path);
        }
        info(registration, new ItemStack(FoodJournal.JOURNAL.get()), "balanced_diet");
        // chat 6: the industrial kitchen
        info(registration, Industrial.DISHWASHER.stack(), "dishwasher");
        info(registration, Industrial.DIRTY_PLATE.toStack(), "dirty_plate");
        info(registration, Industrial.REFRIGERATOR_ITEM.toStack(), "refrigerator");
        for (ItemStack stack : IndustrialDecor.tabItems())
            info(registration, stack, "kitchen_decor");
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.culinary2." + id));
    }
}

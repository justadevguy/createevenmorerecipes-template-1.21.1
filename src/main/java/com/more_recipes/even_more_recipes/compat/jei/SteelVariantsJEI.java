package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.steelvariants.Silal;
import com.more_recipes.even_more_recipes.steelvariants.ShotBlastingRecipe;
import com.more_recipes.even_more_recipes.steelvariants.WhiteIron;
import java.util.List;

import com.more_recipes.even_more_recipes.compat.jei.frontier2.GridCategory;
import com.more_recipes.even_more_recipes.steelvariants.AnnealingRecipe;
import com.more_recipes.even_more_recipes.steelvariants.AcidPicklingRecipe;
import com.more_recipes.even_more_recipes.steelvariants.CipWashingRecipe;
import com.more_recipes.even_more_recipes.steelvariants.HygienicMixingRecipe;
import com.more_recipes.even_more_recipes.steelvariants.Electrical;
import com.more_recipes.even_more_recipes.steelvariants.MagneticSeparatingRecipe;
import com.more_recipes.even_more_recipes.steelvariants.PasteurisingRecipe;
import com.more_recipes.even_more_recipes.steelvariants.SteelVariants;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import com.more_recipes.even_more_recipes.steelvariants.WeatheringSteel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI of Steel Variants: the machines' categories and the info pages of the machines, casings and Stainless fluid set. */
final class SteelVariantsJEI {

    private static final String KEY = "createevenmorerecipes.info.steel_variants.";

    private SteelVariantsJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(GridCategory.create(AnnealingRecipe.class, SteelVariants.ANNEALING,
            SteelVariants.ALLOY_ANNEALER.block()::get, "annealing"));
        categories.add(GridCategory.create(PasteurisingRecipe.class, SteelVariants.PASTEURISING,
            SteelVariants.PASTEURISER.block()::get, "pasteurising"));
        categories.add(GridCategory.create(HygienicMixingRecipe.class, SteelVariants.HYGIENIC_MIXING,
            SteelVariants.HYGIENIC_MIXER.block()::get, "hygienic_mixing"));
        categories.add(GridCategory.create(CipWashingRecipe.class, SteelVariants.CIP_WASHING,
            SteelVariants.CIP_WASHER.block()::get, "cip_washing"));
        categories.add(GridCategory.create(AcidPicklingRecipe.class, SteelVariants.ACID_PICKLING,
            SteelVariants.PICKLING_BATH.block()::get, "acid_pickling"));
        categories.add(GridCategory.create(MagneticSeparatingRecipe.class, SteelVariants.MAGNETIC_SEPARATING,
            SteelVariants.MAGNETIC_SEPARATOR.block()::get, "magnetic_separating"));
        categories.add(GridCategory.create(ShotBlastingRecipe.class, WhiteIron.SHOT_BLASTING,
            WhiteIron.SHOT_BLASTER.block()::get, "shot_blasting"));
    }

    static void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(SteelVariants.ALLOY_ANNEALER.stack(), Component.translatable(KEY + "alloy_annealer"));
        registration.addItemStackInfo(SteelVariants.PASTEURISER.stack(), Component.translatable(KEY + "pasteuriser"));
        registration.addItemStackInfo(SteelVariants.HYGIENIC_MIXER.stack(), Component.translatable(KEY + "hygienic_mixer"));
        registration.addItemStackInfo(SteelVariants.CIP_WASHER.stack(), Component.translatable(KEY + "cip_washer"));
        registration.addItemStackInfo(SteelVariants.PICKLING_BATH.stack(), Component.translatable(KEY + "pickling_bath"));
        registration.addItemStackInfo(SteelVariants.MAGNETIC_SEPARATOR.stack(), Component.translatable(KEY + "magnetic_separator"));
        registration.addItemStackInfo(new ItemStack(Electrical.BELT_PULLER.get()), Component.translatable(KEY + "belt_puller"));
        registration.addItemStackInfo(new ItemStack(Electrical.CRANE.get()), Component.translatable(KEY + "crane"));
        registration.addItemStackInfo(new ItemStack(Electrical.BILLET_HEATER.get()), Component.translatable(KEY + "billet_heater"));
        for (var machine : List.of(WhiteIron.BALL_MILL.stack(), WhiteIron.COMPRESSED_BALL_MILL.stack()))
            registration.addItemStackInfo(machine, Component.translatable(KEY + "white_iron_ball_mill"));
        registration.addItemStackInfo(WhiteIron.JAW_CRUSHER.stack(), Component.translatable(KEY + "white_iron_jaw_crusher"));
        registration.addItemStackInfo(WhiteIron.SHOT_BLASTER.stack(), Component.translatable(KEY + "shot_blaster"));
        registration.addItemStackInfo(WhiteIron.BULK_CHUTE_ITEM.toStack(), Component.translatable(KEY + "bulk_chute"));
        registration.addItemStackInfo(SteelVariants.FLUIDS.items().stream().map(i -> new ItemStack(i.get())).toList(),
            Component.translatable(KEY + "stainless_fluids"));
        registration.addItemStackInfo(SteelVariants.SETS.stream().map(s -> new ItemStack(s.casing.get())).toList(),
            Component.translatable(KEY + "casing"));
        registration.addItemStackInfo(WeatheringSteel.tabItems().subList(0, 24), Component.translatable(KEY + "patina"));
        registration.addItemStackInfo(new ItemStack(WeatheringSteel.FREIGHT_BUFFER.get()),
            Component.translatable(KEY + "freight_buffer"));
        silalInfo(registration);
    }

    private static void silalInfo(IRecipeRegistration registration) {
        registration.addItemStackInfo(List.of(new ItemStack(Silal.FORGE_HEARTH.get()),
            new ItemStack(Silal.COMPRESSED_FORGE_HEARTH.get())), Component.translatable(KEY + "forge_hearth"));
        registration.addItemStackInfo(List.of(new ItemStack(Silal.EMBER_OVEN.get()), Silal.HEAT_BRICK.toStack(),
            Silal.GLOWING_BRICK.toStack(), Silal.WHITE_HOT_BRICK.toStack(), new ItemStack(Silal.HEAT_GRATE.get())),
            Component.translatable(KEY + "heat_bricks"));
        registration.addItemStackInfo(new ItemStack(Silal.CONVEYOR.get()), Component.translatable(KEY + "hot_item_conveyor"));
    }

    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        // the categories of this update register their own; the White Iron mills also run Create's
        for (var mill : List.of(WhiteIron.BALL_MILL, WhiteIron.COMPRESSED_BALL_MILL))
            for (String type : List.of("crushing", "milling"))
                registration.getJeiHelpers()
                    .getRecipeType(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("create", type))
                    .ifPresent(jei -> registration.addRecipeCatalysts(jei, mill.block().get()));
    }
}

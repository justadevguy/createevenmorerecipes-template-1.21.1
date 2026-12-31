package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.compat.jei.frontier2.GridCategory;
import com.more_recipes.even_more_recipes.workshop.machine.kit.KitRecipe;
import com.more_recipes.even_more_recipes.workshop.machine.kit.MachineKit;
import com.more_recipes.even_more_recipes.workshop.machine.kit.RowKit;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

/**
 * JEI of every {@link MachineKit} machine: a {@link GridCategory} (title {@code createevenmorerecipes.recipe.<recipe type>})
 * with all tiers as catalysts, one info page for the plain and Compressed machine
 * ({@code createevenmorerecipes.info.machine.<id>}) and the Supercompressed one's own, which its generator writes.
 */
final class MachineKitJEI {

    private static final String INFO = "createevenmorerecipes.info.machine.";
    private static final String SUPER_INFO = "createevenmorerecipes.info.supercompressed.";

    private MachineKitJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        for (MachineKit.Tiers tiers : MachineKit.all()) {
            List<Supplier<? extends Block>> twins = new ArrayList<>(List.of(tiers.compressed().block(), tiers.supercompressed().block()));
            for (RowKit.Rows rows : RowKit.all())
                if (rows.tiers() == tiers)
                    rows.machines().forEach(row -> twins.add(row.master().block()));
            categories.add(GridCategory.create(KitRecipe.class, tiers.recipeType(), tiers.plain().block(), tiers.recipeName(),
                twins.toArray(Supplier[]::new)));
        }
    }

    static void registerRecipes(IRecipeRegistration registration) {
        for (MachineKit.Tiers tiers : MachineKit.all()) {
            registration.addItemStackInfo(tiers.plain().stack(), Component.translatable(INFO + tiers.id()));
            registration.addItemStackInfo(tiers.compressed().stack(), Component.translatable(INFO + tiers.id()));
            registration.addItemStackInfo(tiers.supercompressed().stack(),
                Component.translatable(SUPER_INFO + "supercompressed_" + tiers.id()));
        }
        for (RowKit.Rows rows : RowKit.all())
            for (var row : rows.machines())
                registration.addItemStackInfo(row.master().stack(), Component.translatable(INFO + row.id()));
    }
}

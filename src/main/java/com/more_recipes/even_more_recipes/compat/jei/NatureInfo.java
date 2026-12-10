package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.nature.Nature;
import com.more_recipes.even_more_recipes.nature.NatureMaterials;
import com.more_recipes.even_more_recipes.nature.bed.GrowingBeds;
import com.more_recipes.even_more_recipes.nature.farm.CropMachines;
import com.more_recipes.even_more_recipes.nature.genetics.GeneticsMachines;
import com.more_recipes.even_more_recipes.nature.timber.Sawmills;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI info pages of the Nature update ({@code createevenmorerecipes.info.nature.<id>}). The numbers in the text are copied by
 * hand from {@code guide/systems/nature.md} ("As built"): change them together. One page per machine id covers its
 * Compressed version too.
 */
final class NatureInfo {

    private static final String KEY = "createevenmorerecipes.info.nature.";

    static void register(IRecipeRegistration registration) {
        for (CropMachines.Pair<?> pair : new CropMachines.Pair<?>[] {CropMachines.HARVESTER, CropMachines.PLANTER, CropMachines.TREE_PLANTER,
            CropMachines.CANE_CUTTER, CropMachines.SPREADER, CropMachines.BREEDER, CropMachines.MILKER, CropMachines.SHEARER,
            CropMachines.EGG_COLLECTOR, CropMachines.APIARY, CropMachines.PUMP}) {
            String id = pair.base().block().getId().getPath();
            registration.addItemStackInfo(pair.base().stack(), Component.translatable(KEY + id));
            registration.addItemStackInfo(pair.compressed().stack(), Component.translatable(KEY + id));
        }
        for (var machine : GeneticsMachines.all())
            registration.addItemStackInfo(machine.stack(), Component.translatable(KEY + (machine == GeneticsMachines.SORTER
                || machine == GeneticsMachines.COMPRESSED_SORTER ? "seed_sorter" : "cross_breeder")));
        for (var machine : GrowingBeds.all()) {
            boolean cellar = machine == GrowingBeds.CELLAR || machine == GrowingBeds.COMPRESSED_CELLAR;
            registration.addItemStackInfo(machine.stack(), Component.translatable(KEY + (cellar ? "mushroom_cellar" : "kelp_tank")));
        }
        registration.addItemStackInfo(Sawmills.SAWMILL.stack(), Component.translatable(KEY + "sawmill"));
        registration.addItemStackInfo(Sawmills.COMPRESSED_SAWMILL.stack(), Component.translatable(KEY + "sawmill"));
        for (var fertilizer : Nature.fertilizers())
            registration.addItemStackInfo(fertilizer.toStack(), Component.translatable(KEY + "fertilizers"));
        registration.addItemStackInfo(Nature.LOAM_ITEM.toStack(), Component.translatable(KEY + "loam"));
        registration.addItemStackInfo(new ItemStack(NatureMaterials.ROYAL_JELLY.get()), Component.translatable(KEY + "royal_jelly"));
        registration.addItemStackInfo(new ItemStack(NatureMaterials.WOOD_PULP.get()), Component.translatable(KEY + "wood_pulp"));
    }

    private NatureInfo() {}
}

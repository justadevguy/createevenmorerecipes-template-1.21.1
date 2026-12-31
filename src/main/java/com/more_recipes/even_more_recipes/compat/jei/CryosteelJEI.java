package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.cryosteel.Cryosteel;
import com.more_recipes.even_more_recipes.cryosteel.decor.CryosteelDecor;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgrades;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlates;
import com.more_recipes.even_more_recipes.multiblocks.GrandMultiblocks;
import com.more_recipes.even_more_recipes.utility_alloys.materials.UtilityMetal;
import com.more_recipes.even_more_recipes.utility_alloys.materials.UtilityMetals;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI info pages of Cryosteel (text from {@code tools/cryosteel/gen_cryosteel.py}, numbers copied from its recipes and {@code MultiblockDef.CRYO_FORGE}). */
final class CryosteelJEI {

    static void registerRecipes(IRecipeRegistration registration) {
        UtilityMetals.MetalSet set = UtilityMetals.get(UtilityMetal.CRYOSTEEL);
        registration.addItemStackInfo(List.of(set.ingot().toStack(), set.sheet().toStack(), set.sheetBlockItem().toStack()),
            Component.translatable("createevenmorerecipes.info.cryosteel.cryosteel"));
        registration.addItemStackInfo(List.of(Cryosteel.RIME_DUST.toStack(), Cryosteel.SUPERCOOLED_FROST_QUARTZ.toStack(),
                Cryosteel.CRYO_CORE.toStack()),
            Component.translatable("createevenmorerecipes.info.cryosteel.cryo_core"));
        registration.addItemStackInfo(Cryosteel.BLEND.toStack(), Component.translatable("createevenmorerecipes.info.cryosteel.blend"));
        registration.addItemStackInfo(Cryosteel.CRYO_MECHANISM.toStack(), Component.translatable("createevenmorerecipes.info.cryosteel.cryo_mechanism"));
        registration.addItemStackInfo(List.of(GrandMultiblocks.CONTROLLER_ITEMS.get("cryo_forge").toStack(),
                GrandMultiblocks.WALL_ITEMS.get("cryo_forge_casing").toStack()),
            Component.translatable("createevenmorerecipes.info.cryosteel.cryo_forge"));
        registration.addItemStackInfo(List.of(CreateEvenMoreRecipes.CRYOSTEEL_FLUIDS, CreateEvenMoreRecipes.COMPRESSED_CRYOSTEEL_FLUIDS)
                .stream().flatMap(fluids -> fluids.items().stream()).map(i -> new ItemStack(i.get())).toList(),
            Component.translatable("createevenmorerecipes.info.cryosteel.fluids"));
        registration.addItemStackInfo(Canisters.CRYOSTEEL.toStack(), Component.translatable("createevenmorerecipes.info.cryosteel.canister"));
        registration.addItemStackInfo(ColdPlates.COLD_PLATE_ITEM.toStack(), Component.translatable("createevenmorerecipes.info.cryosteel.absolute_cold"));
        registration.addItemStackInfo(List.of(MachineUpgrades.CRYOSTEEL_BEARING_KIT.toStack(), MachineUpgrades.CRYOSTEEL_GEARSET.toStack(),
                MachineUpgrades.SUPERCONDUCTING_GEARSET.toStack(), MachineUpgrades.CRYO_SPRING_LOADER.toStack()),
            Component.translatable("createevenmorerecipes.info.cryosteel.upgrades"));
        registration.addItemStackInfo(CryosteelDecor.CRYOSTEEL_CASING.toStack(), Component.translatable("createevenmorerecipes.info.cryosteel.casing"));
        registration.addItemStackInfo(List.of(CryosteelDecor.CRYOSTEEL_PLATING.toStack(), CryosteelDecor.CRYOSTEEL_GRATING.toStack(),
                CryosteelDecor.CRYOSTEEL_CATWALK.toStack(), CryosteelDecor.CRYOSTEEL_BARS.toStack(),
                CryosteelDecor.CRYOSTEEL_DOOR_ITEM.toStack(), CryosteelDecor.CRYOSTEEL_LAMP.toStack()),
            Component.translatable("createevenmorerecipes.info.cryosteel.decor"));
        registration.addItemStackInfo(List.of(CryosteelDecor.FROST_GLASS.toStack(), CryosteelDecor.FROST_GLASS_PANE.toStack()),
            Component.translatable("createevenmorerecipes.info.cryosteel.frost_glass"));
    }

    private CryosteelJEI() {}
}

package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.traps.TrapTier;
import com.more_recipes.even_more_recipes.traps.Traps;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * JEI info pages for the Traps & Fortifications update.
 */
public final class TrapsInfo {

    private TrapsInfo() {}

    public static void register(IRecipeRegistration reg) {
        addInfo(reg, Traps.EXECUTIONER_MODULE.get(), "createevenmorerecipes.info.traps.executioner_module");
        addInfo(reg, Traps.IRON_WIRE_CUTTERS.get(), "createevenmorerecipes.info.traps.wire_cutters");
        addInfo(reg, Traps.BRONZE_MINE_DETECTOR.get(), "createevenmorerecipes.info.traps.mine_detector");
        addInfo(reg, Traps.MINE_SWEEPER.get(), "createevenmorerecipes.info.traps.mine_sweeper");
        addInfo(reg, Traps.SPIKES.get(TrapTier.IRON).get(), "createevenmorerecipes.info.traps.spikes");
        addInfo(reg, Traps.SPIKES.get(TrapTier.CRYOSTEEL).get(), "createevenmorerecipes.info.traps.cryosteel");
        addInfo(reg, Traps.LANDMINES.get(TrapTier.IRON).get(), "createevenmorerecipes.info.traps.landmines");
        addInfo(reg, Traps.CHEMICAL_MINES.get(TrapTier.BRONZE).get(), "createevenmorerecipes.info.traps.chemical_landmines");
        addInfo(reg, Traps.BARBED_WIRE.get(TrapTier.IRON).get(), "createevenmorerecipes.info.traps.barbed_wire");
        addInfo(reg, Traps.BEAR_TRAPS.get(TrapTier.IRON).get(), "createevenmorerecipes.info.traps.bear_traps");
        addInfo(reg, Traps.CATAPULT_PADS.get(TrapTier.IRON).get(), "createevenmorerecipes.info.traps.catapult_pad");
        addInfo(reg, Traps.SPINNING_GRINDERS.get(TrapTier.IRON).get(), "createevenmorerecipes.info.traps.spinning_grinder");
        addInfo(reg, Traps.CLAYMORES.get(TrapTier.STEEL).get(), "createevenmorerecipes.info.traps.claymore");
        addInfo(reg, Traps.FLUID_SPRAYERS.get(TrapTier.BRONZE).get(), "createevenmorerecipes.info.traps.fluid_sprayer");
    }

    private static void addInfo(IRecipeRegistration reg, ItemLike item, String key) {
        reg.addIngredientInfo(new ItemStack(item), VanillaTypes.ITEM_STACK, Component.translatable(key));
    }
}

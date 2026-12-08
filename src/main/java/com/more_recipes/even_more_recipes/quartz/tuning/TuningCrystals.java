package com.more_recipes.even_more_recipes.quartz.tuning;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.hardware.upgrade.CrystalEffect;
import com.more_recipes.even_more_recipes.hardware.upgrade.TuningCrystalItem;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The seven Tuning Crystals (Quartz update): Machine Upgrades of kind CRYSTAL with their own slots. Fitting is the
 * Machine Upgrade's right-click ({@code MachineUpgrades}); the effects arrive in stage Q3. Guide: quartz.md.
 */
public final class TuningCrystals {

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateEvenMoreRecipes.MODID);

    public static final DeferredItem<TuningCrystalItem> ROSE = crystal("rose_tuning_crystal", CrystalEffect.SIGNAL);
    public static final DeferredItem<TuningCrystalItem> SMOKY = crystal("smoky_tuning_crystal", CrystalEffect.HEAT_HOLD);
    public static final DeferredItem<TuningCrystalItem> FROST = crystal("frost_tuning_crystal", CrystalEffect.COOLANT);
    public static final DeferredItem<TuningCrystalItem> ENDER = crystal("ender_tuning_crystal", CrystalEffect.ENDER);
    public static final DeferredItem<TuningCrystalItem> VERDANT = crystal("verdant_tuning_crystal", CrystalEffect.VERDANT);
    public static final DeferredItem<TuningCrystalItem> ONYX = crystal("onyx_tuning_crystal", CrystalEffect.SILENT);
    public static final DeferredItem<TuningCrystalItem> PRISMATIC = crystal("prismatic_tuning_crystal", CrystalEffect.PRISMATIC);

    private TuningCrystals() {}

    private static DeferredItem<TuningCrystalItem> crystal(String id, CrystalEffect effect) {
        return ITEMS.registerItem(id, props -> new TuningCrystalItem(props, effect));
    }

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    /** Creative tab entries, next to the Machine Upgrades. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(ROSE.toStack());
        items.add(SMOKY.toStack());
        items.add(FROST.toStack());
        items.add(ENDER.toStack());
        items.add(VERDANT.toStack());
        items.add(ONYX.toStack());
        items.add(PRISMATIC.toStack());
        return items;
    }
}

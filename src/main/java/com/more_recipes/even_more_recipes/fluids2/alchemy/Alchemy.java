package com.more_recipes.even_more_recipes.fluids2.alchemy;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.charge.Charges;
import com.more_recipes.even_more_recipes.fluids2.leak.LeakEffects;
import com.more_recipes.even_more_recipes.fluids2.medical.Medical;
import com.more_recipes.even_more_recipes.fluids2.mending.Mending;
import com.more_recipes.even_more_recipes.fluids2.pharmacy.Pharmacy;
import com.more_recipes.even_more_recipes.fluids2.propellant.Propellants;
import com.more_recipes.even_more_recipes.fluids2.soulstill.SoulStilling;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Stage X5 of Fluid Expansion II: Line 8 Propellants and Fire, Line 10 Nether and End Alchemy, Line 11 Pharmacy, Line 12
 * Mining. One hook line per method in {@code FluidExpansion2}; each line is its own sub-holder.
 */
public final class Alchemy {

    private Alchemy() {}

    public static void init() {
        Propellants.init();
        SoulStilling.init();
        Mending.init();
        Charges.init();
        Pharmacy.init();
        Medical.init();
    }

    public static void register(IEventBus modEventBus) {
        Propellants.register(modEventBus);
        Charges.register(modEventBus);
    }

    public static void commonSetup() {
        Propellants.commonSetup();
        SoulStilling.commonSetup();
        Charges.commonSetup();
        Pharmacy.commonSetup();
        Medical.commonSetup();
        LeakEffects.init();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Propellants.registerCapabilities(event);
        SoulStilling.registerCapabilities(event);
        Mending.registerCapabilities(event);
        Charges.registerCapabilities(event);
        Pharmacy.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(Propellants.tabItems());
        items.addAll(SoulStilling.tabItems());
        items.addAll(Mending.tabItems());
        items.addAll(Charges.tabItems());
        items.addAll(Pharmacy.tabItems());
        items.addAll(Medical.tabItems());
        return items;
    }
}

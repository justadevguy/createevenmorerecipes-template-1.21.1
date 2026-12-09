package com.more_recipes.even_more_recipes.industry.chiller;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registration of the Cryo Chiller, its recipe type ({@code chilling}) and the Red-hot Steel Sheet (the Ultra-heat
 * step of Hardened Steel: Bulk Fluxing makes it, the Chiller quenches it in Coolant, and Bulk Freezing only cools it
 * back to a plain Steel Sheet).
 */
public final class Chillers {

    public static final WorkshopRecipeType CHILLING = WorkshopRecipeType.create("chilling", ChillingRecipe.Serializer::new);

    public static final Machine<ChillerBlock, ChillerBlockEntity> CHILLER = WorkshopMachines.register("cryo_chiller",
        ChillerBlock::new,
        (type, pos, state) -> new ChillerBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.ICE));

    /** A Steel Sheet heated past glowing. Only Bulk Fluxing makes it; it has no smelting, blasting or melting recipe. */
    public static final DeferredItem<Item> RED_HOT_STEEL_SHEET = CreateEvenMoreRecipes.ITEMS.registerSimpleItem(
        "red_hot_steel_sheet", new Item.Properties().fireResistant());

    static {
        WorkshopMachines.armPoint("cryo_chiller", CHILLER.block());
    }

    private Chillers() {}

    /** Called from {@code Industry.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM and the Workshop machine Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(CHILLER.block(), ChillerBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(CHILLER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, CHILLER.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(CHILLER.stack(), RED_HOT_STEEL_SHEET.toStack());
    }
}

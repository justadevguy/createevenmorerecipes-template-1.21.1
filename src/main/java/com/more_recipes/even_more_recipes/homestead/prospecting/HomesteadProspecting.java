package com.more_recipes.even_more_recipes.homestead.prospecting;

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
 * H3 Prospecting & Panning: Prospecting Pan, Prospector's Pick, Wooden Sluice Box + Compressed Sluice Box.
 */
public final class HomesteadProspecting {

    public static final WorkshopRecipeType SLUICING = WorkshopRecipeType.create("sluicing", SluicingRecipe::new);

    public static final DeferredItem<ProspectingPanItem> PROSPECTING_PAN =
        CreateEvenMoreRecipes.ITEMS.register("prospecting_pan",
            () -> new ProspectingPanItem(new Item.Properties().durability(128)));

    public static final DeferredItem<ProspectorPickItem> PROSPECTOR_PICK =
        CreateEvenMoreRecipes.ITEMS.register("prospector_pick",
            () -> new ProspectorPickItem(new Item.Properties().durability(192)));

    public static final Machine<SluiceBoxBlock, SluiceBoxBlockEntity> SLUICE_BOX = WorkshopMachines.register("sluice_box",
        props -> new SluiceBoxBlock(props, false),
        (type, pos, state) -> new SluiceBoxBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.WOOD));

    public static final Machine<SluiceBoxBlock, SluiceBoxBlockEntity> COMPRESSED_SLUICE_BOX = WorkshopMachines.register(
        "compressed_sluice_box",
        props -> new SluiceBoxBlock(props, true),
        (type, pos, state) -> new SluiceBoxBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    static {
        WorkshopMachines.armPoint("sluice_box", SLUICE_BOX.block());
        WorkshopMachines.armPoint("compressed_sluice_box", COMPRESSED_SLUICE_BOX.block());
    }

    private HomesteadProspecting() {}

    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(SLUICE_BOX.block(), SluiceBoxBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_SLUICE_BOX.block(), SluiceBoxBlockEntity.STRESS_IMPACT, true);
        DisplaySource.BY_BLOCK.register(SLUICE_BOX.block().get(), List.of(Workshop.MACHINE_DISPLAY_SOURCE.get()));
        DisplaySource.BY_BLOCK.register(COMPRESSED_SLUICE_BOX.block().get(), List.of(Workshop.MACHINE_DISPLAY_SOURCE.get()));
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, SLUICE_BOX.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_SLUICE_BOX.type().get());
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(PROSPECTING_PAN.toStack());
        items.add(PROSPECTOR_PICK.toStack());
        items.add(SLUICE_BOX.stack());
        items.add(COMPRESSED_SLUICE_BOX.stack());
    }
}

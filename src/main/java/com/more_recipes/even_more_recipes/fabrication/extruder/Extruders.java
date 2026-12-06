package com.more_recipes.even_more_recipes.fabrication.extruder;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Registration of the Extruder (Fabrication, Bronze tier) and its recipe type {@code extruding}: the heated press
 * that squeezes shafts, pipes, rods and small parts out of metal at twice crafting's yield.
 */
public final class Extruders {

    public static final WorkshopRecipeType EXTRUDING = WorkshopRecipeType.create("extruding", ExtrudingRecipe::new);

    public static final Machine<ExtruderBlock, ExtruderBlockEntity> EXTRUDER = WorkshopMachines.register(
        "extruder",
        ExtruderBlock::new,
        (type, pos, state) -> new ExtruderBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    static {
        WorkshopMachines.armPoint("extruder", EXTRUDER.block());
    }

    private Extruders() {}

    /** Called from {@code Fabrication.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 8 SU per RPM (Display Sources come with the last Fabrication stage). */
    public static void commonSetup() {
        WorkshopMachines.stress(EXTRUDER.block(), ExtruderBlockEntity.STRESS_IMPACT, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, EXTRUDER.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(EXTRUDER.stack());
    }
}

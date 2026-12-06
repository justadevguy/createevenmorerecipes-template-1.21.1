package com.more_recipes.even_more_recipes.frontier.lathe;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** FR15: registration of the Brass Lathe and its recipe type. */
public final class Lathes {

    public static final WorkshopRecipeType TURNING = WorkshopRecipeType.create("turning", TurningRecipe::new);

    public static final Machine<LatheBlock, LatheBlockEntity> LATHE = WorkshopMachines.register("brass_lathe",
        LatheBlock::new,
        LatheBlockEntity::new,
        WorkshopMachines.properties(MapColor.GOLD));

    static {
        WorkshopMachines.armPoint("brass_lathe", LATHE.block());
    }

    private Lathes() {}

    /** Called from {@code Frontier.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM; Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(LATHE.block(), LatheBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(LATHE.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, LATHE.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(LATHE.stack());
    }
}

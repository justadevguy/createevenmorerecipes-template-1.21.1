package com.more_recipes.even_more_recipes.fluids.intake;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Fluid Expansion B4 (F3a): the Seawater Intake. */
public final class SeawaterIntakes {

    public static final Machine<SeawaterIntakeBlock, SeawaterIntakeBlockEntity> INTAKE = WorkshopMachines.register(
        "seawater_intake", SeawaterIntakeBlock::new,
        (type, pos, state) -> new SeawaterIntakeBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    private SeawaterIntakes() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM. */
    public static void commonSetup() {
        WorkshopMachines.stress(INTAKE.block(), SeawaterIntakeBlockEntity.STRESS_IMPACT, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, INTAKE.type().get(), (be, side) -> be.fluidHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(INTAKE.stack());
    }
}

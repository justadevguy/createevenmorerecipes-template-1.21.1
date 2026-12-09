package com.more_recipes.even_more_recipes.fluids.airintake;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Fluid Expansion F6a, S10: the Air Intake. */
public final class AirIntakes {

    public static final Machine<AirIntakeBlock, AirIntakeBlockEntity> INTAKE = WorkshopMachines.register(
        "air_intake", AirIntakeBlock::new,
        (type, pos, state) -> new AirIntakeBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_GRAY));

    private AirIntakes() {}

    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM. */
    public static void commonSetup() {
        WorkshopMachines.stress(INTAKE.block(), AirIntakeBlockEntity.STRESS_IMPACT, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, INTAKE.type().get(), (be, side) -> be.fluidHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(INTAKE.stack());
    }
}

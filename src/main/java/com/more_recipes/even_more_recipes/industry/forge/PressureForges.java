package com.more_recipes.even_more_recipes.industry.forge;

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

/**
 * Registration of the Pressure Forge and its recipe type {@code pressure_forging}: the late-game press that only works
 * on Ultra heat and makes Hardened Steel Gears and Blazesteel Rods.
 */
public final class PressureForges {

    public static final WorkshopRecipeType PRESSURE_FORGING = WorkshopRecipeType.create("pressure_forging", ForgingRecipe::new);

    public static final Machine<PressureForgeBlock, PressureForgeBlockEntity> PRESSURE_FORGE = WorkshopMachines.register(
        "pressure_forge",
        PressureForgeBlock::new,
        (type, pos, state) -> new PressureForgeBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_BLACK));

    static {
        WorkshopMachines.armPoint("pressure_forge", PRESSURE_FORGE.block());
    }

    private PressureForges() {}

    /** Called from {@code Industry.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 16 SU per RPM and the Workshop machine Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(PRESSURE_FORGE.block(), PressureForgeBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(PRESSURE_FORGE.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, PRESSURE_FORGE.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(PRESSURE_FORGE.stack());
    }
}

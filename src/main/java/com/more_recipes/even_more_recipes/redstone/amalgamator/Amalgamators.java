package com.more_recipes.even_more_recipes.redstone.amalgamator;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** R3: registration of the Amalgamator (recipe type {@code RedstoneSynthesis.AMALGAMATING}). */
public final class Amalgamators {

    public static final Machine<AmalgamatorBlock, AmalgamatorBlockEntity> AMALGAMATOR = WorkshopMachines.register("amalgamator",
        AmalgamatorBlock::new,
        (type, pos, state) -> new AmalgamatorBlockEntity(type, pos, state, AmalgamatorBlockEntity.LAYOUT,
            AmalgamatorBlockEntity.SPEED_FACTOR),
        WorkshopMachines.properties(MapColor.METAL));

    private Amalgamators() {}

    /** Called from the mod constructor: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 8 SU per RPM; Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(AMALGAMATOR.block(), AmalgamatorBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(AMALGAMATOR.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    /** Items in from the sides and out from below, fluid in from the sides (never the top, where the shaft is). */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, AMALGAMATOR.type().get(),
            (be, side) -> be.itemHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, AMALGAMATOR.type().get(),
            (be, side) -> be.fluidHandler(side));
    }

    public static List<ItemStack> tabItems() {
        return List.of(AMALGAMATOR.stack());
    }
}

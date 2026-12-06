package com.more_recipes.even_more_recipes.workshop.vacuum;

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

/** Registration of the Andesite, Brass and Galvanized Item Vacuums (no recipe type: they only pull items and experience). */
public final class ItemVacuums {

    public static final Machine<ItemVacuumBlock, ItemVacuumBlockEntity> ANDESITE = WorkshopMachines.register("andesite_item_vacuum",
        props -> new ItemVacuumBlock(props, VacuumTier.ANDESITE),
        (type, pos, state) -> new ItemVacuumBlockEntity(type, pos, state, VacuumTier.ANDESITE),
        WorkshopMachines.properties(MapColor.STONE));
    public static final Machine<ItemVacuumBlock, ItemVacuumBlockEntity> BRASS = WorkshopMachines.register("brass_item_vacuum",
        props -> new ItemVacuumBlock(props, VacuumTier.BRASS),
        (type, pos, state) -> new ItemVacuumBlockEntity(type, pos, state, VacuumTier.BRASS),
        WorkshopMachines.properties(MapColor.GOLD));
    /** FR20: radius 3 to 12, 18 slots, a filter slot, 6 SU per RPM. */
    public static final Machine<ItemVacuumBlock, ItemVacuumBlockEntity> GALVANIZED = WorkshopMachines.register("galvanized_item_vacuum",
        props -> new ItemVacuumBlock(props, VacuumTier.GALVANIZED),
        (type, pos, state) -> new ItemVacuumBlockEntity(type, pos, state, VacuumTier.GALVANIZED),
        WorkshopMachines.properties(MapColor.COLOR_LIGHT_BLUE));

    static {
        WorkshopMachines.armPoint("andesite_item_vacuum", ANDESITE.block());
        WorkshopMachines.armPoint("brass_item_vacuum", BRASS.block());
        WorkshopMachines.armPoint("galvanized_item_vacuum", GALVANIZED.block());
    }

    private ItemVacuums() {}

    public static Machine<ItemVacuumBlock, ItemVacuumBlockEntity> machine(VacuumTier tier) {
        return switch (tier) {
            case ANDESITE -> ANDESITE;
            case BRASS -> BRASS;
            case GALVANIZED -> GALVANIZED;
        };
    }

    /** Called from {@code Workshop.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: the tiers' stress (2 / 4 / 6 SU per RPM) and the Display Source. */
    public static void commonSetup() {
        for (VacuumTier tier : VacuumTier.values()) {
            WorkshopMachines.stress(machine(tier).block(), tier.stress, false);
            // The Andesite and Brass bindings are in Workshop.commonSetup; the Galvanized one is bound here.
            if (tier == VacuumTier.GALVANIZED)
                DisplaySource.BY_BLOCK.add(machine(tier).block().get(), Workshop.VACUUM_DISPLAY_SOURCE.get());
        }
    }

    /** The buffer is extract-only, from every side but the bottom (the shaft). */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ANDESITE.type().get(),
            (be, side) -> side == Direction.DOWN ? null : be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BRASS.type().get(),
            (be, side) -> side == Direction.DOWN ? null : be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, GALVANIZED.type().get(),
            (be, side) -> side == Direction.DOWN ? null : be.handler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(ANDESITE.stack(), BRASS.stack(), GALVANIZED.stack());
    }
}

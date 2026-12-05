package com.more_recipes.even_more_recipes.workshop.vacuum;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Registration of the Andesite and Brass Item Vacuums (no recipe type: they only pull items and experience). */
public final class ItemVacuums {

    public static final Machine<ItemVacuumBlock, ItemVacuumBlockEntity> ANDESITE = WorkshopMachines.register("andesite_item_vacuum",
        props -> new ItemVacuumBlock(props, false),
        (type, pos, state) -> new ItemVacuumBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.STONE));
    public static final Machine<ItemVacuumBlock, ItemVacuumBlockEntity> BRASS = WorkshopMachines.register("brass_item_vacuum",
        props -> new ItemVacuumBlock(props, true),
        (type, pos, state) -> new ItemVacuumBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.GOLD));

    static {
        WorkshopMachines.armPoint("andesite_item_vacuum", ANDESITE.block());
        WorkshopMachines.armPoint("brass_item_vacuum", BRASS.block());
    }

    private ItemVacuums() {}

    /** Called from {@code Workshop.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 2 SU per RPM (Andesite), 4 (Brass). */
    public static void commonSetup() {
        WorkshopMachines.stress(ANDESITE.block(), ItemVacuumBlockEntity.ANDESITE_STRESS, false);
        WorkshopMachines.stress(BRASS.block(), ItemVacuumBlockEntity.BRASS_STRESS, false);
    }

    /** The buffer is extract-only, from every side but the bottom (the shaft). */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ANDESITE.type().get(),
            (be, side) -> side == Direction.DOWN ? null : be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BRASS.type().get(),
            (be, side) -> side == Direction.DOWN ? null : be.handler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(ANDESITE.stack(), BRASS.stack());
    }
}

package com.more_recipes.even_more_recipes.workshop.vacuum;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Registration of the Andesite, Brass, Calloy, Galvanized, Compressed and Supercompressed Item Vacuums (no recipe type: they only pull items and experience). */
public final class ItemVacuums {

    public static final Machine<ItemVacuumBlock, ItemVacuumBlockEntity> ANDESITE = WorkshopMachines.register("andesite_item_vacuum",
        props -> new ItemVacuumBlock(props, VacuumTier.ANDESITE),
        (type, pos, state) -> new ItemVacuumBlockEntity(type, pos, state, VacuumTier.ANDESITE),
        WorkshopMachines.properties(MapColor.STONE));
    public static final Machine<ItemVacuumBlock, ItemVacuumBlockEntity> BRASS = WorkshopMachines.register("brass_item_vacuum",
        props -> new ItemVacuumBlock(props, VacuumTier.BRASS),
        (type, pos, state) -> new ItemVacuumBlockEntity(type, pos, state, VacuumTier.BRASS),
        WorkshopMachines.properties(MapColor.GOLD));
    public static final Machine<ItemVacuumBlock, ItemVacuumBlockEntity> CALLOY = WorkshopMachines.register("calloy_item_vacuum",
        props -> new ItemVacuumBlock(props, VacuumTier.CALLOY),
        (type, pos, state) -> new ItemVacuumBlockEntity(type, pos, state, VacuumTier.CALLOY),
        WorkshopMachines.properties(MapColor.COLOR_GRAY));
    /** FR20: radius 3 to 12, 18 slots, a filter slot, 6 SU per RPM. */
    public static final Machine<ItemVacuumBlock, ItemVacuumBlockEntity> GALVANIZED = WorkshopMachines.register("galvanized_item_vacuum",
        props -> new ItemVacuumBlock(props, VacuumTier.GALVANIZED),
        (type, pos, state) -> new ItemVacuumBlockEntity(type, pos, state, VacuumTier.GALVANIZED),
        WorkshopMachines.properties(MapColor.COLOR_LIGHT_BLUE));
    /** Compressed: radius 4 to 16, 27 slots, 16 stacks per tick, magnet reach 4, 12 SU per RPM (Bronze-graded, Thermal-gated). */
    public static final Machine<ItemVacuumBlock, ItemVacuumBlockEntity> COMPRESSED = WorkshopMachines.register("compressed_item_vacuum",
        props -> new ItemVacuumBlock(props, VacuumTier.COMPRESSED),
        (type, pos, state) -> new ItemVacuumBlockEntity(type, pos, state, VacuumTier.COMPRESSED),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    /**
     * Supercompressed (Titanium line, upgrade of the Compressed one): radius 5 to 20, 54 slots, 24 stacks per tick, magnet reach 5,
     * 48 SU per RPM. Listed in the Supercompressed creative tab ({@code Supercompressed.tabItems}), not in the Workshop one.
     */
    public static final Machine<ItemVacuumBlock, ItemVacuumBlockEntity> SUPER = WorkshopMachines.register("supercompressed_item_vacuum",
        props -> new ItemVacuumBlock(props, VacuumTier.SUPER),
        (type, pos, state) -> new ItemVacuumBlockEntity(type, pos, state, VacuumTier.SUPER),
        WorkshopMachines.properties(MapColor.COLOR_LIGHT_BLUE));

    static {
        WorkshopMachines.armPoint("andesite_item_vacuum", ANDESITE.block());
        WorkshopMachines.armPoint("brass_item_vacuum", BRASS.block());
        WorkshopMachines.armPoint("calloy_item_vacuum", CALLOY.block());
        WorkshopMachines.armPoint("galvanized_item_vacuum", GALVANIZED.block());
        WorkshopMachines.armPoint("compressed_item_vacuum", COMPRESSED.block());
        WorkshopMachines.armPoint("supercompressed_item_vacuum", SUPER.block());
    }

    private ItemVacuums() {}

    public static Machine<ItemVacuumBlock, ItemVacuumBlockEntity> machine(VacuumTier tier) {
        return switch (tier) {
            case ANDESITE -> ANDESITE;
            case BRASS -> BRASS;
            case CALLOY -> CALLOY;
            case GALVANIZED -> GALVANIZED;
            case COMPRESSED -> COMPRESSED;
            case SUPER -> SUPER;
        };
    }

    /** Called from {@code Workshop.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: the tiers' stress (2 / 4 / 6 SU per RPM) and the Display Source. */
    public static void commonSetup() {
        for (VacuumTier tier : VacuumTier.values()) {
            WorkshopMachines.stress(machine(tier).block(), tier.stress, false);
            // The Andesite and Brass bindings are in Workshop.commonSetup; the others are bound here.
            if (tier == VacuumTier.GALVANIZED || tier == VacuumTier.CALLOY || tier == VacuumTier.COMPRESSED
                || tier == VacuumTier.SUPER)
                DisplaySource.BY_BLOCK.add(machine(tier).block().get(), Workshop.VACUUM_DISPLAY_SOURCE.get());
            // On a contraption every tier works at the constant moving RPM, into the contraption's storage.
            MovementBehaviour.REGISTRY.register(machine(tier).block().get(), new ItemVacuumMovement(tier));
        }
    }

    /** The buffer is extract-only, from every side but the bottom (the shaft). */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ANDESITE.type().get(),
            (be, side) -> side == Direction.DOWN ? null : be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BRASS.type().get(),
            (be, side) -> side == Direction.DOWN ? null : be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CALLOY.type().get(),
            (be, side) -> side == Direction.DOWN ? null : be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, GALVANIZED.type().get(),
            (be, side) -> side == Direction.DOWN ? null : be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED.type().get(),
            (be, side) -> side == Direction.DOWN ? null : be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SUPER.type().get(),
            (be, side) -> side == Direction.DOWN ? null : be.handler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(ANDESITE.stack(), BRASS.stack(), CALLOY.stack(), GALVANIZED.stack(), COMPRESSED.stack());
    }
}

package com.more_recipes.even_more_recipes.workshop.fisher;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Registration of the Mechanical Fisher and the Compressed Mechanical Fisher (see {@link FisherBlockEntity} for what
 * they do and {@link FisherLoot} for what they catch).
 */
public final class Fishers {

    public static final Machine<FisherBlock, FisherBlockEntity> FISHER = WorkshopMachines.register("mechanical_fisher",
        props -> new FisherBlock(props, false),
        (type, pos, state) -> new FisherBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.STONE));
    public static final Machine<FisherBlock, FisherBlockEntity> COMPRESSED_FISHER = WorkshopMachines.register(
        "compressed_mechanical_fisher",
        props -> new FisherBlock(props, true),
        (type, pos, state) -> new FisherBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    static {
        WorkshopMachines.armPoint("mechanical_fisher", FISHER.block());
        WorkshopMachines.armPoint("compressed_mechanical_fisher", COMPRESSED_FISHER.block());
    }

    private Fishers() {}

    /** Called from {@code Workshop.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM, 32 for the Compressed Fisher. */
    public static void commonSetup() {
        WorkshopMachines.stress(FISHER.block(), FisherBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_FISHER.block(), FisherBlockEntity.STRESS_IMPACT, true);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var machine : List.of(FISHER, COMPRESSED_FISHER)) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, machine.type().get(), (be, side) -> be.itemHandler());
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, machine.type().get(), (be, side) -> be.fluidHandler(side));
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(FISHER.stack(), COMPRESSED_FISHER.stack());
    }
}

package com.more_recipes.even_more_recipes.indlog.bulk;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.canister.CanisterItem;
import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Industrial Logistics chat 3: bulk fluid and gas. The Tank Container (a 512-bucket canister), the Canister Rack and
 * Cylinder Rack (pipes fill and drain the items on them), the Fluid Router (filtered routing) and the Pumping Station
 * (kinetic transfer pump). Called from {@code IndLog}'s hooks.
 */
public final class IndBulk {

    /**
     * Buckets in a Tank Container: two Blazesteel Canisters' worth, exactly one Compressed Rail Tank. A Fluid Packager
     * only offers a canister while the tank behind it holds a full one (512,000 mB here).
     */
    public static final int TANK_CONTAINER_BUCKETS = 512;

    public static final DeferredItem<CanisterItem> TANK_CONTAINER = CreateEvenMoreRecipes.ITEMS.registerItem(
        "tank_container", p -> new CanisterItem(TANK_CONTAINER_BUCKETS * Canisters.BUCKET, p),
        new Item.Properties().stacksTo(1).fireResistant());

    public static final Machine<RackBlock, RackBlockEntity> CANISTER_RACK = WorkshopMachines.register("canister_rack",
        p -> new RackBlock(p, RackBlockEntity.Kind.CANISTERS, () -> IndBulk.CANISTER_RACK.type().get()),
        (type, pos, state) -> new RackBlockEntity(type, pos, state, RackBlockEntity.Kind.CANISTERS),
        WorkshopMachines.properties(MapColor.COLOR_LIGHT_BLUE));

    public static final Machine<RackBlock, RackBlockEntity> CYLINDER_RACK = WorkshopMachines.register("cylinder_rack",
        p -> new RackBlock(p, RackBlockEntity.Kind.CYLINDERS, () -> IndBulk.CYLINDER_RACK.type().get()),
        (type, pos, state) -> new RackBlockEntity(type, pos, state, RackBlockEntity.Kind.CYLINDERS),
        WorkshopMachines.properties(MapColor.COLOR_LIGHT_GREEN));

    public static final Machine<FluidRouterBlock, FluidRouterBlockEntity> FLUID_ROUTER = WorkshopMachines.register("fluid_router",
        FluidRouterBlock::new, FluidRouterBlockEntity::new, WorkshopMachines.properties(MapColor.COLOR_CYAN));

    public static final Machine<PumpingStationBlock, PumpingStationBlockEntity> PUMPING_STATION = WorkshopMachines.register(
        "pumping_station", PumpingStationBlock::new, PumpingStationBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_GRAY));

    private IndBulk() {}

    /** Loads the class (the registrations above happen in its static initialiser). */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        WorkshopMachines.stress(PUMPING_STATION.block(), PumpingStationBlockEntity.STRESS_IMPACT, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        int capacity = TANK_CONTAINER_BUCKETS * Canisters.BUCKET;
        event.registerItem(Capabilities.FluidHandler.ITEM,
            (stack, ctx) -> new FluidHandlerItemStack(Canisters.FLUID_CONTENT, stack, capacity), TANK_CONTAINER);
        for (Machine<RackBlock, RackBlockEntity> rack : List.of(CANISTER_RACK, CYLINDER_RACK)) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, rack.type().get(), (be, side) -> be.fluids());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, rack.type().get(), (be, side) -> be.automation());
        }
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLUID_ROUTER.type().get(), (be, side) -> be.handler(side));
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(TANK_CONTAINER, CANISTER_RACK.item(), CYLINDER_RACK.item(), FLUID_ROUTER.item(), PUMPING_STATION.item());
    }
}

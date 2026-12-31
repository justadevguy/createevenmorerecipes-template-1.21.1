package com.more_recipes.even_more_recipes.indlog.floor;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.indlog.floor.RackingBayBlockEntity.Tier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Industrial Logistics chat 4: the factory floor and the warehouse. Gravity Rollers (unpowered roller ramps in three tiers),
 * the Freight Lift (a package carried up or down a shaft), Racking Bays (one lane per item type, three tiers), the Picking
 * Display (an Order Slip against an inventory) and the Cross-Dock Gate (splits packages by address). Called from
 * {@code IndLog}'s hooks.
 */
public final class IndFloor {

    /** Gravity Roller speeds in blocks per tick (a flat Roller Conveyor is 0.1). Quoted in the lang text. */
    public static final double GRAVITY_SPEED = 0.07, STEEL_GRAVITY_SPEED = 0.13, BLAZESTEEL_GRAVITY_SPEED = 0.22;

    private static BlockBehaviour.Properties metal(MapColor colour) {
        return WorkshopMachines.properties(colour);
    }

    public static final DeferredBlock<GravityRollerBlock> GRAVITY_ROLLER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "gravity_roller", p -> new GravityRollerBlock(p, GRAVITY_SPEED), metal(MapColor.COLOR_BLACK));
    public static final DeferredItem<BlockItem> GRAVITY_ROLLER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GRAVITY_ROLLER);
    public static final DeferredBlock<GravityRollerBlock> STEEL_GRAVITY_ROLLER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "steel_gravity_roller", p -> new GravityRollerBlock(p, STEEL_GRAVITY_SPEED), metal(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> STEEL_GRAVITY_ROLLER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEEL_GRAVITY_ROLLER);
    public static final DeferredBlock<GravityRollerBlock> BLAZESTEEL_GRAVITY_ROLLER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "blazesteel_gravity_roller", p -> new GravityRollerBlock(p, BLAZESTEEL_GRAVITY_SPEED), metal(MapColor.COLOR_ORANGE));
    public static final DeferredItem<BlockItem> BLAZESTEEL_GRAVITY_ROLLER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BLAZESTEEL_GRAVITY_ROLLER);

    public static final Machine<FreightLiftBlock, FreightLiftBlockEntity> FREIGHT_LIFT = WorkshopMachines.register("freight_lift",
        FreightLiftBlock::new, FreightLiftBlockEntity::new, metal(MapColor.COLOR_ORANGE));

    public static final Machine<RackingBayBlock, RackingBayBlockEntity> RACKING_BAY = WorkshopMachines.register(Tier.STEEL.id(),
        p -> new RackingBayBlock(p, Tier.STEEL, () -> IndFloor.RACKING_BAY.type().get()),
        (type, pos, state) -> new RackingBayBlockEntity(type, pos, state, Tier.STEEL), metal(MapColor.COLOR_GRAY));
    public static final Machine<RackingBayBlock, RackingBayBlockEntity> HEAVY_RACKING_BAY = WorkshopMachines.register(Tier.HEAVY.id(),
        p -> new RackingBayBlock(p, Tier.HEAVY, () -> IndFloor.HEAVY_RACKING_BAY.type().get()),
        (type, pos, state) -> new RackingBayBlockEntity(type, pos, state, Tier.HEAVY), metal(MapColor.COLOR_LIGHT_GRAY));
    public static final Machine<RackingBayBlock, RackingBayBlockEntity> COMPRESSED_RACKING_BAY = WorkshopMachines.register(Tier.COMPRESSED.id(),
        p -> new RackingBayBlock(p, Tier.COMPRESSED, () -> IndFloor.COMPRESSED_RACKING_BAY.type().get()),
        (type, pos, state) -> new RackingBayBlockEntity(type, pos, state, Tier.COMPRESSED), metal(MapColor.COLOR_ORANGE));

    public static final Machine<PickingDisplayBlock, PickingDisplayBlockEntity> PICKING_DISPLAY = WorkshopMachines.register(
        "picking_display", PickingDisplayBlock::new, PickingDisplayBlockEntity::new, metal(MapColor.COLOR_GREEN));

    public static final Machine<CrossDockGateBlock, CrossDockGateBlockEntity> CROSS_DOCK_GATE = WorkshopMachines.register(
        "cross_dock_gate", CrossDockGateBlock::new, CrossDockGateBlockEntity::new, metal(MapColor.COLOR_BLUE));

    private IndFloor() {}

    /** Loads the class (the registrations above happen in its static initialiser). */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup(DisplaySource racking) {
        WorkshopMachines.stress(FREIGHT_LIFT.block(), FreightLiftBlockEntity.STRESS_IMPACT, false);
        for (Machine<RackingBayBlock, RackingBayBlockEntity> bay : racks())
            DisplaySource.BY_BLOCK.add(bay.block().get(), racking);
    }

    private static final List<Machine<RackingBayBlock, RackingBayBlockEntity>> TABLE_RACKS = new java.util.ArrayList<>();

    /** A rack of tools/tables/storage_table.py; called from StorageKit's generated lines. */
    public static void rack(String id, int lanes, int depth, MapColor colour) {
        RackingBayBlockEntity.Tier tier = new RackingBayBlockEntity.Tier(id, lanes, depth);
        var self = new java.util.concurrent.atomic.AtomicReference<Machine<RackingBayBlock, RackingBayBlockEntity>>();
        self.set(WorkshopMachines.register(id, p -> new RackingBayBlock(p, tier, () -> self.get().type().get()),
            (type, pos, state) -> new RackingBayBlockEntity(type, pos, state, tier), metal(colour)));
        TABLE_RACKS.add(self.get());
    }

    /** The racks of the table, for their Ponder scene. */
    public static List<Machine<RackingBayBlock, RackingBayBlockEntity>> tableRacks() {
        return TABLE_RACKS;
    }

    public static List<Machine<RackingBayBlock, RackingBayBlockEntity>> racks() {
        var all = new java.util.ArrayList<>(List.of(RACKING_BAY, HEAVY_RACKING_BAY, COMPRESSED_RACKING_BAY));
        all.addAll(TABLE_RACKS);
        return all;
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FREIGHT_LIFT.type().get(), (be, side) -> be.handler());
        for (Machine<RackingBayBlock, RackingBayBlockEntity> bay : racks())
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, bay.type().get(), (be, side) -> be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CROSS_DOCK_GATE.type().get(), (be, side) -> be.handler(side));
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        var items = new java.util.ArrayList<DeferredItem<? extends Item>>(List.of(GRAVITY_ROLLER_ITEM, STEEL_GRAVITY_ROLLER_ITEM,
            BLAZESTEEL_GRAVITY_ROLLER_ITEM, FREIGHT_LIFT.item(), RACKING_BAY.item(), HEAVY_RACKING_BAY.item(), COMPRESSED_RACKING_BAY.item(),
            PICKING_DISPLAY.item(), CROSS_DOCK_GATE.item()));
        TABLE_RACKS.forEach(rack -> items.add(rack.item()));
        return items;
    }
}

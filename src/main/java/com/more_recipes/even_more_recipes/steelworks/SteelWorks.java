package com.more_recipes.even_more_recipes.steelworks;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.TooltipModifier;
import net.createmod.catnip.lang.FontHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Aggregator for the Steel Works update (S1-S5).
 */
public final class SteelWorks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CreateEvenMoreRecipes.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateEvenMoreRecipes.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CreateEvenMoreRecipes.MODID);

    private static final List<DeferredItem<Item>> TAB_ITEMS = new ArrayList<>();
    private static final List<DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelWorksBlockEntity>>> ALL_BES = new ArrayList<>();

    // S1: Pressure & Heat Treatment
    public static final DeferredBlock<Block> STEEL_PRESSURE_VESSEL = machine("steel_pressure_vessel");
    public static final DeferredBlock<Block> HEAT_TREATMENT_FURNACE = machine("heat_treatment_furnace");
    public static final DeferredBlock<Block> ANNEALING_OVEN = machine("annealing_oven");

    // S2: Power & Pneumatics
    public static final DeferredBlock<Block> FUEL_CELL_STACK = machine("fuel_cell_stack");
    public static final DeferredBlock<Block> HYDROGEN_BOILER = machine("hydrogen_boiler");
    public static final DeferredBlock<Block> STEAM_ACCUMULATOR = machine("steam_accumulator");
    public static final DeferredBlock<Block> COMPRESSED_AIR_RECEIVER = machine("compressed_air_receiver");
    public static final DeferredBlock<Block> PNEUMATIC_DRILL_RIG = machine("pneumatic_drill_rig");

    // S3: Hydraulics & Fire/Safety
    public static final DeferredBlock<Block> HYDRAULIC_PRESS = machine("hydraulic_press");
    public static final DeferredBlock<Block> HYDRAULIC_LIFT = machine("hydraulic_lift");
    public static final DeferredBlock<Block> FIRE_SUPPRESSION_SPRINKLER = machine("fire_suppression_sprinkler");
    public static final DeferredBlock<Block> FOAM_CANNON = machine("foam_cannon");
    public static final DeferredBlock<Block> FRACTIONATING_TRAY = machine("fractionating_tray");

    // S4: Tier Gaps & Logistics
    public static final DeferredBlock<Block> COMPRESSED_STEAM_CRACKER = machine("compressed_steam_cracker");
    public static final DeferredBlock<Block> COMPRESSED_HYDROTREATER = machine("compressed_hydrotreater");
    public static final DeferredBlock<Block> COMPRESSED_GAS_TURBINE = machine("compressed_gas_turbine");
    public static final DeferredBlock<Block> COMPRESSED_PRILLING_TOWER = machine("compressed_prilling_tower");
    public static final DeferredBlock<Block> STEEL_PIPE_BRIDGE = machine("steel_pipe_bridge");
    public static final DeferredBlock<Block> BLAST_HATCH = registerBlock("blast_hatch", () -> new BlastHatchBlock(steelProps(8.0f, 12.0f)));
    public static final DeferredBlock<Block> STEEL_WINCH = machine("steel_winch");
    public static final DeferredBlock<Block> STEEL_CABLE = registerBlock("steel_cable", () -> new Block(steelProps(4.0f, 6.0f).noOcclusion()));
    public static final DeferredBlock<Block> ELECTROPLATING_BATH = machine("electroplating_bath");
    public static final DeferredBlock<Block> HOT_ROLLING_LINE = machine("hot_rolling_line");
    public static final DeferredBlock<Block> SMART_BOILER_CONTROLLER = machine("smart_boiler_controller");

    // S5: Welding, Traps & Decor
    public static final DeferredBlock<Block> ARC_WELDER = machine("arc_welder");
    public static final DeferredItem<Item> WELDING_ROD = registerItem("welding_rod", () -> new WeldingRodItem(new Item.Properties()));
    public static final DeferredItem<Item> FLAMETHROWER = registerItem("flamethrower", () -> new FlamethrowerItem(new Item.Properties().durability(256)));
    public static final DeferredBlock<Block> CHLORINE_GAS_TRAP = machine("chlorine_gas_trap");
    public static final DeferredBlock<Block> CRYO_FREEZER_TRAP = machine("cryo_freezer_trap");
    public static final DeferredBlock<Block> STEEL_SPIKE_PIT = registerBlock("steel_spike_pit", () -> new SteelSpikePitBlock(steelProps(5.0f, 8.0f)));
    public static final DeferredBlock<Block> STEEL_GIRDER = registerBlock("steel_girder", () -> new Block(steelProps(5.0f, 8.0f).noOcclusion()));
    public static final DeferredBlock<Block> STEEL_CATWALK = registerBlock("steel_catwalk", () -> new Block(steelProps(4.0f, 6.0f).noOcclusion()));
    public static final DeferredBlock<Block> STEEL_SCAFFOLD = registerBlock("steel_scaffold", () -> new Block(steelProps(4.0f, 6.0f).noOcclusion()));
    public static final DeferredBlock<Block> CORRUGATED_STEEL_PANEL = registerBlock("corrugated_steel_panel", () -> new Block(steelProps(5.0f, 8.0f)));
    public static final DeferredBlock<Block> ENAMELLED_STEEL_BLOCK = registerBlock("enamelled_steel_block", () -> new Block(steelProps(5.0f, 8.0f)));
    public static final DeferredBlock<Block> ENAMELLED_STEEL_BLOCK_RED = registerBlock("enamelled_steel_block_red", () -> new Block(steelProps(5.0f, 8.0f)));
    public static final DeferredBlock<Block> ENAMELLED_STEEL_BLOCK_BLUE = registerBlock("enamelled_steel_block_blue", () -> new Block(steelProps(5.0f, 8.0f)));
    public static final DeferredBlock<Block> ENAMELLED_STEEL_BLOCK_GREEN = registerBlock("enamelled_steel_block_green", () -> new Block(steelProps(5.0f, 8.0f)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelWorksBlockEntity>> SHARED_BE =
            BLOCK_ENTITIES.register("steelworks_machine", () -> {
                Block[] blocks = {
                        STEEL_PRESSURE_VESSEL.get(), HEAT_TREATMENT_FURNACE.get(), ANNEALING_OVEN.get(),
                        FUEL_CELL_STACK.get(), HYDROGEN_BOILER.get(), STEAM_ACCUMULATOR.get(),
                        COMPRESSED_AIR_RECEIVER.get(), PNEUMATIC_DRILL_RIG.get(),
                        HYDRAULIC_PRESS.get(), HYDRAULIC_LIFT.get(), FIRE_SUPPRESSION_SPRINKLER.get(),
                        FOAM_CANNON.get(), FRACTIONATING_TRAY.get(),
                        COMPRESSED_STEAM_CRACKER.get(), COMPRESSED_HYDROTREATER.get(),
                        COMPRESSED_GAS_TURBINE.get(), COMPRESSED_PRILLING_TOWER.get(),
                        STEEL_PIPE_BRIDGE.get(), STEEL_WINCH.get(), ELECTROPLATING_BATH.get(),
                        HOT_ROLLING_LINE.get(), SMART_BOILER_CONTROLLER.get(),
                        ARC_WELDER.get(), CHLORINE_GAS_TRAP.get(), CRYO_FREEZER_TRAP.get()
                };
                return BlockEntityType.Builder.of(
                        (pos, state) -> new SteelWorksBlockEntity(SteelWorks.SHARED_BE.get(), pos, state),
                        blocks
                ).build(null);
            });

    static {
        ALL_BES.add(SHARED_BE);
    }

    private SteelWorks() {}

    private static BlockBehaviour.Properties steelProps(float strength, float resistance) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(strength, resistance)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops();
    }

    private static DeferredBlock<Block> machine(String name) {
        return registerBlock(name, () -> new SteelWorksBlock(steelProps(5.5f, 8.0f), SHARED_BE));
    }

    private static DeferredBlock<Block> registerBlock(String name, Supplier<Block> supplier) {
        DeferredBlock<Block> block = BLOCKS.register(name, supplier);
        DeferredItem<Item> item = ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        TAB_ITEMS.add(item);
        return block;
    }

    private static DeferredItem<Item> registerItem(String name, Supplier<Item> supplier) {
        DeferredItem<Item> item = ITEMS.register(name, supplier);
        TAB_ITEMS.add(item);
        return item;
    }

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
    }

    public static void commonSetup() {
        for (DeferredItem<Item> item : TAB_ITEMS) {
            TooltipModifier.REGISTRY.register(item.get(), new ItemDescription.Modifier(item.get(), FontHelper.Palette.STANDARD_CREATE));
        }
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelWorksBlockEntity>> be : ALL_BES) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, be.get(), (entity, side) -> entity.tank);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, be.get(), (entity, side) -> entity.inventory);
        }
    }

    public static List<ItemStack> tabItems() {
        return TAB_ITEMS.stream().map(i -> i.get().getDefaultInstance()).toList();
    }
}

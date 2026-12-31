package com.more_recipes.even_more_recipes.casing_expansion;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.advanced_gauge.GaugeTier;
import com.more_recipes.even_more_recipes.advanced_gauge.TieredFactoryGaugeItem;
import com.more_recipes.even_more_recipes.casing_expansion.chain.ChainBoosterBlock;
import com.more_recipes.even_more_recipes.casing_expansion.chain.ChainBoosterBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.chain.TieredChainConveyorBlock;
import com.more_recipes.even_more_recipes.casing_expansion.chain.TieredChainConveyorBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.display.CasingDisplaySources;
import com.more_recipes.even_more_recipes.casing_expansion.gauge.CastIronGaugeBackplateBlock;
import com.more_recipes.even_more_recipes.casing_expansion.gauge.SteelGaugeAggregatorBlock;
import com.more_recipes.even_more_recipes.casing_expansion.gauge.SteelGaugeAggregatorBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.gauge.TitaniumGaugeControllerBlock;
import com.more_recipes.even_more_recipes.casing_expansion.gauge.TitaniumGaugeControllerBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.logistics.CastIronFrogportDockBlock;
import com.more_recipes.even_more_recipes.casing_expansion.logistics.CastIronFrogportDockBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.logistics.SteelPackageBufferBlock;
import com.more_recipes.even_more_recipes.casing_expansion.logistics.SteelPackageBufferBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.logistics.SteelStockBridgeBlock;
import com.more_recipes.even_more_recipes.casing_expansion.logistics.SteelStockBridgeBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.logistics.TieredFrogportBlock;
import com.more_recipes.even_more_recipes.casing_expansion.logistics.TieredFrogportBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.logistics.TieredPackagerBlock;
import com.more_recipes.even_more_recipes.casing_expansion.logistics.TieredPackagerBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.logistics.TieredPackagerDriveBlock;
import com.more_recipes.even_more_recipes.casing_expansion.logistics.TieredPackagerDriveBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.logistics.TitaniumLogisticsTerminalBlock;
import com.more_recipes.even_more_recipes.casing_expansion.logistics.TitaniumLogisticsTerminalBlockEntity;
import com.more_recipes.even_more_recipes.casing_expansion.machine.CastIronCompactorBlock;
import com.more_recipes.even_more_recipes.casing_expansion.machine.CastIronSlagSeparatorBlock;
import com.more_recipes.even_more_recipes.casing_expansion.machine.CastIronStabilizerBlock;
import com.more_recipes.even_more_recipes.casing_expansion.machine.CastIronSteamManifoldBlock;
import com.more_recipes.even_more_recipes.casing_expansion.machine.SteelHeavyGearboxBlock;
import com.more_recipes.even_more_recipes.casing_expansion.machine.SteelLoadBalancerBlock;
import com.more_recipes.even_more_recipes.casing_expansion.machine.SteelRotaryPackerBlock;
import com.more_recipes.even_more_recipes.casing_expansion.machine.SteelTubeLauncherBlock;
import com.more_recipes.even_more_recipes.casing_expansion.machine.TitaniumCentrifugalSorterBlock;
import com.more_recipes.even_more_recipes.casing_expansion.machine.TitaniumCryoVaultBlock;
import com.more_recipes.even_more_recipes.casing_expansion.machine.TitaniumKineticBoosterBlock;
import com.more_recipes.even_more_recipes.casing_expansion.machine.TitaniumMicroAssemblerBlock;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Central registry holder for the Casing Expansion update (Cast Iron, Steel, and Titanium casings only).
 */
public final class CasingExpansion {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CreateEvenMoreRecipes.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateEvenMoreRecipes.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CreateEvenMoreRecipes.MODID);

    private static final List<DeferredItem<? extends Item>> TAB_ITEMS = new ArrayList<>();

    private static BlockBehaviour.Properties casingProps(CasingTier tier) {
        float hardness = switch (tier) {
            case CAST_IRON -> 5.0f;
            case STEEL -> 6.0f;
            case TITANIUM -> 7.0f;
        };
        float resistance = switch (tier) {
            case CAST_IRON -> 12.0f;
            case STEEL -> 10.0f;
            case TITANIUM -> 14.0f;
        };
        return BlockBehaviour.Properties.of()
            .mapColor(tier.mapColor)
            .strength(hardness, resistance)
            .requiresCorrectToolForDrops()
            .sound(SoundType.METAL);
    }

    private static <T extends Block> DeferredBlock<T> blockWithItem(String name, Supplier<T> factory) {
        DeferredBlock<T> block = BLOCKS.register(name, factory);
        DeferredItem<BlockItem> item = ITEMS.registerSimpleBlockItem(block);
        TAB_ITEMS.add(item);
        return block;
    }

    private static DeferredItem<Item> simpleItem(String name) {
        DeferredItem<Item> item = ITEMS.registerSimpleItem(name);
        TAB_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<SequencedAssemblyItem> incompleteItem(String name) {
        return ITEMS.register(name, () -> new SequencedAssemblyItem(new Item.Properties()));
    }

    // --- Mechanisms ---
    public static final DeferredItem<Item> HEAVY_MECHANISM = simpleItem("heavy_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_HEAVY_MECHANISM = incompleteItem("incomplete_heavy_mechanism");
    public static final DeferredItem<Item> STRUCTURAL_MECHANISM = simpleItem("structural_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_STRUCTURAL_MECHANISM = incompleteItem("incomplete_structural_mechanism");
    public static final DeferredItem<Item> AERO_MECHANISM = simpleItem("aero_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_AERO_MECHANISM = incompleteItem("incomplete_aero_mechanism");

    // --- Tiered Factory Gauge Items (placed onto Create's gauge block) ---
    public static final DeferredItem<TieredFactoryGaugeItem> CAST_IRON_FACTORY_GAUGE =
        ITEMS.register("cast_iron_factory_gauge", () -> new TieredFactoryGaugeItem(com.simibubi.create.AllBlocks.FACTORY_GAUGE.get(), new Item.Properties()));
    public static final DeferredItem<TieredFactoryGaugeItem> STEEL_FACTORY_GAUGE =
        ITEMS.register("steel_factory_gauge", () -> new TieredFactoryGaugeItem(com.simibubi.create.AllBlocks.FACTORY_GAUGE.get(), new Item.Properties()));
    public static final DeferredItem<TieredFactoryGaugeItem> TITANIUM_FACTORY_GAUGE =
        ITEMS.register("titanium_factory_gauge", () -> new TieredFactoryGaugeItem(com.simibubi.create.AllBlocks.FACTORY_GAUGE.get(), new Item.Properties()));

    static {
        TAB_ITEMS.add(CAST_IRON_FACTORY_GAUGE);
        TAB_ITEMS.add(STEEL_FACTORY_GAUGE);
        TAB_ITEMS.add(TITANIUM_FACTORY_GAUGE);
    }

    // --- Chain Conveyors ---
    public static final DeferredBlock<TieredChainConveyorBlock> CAST_IRON_CHAIN_CONVEYOR =
        blockWithItem("cast_iron_chain_conveyor", () -> new TieredChainConveyorBlock(casingProps(CasingTier.CAST_IRON).noOcclusion(), CasingTier.CAST_IRON, () -> CasingExpansion.CAST_IRON_CHAIN_CONVEYOR_BE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TieredChainConveyorBlockEntity>> CAST_IRON_CHAIN_CONVEYOR_BE =
        BLOCK_ENTITY_TYPES.register("cast_iron_chain_conveyor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TieredChainConveyorBlockEntity(CasingExpansion.CAST_IRON_CHAIN_CONVEYOR_BE.get(), pos, state, CasingTier.CAST_IRON),
            CAST_IRON_CHAIN_CONVEYOR.get()).build(null));

    public static final DeferredBlock<TieredChainConveyorBlock> STEEL_CHAIN_CONVEYOR =
        blockWithItem("steel_chain_conveyor", () -> new TieredChainConveyorBlock(casingProps(CasingTier.STEEL).noOcclusion(), CasingTier.STEEL, () -> CasingExpansion.STEEL_CHAIN_CONVEYOR_BE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TieredChainConveyorBlockEntity>> STEEL_CHAIN_CONVEYOR_BE =
        BLOCK_ENTITY_TYPES.register("steel_chain_conveyor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TieredChainConveyorBlockEntity(CasingExpansion.STEEL_CHAIN_CONVEYOR_BE.get(), pos, state, CasingTier.STEEL),
            STEEL_CHAIN_CONVEYOR.get()).build(null));

    public static final DeferredBlock<TieredChainConveyorBlock> TITANIUM_CHAIN_CONVEYOR =
        blockWithItem("titanium_chain_conveyor", () -> new TieredChainConveyorBlock(casingProps(CasingTier.TITANIUM).noOcclusion(), CasingTier.TITANIUM, () -> CasingExpansion.TITANIUM_CHAIN_CONVEYOR_BE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TieredChainConveyorBlockEntity>> TITANIUM_CHAIN_CONVEYOR_BE =
        BLOCK_ENTITY_TYPES.register("titanium_chain_conveyor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TieredChainConveyorBlockEntity(CasingExpansion.TITANIUM_CHAIN_CONVEYOR_BE.get(), pos, state, CasingTier.TITANIUM),
            TITANIUM_CHAIN_CONVEYOR.get()).build(null));

    // --- Chain Boosters ---
    public static final DeferredBlock<ChainBoosterBlock> STEEL_CHAIN_BOOSTER =
        blockWithItem("steel_chain_booster", () -> new ChainBoosterBlock(casingProps(CasingTier.STEEL), CasingTier.STEEL, () -> CasingExpansion.STEEL_CHAIN_BOOSTER_BE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChainBoosterBlockEntity>> STEEL_CHAIN_BOOSTER_BE =
        BLOCK_ENTITY_TYPES.register("steel_chain_booster", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ChainBoosterBlockEntity(CasingExpansion.STEEL_CHAIN_BOOSTER_BE.get(), pos, state, CasingTier.STEEL),
            STEEL_CHAIN_BOOSTER.get()).build(null));

    public static final DeferredBlock<ChainBoosterBlock> TITANIUM_CHAIN_BOOSTER =
        blockWithItem("titanium_chain_booster", () -> new ChainBoosterBlock(casingProps(CasingTier.TITANIUM), CasingTier.TITANIUM, () -> CasingExpansion.TITANIUM_CHAIN_BOOSTER_BE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChainBoosterBlockEntity>> TITANIUM_CHAIN_BOOSTER_BE =
        BLOCK_ENTITY_TYPES.register("titanium_chain_booster", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ChainBoosterBlockEntity(CasingExpansion.TITANIUM_CHAIN_BOOSTER_BE.get(), pos, state, CasingTier.TITANIUM),
            TITANIUM_CHAIN_BOOSTER.get()).build(null));

    // --- Factory Gauge Companion Blocks ---
    public static final DeferredBlock<CastIronGaugeBackplateBlock> CAST_IRON_GAUGE_BACKPLATE =
        blockWithItem("cast_iron_gauge_backplate", () -> new CastIronGaugeBackplateBlock(casingProps(CasingTier.CAST_IRON)));

    public static final DeferredBlock<SteelGaugeAggregatorBlock> STEEL_GAUGE_AGGREGATOR =
        blockWithItem("steel_gauge_aggregator", () -> new SteelGaugeAggregatorBlock(casingProps(CasingTier.STEEL)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelGaugeAggregatorBlockEntity>> STEEL_GAUGE_AGGREGATOR_BE =
        BLOCK_ENTITY_TYPES.register("steel_gauge_aggregator", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SteelGaugeAggregatorBlockEntity(CasingExpansion.STEEL_GAUGE_AGGREGATOR_BE.get(), pos, state),
            STEEL_GAUGE_AGGREGATOR.get()).build(null));

    public static final DeferredBlock<TitaniumGaugeControllerBlock> TITANIUM_GAUGE_CONTROLLER =
        blockWithItem("titanium_gauge_controller", () -> new TitaniumGaugeControllerBlock(casingProps(CasingTier.TITANIUM)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TitaniumGaugeControllerBlockEntity>> TITANIUM_GAUGE_CONTROLLER_BE =
        BLOCK_ENTITY_TYPES.register("titanium_gauge_controller", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TitaniumGaugeControllerBlockEntity(CasingExpansion.TITANIUM_GAUGE_CONTROLLER_BE.get(), pos, state),
            TITANIUM_GAUGE_CONTROLLER.get()).build(null));

    // --- Packagers & Heavy Repackager ---
    public static final DeferredBlock<TieredPackagerBlock> CAST_IRON_PACKAGER =
        blockWithItem("cast_iron_packager", () -> new TieredPackagerBlock(casingProps(CasingTier.CAST_IRON), CasingTier.CAST_IRON, () -> CasingExpansion.CAST_IRON_PACKAGER_BE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TieredPackagerBlockEntity>> CAST_IRON_PACKAGER_BE =
        BLOCK_ENTITY_TYPES.register("cast_iron_packager", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TieredPackagerBlockEntity(CasingExpansion.CAST_IRON_PACKAGER_BE.get(), pos, state, CasingTier.CAST_IRON, false),
            CAST_IRON_PACKAGER.get()).build(null));

    public static final DeferredBlock<TieredPackagerBlock> CAST_IRON_REPACKAGER =
        blockWithItem("cast_iron_repackager", () -> new TieredPackagerBlock(casingProps(CasingTier.CAST_IRON), CasingTier.CAST_IRON, () -> CasingExpansion.CAST_IRON_REPACKAGER_BE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TieredPackagerBlockEntity>> CAST_IRON_REPACKAGER_BE =
        BLOCK_ENTITY_TYPES.register("cast_iron_repackager", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TieredPackagerBlockEntity(CasingExpansion.CAST_IRON_REPACKAGER_BE.get(), pos, state, CasingTier.CAST_IRON, true),
            CAST_IRON_REPACKAGER.get()).build(null));

    public static final DeferredBlock<TieredPackagerBlock> STEEL_PACKAGER =
        blockWithItem("steel_packager", () -> new TieredPackagerBlock(casingProps(CasingTier.STEEL), CasingTier.STEEL, () -> CasingExpansion.STEEL_PACKAGER_BE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TieredPackagerBlockEntity>> STEEL_PACKAGER_BE =
        BLOCK_ENTITY_TYPES.register("steel_packager", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TieredPackagerBlockEntity(CasingExpansion.STEEL_PACKAGER_BE.get(), pos, state, CasingTier.STEEL, false),
            STEEL_PACKAGER.get()).build(null));

    public static final DeferredBlock<TieredPackagerBlock> TITANIUM_PACKAGER =
        blockWithItem("titanium_packager", () -> new TieredPackagerBlock(casingProps(CasingTier.TITANIUM), CasingTier.TITANIUM, () -> CasingExpansion.TITANIUM_PACKAGER_BE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TieredPackagerBlockEntity>> TITANIUM_PACKAGER_BE =
        BLOCK_ENTITY_TYPES.register("titanium_packager", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TieredPackagerBlockEntity(CasingExpansion.TITANIUM_PACKAGER_BE.get(), pos, state, CasingTier.TITANIUM, false),
            TITANIUM_PACKAGER.get()).build(null));

    // --- Packager Drives ---
    public static final DeferredBlock<TieredPackagerDriveBlock> STEEL_PACKAGER_DRIVE =
        blockWithItem("steel_packager_drive", () -> new TieredPackagerDriveBlock(casingProps(CasingTier.STEEL).noOcclusion(), CasingTier.STEEL, () -> CasingExpansion.STEEL_PACKAGER_DRIVE_BE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TieredPackagerDriveBlockEntity>> STEEL_PACKAGER_DRIVE_BE =
        BLOCK_ENTITY_TYPES.register("steel_packager_drive", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TieredPackagerDriveBlockEntity(CasingExpansion.STEEL_PACKAGER_DRIVE_BE.get(), pos, state, CasingTier.STEEL),
            STEEL_PACKAGER_DRIVE.get()).build(null));

    public static final DeferredBlock<TieredPackagerDriveBlock> TITANIUM_PACKAGER_DRIVE =
        blockWithItem("titanium_packager_drive", () -> new TieredPackagerDriveBlock(casingProps(CasingTier.TITANIUM).noOcclusion(), CasingTier.TITANIUM, () -> CasingExpansion.TITANIUM_PACKAGER_DRIVE_BE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TieredPackagerDriveBlockEntity>> TITANIUM_PACKAGER_DRIVE_BE =
        BLOCK_ENTITY_TYPES.register("titanium_packager_drive", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TieredPackagerDriveBlockEntity(CasingExpansion.TITANIUM_PACKAGER_DRIVE_BE.get(), pos, state, CasingTier.TITANIUM),
            TITANIUM_PACKAGER_DRIVE.get()).build(null));

    // --- Frogports ---
    public static final DeferredBlock<TieredFrogportBlock> CAST_IRON_FROGPORT =
        blockWithItem("cast_iron_frogport", () -> new TieredFrogportBlock(casingProps(CasingTier.CAST_IRON).noOcclusion(), CasingTier.CAST_IRON, () -> CasingExpansion.CAST_IRON_FROGPORT_BE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TieredFrogportBlockEntity>> CAST_IRON_FROGPORT_BE =
        BLOCK_ENTITY_TYPES.register("cast_iron_frogport", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TieredFrogportBlockEntity(CasingExpansion.CAST_IRON_FROGPORT_BE.get(), pos, state, CasingTier.CAST_IRON),
            CAST_IRON_FROGPORT.get()).build(null));

    public static final DeferredBlock<TieredFrogportBlock> STEEL_FROGPORT =
        blockWithItem("steel_frogport", () -> new TieredFrogportBlock(casingProps(CasingTier.STEEL).noOcclusion(), CasingTier.STEEL, () -> CasingExpansion.STEEL_FROGPORT_BE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TieredFrogportBlockEntity>> STEEL_FROGPORT_BE =
        BLOCK_ENTITY_TYPES.register("steel_frogport", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TieredFrogportBlockEntity(CasingExpansion.STEEL_FROGPORT_BE.get(), pos, state, CasingTier.STEEL),
            STEEL_FROGPORT.get()).build(null));

    public static final DeferredBlock<TieredFrogportBlock> TITANIUM_FROGPORT =
        blockWithItem("titanium_frogport", () -> new TieredFrogportBlock(casingProps(CasingTier.TITANIUM).noOcclusion(), CasingTier.TITANIUM, () -> CasingExpansion.TITANIUM_FROGPORT_BE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TieredFrogportBlockEntity>> TITANIUM_FROGPORT_BE =
        BLOCK_ENTITY_TYPES.register("titanium_frogport", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TieredFrogportBlockEntity(CasingExpansion.TITANIUM_FROGPORT_BE.get(), pos, state, CasingTier.TITANIUM),
            TITANIUM_FROGPORT.get()).build(null));

    // --- Frogport Dock, Package Buffer, Stock Bridge, Logistics Terminal ---
    public static final DeferredBlock<CastIronFrogportDockBlock> CAST_IRON_FROGPORT_DOCK =
        blockWithItem("cast_iron_frogport_dock", () -> new CastIronFrogportDockBlock(casingProps(CasingTier.CAST_IRON)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastIronFrogportDockBlockEntity>> CAST_IRON_FROGPORT_DOCK_BE =
        BLOCK_ENTITY_TYPES.register("cast_iron_frogport_dock", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CastIronFrogportDockBlockEntity(CasingExpansion.CAST_IRON_FROGPORT_DOCK_BE.get(), pos, state),
            CAST_IRON_FROGPORT_DOCK.get()).build(null));

    public static final DeferredBlock<SteelPackageBufferBlock> STEEL_PACKAGE_BUFFER =
        blockWithItem("steel_package_buffer", () -> new SteelPackageBufferBlock(casingProps(CasingTier.STEEL)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelPackageBufferBlockEntity>> STEEL_PACKAGE_BUFFER_BE =
        BLOCK_ENTITY_TYPES.register("steel_package_buffer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SteelPackageBufferBlockEntity(CasingExpansion.STEEL_PACKAGE_BUFFER_BE.get(), pos, state),
            STEEL_PACKAGE_BUFFER.get()).build(null));

    public static final DeferredBlock<SteelStockBridgeBlock> STEEL_STOCK_BRIDGE =
        blockWithItem("steel_stock_bridge", () -> new SteelStockBridgeBlock(casingProps(CasingTier.STEEL)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelStockBridgeBlockEntity>> STEEL_STOCK_BRIDGE_BE =
        BLOCK_ENTITY_TYPES.register("steel_stock_bridge", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SteelStockBridgeBlockEntity(CasingExpansion.STEEL_STOCK_BRIDGE_BE.get(), pos, state),
            STEEL_STOCK_BRIDGE.get()).build(null));

    public static final DeferredBlock<TitaniumLogisticsTerminalBlock> TITANIUM_LOGISTICS_TERMINAL =
        blockWithItem("titanium_logistics_terminal", () -> new TitaniumLogisticsTerminalBlock(casingProps(CasingTier.TITANIUM)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TitaniumLogisticsTerminalBlockEntity>> TITANIUM_LOGISTICS_TERMINAL_BE =
        BLOCK_ENTITY_TYPES.register("titanium_logistics_terminal", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TitaniumLogisticsTerminalBlockEntity(CasingExpansion.TITANIUM_LOGISTICS_TERMINAL_BE.get(), pos, state),
            TITANIUM_LOGISTICS_TERMINAL.get()).build(null));

    // --- 4 Cast Iron Machines ---
    public static final DeferredBlock<CastIronStabilizerBlock> CAST_IRON_STABILIZER =
        blockWithItem("cast_iron_stabilizer", () -> new CastIronStabilizerBlock(casingProps(CasingTier.CAST_IRON)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastIronStabilizerBlock.BE>> CAST_IRON_STABILIZER_BE =
        BLOCK_ENTITY_TYPES.register("cast_iron_stabilizer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CastIronStabilizerBlock.BE(CasingExpansion.CAST_IRON_STABILIZER_BE.get(), pos, state),
            CAST_IRON_STABILIZER.get()).build(null));

    public static final DeferredBlock<CastIronCompactorBlock> CAST_IRON_COMPACTOR =
        blockWithItem("cast_iron_compactor", () -> new CastIronCompactorBlock(casingProps(CasingTier.CAST_IRON)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastIronCompactorBlock.BE>> CAST_IRON_COMPACTOR_BE =
        BLOCK_ENTITY_TYPES.register("cast_iron_compactor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CastIronCompactorBlock.BE(CasingExpansion.CAST_IRON_COMPACTOR_BE.get(), pos, state),
            CAST_IRON_COMPACTOR.get()).build(null));

    public static final DeferredBlock<CastIronSlagSeparatorBlock> CAST_IRON_SLAG_SEPARATOR =
        blockWithItem("cast_iron_slag_separator", () -> new CastIronSlagSeparatorBlock(casingProps(CasingTier.CAST_IRON)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastIronSlagSeparatorBlock.BE>> CAST_IRON_SLAG_SEPARATOR_BE =
        BLOCK_ENTITY_TYPES.register("cast_iron_slag_separator", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CastIronSlagSeparatorBlock.BE(CasingExpansion.CAST_IRON_SLAG_SEPARATOR_BE.get(), pos, state),
            CAST_IRON_SLAG_SEPARATOR.get()).build(null));

    public static final DeferredBlock<CastIronSteamManifoldBlock> CAST_IRON_STEAM_MANIFOLD =
        blockWithItem("cast_iron_steam_manifold", () -> new CastIronSteamManifoldBlock(casingProps(CasingTier.CAST_IRON)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastIronSteamManifoldBlock.BE>> CAST_IRON_STEAM_MANIFOLD_BE =
        BLOCK_ENTITY_TYPES.register("cast_iron_steam_manifold", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CastIronSteamManifoldBlock.BE(CasingExpansion.CAST_IRON_STEAM_MANIFOLD_BE.get(), pos, state),
            CAST_IRON_STEAM_MANIFOLD.get()).build(null));

    // --- 4 Steel Machines ---
    public static final DeferredBlock<SteelHeavyGearboxBlock> STEEL_HEAVY_GEARBOX =
        blockWithItem("steel_heavy_gearbox", () -> new SteelHeavyGearboxBlock(casingProps(CasingTier.STEEL)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelHeavyGearboxBlock.BE>> STEEL_HEAVY_GEARBOX_BE =
        BLOCK_ENTITY_TYPES.register("steel_heavy_gearbox", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SteelHeavyGearboxBlock.BE(CasingExpansion.STEEL_HEAVY_GEARBOX_BE.get(), pos, state),
            STEEL_HEAVY_GEARBOX.get()).build(null));

    public static final DeferredBlock<SteelRotaryPackerBlock> STEEL_ROTARY_PACKER =
        blockWithItem("steel_rotary_packer", () -> new SteelRotaryPackerBlock(casingProps(CasingTier.STEEL)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelRotaryPackerBlock.BE>> STEEL_ROTARY_PACKER_BE =
        BLOCK_ENTITY_TYPES.register("steel_rotary_packer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SteelRotaryPackerBlock.BE(CasingExpansion.STEEL_ROTARY_PACKER_BE.get(), pos, state),
            STEEL_ROTARY_PACKER.get()).build(null));

    public static final DeferredBlock<SteelTubeLauncherBlock> STEEL_TUBE_LAUNCHER =
        blockWithItem("steel_tube_launcher", () -> new SteelTubeLauncherBlock(casingProps(CasingTier.STEEL)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelTubeLauncherBlock.BE>> STEEL_TUBE_LAUNCHER_BE =
        BLOCK_ENTITY_TYPES.register("steel_tube_launcher", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SteelTubeLauncherBlock.BE(CasingExpansion.STEEL_TUBE_LAUNCHER_BE.get(), pos, state),
            STEEL_TUBE_LAUNCHER.get()).build(null));

    public static final DeferredBlock<SteelLoadBalancerBlock> STEEL_LOAD_BALANCER =
        blockWithItem("steel_load_balancer", () -> new SteelLoadBalancerBlock(casingProps(CasingTier.STEEL)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelLoadBalancerBlock.BE>> STEEL_LOAD_BALANCER_BE =
        BLOCK_ENTITY_TYPES.register("steel_load_balancer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SteelLoadBalancerBlock.BE(CasingExpansion.STEEL_LOAD_BALANCER_BE.get(), pos, state),
            STEEL_LOAD_BALANCER.get()).build(null));

    // --- 4 Titanium Machines ---
    public static final DeferredBlock<TitaniumCentrifugalSorterBlock> TITANIUM_CENTRIFUGAL_SORTER =
        blockWithItem("titanium_centrifugal_sorter", () -> new TitaniumCentrifugalSorterBlock(casingProps(CasingTier.TITANIUM)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TitaniumCentrifugalSorterBlock.BE>> TITANIUM_CENTRIFUGAL_SORTER_BE =
        BLOCK_ENTITY_TYPES.register("titanium_centrifugal_sorter", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TitaniumCentrifugalSorterBlock.BE(CasingExpansion.TITANIUM_CENTRIFUGAL_SORTER_BE.get(), pos, state),
            TITANIUM_CENTRIFUGAL_SORTER.get()).build(null));

    public static final DeferredBlock<TitaniumKineticBoosterBlock> TITANIUM_KINETIC_BOOSTER =
        blockWithItem("titanium_kinetic_booster", () -> new TitaniumKineticBoosterBlock(casingProps(CasingTier.TITANIUM)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TitaniumKineticBoosterBlock.BE>> TITANIUM_KINETIC_BOOSTER_BE =
        BLOCK_ENTITY_TYPES.register("titanium_kinetic_booster", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TitaniumKineticBoosterBlock.BE(CasingExpansion.TITANIUM_KINETIC_BOOSTER_BE.get(), pos, state),
            TITANIUM_KINETIC_BOOSTER.get()).build(null));

    public static final DeferredBlock<TitaniumMicroAssemblerBlock> TITANIUM_MICRO_ASSEMBLER =
        blockWithItem("titanium_micro_assembler", () -> new TitaniumMicroAssemblerBlock(casingProps(CasingTier.TITANIUM)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TitaniumMicroAssemblerBlock.BE>> TITANIUM_MICRO_ASSEMBLER_BE =
        BLOCK_ENTITY_TYPES.register("titanium_micro_assembler", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TitaniumMicroAssemblerBlock.BE(CasingExpansion.TITANIUM_MICRO_ASSEMBLER_BE.get(), pos, state),
            TITANIUM_MICRO_ASSEMBLER.get()).build(null));

    public static final DeferredBlock<TitaniumCryoVaultBlock> TITANIUM_CRYO_VAULT =
        blockWithItem("titanium_cryo_vault", () -> new TitaniumCryoVaultBlock(casingProps(CasingTier.TITANIUM)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TitaniumCryoVaultBlock.BE>> TITANIUM_CRYO_VAULT_BE =
        BLOCK_ENTITY_TYPES.register("titanium_cryo_vault", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TitaniumCryoVaultBlock.BE(CasingExpansion.TITANIUM_CRYO_VAULT_BE.get(), pos, state),
            TITANIUM_CRYO_VAULT.get()).build(null));

    // --- Cosmetic Panels & Framed Glass ---
    public static final DeferredBlock<Block> CAST_IRON_PANEL =
        blockWithItem("cast_iron_panel", () -> new Block(casingProps(CasingTier.CAST_IRON)));
    public static final DeferredBlock<Block> STEEL_RIVETED_PANEL =
        blockWithItem("steel_riveted_panel", () -> new Block(casingProps(CasingTier.STEEL)));
    public static final DeferredBlock<Block> TITANIUM_RIBBED_PANEL =
        blockWithItem("titanium_ribbed_panel", () -> new Block(casingProps(CasingTier.TITANIUM)));

    public static final DeferredBlock<TransparentBlock> CAST_IRON_FRAMED_GLASS =
        blockWithItem("cast_iron_framed_glass", () -> new TransparentBlock(casingProps(CasingTier.CAST_IRON).noOcclusion().sound(SoundType.GLASS)));
    public static final DeferredBlock<TransparentBlock> STEEL_FRAMED_GLASS =
        blockWithItem("steel_framed_glass", () -> new TransparentBlock(casingProps(CasingTier.STEEL).noOcclusion().sound(SoundType.GLASS)));
    public static final DeferredBlock<TransparentBlock> TITANIUM_FRAMED_GLASS =
        blockWithItem("titanium_framed_glass", () -> new TransparentBlock(casingProps(CasingTier.TITANIUM).noOcclusion().sound(SoundType.GLASS)));

    // --- Display Sources (registered on Workshop.DISPLAY_SOURCES) ---
    public static final DeferredHolder<DisplaySource, CasingDisplaySources.ChainConveyorSource> CHAIN_CONVEYOR_DISPLAY =
        Workshop.DISPLAY_SOURCES.register("casing_chain_conveyor", CasingDisplaySources.ChainConveyorSource::new);
    public static final DeferredHolder<DisplaySource, CasingDisplaySources.GaugeAggregatorSource> GAUGE_AGGREGATOR_DISPLAY =
        Workshop.DISPLAY_SOURCES.register("steel_gauge_aggregator", CasingDisplaySources.GaugeAggregatorSource::new);
    public static final DeferredHolder<DisplaySource, CasingDisplaySources.GaugeControllerSource> GAUGE_CONTROLLER_DISPLAY =
        Workshop.DISPLAY_SOURCES.register("titanium_gauge_controller", CasingDisplaySources.GaugeControllerSource::new);
    public static final DeferredHolder<DisplaySource, CasingDisplaySources.PackageBufferSource> PACKAGE_BUFFER_DISPLAY =
        Workshop.DISPLAY_SOURCES.register("steel_package_buffer", CasingDisplaySources.PackageBufferSource::new);
    public static final DeferredHolder<DisplaySource, CasingDisplaySources.CryoVaultSource> CRYO_VAULT_DISPLAY =
        Workshop.DISPLAY_SOURCES.register("titanium_cryo_vault", CasingDisplaySources.CryoVaultSource::new);

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITY_TYPES.register(modEventBus);
    }

    public static void commonSetup() {
        // Stress values
        BlockStressValues.IMPACTS.register(CAST_IRON_CHAIN_CONVEYOR.get(), () -> CasingTier.CAST_IRON.chainStressImpact);
        BlockStressValues.IMPACTS.register(STEEL_CHAIN_CONVEYOR.get(), () -> CasingTier.STEEL.chainStressImpact);
        BlockStressValues.IMPACTS.register(TITANIUM_CHAIN_CONVEYOR.get(), () -> CasingTier.TITANIUM.chainStressImpact);

        BlockStressValues.IMPACTS.register(STEEL_PACKAGER_DRIVE.get(), () -> CasingTier.STEEL.driveStressImpact);
        BlockStressValues.IMPACTS.register(TITANIUM_PACKAGER_DRIVE.get(), () -> CasingTier.TITANIUM.driveStressImpact);

        BlockStressValues.IMPACTS.register(CAST_IRON_STABILIZER.get(), () -> 0.5);
        BlockStressValues.IMPACTS.register(CAST_IRON_COMPACTOR.get(), () -> 6.0);
        BlockStressValues.IMPACTS.register(CAST_IRON_SLAG_SEPARATOR.get(), () -> 4.0);
        BlockStressValues.IMPACTS.register(STEEL_HEAVY_GEARBOX.get(), () -> 0.5);
        BlockStressValues.IMPACTS.register(STEEL_ROTARY_PACKER.get(), () -> 4.0);
        BlockStressValues.IMPACTS.register(TITANIUM_KINETIC_BOOSTER.get(), () -> 1.0);
        BlockStressValues.IMPACTS.register(TITANIUM_MICRO_ASSEMBLER.get(), () -> 4.0);

        // Display Sources
        DisplaySource.BY_BLOCK.add(CAST_IRON_CHAIN_CONVEYOR.get(), CHAIN_CONVEYOR_DISPLAY.get());
        DisplaySource.BY_BLOCK.add(STEEL_CHAIN_CONVEYOR.get(), CHAIN_CONVEYOR_DISPLAY.get());
        DisplaySource.BY_BLOCK.add(TITANIUM_CHAIN_CONVEYOR.get(), CHAIN_CONVEYOR_DISPLAY.get());
        DisplaySource.BY_BLOCK.add(STEEL_CHAIN_BOOSTER.get(), CHAIN_CONVEYOR_DISPLAY.get());
        DisplaySource.BY_BLOCK.add(TITANIUM_CHAIN_BOOSTER.get(), CHAIN_CONVEYOR_DISPLAY.get());
        DisplaySource.BY_BLOCK.add(STEEL_GAUGE_AGGREGATOR.get(), GAUGE_AGGREGATOR_DISPLAY.get());
        DisplaySource.BY_BLOCK.add(TITANIUM_GAUGE_CONTROLLER.get(), GAUGE_CONTROLLER_DISPLAY.get());
        DisplaySource.BY_BLOCK.add(STEEL_PACKAGE_BUFFER.get(), PACKAGE_BUFFER_DISPLAY.get());
        DisplaySource.BY_BLOCK.add(TITANIUM_CRYO_VAULT.get(), CRYO_VAULT_DISPLAY.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Packagers
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CAST_IRON_PACKAGER_BE.get(), (be, side) -> be.inventory);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CAST_IRON_REPACKAGER_BE.get(), (be, side) -> be.inventory);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STEEL_PACKAGER_BE.get(), (be, side) -> be.inventory);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TITANIUM_PACKAGER_BE.get(), (be, side) -> be.inventory);

        // Frogports
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CAST_IRON_FROGPORT_BE.get(), (be, side) -> be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STEEL_FROGPORT_BE.get(), (be, side) -> be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TITANIUM_FROGPORT_BE.get(), (be, side) -> be.handler());

        // Logistics & Machines
        SteelPackageBufferBlockEntity.registerCapabilities(event, STEEL_PACKAGE_BUFFER_BE.get());
        CastIronCompactorBlock.BE.registerCapabilities(event, CAST_IRON_COMPACTOR_BE.get());
        CastIronSlagSeparatorBlock.BE.registerCapabilities(event, CAST_IRON_SLAG_SEPARATOR_BE.get());
        CastIronSteamManifoldBlock.BE.registerCapabilities(event, CAST_IRON_STEAM_MANIFOLD_BE.get());
        SteelTubeLauncherBlock.BE.registerCapabilities(event, STEEL_TUBE_LAUNCHER_BE.get());
        SteelLoadBalancerBlock.BE.registerCapabilities(event, STEEL_LOAD_BALANCER_BE.get());
        TitaniumCentrifugalSorterBlock.BE.registerCapabilities(event, TITANIUM_CENTRIFUGAL_SORTER_BE.get());
        TitaniumMicroAssemblerBlock.BE.registerCapabilities(event, TITANIUM_MICRO_ASSEMBLER_BE.get());
        TitaniumCryoVaultBlock.BE.registerCapabilities(event, TITANIUM_CRYO_VAULT_BE.get());
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return TAB_ITEMS;
    }

    private CasingExpansion() {}
}

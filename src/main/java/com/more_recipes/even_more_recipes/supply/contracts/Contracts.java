package com.more_recipes.even_more_recipes.supply.contracts;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import com.more_recipes.even_more_recipes.util.BlockKit;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

/** Supply Chain contracts: registration (guide {@code guide/systems/supply-chain.md}, "Contracts"). */
public final class Contracts {

    private static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ContractRef>> CONTRACT =
        COMPONENTS.registerComponentType("contract",
            builder -> builder.persistent(ContractRef.CODEC).networkSynchronized(ContractRef.STREAM_CODEC));

    public static final DeferredItem<ContractClipboardItem> CLIPBOARD = ITEMS.registerItem(
        "contract_clipboard", ContractClipboardItem::new, new Item.Properties().stacksTo(1));

    public static final DeferredItem<Item> VOUCHER = ITEMS.registerSimpleItem("freight_voucher");
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SealedCrateItem.Crate>> CRATE_DATA =
        COMPONENTS.registerComponentType("sealed_crate",
            builder -> builder.persistent(SealedCrateItem.Crate.CODEC)
                .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(SealedCrateItem.Crate.CODEC)));
    public static final DeferredItem<SealedCrateItem> CRATE = ITEMS.registerItem(
        "sealed_crate", SealedCrateItem::new, new Item.Properties().stacksTo(1));
    public static final BlockKit<PlayerOrderBoardBlock, PlayerOrderBoardBlockEntity> ORDERS = BlockKit
        .block("player_order_board", PlayerOrderBoardBlock::new, props(MapColor.COLOR_BLUE))
        .entity(PlayerOrderBoardBlockEntity::new)
        .items(PlayerOrderBoardBlockEntity::handler).tab();
    public static final BlockKit<CompanyLedgerBlock, CompanyLedgerBlockEntity> COMPANY = BlockKit
        .block("company_ledger", CompanyLedgerBlock::new, props(MapColor.COLOR_PURPLE))
        .entity(CompanyLedgerBlockEntity::new).tab();
    public static final BlockKit<IntermodalTerminalBlock, IntermodalTerminalBlockEntity> TERMINAL = BlockKit
        .block("intermodal_terminal", IntermodalTerminalBlock::new, props(MapColor.COLOR_GRAY))
        .entity(IntermodalTerminalBlockEntity::new)
        .items(be -> be.bay().items).fluids(be -> be.bay().fluids).tab();
    public static final BlockKit<TrolleyDockBlock, TrolleyDockBlockEntity> TROLLEY_DOCK = BlockKit
        .block("trolley_delivery_dock", TrolleyDockBlock::new, props(MapColor.COLOR_ORANGE))
        .entity(TrolleyDockBlockEntity::new)
        .items(be -> be.bay().items).fluids(be -> be.bay().fluids).tab();
    public static final BlockKit<HatchFeedBlock, HatchFeedBlockEntity> HATCH_FEED = BlockKit
        .block("hatch_feed_station", HatchFeedBlock::new, props(MapColor.COLOR_LIGHT_BLUE))
        .entity(HatchFeedBlockEntity::new).tab();
    public static final BlockKit<CompressedDockBlock, CompressedDockBlockEntity> COMPRESSED_DOCK = BlockKit
        .block("compressed_delivery_dock", CompressedDockBlock::new, props(MapColor.COLOR_RED))
        .entity(CompressedDockBlockEntity::new)
        .items(be -> be.bay().items).fluids(be -> be.bay().fluids).tab();
    public static final DeferredHolder<DisplaySource, ContractDisplaySources.Company> COMPANY_SOURCE =
        DISPLAY_SOURCES.register("company_ledger", ContractDisplaySources.Company::new);

    public static final DeferredBlock<FreightOfficeBlock> OFFICE = BLOCKS.registerBlock(
        "freight_office", p -> new FreightOfficeBlock(p, 0), props(MapColor.COLOR_BROWN));
    public static final DeferredBlock<FreightOfficeBlock> STEEL_OFFICE = BLOCKS.registerBlock(
        "steel_freight_office", p -> new FreightOfficeBlock(p, 1), props(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> STEEL_OFFICE_ITEM = ITEMS.registerSimpleBlockItem(STEEL_OFFICE);
    public static final DeferredBlock<FreightOfficeBlock> TITANIUM_OFFICE = BLOCKS.registerBlock(
        "titanium_freight_office", p -> new FreightOfficeBlock(p, 2), props(MapColor.COLOR_LIGHT_GRAY));
    public static final DeferredItem<BlockItem> TITANIUM_OFFICE_ITEM = ITEMS.registerSimpleBlockItem(TITANIUM_OFFICE);
    public static final DeferredItem<BlockItem> OFFICE_ITEM = ITEMS.registerSimpleBlockItem(OFFICE);

    public static final DeferredBlock<DeliveryDockBlock> DOCK = BLOCKS.registerBlock(
        "delivery_dock", DeliveryDockBlock::new, props(MapColor.COLOR_ORANGE));
    public static final DeferredItem<BlockItem> DOCK_ITEM = ITEMS.registerSimpleBlockItem(DOCK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DeliveryDockBlockEntity>> DOCK_BE =
        BLOCK_ENTITY_TYPES.register("delivery_dock",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new DeliveryDockBlockEntity(Contracts.DOCK_BE.get(), pos, state),
                DOCK.get()).build(null));

    public static final DeferredBlock<ContractBoardBlock> BOARD = BLOCKS.registerBlock(
        "contract_board", ContractBoardBlock::new, props(MapColor.COLOR_GREEN));
    public static final DeferredItem<BlockItem> BOARD_ITEM = ITEMS.registerSimpleBlockItem(BOARD);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ContractBoardBlockEntity>> BOARD_BE =
        BLOCK_ENTITY_TYPES.register("contract_board",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new ContractBoardBlockEntity(Contracts.BOARD_BE.get(), pos, state),
                BOARD.get()).build(null));

    public static final DeferredHolder<DisplaySource, ContractDisplaySources.Board> BOARD_SOURCE =
        DISPLAY_SOURCES.register("contract_board", ContractDisplaySources.Board::new);
    public static final DeferredHolder<DisplaySource, ContractDisplaySources.Dock> DOCK_SOURCE =
        DISPLAY_SOURCES.register("delivery_dock", ContractDisplaySources.Dock::new);

    private Contracts() {}

    private static BlockBehaviour.Properties props(MapColor colour) {
        return BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.COPPER_BLOCK).noOcclusion()
            .mapColor(colour).sound(SoundType.COPPER);
    }

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
        DISPLAY_SOURCES.register(modEventBus);
        modEventBus.addListener(ContractPackets::register);
        NeoForge.EVENT_BUS.addListener(ContractDefs::addReloadListeners);
    }

    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(BOARD.get(), BOARD_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPANY.block().get(), COMPANY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(TERMINAL.block().get(), DOCK_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_DOCK.block().get(), DOCK_SOURCE.get());
        DisplaySource.BY_BLOCK.add(DOCK.get(), DOCK_SOURCE.get());
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(OFFICE_ITEM, STEEL_OFFICE_ITEM, TITANIUM_OFFICE_ITEM, DOCK_ITEM, BOARD_ITEM, VOUCHER);
    }
}

package com.more_recipes.even_more_recipes.network;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.network.crate.CargoCrateItem;
import com.more_recipes.even_more_recipes.network.crate.CargoPackagerBlock;
import com.more_recipes.even_more_recipes.network.crate.CargoPackagerBlockEntity;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Network tier: logistics blocks crafted with the teal Network Mechanism (sequenced assembly on a Parallel
 * Mechanism). They make Create's package network keep up with the Parallel machines: Cargo Crates (27-slot packages)
 * and the heavy lane that carries them, the Production Port, the Smart Logistics Node and the Network Monitor.
 * No Compressed versions. Loading this class adds its entries to the shared registers.
 */
public final class NetworkTier {

    // Network Mechanism (recipe/sequenced_assembly/network_mechanism.json).
    public static final DeferredItem<Item> NETWORK_MECHANISM = ITEMS.registerSimpleItem("network_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_NETWORK_MECHANISM = ITEMS.registerItem(
        "incomplete_network_mechanism", SequencedAssemblyItem::new, new Item.Properties().stacksTo(1));

    // Cargo Crate: a 27-slot package (see crate/CargoCrates).
    public static final DeferredItem<CargoCrateItem> CARGO_CRATE = ITEMS.registerItem(
        "cargo_crate", CargoCrateItem::new, new Item.Properties().stacksTo(1));

    // Cargo Packager: a Compressed Packager that packs Cargo Crates.
    public static final DeferredBlock<CargoPackagerBlock> CARGO_PACKAGER = BLOCKS.registerBlock(
        "cargo_packager",
        CargoPackagerBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK)
            .noOcclusion()
            .isRedstoneConductor((state, level, pos) -> false)
            .mapColor(MapColor.COLOR_CYAN)
            .sound(SoundType.NETHERITE_BLOCK));

    public static final DeferredItem<BlockItem> CARGO_PACKAGER_ITEM = ITEMS.registerSimpleBlockItem(CARGO_PACKAGER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CargoPackagerBlockEntity>> CARGO_PACKAGER_BE =
        BLOCK_ENTITY_TYPES.register("cargo_packager",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CargoPackagerBlockEntity(NetworkTier.CARGO_PACKAGER_BE.get(), pos, state),
                CARGO_PACKAGER.get()).build(null));

    // Reinforced Chain: connects chain conveyors with a longer, faster link that carries crates (see chain/ReinforcedChains).
    public static final DeferredItem<Item> REINFORCED_CHAIN = ITEMS.registerSimpleItem("reinforced_chain");

    private NetworkTier() {}

    /** Called from the mod constructor. */
    public static void register(IEventBus modEventBus) {}

    /** Called inside commonSetup's enqueueWork. */
    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        CargoPackagerBlockEntity.registerCargoCapabilities(event, CARGO_PACKAGER_BE.get());
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> items = new ArrayList<>();
        items.add(NETWORK_MECHANISM);
        items.add(CARGO_PACKAGER_ITEM);
        items.add(REINFORCED_CHAIN);
        return items;
    }
}

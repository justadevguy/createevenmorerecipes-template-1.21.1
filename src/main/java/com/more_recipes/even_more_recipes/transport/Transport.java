package com.more_recipes.even_more_recipes.transport;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.millworks.conveyance.Conveyance;
import com.more_recipes.even_more_recipes.mixin.BrassTunnelBlockEntityAccessor;
import com.more_recipes.even_more_recipes.transport.belt.TierBeltConnectorItem;
import com.more_recipes.even_more_recipes.transport.chute.TierChuteBlock;
import com.more_recipes.even_more_recipes.transport.chute.TierChuteBlockEntity;
import com.more_recipes.even_more_recipes.transport.chute.TierChuteItem;
import com.more_recipes.even_more_recipes.transport.chute.TierSmartChuteBlock;
import com.more_recipes.even_more_recipes.transport.chute.TierSmartChuteBlockEntity;
import com.more_recipes.even_more_recipes.transport.router.RouterBlock;
import com.more_recipes.even_more_recipes.transport.router.RouterBlockEntity;
import com.more_recipes.even_more_recipes.transport.router.RouterKind;
import com.more_recipes.even_more_recipes.transport.router.StackSensorBlock;
import com.more_recipes.even_more_recipes.transport.router.StackSensorBlockEntity;
import com.more_recipes.even_more_recipes.transport.funnel.TierBeltFunnelBlock;
import com.more_recipes.even_more_recipes.transport.funnel.TierFunnelBlock;
import com.more_recipes.even_more_recipes.transport.funnel.TierFunnelBlockEntity;
import com.more_recipes.even_more_recipes.transport.tunnel.TierTunnelBlock;
import com.more_recipes.even_more_recipes.transport.tunnel.TierTunnelBlockEntity;
import com.more_recipes.even_more_recipes.transport.depot.TierDepotBlock;
import com.more_recipes.even_more_recipes.transport.depot.TierDepotBlockEntity;
import com.more_recipes.even_more_recipes.transport.vault.LockedVaultBlock;
import com.more_recipes.even_more_recipes.transport.vault.LockedVaultBlockEntity;
import com.more_recipes.even_more_recipes.transport.vault.TierVaultBlock;
import com.more_recipes.even_more_recipes.transport.vault.TierVaultBlockEntity;
import com.more_recipes.even_more_recipes.transport.vault.TierVaultItem;
import com.more_recipes.even_more_recipes.transport.vault.VaultDisplaySource;
import com.more_recipes.even_more_recipes.transport.vault.VaultInterfaceBlock;
import com.more_recipes.even_more_recipes.transport.vault.VaultInterfaceBlockEntity;
import com.more_recipes.even_more_recipes.transport.vault.VaultSorterBlock;
import com.more_recipes.even_more_recipes.transport.vault.VaultSorterBlockEntity;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.simibubi.create.AllDisplaySources;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.content.logistics.funnel.FunnelItem;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Transportation and Storage update: Bronze, Cast Iron, Steel, Titanium and Blazesteel tiers of Create's chutes, funnels,
 * tunnels, belts, vaults and depots. See {@code guide/systems/transport.md}. (The Steel Chute is registered by Millworks'
 * Conveyance; the other four chutes are here.)
 */
public final class Transport {

    public static final Map<TransportTier, DeferredBlock<TierChuteBlock>> CHUTES = new EnumMap<>(TransportTier.class);
    public static final Map<TransportTier, DeferredItem<TierChuteItem>> CHUTE_ITEMS = new EnumMap<>(TransportTier.class);
    public static final Map<TransportTier, DeferredHolder<BlockEntityType<?>, BlockEntityType<TierChuteBlockEntity>>> CHUTE_BES =
        new EnumMap<>(TransportTier.class);

    public static final Map<TransportTier, DeferredBlock<TierFunnelBlock>> FUNNELS = new EnumMap<>(TransportTier.class);
    public static final Map<TransportTier, DeferredBlock<TierBeltFunnelBlock>> BELT_FUNNELS = new EnumMap<>(TransportTier.class);
    public static final Map<TransportTier, DeferredItem<FunnelItem>> FUNNEL_ITEMS = new EnumMap<>(TransportTier.class);
    public static final Map<TransportTier, DeferredHolder<BlockEntityType<?>, BlockEntityType<TierFunnelBlockEntity>>> FUNNEL_BES =
        new EnumMap<>(TransportTier.class);

    public static final Map<TransportTier, DeferredBlock<TierTunnelBlock>> TUNNELS = new EnumMap<>(TransportTier.class);
    public static final Map<TransportTier, DeferredItem<BeltTunnelItem>> TUNNEL_ITEMS = new EnumMap<>(TransportTier.class);
    public static final Map<TransportTier, DeferredHolder<BlockEntityType<?>, BlockEntityType<TierTunnelBlockEntity>>> TUNNEL_BES =
        new EnumMap<>(TransportTier.class);

    public static final Map<TransportTier, DeferredItem<TierBeltConnectorItem>> BELT_CONNECTORS = new EnumMap<>(TransportTier.class);

    public static final Map<TransportTier, DeferredBlock<TierVaultBlock>> VAULTS = new EnumMap<>(TransportTier.class);
    public static final Map<TransportTier, DeferredItem<TierVaultItem>> VAULT_ITEMS = new EnumMap<>(TransportTier.class);
    public static final Map<TransportTier, DeferredHolder<BlockEntityType<?>, BlockEntityType<TierVaultBlockEntity>>> VAULT_BES =
        new EnumMap<>(TransportTier.class);
    public static final Map<TransportTier, DeferredBlock<TierSmartChuteBlock>> SMART_CHUTES = new EnumMap<>(TransportTier.class);
    public static final Map<TransportTier, DeferredItem<TierChuteItem>> SMART_CHUTE_ITEMS = new EnumMap<>(TransportTier.class);
    public static final Map<TransportTier, DeferredHolder<BlockEntityType<?>, BlockEntityType<TierSmartChuteBlockEntity>>> SMART_CHUTE_BES =
        new EnumMap<>(TransportTier.class);
    public static final Map<RouterKind, DeferredBlock<RouterBlock>> ROUTERS = new EnumMap<>(RouterKind.class);
    public static final Map<RouterKind, DeferredItem<BlockItem>> ROUTER_ITEMS = new EnumMap<>(RouterKind.class);
    public static final Map<RouterKind, DeferredHolder<BlockEntityType<?>, BlockEntityType<RouterBlockEntity>>> ROUTER_BES =
        new EnumMap<>(RouterKind.class);
    public static final DeferredBlock<StackSensorBlock> STACK_SENSOR;
    public static final DeferredItem<BlockItem> STACK_SENSOR_ITEM;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StackSensorBlockEntity>> STACK_SENSOR_BE;
    public static final DeferredBlock<LockedVaultBlock> LOCKED_VAULT;
    public static final DeferredItem<TierVaultItem> LOCKED_VAULT_ITEM;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LockedVaultBlockEntity>> LOCKED_VAULT_BE;

    public static final Map<TransportTier, DeferredBlock<TierDepotBlock>> DEPOTS = new EnumMap<>(TransportTier.class);
    public static final Map<TransportTier, DeferredItem<BlockItem>> DEPOT_ITEMS = new EnumMap<>(TransportTier.class);
    public static final Map<TransportTier, DeferredHolder<BlockEntityType<?>, BlockEntityType<TierDepotBlockEntity>>> DEPOT_BES =
        new EnumMap<>(TransportTier.class);

    public static final DeferredBlock<VaultInterfaceBlock> VAULT_INTERFACE;
    public static final DeferredItem<BlockItem> VAULT_INTERFACE_ITEM;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VaultInterfaceBlockEntity>> VAULT_INTERFACE_BE;
    public static final DeferredBlock<VaultSorterBlock> VAULT_SORTER;
    public static final DeferredItem<BlockItem> VAULT_SORTER_ITEM;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VaultSorterBlockEntity>> VAULT_SORTER_BE;
    public static final DeferredHolder<DisplaySource, VaultDisplaySource> VAULT_DISPLAY_SOURCE =
        Workshop.DISPLAY_SOURCES.register("vault", VaultDisplaySource::new);

    static {
        for (TransportTier tier : TransportTier.values()) {
            // chutes (the Steel Chute is Millworks')
            if (tier != TransportTier.STEEL) {
                var chuteBe = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(tier.id("chute"), () -> BlockEntityType.Builder.of(
                    (pos, state) -> new TierChuteBlockEntity(CHUTE_BES.get(tier).get(), pos, state, tier),
                    CHUTES.get(tier).get()).build(null));
                CHUTE_BES.put(tier, chuteBe);
                CHUTES.put(tier, CreateEvenMoreRecipes.BLOCKS.registerBlock(tier.id("chute"),
                    p -> new TierChuteBlock(p, tier, CHUTE_BES.get(tier)), tier.properties().noOcclusion()));
                CHUTE_ITEMS.put(tier, CreateEvenMoreRecipes.ITEMS.registerItem(tier.id("chute"),
                    p -> new TierChuteItem(CHUTES.get(tier).get(), p)));
            }

            // filtered chutes (Create's Smart Chute at the tier's speed)
            var smartBe = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(tier.id("filtered_chute"), () -> BlockEntityType.Builder.of(
                (pos, state) -> new TierSmartChuteBlockEntity(SMART_CHUTE_BES.get(tier).get(), pos, state, tier),
                SMART_CHUTES.get(tier).get()).build(null));
            SMART_CHUTE_BES.put(tier, smartBe);
            SMART_CHUTES.put(tier, CreateEvenMoreRecipes.BLOCKS.registerBlock(tier.id("filtered_chute"),
                p -> new TierSmartChuteBlock(p, tier, SMART_CHUTE_BES.get(tier)), tier.properties().noOcclusion()));
            SMART_CHUTE_ITEMS.put(tier, CreateEvenMoreRecipes.ITEMS.registerItem(tier.id("filtered_chute"),
                p -> new TierChuteItem(SMART_CHUTES.get(tier).get(), p)));

            // funnels: the wall / floor funnel, its belt shape, one block entity type for both
            var funnelBe = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(tier.id("funnel"), () -> BlockEntityType.Builder.of(
                (pos, state) -> new TierFunnelBlockEntity(FUNNEL_BES.get(tier).get(), pos, state, tier),
                FUNNELS.get(tier).get(), BELT_FUNNELS.get(tier).get()).build(null));
            FUNNEL_BES.put(tier, funnelBe);
            FUNNELS.put(tier, CreateEvenMoreRecipes.BLOCKS.registerBlock(tier.id("funnel"),
                p -> new TierFunnelBlock(p, tier, () -> BELT_FUNNELS.get(tier).get(), FUNNEL_BES.get(tier)),
                tier.properties().noOcclusion()));
            BELT_FUNNELS.put(tier, CreateEvenMoreRecipes.BLOCKS.registerBlock(tier.id("belt_funnel"),
                p -> new TierBeltFunnelBlock(p, FUNNELS.get(tier), FUNNEL_BES.get(tier)), tier.properties().noOcclusion()));
            FUNNEL_ITEMS.put(tier, CreateEvenMoreRecipes.ITEMS.registerItem(tier.id("funnel"),
                p -> new FunnelItem(FUNNELS.get(tier).get(), p)));

            // belts: a Belt Connector per tier (the belts are Create's, with the tier on their block entity)
            BELT_CONNECTORS.put(tier, CreateEvenMoreRecipes.ITEMS.registerItem(tier.id("belt_connector"),
                p -> new TierBeltConnectorItem(p, tier)));

            // vaults
            var vaultBe = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(tier.id("vault"), () -> BlockEntityType.Builder.of(
                (pos, state) -> new TierVaultBlockEntity(VAULT_BES.get(tier).get(), pos, state, tier), VAULTS.get(tier).get()).build(null));
            VAULT_BES.put(tier, vaultBe);
            VAULTS.put(tier, CreateEvenMoreRecipes.BLOCKS.registerBlock(tier.id("vault"),
                p -> new TierVaultBlock(p, tier, VAULT_BES.get(tier)), tier.properties().sound(SoundType.NETHERITE_BLOCK).explosionResistance(1200)));
            VAULT_ITEMS.put(tier, CreateEvenMoreRecipes.ITEMS.registerItem(tier.id("vault"),
                p -> new TierVaultItem(VAULTS.get(tier).get(), p)));

            // depots
            var depotBe = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(tier.id("depot"), () -> BlockEntityType.Builder.of(
                (pos, state) -> new TierDepotBlockEntity(DEPOT_BES.get(tier).get(), pos, state, tier), DEPOTS.get(tier).get()).build(null));
            DEPOT_BES.put(tier, depotBe);
            DEPOTS.put(tier, CreateEvenMoreRecipes.BLOCKS.registerBlock(tier.id("depot"),
                p -> new TierDepotBlock(p, tier, DEPOT_BES.get(tier)), tier.properties()));
            DEPOT_ITEMS.put(tier, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(DEPOTS.get(tier)));

            // tunnels
            var tunnelBe = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(tier.id("tunnel"), () -> BlockEntityType.Builder.of(
                (pos, state) -> new TierTunnelBlockEntity(TUNNEL_BES.get(tier).get(), pos, state, tier),
                TUNNELS.get(tier).get()).build(null));
            TUNNEL_BES.put(tier, tunnelBe);
            TUNNELS.put(tier, CreateEvenMoreRecipes.BLOCKS.registerBlock(tier.id("tunnel"),
                p -> new TierTunnelBlock(p, tier, TUNNEL_BES.get(tier)), tier.properties().noOcclusion()));
            TUNNEL_ITEMS.put(tier, CreateEvenMoreRecipes.ITEMS.registerItem(tier.id("tunnel"),
                p -> new BeltTunnelItem(TUNNELS.get(tier).get(), p)));
        }
    }

    static {
        LOCKED_VAULT = CreateEvenMoreRecipes.BLOCKS.registerBlock("locked_vault",
            p -> new LockedVaultBlock(p, TransportTier.STEEL, Transport::lockedVaultBe), TransportTier.STEEL.properties()
                .sound(SoundType.NETHERITE_BLOCK).explosionResistance(1200));
        LOCKED_VAULT_BE = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("locked_vault", () -> BlockEntityType.Builder.of(
            (pos, state) -> new LockedVaultBlockEntity(lockedVaultBe(), pos, state), LOCKED_VAULT.get()).build(null));
        LOCKED_VAULT_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem("locked_vault", p -> new TierVaultItem(LOCKED_VAULT.get(), p));

        VAULT_INTERFACE = CreateEvenMoreRecipes.BLOCKS.registerBlock("vault_interface", VaultInterfaceBlock::new,
            TransportTier.STEEL.properties().noOcclusion());
        VAULT_INTERFACE_BE = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("vault_interface", () -> BlockEntityType.Builder.of(
            (pos, state) -> new VaultInterfaceBlockEntity(vaultInterfaceBe(), pos, state), VAULT_INTERFACE.get()).build(null));
        VAULT_INTERFACE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(VAULT_INTERFACE);
        VAULT_SORTER = CreateEvenMoreRecipes.BLOCKS.registerBlock("vault_sorter", VaultSorterBlock::new, TransportTier.STEEL.properties().noOcclusion());
        VAULT_SORTER_BE = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("vault_sorter", () -> BlockEntityType.Builder.of(
            (pos, state) -> new VaultSorterBlockEntity(vaultSorterBe(), pos, state), VAULT_SORTER.get()).build(null));
        VAULT_SORTER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(VAULT_SORTER);
    }

    static {
        for (RouterKind kind : RouterKind.values()) {
            var be = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(kind.id, () -> BlockEntityType.Builder.of(
                (pos, state) -> new RouterBlockEntity(ROUTER_BES.get(kind).get(), pos, state, kind), ROUTERS.get(kind).get()).build(null));
            ROUTER_BES.put(kind, be);
            ROUTERS.put(kind, CreateEvenMoreRecipes.BLOCKS.registerBlock(kind.id, p -> new RouterBlock(p, kind),
                TransportTier.STEEL.properties().noOcclusion()));
            ROUTER_ITEMS.put(kind, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ROUTERS.get(kind)));
        }
        STACK_SENSOR = CreateEvenMoreRecipes.BLOCKS.registerBlock("stack_counter_sensor", StackSensorBlock::new, TransportTier.STEEL.properties().noOcclusion());
        STACK_SENSOR_BE = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("stack_counter_sensor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new StackSensorBlockEntity(stackSensorBe(), pos, state), STACK_SENSOR.get()).build(null));
        STACK_SENSOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STACK_SENSOR);
    }

    private static BlockEntityType<StackSensorBlockEntity> stackSensorBe() {
        return STACK_SENSOR_BE.get();
    }

    private static BlockEntityType<LockedVaultBlockEntity> lockedVaultBe() {
        return LOCKED_VAULT_BE.get();
    }

    private static BlockEntityType<VaultInterfaceBlockEntity> vaultInterfaceBe() {
        return VAULT_INTERFACE_BE.get();
    }

    private static BlockEntityType<VaultSorterBlockEntity> vaultSorterBe() {
        return VAULT_SORTER_BE.get();
    }

    private Transport() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(net.neoforged.bus.api.IEventBus modEventBus) {}

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        for (TransportTier tier : TransportTier.values()) {
            MountedItemStorageType.REGISTRY.register(VAULTS.get(tier).get(), AllMountedStorageTypes.VAULT.get());
            MountedItemStorageType.REGISTRY.register(DEPOTS.get(tier).get(), AllMountedStorageTypes.DEPOT.get());
            DisplaySource.BY_BLOCK.add(VAULTS.get(tier).get(), VAULT_DISPLAY_SOURCE.get());
            DisplaySource.BY_BLOCK.add(DEPOTS.get(tier).get(), AllDisplaySources.ITEM_NAMES.get());
        }
        MountedItemStorageType.REGISTRY.register(LOCKED_VAULT.get(), AllMountedStorageTypes.VAULT.get());
        DisplaySource.BY_BLOCK.add(LOCKED_VAULT.get(), VAULT_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (TransportTier tier : TransportTier.values()) {
            if (tier != TransportTier.STEEL)
                event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CHUTE_BES.get(tier).get(), (be, side) -> be.handler());
            TierVaultBlockEntity.registerCapabilities(event, VAULT_BES.get(tier).get());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DEPOT_BES.get(tier).get(), (be, side) -> TierDepotBlockEntity.handler(be));
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TUNNEL_BES.get(tier).get(),
                (be, side) -> ((BrassTunnelBlockEntityAccessor) be).createevenmorerecipes$tunnelCapability());
        }
        for (TransportTier tier : TransportTier.values())
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SMART_CHUTE_BES.get(tier).get(), (be, side) -> be.handler());
        for (RouterKind kind : RouterKind.values())
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ROUTER_BES.get(kind).get(), (be, side) -> be.handlerFor(side));
        TierVaultBlockEntity.registerCapabilities(event, LOCKED_VAULT_BE.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VAULT_INTERFACE_BE.get(), (be, side) -> be.filtered());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new java.util.ArrayList<>();
        for (TransportTier tier : TransportTier.values()) {
            if (tier == TransportTier.STEEL)
                items.add(new ItemStack(Conveyance.STEEL_CHUTE_ITEM.get()));
            else
                items.add(new ItemStack(CHUTE_ITEMS.get(tier).get()));
            items.add(new ItemStack(SMART_CHUTE_ITEMS.get(tier).get()));
            for (DeferredItem<? extends Item> item : List.of(FUNNEL_ITEMS.get(tier), TUNNEL_ITEMS.get(tier), BELT_CONNECTORS.get(tier),
                VAULT_ITEMS.get(tier), DEPOT_ITEMS.get(tier)))
                items.add(new ItemStack(item.get()));
        }
        for (DeferredItem<? extends Item> item : List.of(LOCKED_VAULT_ITEM, VAULT_INTERFACE_ITEM, VAULT_SORTER_ITEM, STACK_SENSOR_ITEM))
            items.add(new ItemStack(item.get()));
        for (RouterKind kind : RouterKind.values())
            items.add(new ItemStack(ROUTER_ITEMS.get(kind).get()));
        return items;
    }
}

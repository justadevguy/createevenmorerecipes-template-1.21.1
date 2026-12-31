package com.more_recipes.even_more_recipes.logext;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.logext.gauge.GaugeDialBlockEntity;
import com.more_recipes.even_more_recipes.logext.gauge.GaugeEcoBlockEntity;
import com.more_recipes.even_more_recipes.logext.gauge.GaugeGateBlockEntity;
import com.more_recipes.even_more_recipes.logext.gauge.GaugeGuardBlockEntity;
import com.more_recipes.even_more_recipes.logext.gauge.GaugeLedgerBlockEntity;
import com.more_recipes.even_more_recipes.logext.gauge.GaugeOutputBlockEntity;
import com.more_recipes.even_more_recipes.logext.gauge.GaugePriorities;
import com.more_recipes.even_more_recipes.logext.gauge.GaugePriorityBlockEntity;
import com.more_recipes.even_more_recipes.logext.hub.HubDisplaySource;
import com.more_recipes.even_more_recipes.logext.hub.LogExtHubBlock;
import com.more_recipes.even_more_recipes.logext.hub.LogExtHubBlockEntity;
import com.more_recipes.even_more_recipes.logext.link.LinkAddressBlockEntity;
import com.more_recipes.even_more_recipes.logext.link.LinkAlarmBlockEntity;
import com.more_recipes.even_more_recipes.logext.link.LinkFilterBlockEntity;
import com.more_recipes.even_more_recipes.logext.link.LinkGateBlockEntity;
import com.more_recipes.even_more_recipes.logext.link.LinkLedgerBlockEntity;
import com.more_recipes.even_more_recipes.logext.link.LinkQuotaBlockEntity;
import com.more_recipes.even_more_recipes.logext.link.LinkReserveBlockEntity;
import com.more_recipes.even_more_recipes.logext.vault.VaultEjectorBlockEntity;
import com.more_recipes.even_more_recipes.logext.vault.VaultFilterBlockEntity;
import com.more_recipes.even_more_recipes.logext.vault.VaultLabelBlockEntity;
import com.more_recipes.even_more_recipes.logext.vault.VaultOverflowBlockEntity;
import com.more_recipes.even_more_recipes.logext.vault.VaultTidyBlockEntity;
import com.more_recipes.even_more_recipes.logext.vault.VaultVoidBlockEntity;
import com.more_recipes.even_more_recipes.logext.vault.VaultLedgerBlockEntity;
import com.more_recipes.even_more_recipes.logext.vault.VaultLedgerDisplaySource;
import com.more_recipes.even_more_recipes.logext.vault.VaultLockBlockEntity;
import com.more_recipes.even_more_recipes.logext.vault.VaultMagnetBlockEntity;
import com.more_recipes.even_more_recipes.logext.vault.VaultStackBlockEntity;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Logistics Extensions update (guide: {@code guide/systems/logistics-extensions.md}): passive plates that bolt onto a
 * vault, a Stock Link or a Factory Gauge and change what it does. Chat 1 registers the framework and the vault
 * extensions: Vault Stack I to III, Vault Filter, Vault Lock, Vault Magnet I to III and Vault Ledger. Chat 2 adds the
 * Vault Label, Void, Tidy, Ejector and Overflow and the Extension Copier item. Chat 3 adds the Stock Link extensions (Link Filter, Reserve, Gate, Quota, Ledger, Address). Chat 4 adds the Factory Gauge
 * extensions (Gauge Gate, Eco, Dial, Output, Ledger, Priority). Chat 5 adds the Link Alarm, Gauge Guard, Extension Readout
 * Gauge, the Compressed Hub (a cube, not a plate: {@link LogExtHubBlock}) and the eight Extension Rack decor blocks. Each plate has its
 * own block entity type (the repo's pattern), registered by {@link #add}.
 */
public final class LogExt {

    /** One registered extension block. */
    public record Entry(String id, LogExtKind kind, DeferredBlock<? extends LogExtBlock> block, DeferredItem<BlockItem> item,
                        DeferredHolder<BlockEntityType<?>, ? extends BlockEntityType<? extends LogExtBlockEntity>> type) {}

    private static final List<Entry> ALL = new ArrayList<>();

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, LogExtDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("logext", LogExtDisplaySource::new);
    public static final DeferredHolder<DisplaySource, VaultLedgerDisplaySource> LEDGER_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("vault_ledger", VaultLedgerDisplaySource::new);
    public static final DeferredHolder<DisplaySource, LedgerDisplaySource> LINK_LEDGER_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("link_ledger", LedgerDisplaySource::new);
    public static final DeferredHolder<DisplaySource, LedgerDisplaySource> GAUGE_LEDGER_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("gauge_ledger", LedgerDisplaySource::new);

    // Chat 1: the vault extensions.
    public static final Entry VAULT_STACK_I = add("vault_stack_i", LogExtKind.VAULT, false,
        (t, p, s) -> new VaultStackBlockEntity(t, p, s, VaultStackBlockEntity.MULTIPLIERS[0]));
    public static final Entry VAULT_STACK_II = add("vault_stack_ii", LogExtKind.VAULT, false,
        (t, p, s) -> new VaultStackBlockEntity(t, p, s, VaultStackBlockEntity.MULTIPLIERS[1]));
    public static final Entry VAULT_STACK_III = add("vault_stack_iii", LogExtKind.VAULT, false,
        (t, p, s) -> new VaultStackBlockEntity(t, p, s, VaultStackBlockEntity.MULTIPLIERS[2]));
    public static final Entry VAULT_FILTER = add("vault_filter", LogExtKind.VAULT, false, VaultFilterBlockEntity::new);
    public static final Entry VAULT_LOCK = add("vault_lock", LogExtKind.VAULT, true, VaultLockBlockEntity::new);
    public static final Entry VAULT_MAGNET_I = add("vault_magnet_i", LogExtKind.VAULT, false,
        (t, p, s) -> new VaultMagnetBlockEntity(t, p, s, VaultMagnetBlockEntity.RADII[0]));
    public static final Entry VAULT_MAGNET_II = add("vault_magnet_ii", LogExtKind.VAULT, false,
        (t, p, s) -> new VaultMagnetBlockEntity(t, p, s, VaultMagnetBlockEntity.RADII[1]));
    public static final Entry VAULT_MAGNET_III = add("vault_magnet_iii", LogExtKind.VAULT, false,
        (t, p, s) -> new VaultMagnetBlockEntity(t, p, s, VaultMagnetBlockEntity.RADII[2]));
    public static final Entry VAULT_LEDGER = add("vault_ledger", LogExtKind.VAULT, false, VaultLedgerBlockEntity::new);

    // Chat 2: vault extras and the Extension Copier.
    public static final Entry VAULT_LABEL = add("vault_label", LogExtKind.VAULT, false, VaultLabelBlockEntity::new);
    public static final Entry VAULT_VOID = add("vault_void", LogExtKind.VAULT, false, VaultVoidBlockEntity::new);
    public static final Entry VAULT_TIDY = add("vault_tidy", LogExtKind.VAULT, true, VaultTidyBlockEntity::new);
    public static final Entry VAULT_EJECTOR = add("vault_ejector", LogExtKind.VAULT, true, VaultEjectorBlockEntity::new);
    public static final Entry VAULT_OVERFLOW = add("vault_overflow", LogExtKind.VAULT, false, VaultOverflowBlockEntity::new);

    // Chat 3: the Stock Link extensions.
    public static final Entry LINK_FILTER = add("link_filter", LogExtKind.LINK, false, LinkFilterBlockEntity::new);
    public static final Entry LINK_RESERVE = add("link_reserve", LogExtKind.LINK, false, LinkReserveBlockEntity::new);
    public static final Entry LINK_GATE = add("link_gate", LogExtKind.LINK, true, LinkGateBlockEntity::new);
    public static final Entry LINK_QUOTA = add("link_quota", LogExtKind.LINK, false, LinkQuotaBlockEntity::new);
    public static final Entry LINK_LEDGER = add("link_ledger", LogExtKind.LINK, true, LinkLedgerBlockEntity::new);
    public static final Entry LINK_ADDRESS = add("link_address", LogExtKind.LINK, false, LinkAddressBlockEntity::new);

    // Chat 4: the Factory Gauge extensions.
    public static final Entry GAUGE_GATE = add("gauge_gate", LogExtKind.GAUGE, Shape.LOCK, GaugeGateBlockEntity::new);
    public static final Entry GAUGE_ECO = add("gauge_eco", LogExtKind.GAUGE, Shape.PLAIN, GaugeEcoBlockEntity::new);
    public static final Entry GAUGE_DIAL = add("gauge_dial", LogExtKind.GAUGE, Shape.PLAIN, GaugeDialBlockEntity::new);
    public static final Entry GAUGE_OUTPUT = add("gauge_output", LogExtKind.GAUGE, Shape.SIGNAL, GaugeOutputBlockEntity::new);
    public static final Entry GAUGE_LEDGER = add("gauge_ledger", LogExtKind.GAUGE, Shape.LOCK, GaugeLedgerBlockEntity::new);
    public static final Entry GAUGE_PRIORITY = add("gauge_priority", LogExtKind.GAUGE, Shape.PLAIN, GaugePriorityBlockEntity::new);

    // Chat 5: cross-host plates, the Compressed Hub and the Extension Rack decor.
    public static final Entry LINK_ALARM = add("link_alarm", LogExtKind.LINK, Shape.SIGNAL, LinkAlarmBlockEntity::new);
    public static final Entry GAUGE_GUARD = add("gauge_guard", LogExtKind.GAUGE, Shape.PLAIN, GaugeGuardBlockEntity::new);
    public static final Entry READOUT_GAUGE = add("readout_gauge", LogExtKind.ANY, Shape.PLAIN, ReadoutBlockEntity::new);

    public static final DeferredHolder<DisplaySource, HubDisplaySource> HUB_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("compressed_hub", HubDisplaySource::new);
    public static final DeferredBlock<LogExtHubBlock> HUB = CreateEvenMoreRecipes.BLOCKS.registerBlock("compressed_hub",
        props -> new LogExtHubBlock(props, () -> LogExt.HUB_TYPE.get()),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f, 6.0f).sound(SoundType.METAL));
    public static final DeferredItem<BlockItem> HUB_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HUB);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LogExtHubBlockEntity>> HUB_TYPE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_hub",
            () -> BlockEntityType.Builder.of(LogExtHubBlockEntity::new, HUB.get()).build(null));

    /** The Extension Rack decor (name part of {@code extension_rack_<name>}). */
    public static final List<String> RACK = List.of("casing", "plating", "panel", "grate", "vent", "lamp", "pillar", "cabinet");
    public static final List<DeferredBlock<? extends Block>> RACK_BLOCKS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> RACK_ITEMS = new ArrayList<>();

    static {
        for (String name : RACK) {
            String id = "extension_rack_" + name;
            BlockBehaviour.Properties props = BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE)
                .strength(1.5f, 6.0f).sound(SoundType.METAL).requiresCorrectToolForDrops();
            if (name.equals("lamp"))
                props = props.lightLevel(state -> 15);
            DeferredBlock<? extends Block> block = name.equals("pillar")
                ? CreateEvenMoreRecipes.BLOCKS.registerBlock(id, RotatedPillarBlock::new, props)
                : CreateEvenMoreRecipes.BLOCKS.registerBlock(id, Block::new, props);
            RACK_BLOCKS.add(block);
            RACK_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredItem<ExtensionCopierItem> EXTENSION_COPIER = CreateEvenMoreRecipes.ITEMS.registerItem(
        "extension_copier", ExtensionCopierItem::new, new Item.Properties().stacksTo(1));

    private LogExt() {}

    /** How a block entity is built from its registered type. */
    @FunctionalInterface
    public interface BlockEntityFactory {
        LogExtBlockEntity create(BlockEntityType<?> type, BlockPos pos, BlockState state);
    }

    /** Which block class a plate uses: plain, with a {@code powered} input ({@link LogExtLockBlock}) or a redstone source. */
    private enum Shape { PLAIN, LOCK, SIGNAL }

    private static Entry add(String id, LogExtKind kind, boolean lock, BlockEntityFactory factory) {
        return add(id, kind, lock ? Shape.LOCK : Shape.PLAIN, factory);
    }

    /** How another update's plate block (its own block class, e.g. with a light level) is built. */
    @FunctionalInterface
    public interface BlockFactory {
        LogExtBlock create(BlockBehaviour.Properties props, LogExtKind kind, Supplier<BlockEntityType<LogExtBlockEntity>> type);
    }

    private static Entry add(String id, LogExtKind kind, Shape shape, BlockEntityFactory factory) {
        return add(id, kind, (props, k, typeSupplier) -> switch (shape) {
            case LOCK -> new LogExtLockBlock(props, k, typeSupplier);
            case SIGNAL -> new LogExtSignalBlock(props, k, typeSupplier);
            case PLAIN -> new LogExtBlock(props, k, typeSupplier);
        }, java.util.function.UnaryOperator.identity(), factory);
    }

    /**
     * Registers a plate with its own block class (Vanilla+ Logistics' Link Lantern and Gauge Status Frame). It joins
     * {@link #all()}, so it gets the generic Display Source and a tab entry like the plates above. {@code props} adjusts the
     * shared plate properties (a light level, say).
     */
    public static Entry add(String id, LogExtKind kind, BlockFactory blockFactory,
                            java.util.function.UnaryOperator<BlockBehaviour.Properties> props, BlockEntityFactory factory) {
        // The type is registered after the block (the block only needs a Supplier of it).
        DeferredHolder<BlockEntityType<?>, BlockEntityType<LogExtBlockEntity>>[] type = newHolderBox();
        Supplier<BlockEntityType<LogExtBlockEntity>> typeSupplier = () -> type[0].get();
        DeferredBlock<LogExtBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            p -> blockFactory.create(p, kind, typeSupplier),
            props.apply(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(1.5f, 6.0f)
                .sound(SoundType.METAL).noOcclusion()));
        DeferredItem<BlockItem> item = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block);
        type[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> {
            BlockEntityType<LogExtBlockEntity>[] self = newTypeBox();
            self[0] = BlockEntityType.Builder.<LogExtBlockEntity>of(
                (pos, state) -> factory.create(self[0], pos, state), block.get()).build(null);
            return self[0];
        });
        Entry entry = new Entry(id, kind, block, item, type[0]);
        ALL.add(entry);
        return entry;
    }

    @SuppressWarnings("unchecked")
    private static DeferredHolder<BlockEntityType<?>, BlockEntityType<LogExtBlockEntity>>[] newHolderBox() {
        return new DeferredHolder[1];
    }

    @SuppressWarnings("unchecked")
    private static BlockEntityType<LogExtBlockEntity>[] newTypeBox() {
        return new BlockEntityType[1];
    }

    public static List<Entry> all() {
        return ALL;
    }

    public static void init() {}

    /** Called from the mod constructor. */
    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
            (net.neoforged.neoforge.event.server.ServerStoppedEvent event) -> GaugePriorities.reset());
    }

    /** Inside {@code enqueueWork}: the Display Sources. */
    public static void commonSetup() {
        for (Entry entry : ALL)
            DisplaySource.BY_BLOCK.add(entry.block().get(), entry == VAULT_LEDGER ? LEDGER_DISPLAY_SOURCE.get()
                : entry == LINK_LEDGER ? LINK_LEDGER_DISPLAY_SOURCE.get()
                : entry == GAUGE_LEDGER ? GAUGE_LEDGER_DISPLAY_SOURCE.get() : DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(HUB.get(), HUB_DISPLAY_SOURCE.get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> stacks = new ArrayList<>();
        for (Entry entry : ALL)
            stacks.add(entry.item().toStack());
        stacks.add(HUB_ITEM.toStack());
        for (DeferredItem<BlockItem> rack : RACK_ITEMS)
            stacks.add(rack.toStack());
        stacks.add(EXTENSION_COPIER.toStack());
        return stacks;
    }
}

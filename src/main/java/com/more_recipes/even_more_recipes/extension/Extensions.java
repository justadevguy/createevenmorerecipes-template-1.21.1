package com.more_recipes.even_more_recipes.extension;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fan_extension.FanExtensionBlockEntity;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Extensions update (guide: {@code guide/systems/extensions.md}): the Press, Mixer, Millstone, Deployer, Saw and
 * Drill, Crushing Wheel, Mechanical Arm, Pump, Burner Bellows, Mechanical Crafter and Workshop Machine Extensions, each in
 * a base and a Thermal tier, registered here with one block entity type per block. The Fan
 * Extension and Thermal Fan Extension stay registered where they were ({@code CreateEvenMoreRecipes},
 * {@code Thermal}) and are listed by {@link #all()} too.
 */
public final class Extensions {

    /** One registered extension block. */
    public record Entry(ExtensionKind kind, boolean thermal, DeferredBlock<? extends ExtensionBlock> block,
                        DeferredItem<BlockItem> item,
                        DeferredHolder<BlockEntityType<?>, ? extends BlockEntityType<? extends ExtensionBlockEntity>> type) {

        public String id() {
            return Extensions.id(kind, thermal);
        }
    }

    private static final List<Entry> NEW = new ArrayList<>();

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, ExtensionDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("extension", ExtensionDisplaySource::new);

    public static final Entry PRESS = add(ExtensionKind.PRESS, false);
    public static final Entry THERMAL_PRESS = add(ExtensionKind.PRESS, true);
    public static final Entry MIXER = add(ExtensionKind.MIXER, false);
    public static final Entry THERMAL_MIXER = add(ExtensionKind.MIXER, true);
    public static final Entry MILLSTONE = add(ExtensionKind.MILLSTONE, false);
    public static final Entry THERMAL_MILLSTONE = add(ExtensionKind.MILLSTONE, true);
    public static final Entry DEPLOYER = add(ExtensionKind.DEPLOYER, false);
    public static final Entry THERMAL_DEPLOYER = add(ExtensionKind.DEPLOYER, true);
    public static final Entry CUTTER = add(ExtensionKind.CUTTER, false);
    public static final Entry THERMAL_CUTTER = add(ExtensionKind.CUTTER, true);
    // Chat 2: the specialty hosts.
    public static final Entry CRUSHER = add(ExtensionKind.CRUSHER, false);
    public static final Entry THERMAL_CRUSHER = add(ExtensionKind.CRUSHER, true);
    public static final Entry ARM = add(ExtensionKind.ARM, false);
    public static final Entry THERMAL_ARM = add(ExtensionKind.ARM, true);
    public static final Entry PUMP = add(ExtensionKind.PUMP, false);
    public static final Entry THERMAL_PUMP = add(ExtensionKind.PUMP, true);
    public static final Entry BELLOWS = add(ExtensionKind.BELLOWS, false);
    public static final Entry THERMAL_BELLOWS = add(ExtensionKind.BELLOWS, true);
    public static final Entry CRAFTER = add(ExtensionKind.CRAFTER, false);
    public static final Entry THERMAL_CRAFTER = add(ExtensionKind.CRAFTER, true);
    public static final Entry MACHINE = add(ExtensionKind.MACHINE, false);
    public static final Entry THERMAL_MACHINE = add(ExtensionKind.MACHINE, true);
    // Chat 3: one shaft for up to five hosts.
    public static final Entry COMPRESSED = add(ExtensionKind.COMPRESSED, false, CompressedExtensionBlockEntity::new);
    public static final Entry THERMAL_COMPRESSED = add(ExtensionKind.COMPRESSED, true, CompressedExtensionBlockEntity::new);

    /** Extension Clutch: redstone caps the stage of the extensions touching it. No block entity. */
    public static final DeferredBlock<ExtensionClutchBlock> CLUTCH = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "extension_clutch", ExtensionClutchBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(1.5f, 6.0f).sound(SoundType.METAL));
    public static final DeferredItem<BlockItem> CLUTCH_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CLUTCH);

    /** Extension Gauge: a dial on a machine that reads the extension boost it gets. */
    public static final DeferredBlock<ExtensionGaugeBlock> GAUGE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "extension_gauge", ExtensionGaugeBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).sound(SoundType.COPPER).strength(1.5f).noOcclusion());
    public static final DeferredItem<BlockItem> GAUGE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GAUGE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ExtensionGaugeBlockEntity>> GAUGE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("extension_gauge", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ExtensionGaugeBlockEntity(Extensions.GAUGE_BE.get(), pos, state), GAUGE.get()).build(null));
    public static final DeferredHolder<DisplaySource, ExtensionGaugeDisplaySource> GAUGE_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("extension_gauge", ExtensionGaugeDisplaySource::new);

    private Extensions() {}

    /** Registry name: {@code press_extension}, {@code thermal_press_extension}. */
    public static String id(ExtensionKind kind, boolean thermal) {
        return (thermal ? "thermal_" : "") + kind.name().toLowerCase(Locale.ROOT) + "_extension";
    }

    private static Entry add(ExtensionKind kind, boolean thermal) {
        return add(kind, thermal, ExtensionBlockEntity::new);
    }

    /** How a block entity is built: the plain {@link ExtensionBlockEntity}, or a subclass (the Compressed Extension). */
    @FunctionalInterface
    private interface BlockEntityFactory {
        ExtensionBlockEntity create(BlockEntityType<?> type, net.minecraft.core.BlockPos pos,
                                    net.minecraft.world.level.block.state.BlockState state);
    }

    private static Entry add(ExtensionKind kind, boolean thermal, BlockEntityFactory factory) {
        String id = id(kind, thermal);
        // The type is registered after the block (the block only needs a Supplier of it).
        DeferredHolder<BlockEntityType<?>, BlockEntityType<ExtensionBlockEntity>>[] type = newHolderBox();
        DeferredBlock<ExtensionBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new ExtensionBlock(props, kind, thermal, () -> type[0].get()),
            BlockBehaviour.Properties.of().mapColor(thermal ? MapColor.COLOR_ORANGE : MapColor.TERRACOTTA_BROWN)
                .strength(1.5f, 6.0f).sound(SoundType.METAL).noOcclusion());
        DeferredItem<BlockItem> item = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block);
        type[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> {
            BlockEntityType<ExtensionBlockEntity>[] self = newTypeBox();
            self[0] = BlockEntityType.Builder.<ExtensionBlockEntity>of(
                (pos, state) -> factory.create(self[0], pos, state), block.get()).build(null);
            return self[0];
        });
        Entry entry = new Entry(kind, thermal, block, item, type[0]);
        NEW.add(entry);
        return entry;
    }

    @SuppressWarnings("unchecked")
    private static DeferredHolder<BlockEntityType<?>, BlockEntityType<ExtensionBlockEntity>>[] newHolderBox() {
        return new DeferredHolder[1];
    }

    @SuppressWarnings("unchecked")
    private static BlockEntityType<ExtensionBlockEntity>[] newTypeBox() {
        return new BlockEntityType[1];
    }

    /** The new extension blocks (every kind but the fan). */
    public static List<Entry> added() {
        return NEW;
    }

    /** The block entity types of every extension block, the two Fan Extensions included (renderers, visuals). */
    public static List<BlockEntityType<? extends ExtensionBlockEntity>> allTypes() {
        List<BlockEntityType<? extends ExtensionBlockEntity>> types = new ArrayList<>();
        types.add(CreateEvenMoreRecipes.FAN_EXTENSION_BE.get());
        types.add(com.more_recipes.even_more_recipes.thermal.Thermal.THERMAL_FAN_EXTENSION_BE.get());
        for (Entry entry : NEW)
            types.add(entry.type().get());
        return types;
    }

    /** Every extension block, fan ones first. */
    public static List<net.minecraft.world.level.block.Block> allBlocks() {
        List<net.minecraft.world.level.block.Block> blocks = new ArrayList<>();
        blocks.add(CreateEvenMoreRecipes.FAN_EXTENSION.get());
        blocks.add(com.more_recipes.even_more_recipes.thermal.Thermal.THERMAL_FAN_EXTENSION.get());
        for (Entry entry : NEW)
            blocks.add(entry.block().get());
        return blocks;
    }

    public static void init() {}

    /** Called from the mod constructor. */
    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Inside {@code enqueueWork}: the Display Source on every extension. */
    public static void commonSetup() {
        for (net.minecraft.world.level.block.Block block : allBlocks())
            DisplaySource.BY_BLOCK.add(block, DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(GAUGE.get(), GAUGE_DISPLAY_SOURCE.get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> stacks = new ArrayList<>();
        for (Entry entry : NEW)
            stacks.add(entry.item().toStack());
        stacks.add(CLUTCH_ITEM.toStack());
        stacks.add(GAUGE_ITEM.toStack());
        return stacks;
    }

    /** True for the fan extensions' block entities (they keep their own {@code FanExtensionBlockEntity} class). */
    public static boolean isFan(ExtensionBlockEntity be) {
        return be instanceof FanExtensionBlockEntity;
    }
}

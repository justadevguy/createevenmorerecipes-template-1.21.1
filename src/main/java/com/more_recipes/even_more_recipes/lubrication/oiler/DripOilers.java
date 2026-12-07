package com.more_recipes.even_more_recipes.lubrication.oiler;

import com.more_recipes.even_more_recipes.lubrication.contraption.DripOilerMovementBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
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

/** Lubrication update: the Drip Oiler and Compressed Drip Oiler. Hooked into {@code Lubrication} with one line per method. */
public final class DripOilers {

    public static final DeferredBlock<DripOilerBlock> DRIP_OILER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "drip_oiler", DripOilerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.COPPER).strength(1.5f, 6.0f).noOcclusion());
    public static final DeferredItem<BlockItem> DRIP_OILER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(DRIP_OILER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DripOilerBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("drip_oiler",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new DripOilerBlockEntity(DripOilers.BE.get(), pos, state, false), DRIP_OILER.get()).build(null));

    public static final DeferredBlock<CompressedDripOilerBlock> COMPRESSED_DRIP_OILER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_drip_oiler", CompressedDripOilerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.METAL).strength(3.0f, 6.0f));
    public static final DeferredItem<BlockItem> COMPRESSED_DRIP_OILER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_DRIP_OILER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DripOilerBlockEntity>> COMPRESSED_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_drip_oiler",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new DripOilerBlockEntity(DripOilers.COMPRESSED_BE.get(), pos, state, true),
                COMPRESSED_DRIP_OILER.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    /** One source for both oilers: oil, Spent Oil and the time left on the first machine. */
    public static final DeferredHolder<DisplaySource, DripOilerDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("drip_oiler", DripOilerDisplaySource::new);

    private DripOilers() {}

    /** Loading the class registers its blocks, items and block entities. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** In {@code enqueueWork}. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(DRIP_OILER.get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_DRIP_OILER.get(), DISPLAY_SOURCE.get());
        // Mounted on a contraption: lubricates its Drills and Saws.
        MovementBehaviour.REGISTRY.register(DRIP_OILER.get(), new DripOilerMovementBehaviour(
            DripOilerBlockEntity.OIL_CAPACITY, DripOilerBlockEntity.SPENT_CAPACITY));
        MovementBehaviour.REGISTRY.register(COMPRESSED_DRIP_OILER.get(), new DripOilerMovementBehaviour(
            DripOilerBlockEntity.OIL_CAPACITY * DripOilerBlockEntity.COMPRESSED_FACTOR,
            DripOilerBlockEntity.SPENT_CAPACITY * DripOilerBlockEntity.COMPRESSED_FACTOR));
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BE.get(), (be, side) -> be.fluidHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_BE.get(), (be, side) -> be.fluidHandler(side));
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(DRIP_OILER_ITEM.toStack());
        items.add(COMPRESSED_DRIP_OILER_ITEM.toStack());
        return items;
    }

    /** The server ticker both blocks use. */
    @SuppressWarnings("unchecked")
    static <T extends BlockEntity> @Nullable BlockEntityTicker<T> ticker(Level level, BlockEntityType<T> type,
                                                                        BlockEntityType<DripOilerBlockEntity> expected) {
        return level.isClientSide || type != expected ? null
            : (lvl, pos, state, be) -> ((DripOilerBlockEntity) be).serverTick();
    }
}

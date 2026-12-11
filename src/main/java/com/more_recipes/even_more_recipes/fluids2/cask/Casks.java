package com.more_recipes.even_more_recipes.fluids2.cask;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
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

/**
 * Holder of the Wooden Casks (Fluid Expansion II X1b): the {@code aging} recipe type, five single casks (oak, spruce, dark
 * oak, cherry, acacia; one shared block entity type), the Large Cask (its own type) and the Display Source. See
 * {@code guide/systems/fluid-expansion-2.md}.
 */
public final class Casks {

    public static final WorkshopRecipeType AGING = WorkshopRecipeType.create("aging", AgingRecipe.Serializer::new);

    /** The woods of the single casks, in the order of their ids ({@code <wood>_cask}). */
    public static final List<String> WOODS = List.of("oak", "spruce", "dark_oak", "cherry", "acacia");

    /** Wood id to block, and to block item. */
    public static final Map<String, DeferredBlock<CaskBlock>> CASKS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<BlockItem>> CASK_ITEMS = new LinkedHashMap<>();

    static {
        for (String wood : WOODS) {
            DeferredBlock<CaskBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(wood + "_cask",
                props -> new CaskBlock(props, wood, () -> Casks.CASK_BE.get()), properties(woodColour(wood)));
            CASKS.put(wood, block);
            CASK_ITEMS.put(wood, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CaskBlockEntity>> CASK_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("cask", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CaskBlockEntity(Casks.CASK_BE.get(), pos, state),
            Casks.CASKS.values().stream().map(DeferredBlock::get).toArray(CaskBlock[]::new)).build(null));

    public static final DeferredBlock<LargeCaskBlock> LARGE_CASK = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "large_cask", props -> new LargeCaskBlock(props, () -> Casks.LARGE_CASK_BE.get()), properties(MapColor.WOOD));
    public static final DeferredItem<BlockItem> LARGE_CASK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(LARGE_CASK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LargeCaskBlockEntity>> LARGE_CASK_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("large_cask", () -> BlockEntityType.Builder.of(
            (pos, state) -> new LargeCaskBlockEntity(Casks.LARGE_CASK_BE.get(), pos, state), LARGE_CASK.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, CaskDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("cask", CaskDisplaySource::new);

    private Casks() {}

    private static MapColor woodColour(String wood) {
        return switch (wood) {
            case "spruce" -> MapColor.PODZOL;
            case "dark_oak" -> MapColor.COLOR_BROWN;
            case "cherry" -> MapColor.TERRACOTTA_WHITE;
            case "acacia" -> MapColor.COLOR_ORANGE;
            default -> MapColor.WOOD;
        };
    }

    static BlockBehaviour.Properties properties(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(2.5f).sound(SoundType.WOOD).noOcclusion();
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(LARGE_CASK.get(), DISPLAY_SOURCE.get());
        for (DeferredBlock<CaskBlock> block : CASKS.values())
            DisplaySource.BY_BLOCK.add(block.get(), DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<? extends CaskBlockEntity> type : List.of(CASK_BE.get(), LARGE_CASK_BE.get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        }
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<BlockItem> item : CASK_ITEMS.values())
            items.add(item.toStack());
        items.add(LARGE_CASK_ITEM.toStack());
        return items;
    }
}

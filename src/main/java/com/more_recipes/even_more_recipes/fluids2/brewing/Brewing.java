package com.more_recipes.even_more_recipes.fluids2.brewing;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;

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
 * Holder of the Brewing Kettle (Fluid Expansion II X1a): the {@code brewing} recipe type, the Kettle and the Compressed
 * Kettle (blocks, items, block entity types) and the Display Source. The Parallel / Routed rows are in
 * {@link BrewingTiers}. See {@code guide/systems/fluid-expansion-2.md}.
 */
public final class Brewing {

    public static final WorkshopRecipeType BREWING =
        WorkshopRecipeType.create("brewing", params -> new BrewingRecipe(Brewing.BREWING, params));

    public static final DeferredBlock<KettleBlock> KETTLE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "brewing_kettle", props -> new KettleBlock(props, false, () -> Brewing.KETTLE_BE.get()), properties(MapColor.COLOR_ORANGE));
    public static final DeferredItem<BlockItem> KETTLE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(KETTLE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KettleBlockEntity>> KETTLE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("brewing_kettle", () -> BlockEntityType.Builder.of(
            (pos, state) -> new KettleBlockEntity(Brewing.KETTLE_BE.get(), pos, state, false), KETTLE.get()).build(null));

    public static final DeferredBlock<KettleBlock> COMPRESSED_KETTLE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_brewing_kettle", props -> new KettleBlock(props, true, () -> Brewing.COMPRESSED_KETTLE_BE.get()),
        properties(MapColor.COLOR_BROWN));
    public static final DeferredItem<BlockItem> COMPRESSED_KETTLE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_KETTLE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KettleBlockEntity>> COMPRESSED_KETTLE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_brewing_kettle", () -> BlockEntityType.Builder.of(
            (pos, state) -> new KettleBlockEntity(Brewing.COMPRESSED_KETTLE_BE.get(), pos, state, true),
            COMPRESSED_KETTLE.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, KettleDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("brewing_kettle", KettleDisplaySource::new);

    private Brewing() {}

    static BlockBehaviour.Properties properties(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion();
    }

    /** Loading the class registers everything above. */
    public static void init() {
        BrewingTiers.init();
    }

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: 8 SU per RPM (8x compressed) and the Display Source. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(KETTLE.get(), () -> KettleBlockEntity.STRESS_IMPACT);
        double compressed = KettleBlockEntity.STRESS_IMPACT
            * com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine.STRESS_MULTIPLIER;
        BlockStressValues.IMPACTS.register(COMPRESSED_KETTLE.get(), () -> compressed);
        DisplaySource.BY_BLOCK.add(KETTLE.get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_KETTLE.get(), DISPLAY_SOURCE.get());
        BrewingTiers.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (BlockEntityType<KettleBlockEntity> type : List.of(KETTLE_BE.get(), COMPRESSED_KETTLE_BE.get()))
            registerKettle(event, type);
        BrewingTiers.registerCapabilities(event);
    }

    /** Fluid and item handler of a Kettle-like block entity type. */
    public static void registerKettle(RegisterCapabilitiesEvent event, BlockEntityType<? extends KettleBlockEntity> type) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new java.util.ArrayList<>(List.of(KETTLE_ITEM.toStack(), COMPRESSED_KETTLE_ITEM.toStack()));
        items.addAll(BrewingTiers.tabItems());
        return items;
    }
}

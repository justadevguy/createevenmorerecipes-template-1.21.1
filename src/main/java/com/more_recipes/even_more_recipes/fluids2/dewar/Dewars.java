package com.more_recipes.even_more_recipes.fluids2.dewar;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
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
 * Fluid Expansion II stage X3: the Cryo Dewar, a Steel multiblock store for gases and cryogenic liquids (1x1 to 3x3, up to 4
 * high, 32,000 mB per block, one fluid) and its Compressed version (128,000 mB per block). See
 * {@code guide/systems/fluid-expansion-2.md}.
 */
public final class Dewars {

    public static final int STEEL_PER_BLOCK = 32_000;
    public static final int COMPRESSED_PER_BLOCK = 128_000;
    /** Supercompressed Cryo Dewar: 4x the Compressed one per block (supercompressed/). */
    public static final int SUPER_PER_BLOCK = COMPRESSED_PER_BLOCK * com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier.SUPER_TANK_FACTOR;

    public static final DeferredBlock<DewarBlock> DEWAR = CreateEvenMoreRecipes.BLOCKS.registerBlock("cryo_dewar",
        p -> new DewarBlock(p, () -> Dewars.DEWAR_BE.get()), props());
    public static final DeferredItem<BlockItem> DEWAR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(DEWAR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DewarBlockEntity>> DEWAR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("cryo_dewar", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DewarBlockEntity(Dewars.DEWAR_BE.get(), pos, state, STEEL_PER_BLOCK), DEWAR.get()).build(null));

    public static final DeferredBlock<DewarBlock> COMPRESSED_DEWAR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_cryo_dewar", p -> new DewarBlock(p, () -> Dewars.COMPRESSED_DEWAR_BE.get()), props());
    public static final DeferredItem<BlockItem> COMPRESSED_DEWAR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_DEWAR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DewarBlockEntity>> COMPRESSED_DEWAR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_cryo_dewar", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DewarBlockEntity(Dewars.COMPRESSED_DEWAR_BE.get(), pos, state, COMPRESSED_PER_BLOCK),
            COMPRESSED_DEWAR.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, DewarDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("cryo_dewar", DewarDisplaySource::new);

    private Dewars() {}

    public static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(5.0f, 8.0f)
            .sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops().noOcclusion();
    }

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(DEWAR.get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(COMPRESSED_DEWAR.get(), DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, DEWAR_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_DEWAR_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(DEWAR_ITEM.get()), new ItemStack(COMPRESSED_DEWAR_ITEM.get()));
    }
}

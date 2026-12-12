package com.more_recipes.even_more_recipes.infrastructure.heavy;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Infrastructure stage I6, Heavy Steel: the Blast Door (3x3 sliding multiblock), Steel Scaffolding and the Weighbridge
 * (see {@code guide/systems/infrastructure.md}).
 */
public final class HeavySteel {

    public static final DeferredBlock<BlastDoorBlock> BLAST_DOOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "blast_door", BlastDoorBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)
            .sound(SoundType.NETHERITE_BLOCK).strength(8.0f, 1200.0f).requiresCorrectToolForDrops().noOcclusion()
            .pushReaction(PushReaction.BLOCK).isRedstoneConductor((state, level, pos) -> false));
    public static final DeferredItem<BlastDoorItem> BLAST_DOOR_ITEM = CreateEvenMoreRecipes.ITEMS.register(
        "blast_door", () -> new BlastDoorItem(BLAST_DOOR.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlastDoorBlockEntity>> BLAST_DOOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("blast_door",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new BlastDoorBlockEntity(HeavySteel.BLAST_DOOR_BE.get(), pos, state),
                BLAST_DOOR.get()).build(null));

    public static final DeferredBlock<SteelScaffoldingBlock> STEEL_SCAFFOLDING = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "steel_scaffolding", SteelScaffoldingBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).noCollission().noOcclusion().sound(SoundType.METAL)
            .strength(1.5f, 6.0f).dynamicShape().pushReaction(PushReaction.DESTROY)
            .isValidSpawn((state, level, pos, type) -> false).isRedstoneConductor((state, level, pos) -> false));
    public static final DeferredItem<SteelScaffoldingItem> STEEL_SCAFFOLDING_ITEM = CreateEvenMoreRecipes.ITEMS.register(
        "steel_scaffolding", () -> new SteelScaffoldingItem(STEEL_SCAFFOLDING.get(), new Item.Properties()));

    public static final DeferredBlock<WeighbridgeBlock> WEIGHBRIDGE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "weighbridge", WeighbridgeBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)
            .sound(SoundType.NETHERITE_BLOCK).strength(3.0f, 12.0f).requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredItem<BlockItem> WEIGHBRIDGE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(WEIGHBRIDGE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WeighbridgeBlockEntity>> WEIGHBRIDGE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("weighbridge",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new WeighbridgeBlockEntity(HeavySteel.WEIGHBRIDGE_BE.get(), pos, state),
                WEIGHBRIDGE.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, WeighbridgeDisplaySource> WEIGHBRIDGE_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("weighbridge", WeighbridgeDisplaySource::new);

    private HeavySteel() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(WEIGHBRIDGE.get(), WEIGHBRIDGE_DISPLAY_SOURCE.get());
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(BLAST_DOOR_ITEM.get()));
        items.add(new ItemStack(STEEL_SCAFFOLDING_ITEM.get()));
        items.add(new ItemStack(WEIGHBRIDGE_ITEM.get()));
    }
}

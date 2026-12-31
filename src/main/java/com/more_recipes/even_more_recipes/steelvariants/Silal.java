package com.more_recipes.even_more_recipes.steelvariants;

import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import com.more_recipes.even_more_recipes.util.DisplayKit;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import net.minecraft.network.chat.Component;

/** Steel Variants, chat 7: Silal, the iron that holds heat. */
public final class Silal {

    public static final DeferredItem<Item> HEAT_BRICK = item("silal_heat_brick");
    public static final DeferredItem<Item> GLOWING_BRICK = item("glowing_silal_heat_brick");
    public static final DeferredItem<Item> WHITE_HOT_BRICK = item("white_hot_silal_heat_brick");

    public static final DeferredBlock<ForgeHearthBlock> FORGE_HEARTH = hearth("forge_hearth", false);
    public static final DeferredBlock<ForgeHearthBlock> COMPRESSED_FORGE_HEARTH = hearth("compressed_forge_hearth", true);
    private static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ForgeHearthBlockEntity>> HEARTH_BE =
        hearthType("forge_hearth", FORGE_HEARTH, false);
    private static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ForgeHearthBlockEntity>> COMPRESSED_HEARTH_BE =
        hearthType("compressed_forge_hearth", COMPRESSED_FORGE_HEARTH, true);

    public static final DeferredBlock<HeatBrickBlock> EMBER_OVEN = CreateEvenMoreRecipes.BLOCKS.registerBlock("ember_oven",
        p -> new HeatBrickBlock(p, () -> Silal.OVEN_BE.get()),
        properties().lightLevel(s -> s.getValue(HeatBrickBlock.LIT) ? 9 : 0));
    public static final DeferredBlock<HeatBrickBlock> HEAT_GRATE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "heat_recovery_grate", p -> new HeatBrickBlock(p, () -> Silal.GRATE_BE.get()),
        properties().lightLevel(s -> s.getValue(HeatBrickBlock.LIT) ? 7 : 0));
    private static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeatBrickBlockEntity>> OVEN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("ember_oven", () -> BlockEntityType.Builder
            .<HeatBrickBlockEntity>of((pos, state) -> new EmberOvenBlockEntity(Silal.OVEN_BE.get(), pos, state),
                EMBER_OVEN.get()).build(null));
    private static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeatBrickBlockEntity>> GRATE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("heat_recovery_grate", () -> BlockEntityType.Builder
            .<HeatBrickBlockEntity>of((pos, state) -> new HeatGrateBlockEntity(Silal.GRATE_BE.get(), pos, state),
                HEAT_GRATE.get()).build(null));

    public static final DeferredBlock<ChainConveyorBlock> CONVEYOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "hot_item_conveyor", ChainConveyorBlock::new, properties());
    static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> CONVEYOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("hot_item_conveyor", () -> BlockEntityType.Builder
            .<KineticBlockEntity>of((pos, state) -> new KineticBlockEntity(Silal.CONVEYOR_BE.get(), pos, state),
                CONVEYOR.get()).build(null));

    public static final DeferredBlock<StoveBlock> POT_BELLY_STOVE = stove("silal_pot_belly_stove");
    public static final DeferredBlock<StoveBlock> RANGE_STOVE = stove("silal_range_stove");

    private static final List<DeferredBlock<? extends Block>> BLOCKS = List.of(FORGE_HEARTH, COMPRESSED_FORGE_HEARTH,
        EMBER_OVEN, HEAT_GRATE, CONVEYOR, POT_BELLY_STOVE, RANGE_STOVE);
    private static final List<DeferredItem<BlockItem>> BLOCK_ITEMS =
        BLOCKS.stream().map(b -> CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(b)).toList();

    private Silal() {}

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.TERRACOTTA_BROWN)
            .strength(5.0f, 8.0f).requiresCorrectToolForDrops().noOcclusion();
    }

    private static DeferredItem<Item> item(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id, Item::new);
    }

    private static DeferredBlock<StoveBlock> stove(String id) {
        return CreateEvenMoreRecipes.BLOCKS.registerBlock(id, StoveBlock::new,
            properties().lightLevel(s -> s.getValue(StoveBlock.LIT) ? 14 : 0));
    }

    private static DeferredBlock<ForgeHearthBlock> hearth(String id, boolean compressed) {
        Supplier<BlockEntityType<ForgeHearthBlockEntity>> type =
            () -> (compressed ? Silal.COMPRESSED_HEARTH_BE : Silal.HEARTH_BE).get();
        return CreateEvenMoreRecipes.BLOCKS.registerBlock(id, p -> new ForgeHearthBlock(p, type),
            properties().lightLevel(s -> s.getValue(BlazeBurnerBlock.HEAT_LEVEL) == HeatLevel.NONE ? 0 : 11));
    }

    private static DeferredHolder<BlockEntityType<?>, BlockEntityType<ForgeHearthBlockEntity>> hearthType(String id,
        DeferredBlock<ForgeHearthBlock> block, boolean compressed) {
        return CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder
            .<ForgeHearthBlockEntity>of((pos, state) -> new ForgeHearthBlockEntity(
                (compressed ? Silal.COMPRESSED_HEARTH_BE : Silal.HEARTH_BE).get(), pos, state,
                compressed ? ForgeHearthBlockEntity.COMPRESSED_FACTOR : 1), block.get()).build(null));
    }

    /** Loading the class registers everything above. */
    /** The Metallurgy Monitor: a Display Link on a Forge Hearth reads how much heat it has stored. */
    private static final DeferredHolder<DisplaySource, DisplaySource> MONITOR = DisplayKit.source("metallurgy_monitor",
        ForgeHearthBlockEntity.class,
        DisplayKit.mode("heat", be -> List.of(Component.translatable("createevenmorerecipes.metallurgy_monitor.heat", be.heat() / 20))),
        DisplayKit.mode("superheat", be -> List.of(Component.translatable("createevenmorerecipes.metallurgy_monitor.superheat", be.superHeat() / 20))));

    public static void init() {}

    public static void commonSetup() {
        DisplayKit.attach(MONITOR, FORGE_HEARTH);
        DisplayKit.attach(MONITOR, COMPRESSED_FORGE_HEARTH);
        WorkshopMachines.stress(CONVEYOR, ChainConveyorBlock.STRESS, false);
        for (DeferredBlock<ForgeHearthBlock> hearth : List.of(FORGE_HEARTH, COMPRESSED_FORGE_HEARTH))
            BoilerHeater.REGISTRY.register(hearth.get(), (level, pos, state) -> {
                HeatLevel heat = state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
                return heat == HeatLevel.SEETHING ? 2 : heat == HeatLevel.KINDLED ? 1 : BoilerHeater.NO_HEAT;
            });
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var type : List.of(OVEN_BE, GRATE_BE))
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new java.util.ArrayList<>();
        BLOCK_ITEMS.forEach(i -> items.add(new ItemStack(i.get())));
        items.add(HEAT_BRICK.toStack());
        items.add(GLOWING_BRICK.toStack());
        items.add(WHITE_HOT_BRICK.toStack());
        return items;
    }
}

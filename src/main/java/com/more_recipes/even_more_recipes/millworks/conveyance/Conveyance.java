package com.more_recipes.even_more_recipes.millworks.conveyance;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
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
 * Millworks stage M7b: the Steel Chute, the Bucket Elevator (and its Blazesteel Compressed tier), the Roller Conveyors and
 * the Item Counter. See {@code guide/systems/millworks.md}.
 */
public final class Conveyance {

    private static final BlockBehaviour.Properties STEEL = BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
        .mapColor(MapColor.COLOR_GRAY).sound(SoundType.NETHERITE_BLOCK).strength(4.0f, 6.0f).requiresCorrectToolForDrops();
    private static final BlockBehaviour.Properties BLAZESTEEL = BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
        .mapColor(MapColor.COLOR_ORANGE).sound(SoundType.NETHERITE_BLOCK).strength(5.0f, 8.0f).requiresCorrectToolForDrops();
    private static final BlockBehaviour.Properties CAST_IRON = BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
        .mapColor(MapColor.COLOR_BLACK).sound(SoundType.NETHERITE_BLOCK).strength(3.5f, 6.0f).requiresCorrectToolForDrops();

    // ---- Steel Chute ---------------------------------------------------------------------------------------------
    public static final DeferredBlock<SteelChuteBlock> STEEL_CHUTE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "steel_chute", SteelChuteBlock::new, STEEL.noOcclusion());
    public static final DeferredItem<SteelChuteItem> STEEL_CHUTE_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "steel_chute", p -> new SteelChuteItem(STEEL_CHUTE.get(), p));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelChuteBlockEntity>> STEEL_CHUTE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("steel_chute", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SteelChuteBlockEntity(Conveyance.STEEL_CHUTE_BE.get(), pos, state),
            STEEL_CHUTE.get()).build(null));

    // ---- Bucket Elevators ----------------------------------------------------------------------------------------
    public static final DeferredBlock<BucketElevatorBlock> BUCKET_ELEVATOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "bucket_elevator", p -> new BucketElevatorBlock(p, false), STEEL.noOcclusion());
    public static final DeferredItem<BlockItem> BUCKET_ELEVATOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BUCKET_ELEVATOR);
    public static final DeferredBlock<BucketElevatorBlock> COMPRESSED_BUCKET_ELEVATOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_bucket_elevator", p -> new BucketElevatorBlock(p, true), BLAZESTEEL.noOcclusion());
    public static final DeferredItem<BlockItem> COMPRESSED_BUCKET_ELEVATOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPRESSED_BUCKET_ELEVATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BucketElevatorBlockEntity>> BUCKET_ELEVATOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("bucket_elevator", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BucketElevatorBlockEntity(Conveyance.BUCKET_ELEVATOR_BE.get(), pos, state, false),
            BUCKET_ELEVATOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BucketElevatorBlockEntity>> COMPRESSED_BUCKET_ELEVATOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_bucket_elevator", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BucketElevatorBlockEntity(Conveyance.COMPRESSED_BUCKET_ELEVATOR_BE.get(), pos, state, true),
            COMPRESSED_BUCKET_ELEVATOR.get()).build(null));

    // ---- Roller Conveyors ----------------------------------------------------------------------------------------
    public static final DeferredBlock<RollerConveyorBlock> ROLLER_CONVEYOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "roller_conveyor", RollerConveyorBlock::new, CAST_IRON.noOcclusion());
    public static final DeferredItem<BlockItem> ROLLER_CONVEYOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ROLLER_CONVEYOR);
    public static final DeferredBlock<PoweredRollerConveyorBlock> POWERED_ROLLER_CONVEYOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "powered_roller_conveyor", PoweredRollerConveyorBlock::new, CAST_IRON.noOcclusion());
    public static final DeferredItem<BlockItem> POWERED_ROLLER_CONVEYOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(POWERED_ROLLER_CONVEYOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PoweredRollerConveyorBlockEntity>> POWERED_ROLLER_CONVEYOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("powered_roller_conveyor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PoweredRollerConveyorBlockEntity(Conveyance.POWERED_ROLLER_CONVEYOR_BE.get(), pos, state),
            POWERED_ROLLER_CONVEYOR.get()).build(null));

    // ---- Item Counter --------------------------------------------------------------------------------------------
    public static final DeferredBlock<ItemCounterBlock> ITEM_COUNTER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "item_counter", ItemCounterBlock::new, STEEL);
    public static final DeferredItem<BlockItem> ITEM_COUNTER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ITEM_COUNTER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ItemCounterBlockEntity>> ITEM_COUNTER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("item_counter", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ItemCounterBlockEntity(Conveyance.ITEM_COUNTER_BE.get(), pos, state),
            ITEM_COUNTER.get()).build(null));

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, ItemCounterDisplaySource> ITEM_COUNTER_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("item_counter", ItemCounterDisplaySource::new);

    private Conveyance() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(BUCKET_ELEVATOR.get(), () -> BucketElevatorBlockEntity.STRESS_PER_BLOCK);
        BlockStressValues.IMPACTS.register(COMPRESSED_BUCKET_ELEVATOR.get(), () -> BucketElevatorBlockEntity.COMPRESSED_STRESS_PER_BLOCK);
        BlockStressValues.IMPACTS.register(POWERED_ROLLER_CONVEYOR.get(), () -> PoweredRollerConveyorBlockEntity.STRESS);
        DisplaySource.BY_BLOCK.add(ITEM_COUNTER.get(), ITEM_COUNTER_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STEEL_CHUTE_BE.get(), (be, side) -> be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BUCKET_ELEVATOR_BE.get(), (be, side) -> be.inputHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED_BUCKET_ELEVATOR_BE.get(), (be, side) -> be.inputHandler());
    }

    /** The Steel Chute is not listed here: Transport.tabItems() lists it as the Steel tier of the chutes (a second entry makes NeoForge throw and the whole tab, and JEI's list with it, disappear). */
    public static void tabItems(List<ItemStack> items) {
        for (DeferredItem<?> item : List.of(BUCKET_ELEVATOR_ITEM, COMPRESSED_BUCKET_ELEVATOR_ITEM,
            ROLLER_CONVEYOR_ITEM, POWERED_ROLLER_CONVEYOR_ITEM, ITEM_COUNTER_ITEM))
            items.add(new ItemStack(item.get()));
    }
}

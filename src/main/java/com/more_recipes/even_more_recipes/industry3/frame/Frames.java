package com.more_recipes.even_more_recipes.industry3.frame;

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
import net.minecraft.world.level.block.Block;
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
 * Industry III holder: the expandable framework multiblocks (see {@link FrameControllerBlockEntity}). One loop over
 * {@link FrameMachine#ALL} registers each machine's controller, its six segment blocks (BODY and SPECIAL, per tier), the shared Relief Hatch and Control Console, and the recipe type {@code frame_processing}.
 */
public final class Frames {

    public static final WorkshopRecipeType PROCESSING = WorkshopRecipeType.create("frame_processing", FrameRecipe.Serializer::new);

    public static final Map<String, DeferredBlock<FrameControllerBlock>> CONTROLLERS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<BlockItem>> CONTROLLER_ITEMS = new LinkedHashMap<>();
    public static final Map<String, DeferredHolder<BlockEntityType<?>, BlockEntityType<FrameControllerBlockEntity>>> CONTROLLER_BE =
        new LinkedHashMap<>();
    /** Every segment block id to its block, in registration order. */
    public static final Map<String, DeferredBlock<FrameSegmentBlock>> SEGMENTS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<BlockItem>> SEGMENT_ITEMS = new LinkedHashMap<>();

    public static final DeferredBlock<FrameSegmentBlock> RELIEF_HATCH;
    public static final DeferredItem<BlockItem> RELIEF_HATCH_ITEM;
    public static final DeferredBlock<FrameSegmentBlock> INSULATED_CASING;
    public static final DeferredItem<BlockItem> INSULATED_CASING_ITEM;
    public static final DeferredBlock<FrameSegmentBlock> GLASS_ROOF;
    public static final DeferredItem<BlockItem> GLASS_ROOF_ITEM;
    public static final DeferredBlock<ControlConsoleBlock> CONTROL_CONSOLE;
    public static final DeferredItem<BlockItem> CONTROL_CONSOLE_ITEM;
    public static final DeferredBlock<StatusLampBlock> STATUS_LAMP;
    public static final DeferredItem<BlockItem> STATUS_LAMP_ITEM;

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, FrameDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("frame_controller", FrameDisplaySource::new);

    static {
        for (FrameMachine machine : FrameMachine.ALL) {
            DeferredBlock<FrameControllerBlock> controller = CreateEvenMoreRecipes.BLOCKS.registerBlock(
                machine.controllerId(), props -> new FrameControllerBlock(props, machine), properties(MapColor.COLOR_GRAY, 5f));
            CONTROLLERS.put(machine.id(), controller);
            CONTROLLER_ITEMS.put(machine.id(), CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(controller));
            CONTROLLER_BE.put(machine.id(), CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(machine.controllerId(),
                () -> BlockEntityType.Builder.<FrameControllerBlockEntity>of(
                    (pos, state) -> new FrameControllerBlockEntity(CONTROLLER_BE.get(machine.id()).get(), pos, state, machine),
                    controller.get()).build(null)));
            for (FrameTier tier : FrameTier.values()) {
                segment(machine.bodyId(tier), machine, FrameSegmentBlock.Role.BODY, tier);
                segment(machine.specialId(tier), machine, FrameSegmentBlock.Role.SPECIAL, tier);
            }
        }
        RELIEF_HATCH = CreateEvenMoreRecipes.BLOCKS.registerBlock("relief_hatch",
            props -> new FrameSegmentBlock(props, null, FrameSegmentBlock.Role.RELIEF, FrameTier.STEEL), properties(MapColor.COLOR_ORANGE, 4f));
        RELIEF_HATCH_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(RELIEF_HATCH);
        INSULATED_CASING = CreateEvenMoreRecipes.BLOCKS.registerBlock("insulated_casing",
            props -> new FrameSegmentBlock(props, null, FrameSegmentBlock.Role.CASING, FrameTier.STEEL), properties(MapColor.COLOR_LIGHT_GRAY, 3f));
        INSULATED_CASING_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(INSULATED_CASING);
        GLASS_ROOF = CreateEvenMoreRecipes.BLOCKS.registerBlock("glass_roof",
            props -> new FrameSegmentBlock(props, null, FrameSegmentBlock.Role.CASING, FrameTier.STEEL),
            properties(MapColor.NONE, 2f).noOcclusion().sound(SoundType.GLASS).isViewBlocking((s, l, p) -> false)
                .isSuffocating((s, l, p) -> false));
        GLASS_ROOF_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GLASS_ROOF);
        CONTROL_CONSOLE = CreateEvenMoreRecipes.BLOCKS.registerBlock("control_console", ControlConsoleBlock::new,
            properties(MapColor.COLOR_BLUE, 4f));
        CONTROL_CONSOLE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CONTROL_CONSOLE);
        STATUS_LAMP = CreateEvenMoreRecipes.BLOCKS.registerBlock("status_lamp", StatusLampBlock::new,
            properties(MapColor.COLOR_LIGHT_GREEN, 3f));
        STATUS_LAMP_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STATUS_LAMP);
    }

    private Frames() {}

    private static void segment(String id, FrameMachine machine, FrameSegmentBlock.Role role, FrameTier tier) {
        DeferredBlock<FrameSegmentBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new FrameSegmentBlock(props, machine, role, tier),
            switch (tier) {
                case STEEL -> properties(MapColor.METAL, 4f);
                case COMPRESSED -> properties(MapColor.COLOR_BLACK, 6f);
                case CAST_IRON -> properties(MapColor.COLOR_GRAY, 7f);
                case TITANIUM -> properties(MapColor.COLOR_LIGHT_GRAY, 7f);
                case CARBON_STEEL -> properties(MapColor.COLOR_BLUE, 8f);
                case CRYOSTEEL -> properties(MapColor.ICE, 9f);
            });
        SEGMENTS.put(id, block);
        SEGMENT_ITEMS.put(id, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
    }

    private static BlockBehaviour.Properties properties(MapColor colour, float strength) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(strength, 8f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
    }

    /** Called from the mod constructor: loading the class adds the blocks, items, block entities and recipe type. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
    }

    public static void commonSetup() {
        for (DeferredBlock<FrameControllerBlock> controller : CONTROLLERS.values())
            DisplaySource.BY_BLOCK.add(controller.get(), DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (DeferredHolder<BlockEntityType<?>, BlockEntityType<FrameControllerBlockEntity>> type : CONTROLLER_BE.values()) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type.get(), (be, side) -> be.fluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type.get(), (be, side) -> be.itemHandler());
        }
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (FrameMachine machine : FrameMachine.ALL) {
            items.add(CONTROLLER_ITEMS.get(machine.id()).toStack());
            for (FrameTier tier : FrameTier.values()) {
                items.add(SEGMENT_ITEMS.get(machine.bodyId(tier)).toStack());
                items.add(SEGMENT_ITEMS.get(machine.specialId(tier)).toStack());
            }
        }
        items.add(RELIEF_HATCH_ITEM.toStack());
        items.add(INSULATED_CASING_ITEM.toStack());
        items.add(GLASS_ROOF_ITEM.toStack());
        items.add(CONTROL_CONSOLE_ITEM.toStack());
        items.add(STATUS_LAMP_ITEM.toStack());
        return items;
    }

    /** All blocks of the framework (controllers, segments, hatch, console), for generators' sake and tags. */
    public static List<Block> allBlocks() {
        List<Block> blocks = new ArrayList<>();
        CONTROLLERS.values().forEach(b -> blocks.add(b.get()));
        SEGMENTS.values().forEach(b -> blocks.add(b.get()));
        blocks.add(RELIEF_HATCH.get());
        blocks.add(STATUS_LAMP.get());
        blocks.add(INSULATED_CASING.get());
        blocks.add(GLASS_ROOF.get());
        blocks.add(CONTROL_CONSOLE.get());
        return blocks;
    }
}

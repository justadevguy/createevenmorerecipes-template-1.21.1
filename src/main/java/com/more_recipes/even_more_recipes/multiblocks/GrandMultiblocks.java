package com.more_recipes.even_more_recipes.multiblocks;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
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
 * Registry holder for the Grand Multiblocks system: 33 distinct 3D multiblock controllers,
 * 25 passive wall/casing blocks (one of them the Lagging Panel), 13 shared upgradeable hatches, 1 Kinetic Port, 4 Hatch Upgrade Kits,
 * the Structure Projector, the {@code grand_multiblock} recipe type, and the Display Source.
 */
public final class GrandMultiblocks {

    public static final WorkshopRecipeType RECIPE_TYPE =
        WorkshopRecipeType.create("grand_multiblock", GrandMultiblockRecipe.Serializer::new);

    public static final Map<String, DeferredBlock<MultiblockControllerBlock>> CONTROLLERS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<BlockItem>> CONTROLLER_ITEMS = new LinkedHashMap<>();
    public static final Map<String, DeferredHolder<BlockEntityType<?>, BlockEntityType<MultiblockControllerBlockEntity>>> CONTROLLER_BE =
        new LinkedHashMap<>();

    public static final Map<String, DeferredBlock<Block>> WALLS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<BlockItem>> WALL_ITEMS = new LinkedHashMap<>();

    public static final Map<HatchRole, DeferredBlock<MultiblockHatchBlock>> HATCHES = new EnumMap<>(HatchRole.class);
    public static final Map<HatchRole, DeferredItem<BlockItem>> HATCH_ITEMS = new EnumMap<>(HatchRole.class);
    public static final Map<HatchRole, DeferredHolder<BlockEntityType<?>, BlockEntityType<MultiblockHatchBlockEntity>>> HATCH_BE =
        new EnumMap<>(HatchRole.class);

    public static final DeferredBlock<KineticPortBlock> KINETIC_PORT;
    public static final DeferredItem<BlockItem> KINETIC_PORT_ITEM;
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticPortBlockEntity>> KINETIC_PORT_BE;

    public static final DeferredItem<StructureProjectorItem> STRUCTURE_PROJECTOR;
    public static final DeferredItem<LinkToolItem> LINK_TOOL;
    public static final DeferredItem<HatchUpgradeItem> STEEL_HATCH_UPGRADE;
    public static final DeferredItem<HatchUpgradeItem> TITANIUM_HATCH_UPGRADE;
    public static final DeferredItem<HatchUpgradeItem> CARBON_STEEL_HATCH_UPGRADE;
    public static final DeferredItem<HatchUpgradeItem> BLAZESTEEL_HATCH_UPGRADE;
    public static final DeferredItem<HatchUpgradeItem> CRYOSTEEL_HATCH_UPGRADE;

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<DisplaySource, GrandDisplaySource> DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("grand_multiblock_controller", GrandDisplaySource::new);

    public static final String[] WALL_IDS = {
        "kiln_brick_wall",
        "slatted_timber_wall",
        "refractory_drum_casing",
        "cooling_concrete_shell",
        "silo_plate_wall",
        "vacuum_vessel_casing",
        "fractionation_shell",
        "electrolytic_cell_block",
        "greenhouse_frame_glass",
        "cryo_coldbox_casing",
        "trommel_drum_casing",
        "fusion_sinter_casing",
        "turbine_hall_casing",
        "derrick_steel_frame",
        "carbon_forge_casing",
        "lagging_panel",
        "salt_pan_wall",
        "tannery_wall",
        "sawmill_hall_casing",
        "foundry_floor_casing",
        "desalination_casing",
        "polymer_reactor_casing",
        "synthesis_loop_casing",
        "cleanroom_panel",
        "plasma_vitrifier_casing",
        "cementation_hall_casing",
        "annealing_hall_casing",
        "isostatic_press_casing",
        "heliostat_tower_casing",
        "cryo_forge_casing",
        "biorefinery_casing",
        "semiconductor_casing",
        "float_glass_casing",
        "food_factory_casing",
        "dairy_plant_casing",
        "superconductor_casing",
        "deep_freeze_casing",
        "fountain_casing",
        // <table> written by tools/multiblocks/gen_multiblocks.py from multiblocks_table.py
        "petroleum_complex_casing",
        "screening_plant_casing",
        "alloy_works_casing",
        "boiler_shop_casing",
        "restaurant_kitchen_casing",
        "waterworks_casing",
        "composite_works_casing",
        // </table>
    };

    static {
        // 25 passive wall/casing blocks (no BlockEntity, no ticker)
        for (String wallId : WALL_IDS) {
            DeferredBlock<Block> wall;
            if (wallId.equals("greenhouse_frame_glass")) {
                wall = CreateEvenMoreRecipes.BLOCKS.registerBlock(wallId,
                    MultiblockWallBlock.Glass::new,
                    BlockBehaviour.Properties.of()
                        .mapColor(MapColor.NONE)
                        .strength(2.5f, 6f)
                        .sound(SoundType.GLASS)
                        .noOcclusion()
                        .isViewBlocking((s, l, p) -> false)
                        .isSuffocating((s, l, p) -> false)
                        .requiresCorrectToolForDrops());
            } else {
                SoundType sound = wallId.equals("slatted_timber_wall") ? SoundType.WOOD
                    : wallId.equals("kiln_brick_wall") || wallId.equals("cooling_concrete_shell") ? SoundType.STONE
                    : SoundType.METAL;
                MapColor color = wallId.equals("slatted_timber_wall") ? MapColor.WOOD
                    : wallId.equals("kiln_brick_wall") ? MapColor.TERRACOTTA_RED
                    : MapColor.COLOR_GRAY;
                wall = CreateEvenMoreRecipes.BLOCKS.registerBlock(wallId,
                    MultiblockWallBlock::new,
                    BlockBehaviour.Properties.of()
                        .mapColor(color)
                        .strength(4.0f, 8.0f)
                        .sound(sound)
                        .requiresCorrectToolForDrops());
            }
            WALLS.put(wallId, wall);
            WALL_ITEMS.put(wallId, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(wall));
        }

        // The shared passive hatches (no ticker)
        for (HatchRole role : HatchRole.values()) {
            DeferredBlock<MultiblockHatchBlock> hatch = CreateEvenMoreRecipes.BLOCKS.registerBlock(
                role.id,
                props -> new MultiblockHatchBlock(props, role),
                BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(4.5f, 8.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops());
            HATCHES.put(role, hatch);
            HATCH_ITEMS.put(role, role.networked()
                ? CreateEvenMoreRecipes.ITEMS.registerItem(role.id, p -> new SupplyHatchItem(hatch.get(), p, role))
                : CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(hatch));
            HATCH_BE.put(role, CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(role.id,
                () -> BlockEntityType.Builder.<MultiblockHatchBlockEntity>of(
                    (pos, state) -> new MultiblockHatchBlockEntity(HATCH_BE.get(role).get(), pos, state, role),
                    hatch.get()).build(null)));
        }

        // Shared Kinetic Port
        KINETIC_PORT = CreateEvenMoreRecipes.BLOCKS.registerBlock("gm_kinetic_input_port",
            KineticPortBlock::new,
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GRAY)
                .strength(4.5f, 8.0f)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops());
        KINETIC_PORT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(KINETIC_PORT);
        KINETIC_PORT_BE = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("gm_kinetic_input_port",
            () -> BlockEntityType.Builder.<KineticPortBlockEntity>of(
                (pos, state) -> new KineticPortBlockEntity(GrandMultiblocks.KINETIC_PORT_BE.get(), pos, state),
                KINETIC_PORT.get()).build(null));

        // 33 controllers
        for (MultiblockDef def : MultiblockDef.values()) {
            DeferredBlock<MultiblockControllerBlock> ctrl = CreateEvenMoreRecipes.BLOCKS.registerBlock(
                def.controllerId(),
                props -> new MultiblockControllerBlock(props, def),
                BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(5.0f, 10.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops());
            CONTROLLERS.put(def.id, ctrl);
            CONTROLLER_ITEMS.put(def.id, CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ctrl));
            CONTROLLER_BE.put(def.id, CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(def.controllerId(),
                () -> BlockEntityType.Builder.<MultiblockControllerBlockEntity>of(
                    (pos, state) -> new MultiblockControllerBlockEntity(CONTROLLER_BE.get(def.id).get(), pos, state, def),
                    ctrl.get()).build(null)));
        }

        // Tools & Upgrade Kits
        STRUCTURE_PROJECTOR = CreateEvenMoreRecipes.ITEMS.registerItem("structure_projector",
            StructureProjectorItem::new, new Item.Properties().stacksTo(1));
        LINK_TOOL = CreateEvenMoreRecipes.ITEMS.registerItem("gm_link_tool",
            LinkToolItem::new, new Item.Properties().stacksTo(1));
        STEEL_HATCH_UPGRADE = CreateEvenMoreRecipes.ITEMS.registerItem("steel_hatch_upgrade",
            p -> new HatchUpgradeItem(p, HatchTier.STEEL), new Item.Properties());
        TITANIUM_HATCH_UPGRADE = CreateEvenMoreRecipes.ITEMS.registerItem("titanium_hatch_upgrade",
            p -> new HatchUpgradeItem(p, HatchTier.TITANIUM), new Item.Properties());
        CARBON_STEEL_HATCH_UPGRADE = CreateEvenMoreRecipes.ITEMS.registerItem("carbon_steel_hatch_upgrade",
            p -> new HatchUpgradeItem(p, HatchTier.CARBON_STEEL), new Item.Properties());
        BLAZESTEEL_HATCH_UPGRADE = CreateEvenMoreRecipes.ITEMS.registerItem("blazesteel_hatch_upgrade",
            p -> new HatchUpgradeItem(p, HatchTier.BLAZESTEEL), new Item.Properties());
        CRYOSTEEL_HATCH_UPGRADE = CreateEvenMoreRecipes.ITEMS.registerItem("cryosteel_hatch_upgrade",
            p -> new HatchUpgradeItem(p, HatchTier.CRYOSTEEL), new Item.Properties());
    }

    private GrandMultiblocks() {}

    public static void init(IEventBus modEventBus) {
        FloorBoard.init();
        DISPLAY_SOURCES.register(modEventBus);
    }

    public static void commonSetup() {
        for (MultiblockDef def : MultiblockDef.values()) {
            DisplaySource.BY_BLOCK.add(CONTROLLERS.get(def.id).get(), DISPLAY_SOURCE.get());
        }
        DisplaySource.BY_BLOCK.add(FloorBoard.BLOCK.get(), FloorBoard.DISPLAY_SOURCE.get());
        BlockStressValues.IMPACTS.register(KINETIC_PORT.get(), () -> 16.0);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (MultiblockDef def : MultiblockDef.values()) {
            BlockEntityType<MultiblockControllerBlockEntity> type = CONTROLLER_BE.get(def.id).get();
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) ->
                be.isFormed() ? (def.storageOnly ? be.inputInv : (side == Direction.DOWN ? be.outputInv : be.inputInv)) : null);
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) ->
                be.isFormed() ? (side == Direction.DOWN ? be.fluidOutputHandler() : be.fluidInputHandler()) : null);
        }
        for (HatchRole role : HatchRole.values()) {
            BlockEntityType<MultiblockHatchBlockEntity> type = HATCH_BE.get(role).get();
            if (role.acceptsItems())
                event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemCapability());
            if (role.acceptsFluids())
                event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidCapability());
        }
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(new ItemStack(STRUCTURE_PROJECTOR.get()));
        items.add(new ItemStack(LINK_TOOL.get()));
        items.add(new ItemStack(FloorBoard.ITEM.get()));
        items.add(new ItemStack(STEEL_HATCH_UPGRADE.get()));
        items.add(new ItemStack(TITANIUM_HATCH_UPGRADE.get()));
        items.add(new ItemStack(CARBON_STEEL_HATCH_UPGRADE.get()));
        items.add(new ItemStack(BLAZESTEEL_HATCH_UPGRADE.get()));
        items.add(new ItemStack(CRYOSTEEL_HATCH_UPGRADE.get()));
        for (HatchRole role : HatchRole.values())
            items.add(new ItemStack(HATCH_ITEMS.get(role).get()));
        items.add(new ItemStack(KINETIC_PORT_ITEM.get()));
        for (String wallId : WALL_IDS)
            items.add(new ItemStack(WALL_ITEMS.get(wallId).get()));
        for (MultiblockDef def : MultiblockDef.values())
            items.add(new ItemStack(CONTROLLER_ITEMS.get(def.id).get()));
        return items;
    }
}

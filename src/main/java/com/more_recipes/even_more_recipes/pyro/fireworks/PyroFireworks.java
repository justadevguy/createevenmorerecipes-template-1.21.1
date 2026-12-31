package com.more_recipes.even_more_recipes.pyro.fireworks;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.trades.TradeBlock;
import com.more_recipes.even_more_recipes.trades.TradeRecipe;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Pyro chat 3, Fireworks (guide {@code guide/systems/pyro.md}): the Star Roller and Rocket Roller (Workshop machines, Fire gated), the
 * Colourant Salt (a dyeable salt: dye it with any dyes for any colour), the Aerial Shells I-III, the Mortar Tube and Rack and the Firing
 * Board. Hooked from {@code Pyro} with one line per method. Numbers (stars per shell, stress, fuse, step gap, tempos) are constants
 * here, in {@link ShellItem}, {@link MortarBlockEntity}, {@link FiringBoardBlockEntity}, the roller block entities and
 * {@code tools/pyro/gen_pyro_chat3.py}: change them together.
 */
public final class PyroFireworks {

    // ---- Items ------------------------------------------------------------------------------------------------------------
    public static final DeferredItem<Item> COLOURANT_SALT = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("colourant_salt");
    /** Stars per shell tier I, II, III. */
    public static final int[] SHELL_STARS = {1, 3, 5};
    public static final DeferredItem<ShellItem> AERIAL_SHELL_1 = shell(1);
    public static final DeferredItem<ShellItem> AERIAL_SHELL_2 = shell(2);
    public static final DeferredItem<ShellItem> AERIAL_SHELL_3 = shell(3);
    public static final TagKey<Item> AERIAL_SHELLS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "aerial_shells"));

    private static DeferredItem<ShellItem> shell(int tier) {
        return CreateEvenMoreRecipes.ITEMS.registerItem("aerial_shell_" + tier, p -> new ShellItem(p, tier, SHELL_STARS[tier - 1]));
    }

    // ---- The rollers (Workshop machines, Fire Mechanism tier) -------------------------------------------------------------
    public static final WorkshopRecipeType STAR_ROLLING = WorkshopRecipeType.create("star_rolling", StarRolling::new);
    public static final WorkshopRecipeType ROCKET_ROLLING = WorkshopRecipeType.create("rocket_rolling", RocketRolling::new);

    public static final class StarRolling extends TradeRecipe {
        public StarRolling(ProcessingRecipeParams params) { super(STAR_ROLLING, params, 3, 0); }
    }

    public static final class RocketRolling extends TradeRecipe {
        public RocketRolling(ProcessingRecipeParams params) { super(ROCKET_ROLLING, params, 4, 0); }
    }

    public static final double ROLLER_STRESS = 4;

    public static final Machine<TradeBlock, StarRollerBlockEntity> STAR_ROLLER = WorkshopMachines.register("star_roller",
        p -> new TradeBlock(p, () -> PyroFireworks.STAR_ROLLER.type().get()), StarRollerBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_RED));
    public static final Machine<TradeBlock, RocketRollerBlockEntity> ROCKET_ROLLER = WorkshopMachines.register("rocket_roller",
        p -> new TradeBlock(p, () -> PyroFireworks.ROCKET_ROLLER.type().get()), RocketRollerBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    static {
        WorkshopMachines.armPoint("star_roller", STAR_ROLLER.block());
        WorkshopMachines.armPoint("rocket_roller", ROCKET_ROLLER.block());
    }

    // ---- Mortars and the Firing Board ---------------------------------------------------------------------------------------
    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2f, 6f).sound(SoundType.METAL).requiresCorrectToolForDrops()
            .noOcclusion();
    }

    public static final DeferredBlock<MortarBlock> MORTAR_TUBE = CreateEvenMoreRecipes.BLOCKS.registerBlock("mortar_tube",
        p -> new MortarBlock(p, MortarBlock.Kind.TUBE), metal());
    public static final DeferredBlock<MortarBlock> MORTAR_RACK = CreateEvenMoreRecipes.BLOCKS.registerBlock("mortar_rack",
        p -> new MortarBlock(p, MortarBlock.Kind.RACK), metal());
    public static final DeferredItem<BlockItem> MORTAR_TUBE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(MORTAR_TUBE);
    public static final DeferredItem<BlockItem> MORTAR_RACK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(MORTAR_RACK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MortarBlockEntity>> MORTAR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("mortar", () -> BlockEntityType.Builder.of(
            (pos, state) -> new MortarBlockEntity(PyroFireworks.MORTAR_BE.get(), pos, state), MORTAR_TUBE.get(), MORTAR_RACK.get()).build(null));

    public static final DeferredBlock<FiringBoardBlock> FIRING_BOARD = CreateEvenMoreRecipes.BLOCKS.registerBlock("firing_board",
        FiringBoardBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f, 4f).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredItem<BlockItem> FIRING_BOARD_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FIRING_BOARD);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FiringBoardBlockEntity>> BOARD_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("firing_board", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FiringBoardBlockEntity(PyroFireworks.BOARD_BE.get(), pos, state), FIRING_BOARD.get()).build(null));

    private PyroFireworks() {}

    /** Called from {@code Pyro.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress and Display Sources. */
    public static void commonSetup() {
        for (Machine<TradeBlock, ? extends WorkshopMachineBlockEntity<?>> machine : List.of(STAR_ROLLER, ROCKET_ROLLER)) {
            WorkshopMachines.stress(machine.block(), ROLLER_STRESS, false);
            DisplaySource.BY_BLOCK.add(machine.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        }
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, STAR_ROLLER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, ROCKET_ROLLER.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(STAR_ROLLER.stack());
        items.add(ROCKET_ROLLER.stack());
        for (DeferredItem<? extends Item> item : List.of(COLOURANT_SALT, AERIAL_SHELL_1, AERIAL_SHELL_2, AERIAL_SHELL_3, MORTAR_TUBE_ITEM,
            MORTAR_RACK_ITEM, FIRING_BOARD_ITEM))
            items.add(item.toStack());
        return items;
    }
}

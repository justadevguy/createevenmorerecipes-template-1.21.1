package com.more_recipes.even_more_recipes.hardware.storage;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Part storage blocks: 9 parts <-> 1 block. Kegs (plain, axe), spools (pillar, axe), rod bundles (pillar, pickaxe),
 * gear and spring crates (plain, axe). Recipes live in {@code recipe/crafting/hardware/storage/}.
 */
public final class HardwareStorage {

    /** Every storage block item, in table order (the creative tab uses this order). Declared first: the blocks add to it. */
    private static final List<DeferredItem<BlockItem>> ITEMS_IN_ORDER = new ArrayList<>();

    /** Wooden kegs, spools and crates. */
    private static final BlockBehaviour.Properties WOOD = BlockBehaviour.Properties.of()
        .mapColor(MapColor.WOOD)
        .strength(2.0f)
        .sound(SoundType.WOOD);

    /** Rod bundles: metal, needs a pickaxe. */
    private static final BlockBehaviour.Properties ROD_BUNDLE = BlockBehaviour.Properties.of()
        .mapColor(MapColor.METAL)
        .strength(5.0f, 6.0f)
        .sound(SoundType.METAL)
        .requiresCorrectToolForDrops();

    // Kegs (plain blocks, axe).
    public static final DeferredBlock<Block> IRON_NAIL_KEG = plain("iron_nail_keg", WOOD);
    public static final DeferredBlock<Block> BRONZE_RIVET_KEG = plain("bronze_rivet_keg", WOOD);
    public static final DeferredBlock<Block> STEEL_BOLT_KEG = plain("steel_bolt_keg", WOOD);
    public static final DeferredBlock<Block> TITANIUM_BOLT_KEG = plain("titanium_bolt_keg", WOOD);

    // Wire spools (pillars, axe).
    public static final DeferredBlock<RotatedPillarBlock> COPPER_WIRE_SPOOL = pillar("copper_wire_spool", WOOD, false);
    public static final DeferredBlock<RotatedPillarBlock> GOLD_WIRE_SPOOL = pillar("gold_wire_spool", WOOD, false);
    public static final DeferredBlock<RotatedPillarBlock> STEEL_WIRE_SPOOL = pillar("steel_wire_spool", WOOD, false);

    // Rod bundles (pillars, pickaxe). The blazesteel one does not burn.
    public static final DeferredBlock<RotatedPillarBlock> IRON_ROD_BUNDLE = pillar("iron_rod_bundle", ROD_BUNDLE, false);
    public static final DeferredBlock<RotatedPillarBlock> BRONZE_ROD_BUNDLE = pillar("bronze_rod_bundle", ROD_BUNDLE, false);
    public static final DeferredBlock<RotatedPillarBlock> STEEL_ROD_BUNDLE = pillar("steel_rod_bundle", ROD_BUNDLE, false);
    public static final DeferredBlock<RotatedPillarBlock> TITANIUM_ROD_BUNDLE = pillar("titanium_rod_bundle", ROD_BUNDLE, false);
    public static final DeferredBlock<RotatedPillarBlock> BLAZESTEEL_ROD_BUNDLE = pillar("blazesteel_rod_bundle", ROD_BUNDLE, true);

    // Gear and spring crates (plain blocks, axe).
    public static final DeferredBlock<Block> IRON_GEAR_CRATE = plain("iron_gear_crate", WOOD);
    public static final DeferredBlock<Block> BRONZE_GEAR_CRATE = plain("bronze_gear_crate", WOOD);
    public static final DeferredBlock<Block> STEEL_GEAR_CRATE = plain("steel_gear_crate", WOOD);
    public static final DeferredBlock<Block> HARDENED_STEEL_GEAR_CRATE = plain("hardened_steel_gear_crate", WOOD);
    public static final DeferredBlock<Block> TITANIUM_GEAR_CRATE = plain("titanium_gear_crate", WOOD);
    public static final DeferredBlock<Block> BRASS_GEAR_CRATE = plain("brass_gear_crate", WOOD);
    public static final DeferredBlock<Block> IRON_SPRING_CRATE = plain("iron_spring_crate", WOOD);
    public static final DeferredBlock<Block> STEEL_SPRING_CRATE = plain("steel_spring_crate", WOOD);
    public static final DeferredBlock<Block> TITANIUM_SPRING_CRATE = plain("titanium_spring_crate", WOOD);

    private HardwareStorage() {}

    /** Called from {@code Hardware.init()}: loading this class adds the blocks and their items. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> stacks = new ArrayList<>();
        for (DeferredItem<BlockItem> item : ITEMS_IN_ORDER) {
            stacks.add(new ItemStack(item.get()));
        }
        return stacks;
    }

    private static DeferredBlock<Block> plain(String id, BlockBehaviour.Properties props) {
        DeferredBlock<Block> block = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(id, props);
        ITEMS_IN_ORDER.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    private static DeferredBlock<RotatedPillarBlock> pillar(String id, BlockBehaviour.Properties props, boolean fireResistant) {
        DeferredBlock<RotatedPillarBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, RotatedPillarBlock::new, props);
        ITEMS_IN_ORDER.add(CreateEvenMoreRecipes.ITEMS.registerItem(id,
            p -> new BlockItem(block.get(), fireResistant ? p.fireResistant() : p)));
        return block;
    }
}

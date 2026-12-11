package com.more_recipes.even_more_recipes.fluids2.construction;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;
import java.util.function.Function;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.sprayer.SprayerModes;
import com.more_recipes.even_more_recipes.fluids2.PlacedFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Line 4 Construction (Fluid Expansion II X2): the construction decor blocks (Plaster, Cement, Fiberglass, Epoxy,
 * Whitewashed, Fireproofed, Sealed, Stabilised Road) and the Liquid Sprayer modes that make them: Plaster, Cement Slurry,
 * Whitewash, Fireproofing Compound, Waterproof Sealant, Dust Suppressant and Epoxy Resin. Blocks have no block entities;
 * their assets are written by {@code tools/fluids2/gen_x2_polymers.py} from the same list.
 */
public final class Construction {

    /** Every block of this class by id, in registration order. */
    public static final Map<String, DeferredBlock<? extends Block>> BLOCKS = new LinkedHashMap<>();
    private static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

    /** Blocks an Epoxy spray turns into Epoxy Floor (data tag, generated). */
    public static final TagKey<Block> EPOXY_TARGETS = TagKey.create(Registries.BLOCK,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "epoxy_floor_targets"));

    // Plaster / Cement / Epoxy: poured by the Sprayer (or cured from a placed source).
    public static final DeferredBlock<Block> PLASTER_BLOCK = reg("plaster_block", Block::new, stone(MapColor.TERRACOTTA_WHITE, 1.2f));
    public static final DeferredBlock<Block> CEMENT_BLOCK = reg("cement_block", Block::new, stone(MapColor.COLOR_GRAY, 2.5f));
    public static final DeferredBlock<Block> EPOXY_BLOCK = reg("epoxy_block", Block::new, stone(MapColor.COLOR_ORANGE, 2.0f));
    public static final DeferredBlock<Block> EPOXY_FLOOR = reg("epoxy_floor", Block::new, stone(MapColor.COLOR_YELLOW, 2.0f));
    public static final DeferredBlock<Block> STABILISED_ROAD = reg("stabilised_road", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(1.0f, 3.0f).sound(SoundType.GRAVEL));
    // Whitewashed (sprayed Whitewash).
    public static final DeferredBlock<Block> WHITEWASHED_STONE = reg("whitewashed_stone", Block::new, stone(MapColor.SNOW, 1.5f));
    public static final DeferredBlock<Block> WHITEWASHED_COBBLESTONE =
        reg("whitewashed_cobblestone", Block::new, stone(MapColor.SNOW, 2.0f));
    public static final DeferredBlock<Block> WHITEWASHED_STONE_BRICKS =
        reg("whitewashed_stone_bricks", Block::new, stone(MapColor.SNOW, 1.5f));
    public static final DeferredBlock<Block> WHITEWASHED_BRICKS = reg("whitewashed_bricks", Block::new, stone(MapColor.SNOW, 2.0f));
    public static final DeferredBlock<RotatedPillarBlock> WHITEWASHED_LOG = reg("whitewashed_log", RotatedPillarBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(2.0f).sound(SoundType.WOOD));
    // Fireproofed: never catch fire (no flammability).
    public static final DeferredBlock<Block> FIREPROOFED_PLANKS = reg("fireproofed_planks", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.0f, 3.0f).sound(SoundType.WOOD));
    public static final DeferredBlock<RotatedPillarBlock> FIREPROOFED_LOG = reg("fireproofed_log", RotatedPillarBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.0f).sound(SoundType.WOOD));
    public static final DeferredBlock<Block> FIREPROOFED_WOOL = reg("fireproofed_wool", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.8f).sound(SoundType.WOOL));
    // Sealed (decor only).
    public static final DeferredBlock<Block> SEALED_STONE = reg("sealed_stone", Block::new, stone(MapColor.COLOR_BLACK, 1.5f));
    public static final DeferredBlock<Block> SEALED_CONCRETE = reg("sealed_concrete", Block::new, stone(MapColor.COLOR_BLACK, 1.8f));
    // Fiberglass (translucent).
    public static final DeferredBlock<TransparentBlock> FIBERGLASS_BLOCK = reg("fiberglass_block", TransparentBlock::new, glass());
    public static final DeferredBlock<IronBarsBlock> FIBERGLASS_PANEL = reg("fiberglass_panel", IronBarsBlock::new, glass());

    static {
        slabStairs("plaster_block", "plaster_slab", "plaster_stairs", stone(MapColor.TERRACOTTA_WHITE, 1.2f));
        wall("plaster_block", "plaster_wall", stone(MapColor.TERRACOTTA_WHITE, 1.2f));
        slabStairs("cement_block", "cement_slab", "cement_stairs", stone(MapColor.COLOR_GRAY, 2.5f));
        wall("cement_block", "cement_wall", stone(MapColor.COLOR_GRAY, 2.5f));
        slabStairs("whitewashed_stone", "whitewashed_stone_slab", "whitewashed_stone_stairs", stone(MapColor.SNOW, 1.5f));
        slabStairs("whitewashed_cobblestone", "whitewashed_cobblestone_slab", "whitewashed_cobblestone_stairs",
            stone(MapColor.SNOW, 2.0f));
        slabStairs("whitewashed_stone_bricks", "whitewashed_stone_brick_slab", "whitewashed_stone_brick_stairs",
            stone(MapColor.SNOW, 1.5f));
        slabStairs("whitewashed_bricks", "whitewashed_brick_slab", "whitewashed_brick_stairs", stone(MapColor.SNOW, 2.0f));
        slabStairs("fiberglass_block", "fiberglass_slab", "fiberglass_stairs", glass());
    }

    private Construction() {}

    private static BlockBehaviour.Properties stone(MapColor colour, float hardness) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(hardness, 6.0f).sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties glass() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(0.6f).sound(SoundType.GLASS)
            .noOcclusion().isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false)
            .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false);
    }

    private static <T extends Block> DeferredBlock<T> reg(String id, Function<BlockBehaviour.Properties, T> factory,
                                                          BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, properties);
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        BLOCKS.put(id, block);
        return block;
    }

    private static void slabStairs(String base, String slab, String stairs, BlockBehaviour.Properties properties) {
        DeferredBlock<? extends Block> full = BLOCKS.get(base);
        reg(slab, SlabBlock::new, properties);
        reg(stairs, props -> new StairBlock(full.get().defaultBlockState(), props), properties);
    }

    private static void wall(String base, String wall, BlockBehaviour.Properties properties) {
        reg(wall, WallBlock::new, properties);
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    // ---- Sprayer modes ------------------------------------------------------------------------------------------

    /** In {@code commonSetup}'s {@code enqueueWork}: the curing blocks of placed sources and the Liquid Sprayer modes. */
    public static void commonSetup() {
        PlacedFluids.CURING.put("plaster", () -> PLASTER_BLOCK.get());
        PlacedFluids.CURING.put("cement_slurry", () -> CEMENT_BLOCK.get());
        PlacedFluids.CURING.put("epoxy_resin", () -> EPOXY_BLOCK.get());
        PlacedFluids.WHITEWASH.put(Blocks.STONE, () -> WHITEWASHED_STONE.get());
        PlacedFluids.WHITEWASH.put(Blocks.COBBLESTONE, () -> WHITEWASHED_COBBLESTONE.get());
        PlacedFluids.WHITEWASH.put(Blocks.STONE_BRICKS, () -> WHITEWASHED_STONE_BRICKS.get());
        PlacedFluids.WHITEWASH.put(Blocks.BRICKS, () -> WHITEWASHED_BRICKS.get());

        SprayerModes.register("plaster", new StepMode(COST_POUR, (level, pos) -> pour(level, pos, PLASTER_BLOCK.get())));
        SprayerModes.register("cement_slurry", new StepMode(COST_POUR, (level, pos) -> pour(level, pos, CEMENT_BLOCK.get())));
        SprayerModes.register("whitewash", new StepMode(COST_COAT, Construction::whitewash));
        SprayerModes.register("fireproofing_compound", new StepMode(COST_COAT, Construction::fireproof));
        SprayerModes.register("waterproof_sealant", new StepMode(COST_COAT, Construction::seal));
        SprayerModes.register("dust_suppressant", new StepMode(COST_COAT, Construction::stabilise));
        SprayerModes.register("epoxy_resin", new StepMode(COST_POUR, Construction::epoxy));
    }

    /** Plaster, Cement Slurry and Epoxy Resin: one block per 250 mB. */
    public static final int COST_POUR = 250;
    /** Whitewash, Fireproofing, Sealant, Dust Suppressant: one block per 50 mB. */
    public static final int COST_COAT = 50;

    /** A mode that tries its operation on the block in front, then (stationary sprayers only) the one behind it. */
    private record StepMode(int cost, BiPredicate<Level, BlockPos> operation) implements SprayerModes.Mode {
        @Override
        public boolean apply(Level level, BlockPos target, Direction facing, boolean contraption) {
            for (int step = 0; step < (contraption ? 1 : 2); step++)
                if (operation.test(level, target.relative(facing, step)))
                    return true;
            return false;
        }
    }

    /** Sets {@code block} on an air block that touches a solid block (so it is applied to something, never in mid-air). */
    private static boolean pour(Level level, BlockPos pos, Block block) {
        if (!level.getBlockState(pos).isAir())
            return false;
        for (Direction dir : Direction.values()) {
            BlockPos neighbour = pos.relative(dir);
            if (level.getBlockState(neighbour).isFaceSturdy(level, neighbour, dir.getOpposite())) {
                level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_ALL);
                return true;
            }
        }
        return false;
    }

    /** Stone, Cobblestone, Stone Bricks and Bricks (and their slabs and stairs), and any log, become whitewashed. */
    private static boolean whitewash(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Block target = null;
        if (state.is(BlockTags.LOGS))
            target = WHITEWASHED_LOG.get();
        else
            target = family(state.getBlock(), Blocks.STONE, "whitewashed_stone", Blocks.STONE_SLAB, Blocks.STONE_STAIRS);
        if (target == null)
            target = family(state.getBlock(), Blocks.COBBLESTONE, "whitewashed_cobblestone", Blocks.COBBLESTONE_SLAB,
                Blocks.COBBLESTONE_STAIRS);
        if (target == null)
            target = family(state.getBlock(), Blocks.STONE_BRICKS, "whitewashed_stone_brick", Blocks.STONE_BRICK_SLAB,
                Blocks.STONE_BRICK_STAIRS);
        if (target == null)
            target = family(state.getBlock(), Blocks.BRICKS, "whitewashed_brick", Blocks.BRICK_SLAB, Blocks.BRICK_STAIRS);
        return target != null && replace(level, pos, state, target);
    }

    /** The whitewashed block for a vanilla block, slab or stairs of a family; null if the block is none of the three. */
    private static @Nullable Block family(Block block, Block full, String prefix, Block slab, Block stairs) {
        if (block == full)
            return BLOCKS.get(prefix.endsWith("_brick") ? prefix + "s" : prefix).get();
        if (block == slab)
            return BLOCKS.get(prefix + "_slab").get();
        if (block == stairs)
            return BLOCKS.get(prefix + "_stairs").get();
        return null;
    }

    /** Any planks, log or wool becomes the fireproofed block of its kind. */
    private static boolean fireproof(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Block target = state.is(BlockTags.PLANKS) ? FIREPROOFED_PLANKS.get()
            : state.is(BlockTags.LOGS) ? FIREPROOFED_LOG.get() : state.is(BlockTags.WOOL) ? FIREPROOFED_WOOL.get() : null;
        return target != null && replace(level, pos, state, target);
    }

    /** Stone and every concrete become sealed (decor only). */
    private static boolean seal(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Block target = null;
        if (state.is(Blocks.STONE))
            target = SEALED_STONE.get();
        else if (state.getBlock().builtInRegistryHolder().key().location().getPath().endsWith("_concrete")
            && "minecraft".equals(state.getBlock().builtInRegistryHolder().key().location().getNamespace()))
            target = SEALED_CONCRETE.get();
        return target != null && replace(level, pos, state, target);
    }

    /** Dirt (every kind), grass and gravel become Stabilised Road. */
    private static boolean stabilise(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return (state.is(BlockTags.DIRT) || state.is(Blocks.GRAVEL)) && replace(level, pos, state, STABILISED_ROAD.get());
    }

    /** Floor plates (the {@code epoxy_floor_targets} tag) become Epoxy Floor. */
    private static boolean epoxy(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(EPOXY_TARGETS) && replace(level, pos, state, EPOXY_FLOOR.get());
    }

    /** Replaces a block by another, keeping a pillar's axis and a slab's / stairs' shape. */
    private static boolean replace(Level level, BlockPos pos, BlockState from, Block to) {
        if (from.is(to))
            return false;
        BlockState out = to.defaultBlockState();
        for (var property : from.getProperties())
            if (out.hasProperty(property) && property != SlabBlock.WATERLOGGED)
                out = copy(out, from, property);
        level.setBlock(pos, out, Block.UPDATE_ALL);
        return true;
    }

    private static <T extends Comparable<T>> BlockState copy(BlockState out, BlockState from,
                                                             net.minecraft.world.level.block.state.properties.Property<T> property) {
        return out.setValue(property, from.getValue(property));
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<BlockItem> item : ITEMS)
            items.add(item.toStack());
        return items;
    }
}

package com.more_recipes.even_more_recipes.deepfreeze;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Deep Freeze chat 6: the Permafrost stone set (4 stones with stairs, slabs and walls), the Cryo Insulation set (casing, panel
 * block, hatch door, lamp), Rime Crystal decor (cluster, lantern, Insulated / Mirror Glass panes) and the Frost Vent. Every asset,
 * recipe and lang key is written by {@code tools/deepfreeze/gen_decor.py}.
 */
public final class DeepFreezeDecor {
    private static final List<DeferredItem<? extends Item>> TAB = new ArrayList<>();

    private static BlockBehaviour.Properties stone(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(2.0f, 6.0f).sound(SoundType.STONE).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties plate() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(3.0f, 8.0f)
            .sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties glass() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.6f).sound(SoundType.GLASS).noOcclusion()
            .isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false)
            .isViewBlocking((s, l, p) -> false);
    }

    private static <T extends Block> DeferredBlock<T> block(String id, Function<BlockBehaviour.Properties, T> factory,
                                                            BlockBehaviour.Properties props) {
        DeferredBlock<T> b = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, props);
        TAB.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(b));
        return b;
    }

    /** One stone with slab, stairs and wall. */
    public static final class StoneSet {
        public final DeferredBlock<Block> base;
        public final DeferredBlock<SlabBlock> slab;
        public final DeferredBlock<StairBlock> stairs;
        public final DeferredBlock<WallBlock> wall;

        StoneSet(String id, String variantId, MapColor color) {
            base = block(id, Block::new, stone(color));
            slab = block(variantId + "_slab", SlabBlock::new, stone(color));
            stairs = block(variantId + "_stairs", p -> new StairBlock(base.get().defaultBlockState(), p), stone(color));
            wall = block(variantId + "_wall", WallBlock::new, stone(color).forceSolidOn());
        }
    }

    // ---- Permafrost set -----------------------------------------------------------------------------------------------
    public static final StoneSet FROSTED_COBBLE = new StoneSet("frosted_cobble", "frosted_cobble", MapColor.COLOR_LIGHT_GRAY);
    public static final StoneSet PERMAFROST = new StoneSet("permafrost", "permafrost", MapColor.COLOR_BLUE);
    public static final StoneSet RIME_BRICKS = new StoneSet("rime_bricks", "rime_brick", MapColor.SNOW);
    public static final StoneSet GLACIAL_BRICKS = new StoneSet("glacial_bricks", "glacial_brick", MapColor.ICE);

    // ---- Cryo Insulation set ------------------------------------------------------------------------------------------
    public static final DeferredBlock<Block> CRYO_INSULATION_CASING = block("cryo_insulation_casing", Block::new, plate());
    public static final DeferredBlock<Block> CRYO_INSULATION_PANEL_BLOCK = block("cryo_insulation_panel_block", Block::new, plate());
    public static final BlockSetType HATCH_SET = BlockSetType.register(new BlockSetType(
        CreateEvenMoreRecipes.MODID + ":cryo_hatch", false, false, false,
        BlockSetType.PressurePlateSensitivity.EVERYTHING, SoundType.NETHERITE_BLOCK,
        SoundEvents.IRON_DOOR_CLOSE, SoundEvents.IRON_DOOR_OPEN, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundEvents.IRON_TRAPDOOR_OPEN,
        SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF, SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON,
        SoundEvents.STONE_BUTTON_CLICK_OFF, SoundEvents.STONE_BUTTON_CLICK_ON));
    public static final DeferredBlock<DoorBlock> CRYO_HATCH_DOOR = CreateEvenMoreRecipes.BLOCKS.registerBlock("cryo_hatch_door",
        p -> new DoorBlock(HATCH_SET, p), plate().noOcclusion().pushReaction(PushReaction.DESTROY));
    public static final DeferredItem<DoubleHighBlockItem> CRYO_HATCH_DOOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "cryo_hatch_door", p -> new DoubleHighBlockItem(CRYO_HATCH_DOOR.get(), p), new Item.Properties());
    public static final DeferredBlock<Block> CRYO_LAMP = block("cryo_lamp", Block::new, plate().lightLevel(s -> 15));

    // ---- Rime Crystal decor -------------------------------------------------------------------------------------------
    /** A decor block with a smaller collision box (cluster, lantern). */
    public static final class ShapedBlock extends Block {
        private final VoxelShape shape;

        public ShapedBlock(Properties properties, VoxelShape shape) {
            super(properties);
            this.shape = shape;
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return shape;
        }
    }

    public static final DeferredBlock<ShapedBlock> RIME_CRYSTAL_CLUSTER = block("rime_crystal_cluster",
        p -> new ShapedBlock(p, Block.box(3, 0, 3, 13, 13, 13)),
        BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(1.5f).sound(SoundType.AMETHYST_CLUSTER).noOcclusion()
            .lightLevel(s -> 7).requiresCorrectToolForDrops());
    public static final DeferredBlock<ShapedBlock> RIME_LANTERN = block("rime_lantern",
        p -> new ShapedBlock(p, Block.box(4, 0, 4, 12, 12, 12)),
        BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(1.5f).sound(SoundType.GLASS).noOcclusion()
            .lightLevel(s -> 14));
    public static final DeferredBlock<IronBarsBlock> INSULATED_GLASS_PANE = block("insulated_glass_pane", IronBarsBlock::new, glass());
    public static final DeferredBlock<IronBarsBlock> MIRROR_GLASS_PANE = block("mirror_glass_pane", IronBarsBlock::new, glass());

    // ---- Frost Vent ---------------------------------------------------------------------------------------------------
    /** Puffs cold fog (client particles only: no block entity, no ticker, no cold). */
    public static final class FrostVentBlock extends Block {
        public FrostVentBlock(Properties properties) {
            super(properties);
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (random.nextInt(3) != 0) {
                return;
            }
            double x = pos.getX() + 0.25 + random.nextDouble() * 0.5;
            double z = pos.getZ() + 0.25 + random.nextDouble() * 0.5;
            level.addParticle(ParticleTypes.CLOUD, x, pos.getY() + 1.02, z, 0.0, 0.03 + random.nextDouble() * 0.03, 0.0);
            if (random.nextInt(4) == 0) {
                level.addParticle(ParticleTypes.SNOWFLAKE, x, pos.getY() + 1.1, z,
                    (random.nextDouble() - 0.5) * 0.04, 0.05, (random.nextDouble() - 0.5) * 0.04);
            }
        }
    }

    public static final DeferredBlock<FrostVentBlock> FROST_VENT = block("frost_vent", FrostVentBlock::new, plate());

    private DeepFreezeDecor() {}

    public static void init() {}

    /** Every item of the set, in tab order (the door item replaces its block item). */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<? extends Item> i : TAB) {
            items.add(i.toStack());
        }
        items.add(CRYO_HATCH_DOOR_ITEM.toStack());
        return items;
    }
}

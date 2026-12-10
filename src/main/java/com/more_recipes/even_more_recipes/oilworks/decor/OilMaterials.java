package com.more_recipes.even_more_recipes.oilworks.decor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionItems;
import com.more_recipes.even_more_recipes.industry.asphalt.Asphalts;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Oil Works S4, materials and decor: Petroleum Coke (fuel, never in the coke tags), Carbon Black, the Graphite Electrode
 * (an Electrolyzer electrode with four times the Copper Electrode's life), Synthetic Fibre / Fabric, the Parachute, Tar
 * Paper, Asphalt Shingles, Road Markings, the Tyre Stack and the Paraffin Candle. Assets, recipes, tags and lang come
 * from {@code tools/oilworks/gen_ow_materials.py}. See {@code guide/systems/oilworks.md} "S4 as built".
 */
public final class OilMaterials {

    /** Petroleum Coke burns 4800 ticks (a Coal is 1600, the Coke 3200); its block burns nine times that. */
    public static final int COKE_BURN_TICKS = 4800;
    /** A Graphite Electrode lasts 4x a Copper Electrode (128 runs). */
    public static final int GRAPHITE_ELECTRODE_DURABILITY = 512;
    /** The Tyre Stack passes on this part of a fall's damage (a slime block passes none, plain blocks all). */
    public static final float TYRE_FALL_DAMAGE = 0.4f;

    private static final List<DeferredItem<? extends Item>> TAB = new ArrayList<>();

    private static <I extends Item> DeferredItem<I> item(String id, Function<Item.Properties, I> factory, Item.Properties props) {
        DeferredItem<I> item = CreateEvenMoreRecipes.ITEMS.registerItem(id, factory, props);
        TAB.add(item);
        return item;
    }

    private static DeferredItem<Item> item(String id) {
        return item(id, Item::new, new Item.Properties());
    }

    private static <B extends Block> DeferredBlock<B> block(String id, Function<BlockBehaviour.Properties, B> factory,
                                                            BlockBehaviour.Properties props) {
        return block(id, factory, props, BlockItem::new);
    }

    private static <B extends Block> DeferredBlock<B> block(String id, Function<BlockBehaviour.Properties, B> factory,
                                                            BlockBehaviour.Properties props,
                                                            java.util.function.BiFunction<B, Item.Properties, ? extends BlockItem> itemFactory) {
        DeferredBlock<B> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, props);
        TAB.add(CreateEvenMoreRecipes.ITEMS.registerItem(id, p -> itemFactory.apply(block.get(), p), new Item.Properties()));
        return block;
    }

    // ---- Items ------------------------------------------------------------------------------------------------

    public static final DeferredItem<ExpansionItems.Fuel> PETROLEUM_COKE = item("petroleum_coke",
        p -> new ExpansionItems.Fuel(p, COKE_BURN_TICKS), new Item.Properties());
    public static final DeferredItem<Item> CARBON_BLACK = item("carbon_black");
    public static final DeferredItem<Item> GRAPHITE_ELECTRODE = item("graphite_electrode", Item::new,
        new Item.Properties().stacksTo(1).durability(GRAPHITE_ELECTRODE_DURABILITY));
    public static final DeferredItem<Item> SYNTHETIC_FIBRE = item("synthetic_fibre");
    public static final DeferredItem<Item> SYNTHETIC_FABRIC = item("synthetic_fabric");
    public static final DeferredItem<ParachuteItem> PARACHUTE = item("parachute", ParachuteItem::new,
        new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> TAR_PAPER = item("tar_paper");

    // ---- Blocks -----------------------------------------------------------------------------------------------

    private static BlockBehaviour.Properties roadProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.0f, 6.0f).sound(SoundType.STONE)
            .requiresCorrectToolForDrops().speedFactor(Asphalts.SPEED_FACTOR);
    }

    private static BlockBehaviour.Properties shingleProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5f, 6.0f).sound(SoundType.STONE)
            .requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<Block> PETROLEUM_COKE_BLOCK = block("petroleum_coke_block", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(5.0f, 6.0f).sound(SoundType.STONE)
            .requiresCorrectToolForDrops(),
        (b, p) -> new FuelBlockItem(b, p, COKE_BURN_TICKS * 9));

    public static final DeferredBlock<Block> ASPHALT_SHINGLES = block("asphalt_shingles", Block::new, shingleProps());
    public static final DeferredBlock<SlabBlock> ASPHALT_SHINGLES_SLAB = block("asphalt_shingles_slab", SlabBlock::new,
        shingleProps());
    public static final DeferredBlock<StairBlock> ASPHALT_SHINGLES_STAIRS = block("asphalt_shingles_stairs",
        p -> new StairBlock(ASPHALT_SHINGLES.get().defaultBlockState(), p), shingleProps());

    /** Same speed bonus as Asphalt ({@link Asphalts#SPEED_FACTOR}). */
    public static final DeferredBlock<RoadMarkingBlock> ROAD_MARKING_WHITE = block("road_marking_white",
        RoadMarkingBlock::new, roadProps());
    public static final DeferredBlock<RoadMarkingBlock> ROAD_MARKING_YELLOW = block("road_marking_yellow",
        RoadMarkingBlock::new, roadProps());

    public static final DeferredBlock<TyreStackBlock> TYRE_STACK = block("tyre_stack", TyreStackBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.5f, 4.0f).sound(SoundType.WOOL));

    /** Lit light is 9 for one candle up to 12 for four (vanilla: 3 per candle). */
    public static final DeferredBlock<CandleBlock> PARAFFIN_CANDLE = block("paraffin_candle", CandleBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.SAND).noOcclusion().strength(0.1f).sound(SoundType.CANDLE)
            .lightLevel(state -> state.getValue(CandleBlock.LIT) ? 8 + state.getValue(CandleBlock.CANDLES) : 0)
            .pushReaction(PushReaction.DESTROY));

    private OilMaterials() {}

    /** Called from {@code OilWorks.init()}: loading the class registers everything above. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<? extends Item> item : TAB)
            items.add(item.toStack());
        return items;
    }

    /** A block item that burns in furnaces. */
    public static final class FuelBlockItem extends BlockItem {
        private final int burnTime;

        public FuelBlockItem(Block block, Properties properties, int burnTime) {
            super(block, properties);
            this.burnTime = burnTime;
        }

        @Override
        public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> recipeType) {
            return burnTime;
        }
    }

    /**
     * Held in either hand while falling, it gives Slow Falling every tick on the server (a 5 tick, hidden effect, so it
     * never beats a longer potion and leaves no icon or particles). It gives no flight and no elytra effect: standing,
     * swimming, gliding and creative flight are left alone.
     */
    public static final class ParachuteItem extends Item {
        public static final int EFFECT_TICKS = 5;

        public ParachuteItem(Properties properties) {
            super(properties);
        }

        @Override
        public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
            super.inventoryTick(stack, level, entity, slot, selected);
            if (level.isClientSide || !(entity instanceof Player player) || !isFalling(player))
                return;
            if (player.getMainHandItem() != stack && player.getOffhandItem() != stack)
                return;
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, EFFECT_TICKS, 0, true, false, false));
        }

        /** Falling: airborne, moving down, not gliding, not flying, not in water. */
        public static boolean isFalling(Player player) {
            return !player.onGround() && player.getDeltaMovement().y < -0.1 && !player.isFallFlying()
                && !player.getAbilities().flying && !player.isInWater() && !player.onClimbable();
        }
    }

    /** A painted Asphalt block: the lines run along the way the placing player faced. */
    public static class RoadMarkingBlock extends HorizontalDirectionalBlock {
        public static final MapCodec<RoadMarkingBlock> CODEC = simpleCodec(RoadMarkingBlock::new);

        public RoadMarkingBlock(Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
        }

        @Override
        protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return CODEC;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
        }

        @Override
        protected BlockState rotate(BlockState state, Rotation rotation) {
            return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
        }

        @Override
        protected BlockState mirror(BlockState state, Mirror mirror) {
            return state.rotate(mirror.getRotation(state.getValue(FACING)));
        }
    }

    /** Stacked tyres: a fall onto them costs {@value #TYRE_FALL_DAMAGE} of the damage. No bounce, no launch. */
    public static class TyreStackBlock extends Block {
        public TyreStackBlock(Properties properties) {
            super(properties);
        }

        @Override
        public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
            DamageSource source = level.damageSources().fall();
            entity.causeFallDamage(fallDistance, TYRE_FALL_DAMAGE, source);
        }
    }
}

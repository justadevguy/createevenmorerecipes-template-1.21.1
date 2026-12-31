package com.more_recipes.even_more_recipes.travel.water;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;
import java.util.Map;

import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Fast Travel chat 9: water routes for vanilla boats. */
public final class Waterways {

    public static final String TEXT = "createevenmorerecipes.water.";

    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).sound(SoundType.COPPER).strength(2.0f, 6.0f)
            .requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<CurrentJetBlock> JET =
        BLOCKS.registerBlock("current_jet", p -> new CurrentJetBlock(p, 24, 256, 0.5), props());
    public static final DeferredBlock<CurrentJetBlock> EXPRESS_JET =
        BLOCKS.registerBlock("express_jet", p -> new CurrentJetBlock(p, 48, 128, 1.0), props());
    public static final DeferredBlock<TowWinchBlock> TOW_WINCH =
        BLOCKS.registerBlock("tow_winch", TowWinchBlock::new, props());
    public static final DeferredBlock<LockGateBlock> LOCK_GATE = BLOCKS.registerBlock("lock_gate", LockGateBlock::new,
        props().noOcclusion().forceSolidOn());
    public static final DeferredBlock<LockPumpBlock> LOCK_PUMP =
        BLOCKS.registerBlock("lock_pump", LockPumpBlock::new, props());
    public static final DeferredBlock<MooringStageBlock> MOORING =
        BLOCKS.registerBlock("mooring_stage", MooringStageBlock::new, props().noOcclusion());
    public static final DeferredBlock<GuideBuoyBlock> BUOY = BLOCKS.registerBlock("guide_buoy", GuideBuoyBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).sound(SoundType.WOOD).instabreak().noOcclusion()
            .lightLevel(s -> 7));

    private static final List<DeferredItem<? extends BlockItem>> BLOCK_ITEMS = List.of(
        ITEMS.registerSimpleBlockItem(JET), ITEMS.registerSimpleBlockItem(EXPRESS_JET),
        ITEMS.registerSimpleBlockItem(TOW_WINCH), ITEMS.registerSimpleBlockItem(LOCK_GATE),
        ITEMS.registerSimpleBlockItem(LOCK_PUMP), ITEMS.registerSimpleBlockItem(MOORING),
        ITEMS.registerItem("guide_buoy", p -> new PlaceOnWaterBlockItem(BUOY.get(), p)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CurrentJetBlockEntity>> JET_BE =
        BLOCK_ENTITY_TYPES.register("current_jet", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CurrentJetBlockEntity(Waterways.JET_BE.get(), pos, state),
            JET.get(), EXPRESS_JET.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TowWinchBlockEntity>> TOW_BE =
        BLOCK_ENTITY_TYPES.register("tow_winch", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TowWinchBlockEntity(Waterways.TOW_BE.get(), pos, state), TOW_WINCH.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LockPumpBlockEntity>> PUMP_BE =
        BLOCK_ENTITY_TYPES.register("lock_pump", () -> BlockEntityType.Builder.of(
            (pos, state) -> new LockPumpBlockEntity(Waterways.PUMP_BE.get(), pos, state), LOCK_PUMP.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MooringStageBlockEntity>> MOORING_BE =
        BLOCK_ENTITY_TYPES.register("mooring_stage", () -> BlockEntityType.Builder.of(
            (pos, state) -> new MooringStageBlockEntity(Waterways.MOORING_BE.get(), pos, state), MOORING.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GuideBuoyBlockEntity>> BUOY_BE =
        BLOCK_ENTITY_TYPES.register("guide_buoy", () -> BlockEntityType.Builder.of(
            (pos, state) -> new GuideBuoyBlockEntity(Waterways.BUOY_BE.get(), pos, state), BUOY.get()).build(null));

    private Waterways() {}

    /** Loading the class adds the blocks and items to our registers. */
    public static void init() {}

    public static void commonSetup() {
        Map<DeferredBlock<? extends Block>, Double> stress = Map.of(JET, 4.0, EXPRESS_JET, 8.0, TOW_WINCH, 4.0,
            LOCK_PUMP, 8.0);
        stress.forEach((block, impact) -> BlockStressValues.IMPACTS.register(block.get(), () -> impact));
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.copyOf(BLOCK_ITEMS);
    }
}

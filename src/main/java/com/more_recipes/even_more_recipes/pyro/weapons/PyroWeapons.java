package com.more_recipes.even_more_recipes.pyro.weapons;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.traps.TrapOwnerBlockEntity;
import com.more_recipes.even_more_recipes.traps.TrapTier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Pyro chat 9 (Fire Weapons &amp; Traps): Flame Jet Trap (four tiers), Pitch and Fire Arrows, Incendiary Mine, Smoke Screen Generator,
 * Ember Bed and Napalm Pit. Hooked from {@code Pyro} with one line per method. Generator {@code tools/pyro/gen_pyro_chat9.py}.
 */
public final class PyroWeapons {

    private static BlockBehaviour.Properties metal(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3f, 6f).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion();
    }

    public static final Map<TrapTier, DeferredBlock<FlameJetTrapBlock>> FLAME_JETS = new EnumMap<>(TrapTier.class);
    private static final List<DeferredItem<BlockItem>> FLAME_JET_ITEMS = new ArrayList<>();

    static {
        for (TrapTier tier : new TrapTier[] { TrapTier.IRON, TrapTier.BRONZE, TrapTier.STEEL, TrapTier.BLAZESTEEL }) {
            DeferredBlock<FlameJetTrapBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(tier.id + "_flame_jet_trap",
                p -> new FlameJetTrapBlock(tier, p), metal(tier.mapColor));
            FLAME_JETS.put(tier, block);
            FLAME_JET_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlameJetBlockEntity>> FLAME_JET_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("flame_jet_trap", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FlameJetBlockEntity(PyroWeapons.FLAME_JET_BE.get(), pos, state),
            FLAME_JETS.values().stream().map(DeferredBlock::get).toArray(net.minecraft.world.level.block.Block[]::new)).build(null));

    public static final DeferredBlock<NapalmPitBlock> NAPALM_PIT = CreateEvenMoreRecipes.BLOCKS.registerBlock("napalm_pit",
        NapalmPitBlock::new, metal(MapColor.COLOR_ORANGE).lightLevel(s -> s.getValue(NapalmPitBlock.LIT) ? 15 : 0));
    public static final DeferredItem<BlockItem> NAPALM_PIT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(NAPALM_PIT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NapalmPitBlockEntity>> NAPALM_PIT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("napalm_pit", () -> BlockEntityType.Builder.of(
            (pos, state) -> new NapalmPitBlockEntity(PyroWeapons.NAPALM_PIT_BE.get(), pos, state), NAPALM_PIT.get()).build(null));

    public static final DeferredBlock<IncendiaryMineBlock> INCENDIARY_MINE = CreateEvenMoreRecipes.BLOCKS.registerBlock("incendiary_mine",
        IncendiaryMineBlock::new, metal(MapColor.COLOR_RED).noCollission());
    public static final DeferredItem<BlockItem> INCENDIARY_MINE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(INCENDIARY_MINE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrapOwnerBlockEntity>> INCENDIARY_MINE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("incendiary_mine", () -> BlockEntityType.Builder.of(
            PyroWeapons::mineEntity, INCENDIARY_MINE.get()).build(null));

    private static TrapOwnerBlockEntity mineEntity(BlockPos pos, BlockState state) {
        return new TrapOwnerBlockEntity(PyroWeapons.INCENDIARY_MINE_BE.get(), pos, state);
    }

    public static final DeferredBlock<SmokeScreenBlock> SMOKE_SCREEN = CreateEvenMoreRecipes.BLOCKS.registerBlock("smoke_screen_generator",
        SmokeScreenBlock::new, metal(MapColor.COLOR_GRAY));
    public static final DeferredItem<BlockItem> SMOKE_SCREEN_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SMOKE_SCREEN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmokeScreenBlockEntity>> SMOKE_SCREEN_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("smoke_screen_generator", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SmokeScreenBlockEntity(PyroWeapons.SMOKE_SCREEN_BE.get(), pos, state), SMOKE_SCREEN.get()).build(null));

    public static final DeferredBlock<EmberBedBlock> EMBER_BED = CreateEvenMoreRecipes.BLOCKS.registerBlock("ember_bed", EmberBedBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).strength(1.5f, 6f).sound(SoundType.NETHER_BRICKS).requiresCorrectToolForDrops()
            .noOcclusion().lightLevel(s -> s.getValue(EmberBedBlock.LIT) ? 8 : 0));
    public static final DeferredItem<BlockItem> EMBER_BED_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(EMBER_BED);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EmberBedBlockEntity>> EMBER_BED_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("ember_bed", () -> BlockEntityType.Builder.of(
            (pos, state) -> new EmberBedBlockEntity(PyroWeapons.EMBER_BED_BE.get(), pos, state), EMBER_BED.get()).build(null));

    public static final DeferredItem<FireArrowItem> PITCH_ARROW = CreateEvenMoreRecipes.ITEMS.registerItem("pitch_arrow",
        p -> new FireArrowItem(p, false));
    public static final DeferredItem<FireArrowItem> FIRE_ARROW = CreateEvenMoreRecipes.ITEMS.registerItem("fire_arrow",
        p -> new FireArrowItem(p, true));

    private PyroWeapons() {}

    /** Called from {@code Pyro.register}: the arrow impact listener. */
    public static void register() {
        NeoForge.EVENT_BUS.addListener(FireArrowItem::onImpact);
    }

    /** Called from {@code Pyro.init()}: loading the class registers everything. */
    public static void init() {}

    public static void commonSetup() {
        DispenserBlock.registerProjectileBehavior(PITCH_ARROW.get());
        DispenserBlock.registerProjectileBehavior(FIRE_ARROW.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLAME_JET_BE.get(), (be, side) -> be.tank);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, NAPALM_PIT_BE.get(), (be, side) -> be.tank);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SMOKE_SCREEN_BE.get(), (be, side) -> be.automation);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<BlockItem> item : FLAME_JET_ITEMS)
            items.add(item.toStack());
        for (DeferredItem<? extends Item> item : List.of(NAPALM_PIT_ITEM, INCENDIARY_MINE_ITEM, SMOKE_SCREEN_ITEM, EMBER_BED_ITEM,
            PITCH_ARROW, FIRE_ARROW))
            items.add(item.toStack());
        return items;
    }

    public static List<ItemStack> flameJetStacks() {
        return FLAME_JET_ITEMS.stream().map(DeferredItem::toStack).toList();
    }
}

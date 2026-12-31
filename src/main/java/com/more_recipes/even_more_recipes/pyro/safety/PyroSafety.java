package com.more_recipes.even_more_recipes.pyro.safety;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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

/**
 * Pyro chat 8 (Fire Safety): Fire Extinguisher, Heat Detector, Firebreak (with {@code FireBlockFirebreakMixin}), Fire Suit, Fire Control
 * Panel and Flare Gun. Hooked from {@code Pyro} with one line per method. Generator {@code tools/pyro/gen_pyro_chat8.py}.
 */
public final class PyroSafety {

    public static final DeferredBlock<HeatDetectorBlock> HEAT_DETECTOR = CreateEvenMoreRecipes.BLOCKS.registerBlock("heat_detector",
        HeatDetectorBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.5f, 4f).sound(SoundType.METAL)
            .noOcclusion().noCollission());
    public static final DeferredItem<BlockItem> HEAT_DETECTOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HEAT_DETECTOR);

    public static final DeferredBlock<FirebreakBlock> FIREBREAK = CreateEvenMoreRecipes.BLOCKS.registerBlock("firebreak", FirebreakBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(2f, 6f).sound(SoundType.STONE).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> FIREBREAK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FIREBREAK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FirebreakBlockEntity>> FIREBREAK_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("firebreak", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FirebreakBlockEntity(PyroSafety.FIREBREAK_BE.get(), pos, state), FIREBREAK.get()).build(null));

    public static final DeferredBlock<FireControlPanelBlock> FIRE_CONTROL_PANEL = CreateEvenMoreRecipes.BLOCKS.registerBlock("fire_control_panel",
        FireControlPanelBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(3.5f, 6f).sound(SoundType.METAL)
            .requiresCorrectToolForDrops().lightLevel(s -> s.getValue(FireControlPanelBlock.ALARM) ? 7 : 0));
    public static final DeferredItem<FireControlPanelItem> FIRE_CONTROL_PANEL_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem("fire_control_panel",
        p -> new FireControlPanelItem(FIRE_CONTROL_PANEL.get(), p));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FireControlPanelBlockEntity>> FIRE_CONTROL_PANEL_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("fire_control_panel", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FireControlPanelBlockEntity(PyroSafety.FIRE_CONTROL_PANEL_BE.get(), pos, state), FIRE_CONTROL_PANEL.get()).build(null));

    public static final DeferredItem<FireExtinguisherItem> FIRE_EXTINGUISHER = CreateEvenMoreRecipes.ITEMS.registerItem("fire_extinguisher",
        FireExtinguisherItem::new);
    public static final DeferredItem<FlareGunItem> FLARE_GUN = CreateEvenMoreRecipes.ITEMS.registerItem("flare_gun", FlareGunItem::new);

    private PyroSafety() {}

    /** Called from {@code Pyro.register(modEventBus)}: the Fire Suit's armour material. */
    public static void register(IEventBus modEventBus) {
        FireSuit.register(modEventBus);
    }

    /** Called from {@code Pyro.init()}: loading the classes registers everything. */
    public static void init() {
        FireSuit.pieces();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new FireExtinguisherItem.Handler(stack), FIRE_EXTINGUISHER);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<? extends Item> item : List.of(FIRE_EXTINGUISHER, HEAT_DETECTOR_ITEM, FIREBREAK_ITEM, FIRE_CONTROL_PANEL_ITEM, FLARE_GUN))
            items.add(item.toStack());
        for (DeferredItem<? extends Item> item : FireSuit.pieces())
            items.add(item.toStack());
        return items;
    }
}

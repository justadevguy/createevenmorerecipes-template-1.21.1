package com.more_recipes.even_more_recipes.culinary.pantry;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.spices.Spices;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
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
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Culinary chat 5: the Pantry Cabinet (36 slots, food only, a GUI) and the Food Display Case (four single-item slots shown
 * on plates under glass). Both take only food: anything with a food component, or an item of the Culinary tags
 * {@code culinary_foods}, {@code culinary_ingredients}, {@code culinary_drinks} or {@code culinary_spices}. Pipes, hoppers and
 * chutes reach them from every side.
 */
public final class Pantry {

    public static final TagKey<Item> FOODS = tag("culinary_foods");
    public static final TagKey<Item> INGREDIENTS = tag("culinary_ingredients");
    public static final TagKey<Item> DRINKS = tag("culinary_drinks");

    private static BlockBehaviour.Properties wood(MapColor colour, SoundType sound) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(2.0f).sound(sound).noOcclusion();
    }

    public static final DeferredBlock<PantryCabinetBlock> PANTRY_CABINET = CreateEvenMoreRecipes.BLOCKS.registerBlock("pantry_cabinet",
        PantryCabinetBlock::new, wood(MapColor.WOOD, SoundType.WOOD));
    public static final DeferredItem<BlockItem> PANTRY_CABINET_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PANTRY_CABINET);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PantryCabinetBlockEntity>> PANTRY_CABINET_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("pantry_cabinet", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PantryCabinetBlockEntity(Pantry.PANTRY_CABINET_BE.get(), pos, state), PANTRY_CABINET.get()).build(null));

    public static final DeferredBlock<FoodDisplayCaseBlock> FOOD_DISPLAY_CASE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "food_display_case", FoodDisplayCaseBlock::new, wood(MapColor.TERRACOTTA_WHITE, SoundType.GLASS));
    public static final DeferredItem<BlockItem> FOOD_DISPLAY_CASE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FOOD_DISPLAY_CASE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FoodDisplayCaseBlockEntity>> FOOD_DISPLAY_CASE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("food_display_case", () -> BlockEntityType.Builder.of(
            (pos, state) -> new FoodDisplayCaseBlockEntity(Pantry.FOOD_DISPLAY_CASE_BE.get(), pos, state), FOOD_DISPLAY_CASE.get()).build(null));

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<PantryCabinetMenu>> PANTRY_CABINET_MENU = MENUS.register("pantry_cabinet",
        () -> new MenuType<>((id, inv) -> new PantryCabinetMenu(id, inv, new FoodHandler(PantryCabinetBlockEntity.SLOTS, 64, () -> {})),
            FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<DisplaySource, PantryDisplaySource> DISPLAY_SOURCE =
        Workshop.DISPLAY_SOURCES.register("pantry", PantryDisplaySource::new);

    private Pantry() {}

    private static TagKey<Item> tag(String id) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, id));
    }

    /** Whether the Pantry Cabinet and the Display Case take this stack. */
    public static boolean isStorable(ItemStack stack) {
        return stack.has(DataComponents.FOOD) || stack.is(FOODS) || stack.is(INGREDIENTS) || stack.is(DRINKS) || stack.is(Spices.SPICES);
    }

    /** Loading the class registers the blocks, items and block entity types. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(PANTRY_CABINET.get(), DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PANTRY_CABINET_BE.get(), (be, side) -> be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FOOD_DISPLAY_CASE_BE.get(), (be, side) -> be.handler());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(PANTRY_CABINET_ITEM.toStack());
        items.add(FOOD_DISPLAY_CASE_ITEM.toStack());
        return items;
    }

    /** An item handler that holds only food (the same on both sides, so the menu predicts correctly). */
    public static class FoodHandler extends ItemStackHandler {

        private final int slotLimit;
        private final Runnable onChange;
        private final java.util.function.BooleanSupplier open;

        public FoodHandler(int slots, int slotLimit, Runnable onChange) {
            this(slots, slotLimit, onChange, () -> true);
        }

        /** {@code open}: false while the container takes nothing in (the Culinary II Refrigerator without its Cold Plate); taking out always works. */
        public FoodHandler(int slots, int slotLimit, Runnable onChange, java.util.function.BooleanSupplier open) {
            super(slots);
            this.slotLimit = slotLimit;
            this.onChange = onChange;
            this.open = open;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return open.getAsBoolean() && isStorable(stack);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slotLimit;
        }

        @Override
        protected void onContentsChanged(int slot) {
            onChange.run();
        }
    }
}

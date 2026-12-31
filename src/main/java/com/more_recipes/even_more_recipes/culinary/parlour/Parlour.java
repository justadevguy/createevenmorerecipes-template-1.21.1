package com.more_recipes.even_more_recipes.culinary.parlour;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.bakery.SugarRush;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The parlour and shop (Dessert Expansion chat 4): the Sundae Counter with its Sundae Glass, Sundae and Banana Split, the Dessert
 * Display Case, the Candy Jar and the Vending Machine. The Soda Fountain's floats are rows of the drinks table. Hooked from
 * {@code Culinary}.
 */
public final class Parlour {

    public static final TagKey<Item> SCOOPS = tag("sundae_scoops");
    public static final TagKey<Item> TOPPINGS = tag("sundae_toppings");
    public static final TagKey<Item> BANANA = tag("bananas");
    public static final TagKey<Item> CANDIES = tag("culinary_candies");
    private static final TagKey<Item> FROZEN_TREATS = tag("culinary_frozen_treats");

    public static final DeferredItem<Item> SUNDAE_GLASS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("sundae_glass");
    public static final DeferredItem<SundaeItem> SUNDAE = sundae("sundae");
    public static final DeferredItem<SundaeItem> BANANA_SPLIT = sundae("banana_split");

    public static final DeferredBlock<SundaeCounterBlock> SUNDAE_COUNTER = CreateEvenMoreRecipes.BLOCKS.registerBlock("sundae_counter",
        p -> new SundaeCounterBlock(p, Block.box(0, 0, 0, 16, 12, 16)), block(MapColor.QUARTZ, SoundType.STONE));
    public static final DeferredBlock<ShelfBlock> DESSERT_DISPLAY_CASE = shelf("dessert_display_case", 8, 1,
        Block.box(1, 0, 1, 15, 16, 15), MapColor.COLOR_PINK, (inv, stack) -> isDessert(stack));
    public static final DeferredBlock<ShelfBlock> CANDY_JAR = shelf("candy_jar", 4, 64, Block.box(4, 0, 4, 12, 13, 12),
        MapColor.NONE, (inv, stack) -> stack.is(CANDIES) && sameSweet(inv, stack));
    public static final DeferredBlock<VendingMachineBlock> VENDING_MACHINE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "dessert_vending_machine", VendingMachineBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(2.5f, 1200f).sound(SoundType.METAL).noOcclusion());

    public static final DeferredItem<BlockItem> SUNDAE_COUNTER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SUNDAE_COUNTER);
    public static final DeferredItem<BlockItem> DESSERT_DISPLAY_CASE_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(DESSERT_DISPLAY_CASE);
    public static final DeferredItem<BlockItem> CANDY_JAR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CANDY_JAR);
    public static final DeferredItem<BlockItem> VENDING_MACHINE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(VENDING_MACHINE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShelfBlockEntity>> SHELF_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("parlour_shelf", () -> BlockEntityType.Builder.of(ShelfBlockEntity::new,
            SUNDAE_COUNTER.get(), DESSERT_DISPLAY_CASE.get(), CANDY_JAR.get(),
            com.more_recipes.even_more_recipes.culinary.boba.Boba.MILK_TEA_BAR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VendingMachineBlockEntity>> VENDING_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("dessert_vending_machine", () -> BlockEntityType.Builder.of(
            VendingMachineBlockEntity::new, VENDING_MACHINE.get()).build(null));

    public static final DeferredHolder<DisplaySource, ParlourDisplaySource> DISPLAY_SOURCE =
        Workshop.DISPLAY_SOURCES.register("parlour", ParlourDisplaySource::new);

    private Parlour() {}

    private static TagKey<Item> tag(String id) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, id));
    }

    /** A default food value so that a stack not built on the counter (creative, commands) can still be eaten. */
    private static DeferredItem<SundaeItem> sundae(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id, SundaeItem::new,
            new Item.Properties().stacksTo(16).food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.5f).build()));
    }

    private static BlockBehaviour.Properties block(MapColor colour, SoundType sound) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(1.5f).sound(sound).noOcclusion();
    }

    private static DeferredBlock<ShelfBlock> shelf(String id, int slots, int limit, VoxelShape shape, MapColor colour,
                                                   ShelfBlock.Filter filter) {
        return CreateEvenMoreRecipes.BLOCKS.registerBlock(id, p -> new ShelfBlock(p, slots, limit, shape, filter),
            block(colour, SoundType.GLASS));
    }

    private static boolean isDessert(ItemStack stack) {
        return stack.is(SugarRush.DESSERTS) || stack.is(FROZEN_TREATS) || stack.is(CANDIES);
    }

    private static boolean sameSweet(IItemHandler inv, ItemStack stack) {
        for (int i = 0; i < inv.getSlots(); i++)
            if (!inv.getStackInSlot(i).isEmpty() && !inv.getStackInSlot(i).is(stack.getItem()))
                return false;
        return true;
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(DESSERT_DISPLAY_CASE.get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(CANDY_JAR.get(), DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(VENDING_MACHINE.get(), DISPLAY_SOURCE.get());
    }

    /** The Sundae Counter is built by hand only, so it offers pipes nothing. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SHELF_BE.get(),
            (be, side) -> be.getBlockState().getBlock() instanceof SundaeCounterBlock
                || be.getBlockState().getBlock() instanceof com.more_recipes.even_more_recipes.culinary.boba.MilkTeaBarBlock ? null : be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, VENDING_BE.get(), (be, side) -> be.restockHandler());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<?> item : List.of(SUNDAE_COUNTER_ITEM, DESSERT_DISPLAY_CASE_ITEM, CANDY_JAR_ITEM, VENDING_MACHINE_ITEM,
                SUNDAE_GLASS, SUNDAE, BANANA_SPLIT))
            items.add(item.toStack());
        return items;
    }
}

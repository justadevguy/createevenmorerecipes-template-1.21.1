package com.more_recipes.even_more_recipes.culinary.bakery;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Bakery chat 3, Showpieces: the Wedding Cake ({@link WeddingCakeBlock}, up to three tiers), the Birthday Cake
 * ({@link BirthdayCakeBlock}, lightable Number Candles), the Cake Stand with its Cake Dome ({@link CakeStandBlock}), the Cupcake Tower
 * ({@link CupcakeTowerBlock}) and Sugar Rush ({@link SugarRush}). The foods, frosted cupcakes and Number Candles are generated in
 * {@link BakeryShowpieceFoods}. Guide: {@code guide/systems/bakery.md}. Hooked from {@link Bakery}.
 */
public final class BakeryShowpieces {

    /** Every cupcake the Cupcake Tower holds. */
    public static final TagKey<Item> CUPCAKES = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "cupcakes"));

    private static final List<DeferredItem<?>> TAB = new ArrayList<>();

    public static final DeferredBlock<WeddingCakeBlock> WEDDING_CAKE = CreateEvenMoreRecipes.BLOCKS.registerBlock("wedding_cake",
        props -> new WeddingCakeBlock(props, () -> BakeryShowpieceFoods.WEDDING_CAKE_SLICE.get()), cakeProps(MapColor.SNOW));
    public static final DeferredItem<BlockItem> WEDDING_CAKE_ITEM = tab(
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(WEDDING_CAKE, new Item.Properties().stacksTo(1)));

    public static final DeferredBlock<BirthdayCakeBlock> BIRTHDAY_CAKE = CreateEvenMoreRecipes.BLOCKS.registerBlock("birthday_cake",
        props -> new BirthdayCakeBlock(props, () -> BakeryShowpieceFoods.BIRTHDAY_CAKE_SLICE.get()),
        cakeProps(MapColor.COLOR_PINK).lightLevel(state -> state.getValue(BirthdayCakeBlock.LIT) ? 6 : 0));
    public static final DeferredItem<BlockItem> BIRTHDAY_CAKE_ITEM = tab(
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BIRTHDAY_CAKE, new Item.Properties().stacksTo(1)));

    public static final DeferredBlock<CakeStandBlock> CAKE_STAND = CreateEvenMoreRecipes.BLOCKS.registerBlock("cake_stand",
        CakeStandBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(1.0f).sound(SoundType.STONE)
            .noOcclusion());
    public static final DeferredItem<BlockItem> CAKE_STAND_ITEM = tab(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CAKE_STAND));
    public static final DeferredItem<Item> CAKE_DOME = tab(CreateEvenMoreRecipes.ITEMS.registerSimpleItem("cake_dome"));

    public static final DeferredBlock<CupcakeTowerBlock> CUPCAKE_TOWER = CreateEvenMoreRecipes.BLOCKS.registerBlock("cupcake_tower",
        CupcakeTowerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(1.0f).sound(SoundType.STONE)
            .noOcclusion());
    public static final DeferredItem<BlockItem> CUPCAKE_TOWER_ITEM = tab(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CUPCAKE_TOWER));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CupcakeTowerBlockEntity>> CUPCAKE_TOWER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("cupcake_tower", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CupcakeTowerBlockEntity(BakeryShowpieces.CUPCAKE_TOWER_BE.get(), pos, state), CUPCAKE_TOWER.get()).build(null));

    private BakeryShowpieces() {}

    private static BlockBehaviour.Properties cakeProps(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).forceSolidOn().noOcclusion().strength(0.5f).sound(SoundType.WOOL)
            .pushReaction(PushReaction.DESTROY);
    }

    private static <T extends Item> DeferredItem<T> tab(DeferredItem<T> item) {
        TAB.add(item);
        return item;
    }

    /** The Number Candle of {@code digit} (0 to 9). */
    public static Item candle(int digit) {
        return BakeryShowpieceFoods.NUMBER_CANDLES.get(digit).get();
    }

    /** The digit of a Number Candle stack, or -1 for any other item. */
    public static int digitOf(ItemStack stack) {
        for (int digit = 0; digit < BakeryShowpieceFoods.NUMBER_CANDLES.size(); digit++)
            if (stack.is(BakeryShowpieceFoods.NUMBER_CANDLES.get(digit).get()))
                return digit;
        return -1;
    }

    /** Loading the class registers the blocks and items. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CUPCAKE_TOWER_BE.get(), (be, side) -> be.handler());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<?> item : TAB)
            items.add(item.toStack());
        return items;
    }
}

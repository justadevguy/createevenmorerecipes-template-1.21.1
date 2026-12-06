package com.more_recipes.even_more_recipes.frontier.copper_tools;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Frontier FR19: Copper Tools (sword, pickaxe, axe, shovel, hoe), a tier between stone and iron that oxidises like
 * copper. Oxidation is the int component {@code oxidation} (0 to 3) and wax the bool component {@code waxed}; see
 * {@link CopperTool} for the rules and {@code guide/systems/frontier.md}.
 */
public final class CopperTools {

    private static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, CreateEvenMoreRecipes.MODID);

    /** Oxidation stage of a tool: 0 clean, 1 Exposed, 2 Weathered, 3 Oxidized. Absent means 0. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> OXIDATION =
        COMPONENTS.registerComponentType("oxidation", b -> b
            .persistent(Codec.intRange(0, 3))
            .networkSynchronized(ByteBufCodecs.VAR_INT));
    /** A waxed tool never oxidises (Bulk Weathering skips it too). Absent means not waxed. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> WAXED =
        COMPONENTS.registerComponentType("waxed", b -> b
            .persistent(Codec.BOOL)
            .networkSynchronized(ByteBufCodecs.BOOL));

    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<CopperToolWaxingRecipe>> WAXING_SERIALIZER =
        SERIALIZERS.register("copper_tool_waxing", () -> new SimpleCraftingRecipeSerializer<>(CopperToolWaxingRecipe::new));
    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<CopperToolSandingRecipe>> SANDING_SERIALIZER =
        SERIALIZERS.register("copper_tool_sanding", () -> new SimpleCraftingRecipeSerializer<>(CopperToolSandingRecipe::new));

    /** Between stone and iron: 190 uses, speed 5, +1.5 attack, enchantability 13, stone-level blocks, repaired with copper ingots. */
    public static final Tier TIER = new SimpleTier(BlockTags.INCORRECT_FOR_STONE_TOOL, 190, 5.0F, 1.5F, 13,
        () -> Ingredient.of(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/copper"))));

    public static final DeferredItem<CopperSwordItem> SWORD = CreateEvenMoreRecipes.ITEMS.registerItem(
        "copper_sword", CopperSwordItem::new, new Item.Properties());
    public static final DeferredItem<CopperPickaxeItem> PICKAXE = CreateEvenMoreRecipes.ITEMS.registerItem(
        "copper_pickaxe", CopperPickaxeItem::new, new Item.Properties());
    public static final DeferredItem<CopperAxeItem> AXE = CreateEvenMoreRecipes.ITEMS.registerItem(
        "copper_axe", CopperAxeItem::new, new Item.Properties());
    public static final DeferredItem<CopperShovelItem> SHOVEL = CreateEvenMoreRecipes.ITEMS.registerItem(
        "copper_shovel", CopperShovelItem::new, new Item.Properties());
    public static final DeferredItem<CopperHoeItem> HOE = CreateEvenMoreRecipes.ITEMS.registerItem(
        "copper_hoe", CopperHoeItem::new, new Item.Properties());

    private CopperTools() {}

    /** Called from {@code Frontier.init()}: loading the class adds the items to our register. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
        SERIALIZERS.register(modEventBus);
    }

    /** The five tools, for the client's item property and the JEI info page. */
    public static List<DeferredItem<? extends Item>> tools() {
        return List.of(SWORD, PICKAXE, AXE, SHOVEL, HOE);
    }

    /** Creative tab entries, in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<? extends Item> tool : tools())
            items.add(tool.toStack());
        return items;
    }
}

package com.more_recipes.even_more_recipes.hardware.client;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * The "Used in" tooltips on the small parts (items of {@code createevenmorerecipes:hardware_parts}). While Shift is
 * held, up to {@link #MAX_LINES} result items of recipes that use the part are listed. The part -> results index is
 * built lazily from the client's synced recipes on the first tooltip request, in one pass over every recipe, and
 * dropped when recipes are resynced or the player leaves the world.
 */
public final class PartUsageTooltips {

    private static final int MAX_LINES = 6;
    private static final TagKey<Item> PARTS = tag(CreateEvenMoreRecipes.MODID, "hardware_parts");
    private static final List<TagKey<Item>> RECYCLING = List.of(
        tag("c", "nuggets"), tag("c", "ingots"), tag("c", "plates"), tag("c", "storage_blocks"));
    private static final ResourceLocation SALVAGING = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "salvaging");

    /** Null until built. Replaced wholesale, never mutated after publication. */
    private static volatile @Nullable Map<Item, List<Item>> index;

    private PartUsageTooltips() {}

    private static TagKey<Item> tag(String namespace, String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    public static void init(IEventBus modEventBus) {
        // Lowest priority: Create's TooltipModifier lines (the "Hold [Shift]" summary) are added first.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, PartUsageTooltips::onTooltip);
        NeoForge.EVENT_BUS.addListener(PartUsageTooltips::onRecipesUpdated);
        NeoForge.EVENT_BUS.addListener(PartUsageTooltips::onLoggingOut);
    }

    private static void onRecipesUpdated(RecipesUpdatedEvent event) {
        index = null;
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        index = null;
    }

    private static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !stack.is(PARTS) || !Screen.hasShiftDown())
            return;
        Map<Item, List<Item>> map = index;
        if (map == null) {
            map = build();
            if (map == null)
                return;
            index = map;
        }
        List<Item> results = map.get(stack.getItem());
        if (results == null || results.isEmpty())
            return;
        List<Component> lines = event.getToolTip();
        lines.add(Component.translatable("createevenmorerecipes.hardware.used_in").withStyle(net.minecraft.ChatFormatting.GRAY));
        int shown = Math.min(MAX_LINES, results.size());
        for (int i = 0; i < shown; i++)
            lines.add(Component.literal("  ").append(results.get(i).getDescription()).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
        if (results.size() > shown)
            lines.add(Component.translatable("createevenmorerecipes.hardware.used_in.more", results.size() - shown)
                .withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
    }

    /** One pass over every recipe; null when no level is loaded (nothing is cached then). */
    private static @Nullable Map<Item, List<Item>> build() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null)
            return null;
        RecipeManager manager = mc.level.getRecipeManager();
        RegistryAccess access = mc.level.registryAccess();

        List<Item> parts = new ArrayList<>();
        BuiltInRegistries.ITEM.getTag(PARTS).ifPresent(set -> set.forEach(holder -> parts.add(holder.value())));
        List<ItemStack> partStacks = new ArrayList<>();
        for (Item part : parts)
            partStacks.add(new ItemStack(part));

        Map<Item, Set<Item>> found = new HashMap<>();
        Collection<RecipeHolder<?>> recipes = manager.getRecipes();
        for (RecipeHolder<?> holder : recipes) {
            try {
                Recipe<?> recipe = holder.value();
                if (SALVAGING.equals(BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType())))
                    continue;
                List<Ingredient> ingredients = new ArrayList<>(recipe.getIngredients());
                if (recipe instanceof StampingRecipe stamping && stamping.supply() != null)
                    ingredients.add(stamping.supply());
                if (recipe instanceof SequencedAssemblyRecipe assembly) {
                    ingredients.add(assembly.getIngredient());
                    for (SequencedRecipe<?> step : assembly.getSequence()) {
                        ProcessingRecipe<?, ?> stepRecipe = step.getRecipe();
                        if (stepRecipe != null)
                            ingredients.addAll(stepRecipe.getIngredients());
                    }
                }
                if (ingredients.isEmpty())
                    continue;
                ItemStack resultStack = recipe.getResultItem(access);
                if (resultStack.isEmpty())
                    continue;
                Item result = resultStack.getItem();
                if (isRecycling(resultStack))
                    continue;
                for (int i = 0; i < partStacks.size(); i++) {
                    Item part = parts.get(i);
                    if (part == result)
                        continue;
                    ItemStack partStack = partStacks.get(i);
                    for (Ingredient ingredient : ingredients) {
                        if (!ingredient.isEmpty() && ingredient.test(partStack)) {
                            found.computeIfAbsent(part, k -> new LinkedHashSet<>()).add(result);
                            break;
                        }
                    }
                }
            } catch (RuntimeException e) {
                // A broken third-party recipe must never break tooltips.
            }
        }

        Comparator<Item> order = Comparator
            .comparingInt((Item item) -> isOurs(item) ? 0 : 1)
            .thenComparing(item -> item.getDescription().getString());
        Map<Item, List<Item>> result = new HashMap<>();
        found.forEach((part, set) -> {
            List<Item> list = new ArrayList<>(set);
            list.sort(order);
            result.put(part, List.copyOf(list));
        });
        return result;
    }

    private static boolean isOurs(Item item) {
        String namespace = BuiltInRegistries.ITEM.getKey(item).getNamespace();
        return namespace.equals(CreateEvenMoreRecipes.MODID) || namespace.equals("create");
    }

    private static boolean isRecycling(ItemStack stack) {
        if (stack.getItem() instanceof BucketItem || BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().endsWith("_bucket"))
            return true;
        for (TagKey<Item> tag : RECYCLING)
            if (stack.is(tag))
                return true;
        return false;
    }
}

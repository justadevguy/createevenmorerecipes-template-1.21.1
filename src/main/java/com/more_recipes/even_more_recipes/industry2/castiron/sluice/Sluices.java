package com.more_recipes.even_more_recipes.industry2.castiron.sluice;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Industry II B: the Washing Sluice and its recipe type {@code createevenmorerecipes:washing} (one item and water in,
 * items out). The Settling Tank itself already exists (Fluid Expansion, {@code fluids/settling/}); the Cast Iron
 * tier only adds recipes to it.
 */
public final class Sluices {

    /** Create's standard processing JSON, in {@code recipe/washing/}. */
    public static final WorkshopRecipeType SLUICING = WorkshopRecipeType.create("washing", SluiceRecipe::new);

    public static final DeferredBlock<SluiceBlock> SLUICE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "sluice", SluiceBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3f, 6f).sound(SoundType.METAL)
            .requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredItem<BlockItem> SLUICE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SLUICE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SluiceBlockEntity>> SLUICE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("sluice", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SluiceBlockEntity(Sluices.SLUICE_BE.get(), pos, state), SLUICE.get()).build(null));

    private static @Nullable RecipeManager cachedManager;
    private static List<RecipeHolder<SluiceRecipe>> cachedRecipes = List.of();

    private Sluices() {}

    public static void init() {}

    /** Every sluicing recipe (cached per recipe manager). */
    public static List<RecipeHolder<SluiceRecipe>> recipes(Level level) {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(SLUICING.<SingleRecipeInput, SluiceRecipe>getType());
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SLUICE_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SLUICE_BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(SLUICE_ITEM.toStack());
    }
}

package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.components.Components;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * The JEI "Component Catalog": one page per kind of component (passive, active, ...), listing every part of the kind and the
 * machine that makes it. Built on the client from {@link Components#PARTS}; the pages are data for JEI only and are never
 * registered with the game.
 */
@ParametersAreNonnullByDefault
public class ComponentCatalogCategory extends CreateRecipeCategory<ComponentCatalogCategory.CatalogRecipe> {

    public ComponentCatalogCategory(Info<CatalogRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<CatalogRecipe> create() {
        var builder = new CreateRecipeCategory.Builder<CatalogRecipe>(CatalogRecipe.class).addRecipes(ComponentCatalogCategory::load);
        Components.MACHINES.values().forEach(machine -> builder.catalyst(machine.block()::get));
        return builder.itemIcon(Components.MACHINES.get("component_assembler").block().get())
            .emptyBackground(178, 70)
            .build(FabricationJEI.id("component_catalog"), ComponentCatalogCategory::new);
    }

    /** One page: the kind, the machine that makes its parts and the parts. */
    public record CatalogRecipe(String kind, String machine, List<ItemStack> parts) implements Recipe<RecipeInput> {
        @Override public boolean matches(RecipeInput input, Level level) { return false; }
        @Override public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) { return parts.get(0).copy(); }
        @Override public boolean canCraftInDimensions(int width, int height) { return false; }
        @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return parts.get(0); }
        @Override public RecipeSerializer<?> getSerializer() { return RecipeSerializer.SHAPELESS_RECIPE; }
        @Override public RecipeType<?> getType() { return RecipeType.CRAFTING; }
    }

    private static Collection<RecipeHolder<CatalogRecipe>> load() {
        Map<String, List<ItemStack>> byKind = new LinkedHashMap<>();
        Map<String, String> machineOf = new LinkedHashMap<>();
        for (Components.Part part : Components.PARTS) {
            byKind.computeIfAbsent(part.kind(), k -> new ArrayList<>()).add(Components.ITEMS.get(part.id()).toStack());
            machineOf.putIfAbsent(part.kind(), part.machine());
        }
        List<RecipeHolder<CatalogRecipe>> out = new ArrayList<>();
        byKind.forEach((kind, parts) -> out.add(new RecipeHolder<>(FabricationJEI.id("component_catalog/" + kind),
            new CatalogRecipe(kind, machineOf.get(kind), parts))));
        return out;
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, CatalogRecipe recipe, IFocusGroup focuses) {
        for (int i = 0; i < recipe.parts().size(); i++)
            builder.addSlot(RecipeIngredientRole.OUTPUT, 8 + (i % 8) * 19, 32 + (i / 8) * 19)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStack(recipe.parts().get(i));
    }

    @Override
    protected void draw(CatalogRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        var machine = Components.MACHINES.get(recipe.machine());
        AllGuiTextures.JEI_ARROW.render(graphics, 34, 8);
        GuiGameElement.of(machine.block().get().asItem()).scale(1.5).at(60, 2).render(graphics);
        graphics.drawString(font, Component.translatable("createevenmorerecipes.components.catalog." + recipe.kind()), 90, 6, 0x404040, false);
        graphics.drawString(font, Component.translatable("createevenmorerecipes.components.made_in", machine.block().get().getName()),
            90, 18, 0x808080, false);
    }
}

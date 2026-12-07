package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.Lubrication;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI "Lubricants" page: one entry per {@link Lubricant} grade (a fluid or a grease item) with its machine speed, its
 * Trip Hammer speed and how long it lasts. Not a real recipe type: the records only carry data to JEI. The catalysts
 * (Drip Oilers, Central Lubricator, Oil Cans, greases) belong to other stages and are looked up by id at runtime, so
 * a missing one is skipped. Title lang key {@code createevenmorerecipes.recipe.lubricants}.
 */
@ParametersAreNonnullByDefault
public class LubricantsCategory extends CreateRecipeCategory<LubricantsCategory.LubricantRecipe> {

    /** Item ids of the lubrication machines and cans, looked up at runtime. */
    static final List<String> MACHINE_IDS = List.of("drip_oiler", "compressed_drip_oiler", "central_lubricator", "oil_can", "steel_oil_can");

    public LubricantsCategory(Info<LubricantRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link LubricationJEI}. */
    public static CreateRecipeCategory<LubricantRecipe> create() {
        return new CreateRecipeCategory.Builder<LubricantRecipe>(LubricantRecipe.class)
            .addRecipes(LubricantsCategory::load)
            .itemIcon(iconItem())
            .emptyBackground(178, 60)
            .build(LubricationJEI.id("lubricants"), LubricantsCategory::new);
    }

    private static Item iconItem() {
        return optional("drip_oiler").orElse(Lubrication.GREASE.get());
    }

    static java.util.Optional<Item> optional(String path) {
        return BuiltInRegistries.ITEM.getOptional(LubricationJEI.id(path));
    }

    /** The record the page shows. It only exists to carry data to JEI; vanilla never sees it. */
    public record LubricantRecipe(Lubricant lubricant) implements Recipe<RecipeInput> {
        @Override public boolean matches(RecipeInput input, Level level) { return false; }
        @Override public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) { return ItemStack.EMPTY; }
        @Override public boolean canCraftInDimensions(int width, int height) { return false; }
        @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return ItemStack.EMPTY; }
        @Override public RecipeSerializer<?> getSerializer() { return RecipeSerializer.SHAPELESS_RECIPE; }
        @Override public RecipeType<?> getType() { return RecipeType.CRAFTING; }
    }

    private static Collection<RecipeHolder<LubricantRecipe>> load() {
        List<RecipeHolder<LubricantRecipe>> out = new ArrayList<>();
        for (Lubricant lubricant : Lubricant.ALL)
            out.add(new RecipeHolder<>(LubricationJEI.id("lubricants/" + lubricant.id()), new LubricantRecipe(lubricant)));
        return out;
    }

    @Override
    @SuppressWarnings("removal") // setFluidRenderer, as in Create's own addFluidSlot
    protected void setRecipe(IRecipeLayoutBuilder builder, LubricantRecipe recipe, IFocusGroup focuses) {
        Lubricant lubricant = recipe.lubricant();
        var slot = builder.addSlot(RecipeIngredientRole.INPUT, 4, 4).setBackground(getRenderedSlot(), -1, -1);
        if (lubricant.isFluid()) {
            FluidStack stack = new FluidStack(lubricant.fluid().get(), 1000);
            slot.addIngredient(NeoForgeTypes.FLUID_STACK, stack).setFluidRenderer(stack.getAmount(), false, 16, 16);
        } else {
            slot.addItemStack(new ItemStack(lubricant.item().get()));
        }
    }

    @Override
    protected void draw(LubricantRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        Lubricant lubricant = recipe.lubricant();
        graphics.drawString(font, lubricant.displayName(), 26, 8, 0x404040, false);
        graphics.drawString(font, Component.translatable("createevenmorerecipes.lubricants.speed",
            Lubrications.formatFactor(lubricant.speed())), 4, 26, 0x404040, false);
        graphics.drawString(font, Component.translatable("createevenmorerecipes.lubricants.hammer",
            Lubrications.formatFactor(lubricant.hammerSpeed())), 4, 36, 0x404040, false);
        Component last = lubricant.isFluid()
            ? Component.translatable("createevenmorerecipes.lubricants.fluid_rate", Lubrications.formatFactor(lubricant.ticksPerMb() / 20f))
            : Component.translatable("createevenmorerecipes.lubricants.grease_time", Lubrications.formatFactor(lubricant.greaseTicks() / 1200f));
        graphics.drawString(font, last, 4, 46, 0x808080, false);
    }

    /** The lubrication machines and every grease, as catalysts; a machine that isn't registered is skipped. */
    @Override
    public void registerCatalysts(IRecipeCatalystRegistration registration) {
        for (String id : MACHINE_IDS)
            optional(id).ifPresent(item -> registration.addRecipeCatalyst(new ItemStack(item), getRecipeType()));
        for (Lubricant lubricant : Lubricant.GREASES)
            registration.addRecipeCatalyst(new ItemStack(lubricant.item().get()), getRecipeType());
    }
}

package com.more_recipes.even_more_recipes.compat.jei;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.bitsbobs.BitsBobs;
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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * The JEI "Bits & Bobs Catalog": one page per form (22) and per soft part (4), read on the client from
 * {@code assets/createevenmorerecipes/bitsbobs/catalog.json} (written by {@code tools/smallparts/gen_smallparts.py}): the stock
 * (cycling through the eight metals), the machine, the part in every metal, the parts per run and how the yield compares with a
 * hand route. It extends the Part Yields idea to the machines whose parts have no crafting route to compare with. A missing or
 * garbled file logs a {@code Bits catalog:} warning and gives no pages.
 */
@ParametersAreNonnullByDefault
public class BitsCatalogCategory extends CreateRecipeCategory<BitsCatalogCategory.CatalogRecipe> {

    private static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "bitsbobs/catalog.json");

    public BitsCatalogCategory(Info<CatalogRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<CatalogRecipe> create() {
        var builder = new CreateRecipeCategory.Builder<CatalogRecipe>(CatalogRecipe.class).addRecipes(BitsCatalogCategory::load);
        BitsBobs.MACHINES.forEach((id, machine) -> {
            if (!id.equals("kitting_bench") && !id.equals("plating_barrel") && !id.equals("riveting_station"))
                builder.catalyst(machine.block()::get);
        });
        return builder.itemIcon(BitsBobs.MACHINES.get("gear_shaper").block().get())
            .emptyBackground(178, 92)
            .build(FabricationJEI.id("bits_catalog"), BitsCatalogCategory::new);
    }

    /** The record a page shows; it only carries data to JEI and is never registered with the game. */
    public record CatalogRecipe(String id, String name, String machine, String input, int perRun, int time, double baseline,
                                double ratio, List<ItemStack> stocks, List<ItemStack> parts) implements Recipe<RecipeInput> {
        @Override public boolean matches(RecipeInput input, Level level) { return false; }
        @Override public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) { return parts.get(0).copy(); }
        @Override public boolean canCraftInDimensions(int width, int height) { return false; }
        @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return parts.get(0); }
        @Override public RecipeSerializer<?> getSerializer() { return RecipeSerializer.SHAPELESS_RECIPE; }
        @Override public RecipeType<?> getType() { return RecipeType.CRAFTING; }
    }

    private static Collection<RecipeHolder<CatalogRecipe>> load() {
        List<RecipeHolder<CatalogRecipe>> out = new ArrayList<>();
        try {
            var resource = Minecraft.getInstance().getResourceManager().getResource(FILE);
            if (resource.isEmpty()) {
                CreateEvenMoreRecipes.LOGGER.warn("Bits catalog: {} is missing, the page stays empty", FILE);
                return out;
            }
            JsonArray entries;
            try (Reader reader = resource.get().openAsReader()) {
                entries = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("entries");
            }
            for (JsonElement element : entries) {
                try {
                    JsonObject json = element.getAsJsonObject();
                    String id = json.get("id").getAsString();
                    out.add(new RecipeHolder<>(FabricationJEI.id("bits_catalog/" + id), parse(id, json)));
                } catch (Exception e) {
                    CreateEvenMoreRecipes.LOGGER.warn("Bits catalog: skipping a garbled entry in {}: {}", FILE, e.toString());
                }
            }
        } catch (Exception e) {
            CreateEvenMoreRecipes.LOGGER.warn("Bits catalog: could not read {}: {}", FILE, e.toString());
            return new ArrayList<>();
        }
        return out;
    }

    private static CatalogRecipe parse(String id, JsonObject json) {
        List<ItemStack> stocks = new ArrayList<>();
        for (JsonElement stock : json.getAsJsonArray("stocks")) {
            String text = stock.getAsString();
            if (text.contains("/")) {
                for (ItemStack stack : Ingredient.of(TagKey.create(Registries.ITEM, ResourceLocation.parse(text))).getItems())
                    stocks.add(stack);
            } else {
                stocks.add(new ItemStack(item(text)));
            }
        }
        List<ItemStack> parts = new ArrayList<>();
        for (JsonElement part : json.getAsJsonArray("parts"))
            parts.add(new ItemStack(item(part.getAsString())));
        if (parts.isEmpty() || stocks.isEmpty())
            throw new IllegalArgumentException("empty entry " + id);
        int perRun = json.get("per_run").getAsInt();
        return new CatalogRecipe(id, json.get("name").getAsString(), json.get("machine").getAsString(), json.get("input").getAsString(),
            perRun, json.get("time").getAsInt(), json.has("baseline") ? json.get("baseline").getAsDouble() : 0,
            json.has("ratio") ? json.get("ratio").getAsDouble() : 0, stocks, parts);
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).orElseThrow(() -> new IllegalArgumentException("unknown item " + id));
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, CatalogRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 8, 14).setBackground(getRenderedSlot(), -1, -1).addItemStacks(recipe.stocks());
        for (int i = 0; i < recipe.parts().size(); i++)
            builder.addSlot(RecipeIngredientRole.OUTPUT, 8 + i * 19, 56)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStack(recipe.parts().get(i).copyWithCount(recipe.perRun()));
    }

    @Override
    protected void draw(CatalogRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        var machine = BitsBobs.MACHINES.get(recipe.machine());
        AllGuiTextures.JEI_ARROW.render(graphics, 34, 18);
        GuiGameElement.of(machine.block().get().asItem()).scale(1.5).at(60, 10).render(graphics);
        graphics.drawString(font, Component.literal(recipe.name()), 90, 6, 0x404040, false);
        graphics.drawString(font, Component.translatable("createevenmorerecipes.bitsbobs.catalog.per_run", recipe.perRun()), 90, 18, 0x808080, false);
        String stock = switch (recipe.input()) {
            case "plate" -> "createevenmorerecipes.bitsbobs.catalog.stock_plate";
            case "ingot" -> "createevenmorerecipes.bitsbobs.catalog.stock_ingot";
            default -> "createevenmorerecipes.bitsbobs.catalog.stock_item";
        };
        graphics.drawString(font, Component.translatable(stock), 90, 30, 0x808080, false);
        graphics.drawString(font, Component.translatable("createevenmorerecipes.bitsbobs.catalog.made_in", machine.block().get().getName(),
            String.format("%.1f", recipe.time() / 20f)), 6, 78, 0x808080, false);
        if (recipe.ratio() > 0)
            graphics.drawString(font, Component.translatable("createevenmorerecipes.bitsbobs.catalog.ratio",
                String.format("%.2f", recipe.ratio()), String.format("%.2f", recipe.baseline())), 6, 86 - 1, 0x404040, false);
        else
            graphics.drawString(font, Component.translatable("createevenmorerecipes.bitsbobs.catalog.soft"), 6, 86 - 1, 0x404040, false);
    }
}

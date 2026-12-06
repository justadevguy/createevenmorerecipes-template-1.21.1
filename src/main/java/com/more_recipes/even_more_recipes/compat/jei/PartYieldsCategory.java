package com.more_recipes.even_more_recipes.compat.jei;

import java.io.Reader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fabrication.caster.DieCasters;
import com.more_recipes.even_more_recipes.fabrication.extruder.Extruders;
import com.more_recipes.even_more_recipes.fabrication.hobber.GearHobbers;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPresses;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammers;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI "Part Yields" page: one page per Fabrication recipe, read on the client from
 * {@code assets/createevenmorerecipes/fabrication/yields.json} (written by {@code tools/fabrication/gen_fabrication_recipes.py}).
 * Row 1 is the baseline (the part's crafting recipe, or the Trip Hammer where there is none), row 2 the Fabrication
 * machine's recipe, and the yield ratio is printed under them. A missing or garbled file logs a warning and gives no pages.
 */
@ParametersAreNonnullByDefault
public class PartYieldsCategory extends CreateRecipeCategory<PartYieldsCategory.YieldRecipe> {

    private static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fabrication/yields.json");
    private static final int MAX_SLOTS = 5;
    private static final Map<String, Supplier<ItemStack>> MACHINES = Map.of(
        "stamping_press", () -> new ItemStack(StampingPresses.STAMPING_PRESS.get()),
        "extruder", () -> new ItemStack(Extruders.EXTRUDER.block().get()),
        "gear_hobber", () -> new ItemStack(GearHobbers.HOBBER.block().get()),
        "die_caster", () -> new ItemStack(DieCasters.DIE_CASTER.block().get()),
        "sand_caster", () -> new ItemStack(com.more_recipes.even_more_recipes.fabrication.sand_caster.SandCasters.SAND_CASTER.block().get()),
        // The Coil Winder is built on another branch: looked up by id, a barrier stands in while it is missing.
        "coil_winder", () -> {
            var block = net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(
                ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "coil_winder"));
            return block.map(ItemStack::new).orElseGet(() -> new ItemStack(Items.BARRIER));
        });

    public PartYieldsCategory(Info<YieldRecipe> info) {
        super(info);
    }

    /** The category, registered by {@link FabricationJEI}. */
    public static CreateRecipeCategory<YieldRecipe> create() {
        return new CreateRecipeCategory.Builder<YieldRecipe>(YieldRecipe.class)
            .addRecipes(PartYieldsCategory::load)
            .catalyst(StampingPresses.STAMPING_PRESS::get)
            .catalyst(Extruders.EXTRUDER.block()::get)
            .catalyst(com.more_recipes.even_more_recipes.fabrication.sand_caster.SandCasters.SAND_CASTER.block()::get)
            .catalyst(GearHobbers.HOBBER.block()::get)
            .catalyst(DieCasters.DIE_CASTER.block()::get)
            .itemIcon(StampingPresses.STAMPING_PRESS.get())
            .emptyBackground(178, 100)
            .build(FabricationJEI.id("part_yields"), PartYieldsCategory::new);
    }

    // ---- data ---------------------------------------------------------------------------------------------------------

    /** The recipe record the page shows. It only exists to carry data to JEI; vanilla never sees it. */
    public record YieldRecipe(String machine, ItemStack output, String baselineKind, ItemStack baselineOutput,
                              List<List<ItemStack>> baselineInputs, List<List<ItemStack>> inputs, FluidStack fluid,
                              double ratio, double ratioLubricated) implements Recipe<RecipeInput> {
        @Override public boolean matches(RecipeInput input, Level level) { return false; }
        @Override public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) { return output.copy(); }
        @Override public boolean canCraftInDimensions(int width, int height) { return false; }
        @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return output; }
        @Override public RecipeSerializer<?> getSerializer() { return RecipeSerializer.SHAPELESS_RECIPE; }
        @Override public RecipeType<?> getType() { return RecipeType.CRAFTING; }
    }

    /** Reads the JSON; every failure is a warning and an empty (or shorter) list, never an exception. */
    private static Collection<RecipeHolder<YieldRecipe>> load() {
        List<RecipeHolder<YieldRecipe>> out = new ArrayList<>();
        try {
            Optional<net.minecraft.server.packs.resources.Resource> resource = Minecraft.getInstance().getResourceManager().getResource(FILE);
            if (resource.isEmpty()) {
                CreateEvenMoreRecipes.LOGGER.warn("Part Yields: {} is missing, the page stays empty", FILE);
                return out;
            }
            JsonArray entries;
            try (Reader reader = resource.get().openAsReader()) {
                entries = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("entries");
            }
            for (JsonElement element : entries) {
                try {
                    JsonObject json = element.getAsJsonObject();
                    YieldRecipe recipe = parse(json);
                    ResourceLocation id = ResourceLocation.parse(json.get("recipe").getAsString());
                    out.add(new RecipeHolder<>(FabricationJEI.id("part_yields/" + id.getPath()), recipe));
                } catch (Exception e) {
                    CreateEvenMoreRecipes.LOGGER.warn("Part Yields: skipping a garbled entry in {}: {}", FILE, e.toString());
                }
            }
        } catch (Exception e) {
            CreateEvenMoreRecipes.LOGGER.warn("Part Yields: could not read {}: {}", FILE, e.toString());
            return new ArrayList<>();
        }
        return out;
    }

    private static YieldRecipe parse(JsonObject json) {
        String machine = json.get("machine").getAsString();
        if (!MACHINES.containsKey(machine))
            throw new IllegalArgumentException("unknown machine " + machine);
        JsonObject output = json.getAsJsonObject("output");
        ItemStack out = stack(output.get("id").getAsString(), output.get("count").getAsInt());
        JsonObject baseline = json.getAsJsonObject("baseline");
        FluidStack fluid = FluidStack.EMPTY;
        if (json.has("fluid")) {
            JsonObject f = json.getAsJsonObject("fluid");
            Fluid fluidType = BuiltInRegistries.FLUID.getOptional(ResourceLocation.parse(f.get("id").getAsString()))
                .orElseThrow(() -> new IllegalArgumentException("unknown fluid " + f.get("id").getAsString()));
            fluid = new FluidStack(fluidType, f.get("amount").getAsInt());
        }
        double ratio = json.get("ratio").getAsDouble();
        return new YieldRecipe(machine, out, baseline.get("kind").getAsString(),
            out.copyWithCount(baseline.get("output_count").getAsInt()), inputs(baseline.getAsJsonArray("inputs")),
            inputs(json.getAsJsonArray("inputs")), fluid, ratio,
            json.has("ratio_lubricated") ? json.get("ratio_lubricated").getAsDouble() : 0);
    }

    private static ItemStack stack(String id, int count) {
        Item item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).orElseThrow(() -> new IllegalArgumentException("unknown item " + id));
        return new ItemStack(item, count);
    }

    /** One list of alternative stacks per input (a tag gives all its items); an empty tag is skipped with the entry. */
    private static List<List<ItemStack>> inputs(JsonArray array) {
        List<List<ItemStack>> out = new ArrayList<>();
        for (JsonElement element : array) {
            JsonObject json = element.getAsJsonObject();
            int count = json.get("count").getAsInt();
            if (json.has("tag")) {
                ItemStack[] items = Ingredient.of(TagKey.create(Registries.ITEM, ResourceLocation.parse(json.get("tag").getAsString()))).getItems();
                if (items.length == 0)
                    throw new IllegalArgumentException("empty tag " + json.get("tag").getAsString());
                out.add(Arrays.stream(items).map(s -> s.copyWithCount(count)).toList());
            } else {
                out.add(List.of(stack(json.get("item").getAsString(), count)));
            }
        }
        return out;
    }

    // ---- layout -------------------------------------------------------------------------------------------------------

    private static final int ROW2 = 46;

    private static void row(IRecipeLayoutBuilder builder, int y, List<List<ItemStack>> inputs, FluidStack fluid, ItemStack output) {
        int i = 0;
        for (List<ItemStack> stacks : inputs) {
            if (i >= MAX_SLOTS)
                break;
            builder.addSlot(RecipeIngredientRole.INPUT, 4 + i * 19, y).setBackground(getRenderedSlot(), -1, -1).addItemStacks(stacks);
            i++;
        }
        if (!fluid.isEmpty() && i < MAX_SLOTS)
            addFluidSlot(builder, 4 + i * 19, y, fluid);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 146, y).setBackground(getRenderedSlot(), -1, -1).addItemStack(output);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, YieldRecipe recipe, IFocusGroup focuses) {
        row(builder, 16, recipe.baselineInputs(), FluidStack.EMPTY, recipe.baselineOutput());
        row(builder, ROW2 + 16, recipe.inputs(), recipe.fluid(), recipe.output());
    }

    private static String ratioText(double ratio) {
        return new BigDecimal(ratio).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + "x";
    }

    @Override
    protected void draw(YieldRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        ItemStack machine = MACHINES.get(recipe.machine()).get();
        boolean hammering = recipe.baselineKind().equals("hammering");
        graphics.drawString(font, Component.translatable(hammering ? "createevenmorerecipes.part_yields.hammering" : "createevenmorerecipes.part_yields.crafting"),
            4, 3, 0x808080, false);
        graphics.drawString(font, machine.getHoverName(), 4, ROW2 + 3, 0x808080, false);
        GuiGameElement.of(hammering ? TripHammers.TRIP_HAMMER.get().asItem() : Items.CRAFTING_TABLE).at(116, 0).render(graphics);
        GuiGameElement.of(machine.getItem()).at(116, ROW2).render(graphics);
        AllGuiTextures.JEI_ARROW.render(graphics, 112, 17);
        AllGuiTextures.JEI_ARROW.render(graphics, 112, ROW2 + 17);

        graphics.drawString(font, Component.translatable("createevenmorerecipes.part_yields.ratio", ratioText(recipe.ratio())), 4, 86, 0x404040, false);
        if (recipe.ratioLubricated() > 0)
            graphics.drawString(font, Component.translatable("createevenmorerecipes.part_yields.lubricated", ratioText(recipe.ratioLubricated())), 4, 87 + 9, 0x808080, false);
    }
}

package com.more_recipes.even_more_recipes.benchkit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.util.view.RecipeViews;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.more_recipes.even_more_recipes.workshop.machine.RecipeLimits;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.Nullable;

/** Registration of the hand-worked benches of tools/tables/benches_table.py, one line each in {@link GeneratedBenches}. */
public final class BenchKit {

    private static final List<BlockKit<BenchBlock, BenchBlockEntity>> BENCHES = new ArrayList<>();

    private BenchKit() {}

    static void bench(String id, int strokes, @Nullable String tool, MapColor colour) {
        BenchSpec spec = new BenchSpec(id, strokes, tool);
        List<BlockKit<BenchBlock, BenchBlockEntity>> self = new ArrayList<>(1);
        self.add(BlockKit.block(id, props -> new BenchBlock(props, spec, () -> self.get(0).type()),
                WorkshopMachines.properties(colour).strength(2f, 4f).noOcclusion())
            .entity(BenchBlockEntity::new).tab());
        BENCHES.add(self.get(0));

        @SuppressWarnings({"unchecked", "rawtypes"})
        RecipeViews.View<?> view = RecipeViews.add((Class) ProcessingRecipe.class,
            WorkshopRecipeType.create(id, RecipeLimits.items(BenchBlockEntity.SLOTS, 4)), id, () -> self.get(0).block().get());
        view.note(recipe -> Component.translatable("createevenmorerecipes.bench.strokes", strokes));
        if (tool != null)
            needs(view, tool);
    }

    private static <R extends net.minecraft.world.item.crafting.Recipe<?>> void needs(RecipeViews.View<R> view, String tool) {
        view.needs(recipe -> {
            ResourceLocation id = ResourceLocation.parse(tool.startsWith("#") ? tool.substring(1) : tool);
            if (!tool.startsWith("#"))
                return List.of(new ItemStack(BuiltInRegistries.ITEM.get(id)));
            List<ItemStack> stacks = new ArrayList<>();
            BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.create(Registries.ITEM, id)).forEach(item -> stacks.add(new ItemStack(item)));
            return stacks;
        }, "createevenmorerecipes.bench.tool");
    }

    public static void init() {
        GeneratedBenches.init();
    }

    public static List<BlockKit<BenchBlock, BenchBlockEntity>> benches() {
        return Collections.unmodifiableList(BENCHES);
    }
}

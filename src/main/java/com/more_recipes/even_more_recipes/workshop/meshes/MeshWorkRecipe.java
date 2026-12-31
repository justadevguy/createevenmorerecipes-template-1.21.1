package com.more_recipes.even_more_recipes.workshop.meshes;

import com.more_recipes.even_more_recipes.workshop.loom.WeavingRecipe;
import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * A Mesh Loom recipe ({@code createevenmorerecipes:mesh_weaving}), standard processing JSON. If the result is a mesh that
 * is also an ingredient, it is upkeep: the fitted mesh is kept (enchantments and all) and repaired, waxed (Honeycomb)
 *, gilded (Golden Sheet) or tempered (Blaze Powder, heat). Otherwise it weaves a new mesh.
 */
public class MeshWorkRecipe extends WeavingRecipe {

    public enum Upkeep { NONE, REPAIR, WAX, GILD, TEMPER }

    public MeshWorkRecipe(ProcessingRecipeParams params) {
        super(MeshUpkeep.MESH_WEAVING, params);
    }

    public Upkeep upkeep() {
        if (getRollableResults().isEmpty())
            return Upkeep.NONE;
        ItemStack result = getRollableResults().get(0).getStack();
        if (!result.is(Sifters.MESHES) || ingredients.stream().noneMatch(i -> i.test(result)))
            return Upkeep.NONE;
        for (Ingredient ingredient : ingredients) {
            if (ingredient.test(new ItemStack(Items.HONEYCOMB)))
                return Upkeep.WAX;
            if (ingredient.test(AllItems.GOLDEN_SHEET.asStack()))
                return Upkeep.GILD;
            if (ingredient.test(new ItemStack(Items.BLAZE_POWDER)))
                return Upkeep.TEMPER;
        }
        return Upkeep.REPAIR;
    }
}

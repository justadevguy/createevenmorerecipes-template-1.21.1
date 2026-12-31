package com.more_recipes.even_more_recipes.workshop.meshes;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import net.minecraft.core.Direction;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.meshes.MeshWorkRecipe.Upkeep;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mesh Loom: 4 input and 4 output slots, 4 SU per RPM. Weaves meshes with one rod and one wire fewer than the crafting
 * table, repairs a worn mesh by half its durability per material, and applies coatings.
 */
public class MeshLoomBlockEntity extends WorkshopMachineBlockEntity<MeshWorkRecipe> {

    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(4, 4);
    /** Share of the maximum durability one repair material restores. */
    public static final float REPAIR_SHARE = 0.5f;

    public MeshLoomBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return MeshUpkeep.MESH_WEAVING;
    }

    private record Sorted(RecipeManager manager, List<RecipeHolder<MeshWorkRecipe>> recipes) {}

    private static volatile @Nullable Sorted sorted;

    /** Most ingredients first, so a Magnetic Mesh (which holds an Iron Mesh's parts and a tube) is not woven as Iron. */
    @Override
    protected List<RecipeHolder<MeshWorkRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Sorted cached = sorted;
        if (cached == null || cached.manager() != manager) {
            List<RecipeHolder<MeshWorkRecipe>> all = new ArrayList<>(super.recipes());
            all.sort(Comparator
                .comparingInt((RecipeHolder<MeshWorkRecipe> holder) -> -holder.value().getIngredients().size())
                .thenComparing(holder -> holder.id().toString()));
            cached = new Sorted(manager, List.copyOf(all));
            sorted = cached;
        }
        return cached.recipes();
    }

    @Override
    protected boolean rechecksOnInputChange() {
        return true;
    }

    /** The first input slot holding the recipe's mesh (the one {@code plan} takes), or empty. */
    private ItemStack targetMesh(MeshWorkRecipe recipe) {
        ItemStack result = recipe.getRollableResults().get(0).getStack();
        for (int slot = 0; slot < inputInv.getSlots(); slot++)
            if (inputInv.getStackInSlot(slot).is(result.getItem()))
                return inputInv.getStackInSlot(slot);
        return ItemStack.EMPTY;
    }

    /** A lit Blaze Burner beside the loom (tempering needs it). */
    private boolean heated;

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        boolean now = false;
        for (Direction side : Direction.Plane.HORIZONTAL)
            now |= BlazeBurnerBlock.getHeatLevelOf(level.getBlockState(worldPosition.relative(side))).isAtLeast(HeatLevel.FADING);
        if (now != heated) {
            heated = now;
            // Look for a recipe again: the inputs did not change, but what they can do has.
            inputInv.setStackInSlot(0, inputInv.getStackInSlot(0));
        }
    }

    @Override
    protected boolean matches(MeshWorkRecipe recipe) {
        if (!super.matches(recipe))
            return false;
        Upkeep upkeep = recipe.upkeep();
        if (upkeep == Upkeep.NONE)
            return true;
        ItemStack mesh = targetMesh(recipe);
        return switch (upkeep) {
            case REPAIR -> mesh.isDamaged();
            case WAX -> !MeshCoatings.has(mesh, MeshCoatings.WAXED);
            case GILD -> !MeshCoatings.has(mesh, MeshCoatings.GILDED);
            case TEMPER -> !MeshCoatings.isTempered(mesh) && heated;
            default -> false;
        };
    }

    @Override
    protected List<ItemStack> rollItemResults(MeshWorkRecipe recipe) {
        Upkeep upkeep = recipe.upkeep();
        if (upkeep == Upkeep.NONE)
            return super.rollItemResults(recipe);
        ItemStack mesh = targetMesh(recipe).copyWithCount(1);
        switch (upkeep) {
            case REPAIR -> mesh.setDamageValue(Math.max(0,
                mesh.getDamageValue() - (int) Math.ceil(mesh.getMaxDamage() * REPAIR_SHARE)));
            case WAX -> mesh.set(MeshCoatings.COATING.get(), MeshCoatings.WAXED);
            case GILD -> mesh.set(MeshCoatings.COATING.get(), MeshCoatings.GILDED);
            case TEMPER -> MeshCoatings.temper(mesh);
            default -> { }
        }
        return List.of(mesh);
    }
}

package com.more_recipes.even_more_recipes.frontier.lathe;

import com.more_recipes.even_more_recipes.maintenance.CuttingMachine;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The Brass Lathe: turns wood on a spinning chuck into sticks, bowls, ladders, fences and the like. One input slot and a
 * nine-slot output buffer (arms, funnels and belts feed and empty it); everything else is the Workshop machine base.
 * There is no Compressed version.
 * <p>
 * <b>Which recipe</b>: one input can make several things (a stripped log: sticks, a fence, a gate, a trapdoor, a sign;
 * a plank: bowls, a ladder, a button). The filter on the west side of the bed picks the product (tested against the
 * recipe's first result). With no filter the Lathe makes the most basic product: bowls first, then sticks, then
 * anything else by recipe id, so logs give sticks and planks give bowls.
 */
public class LatheBlockEntity extends WorkshopMachineBlockEntity<TurningRecipe> implements CuttingMachine {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(1, 9);

    /** Recipes in the order the Lathe tries them, for one recipe manager (shared by every Lathe). */
    private record Sorted(RecipeManager manager, List<RecipeHolder<TurningRecipe>> recipes) {}

    private static volatile @Nullable Sorted sorted;

    // No initialiser: addBehaviours runs inside the super constructor.
    private FilteringBehaviour filtering;

    public LatheBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Lathes.TURNING;
    }

    // ---- Filter and recipes -------------------------------------------------------------------------------------

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new FrontSlot()).withCallback(filter -> filterChanged());
        behaviours.add(filtering);
        super.addBehaviours(behaviours);
    }

    /** A new filter: forget the current recipe and search again (re-storing a slot is what flags the inputs as changed). */
    private void filterChanged() {
        currentRecipe = null;
        progress = 0;
        if (inputInv != null && inputInv.getSlots() > 0)
            inputInv.setStackInSlot(0, inputInv.getStackInSlot(0));
    }

    public ItemStack filter() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }

    @Override
    protected boolean matches(TurningRecipe recipe) {
        return makesFilter(recipe) && super.matches(recipe);
    }

    /** True if the filter is empty or it passes the recipe's first result. */
    private boolean makesFilter(TurningRecipe recipe) {
        if (filtering == null || filtering.getFilter().isEmpty())
            return true;
        List<ProcessingOutput> results = recipe.getRollableResults();
        return !results.isEmpty() && filtering.test(results.get(0).getStack());
    }

    /** 0 for a recipe whose first result is a bowl, 1 for sticks, 2 for the rest: what the Lathe makes with no filter. */
    private static int rank(TurningRecipe recipe) {
        List<ProcessingOutput> results = recipe.getRollableResults();
        if (results.isEmpty())
            return 2;
        Item first = results.get(0).getStack().getItem();
        return first == Items.BOWL ? 0 : first == Items.STICK ? 1 : 2;
    }

    /** Bowls first, then sticks, then the rest by id, so "the first match" is the same everywhere. */
    @Override
    protected List<RecipeHolder<TurningRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Sorted cached = sorted;
        if (cached == null || cached.manager() != manager) {
            List<RecipeHolder<TurningRecipe>> all = new ArrayList<>(super.recipes());
            all.sort(Comparator.<RecipeHolder<TurningRecipe>>comparingInt(holder -> rank(holder.value()))
                .thenComparing(holder -> holder.id().toString()));
            cached = new Sorted(manager, List.copyOf(all));
            sorted = cached;
        }
        return cached.recipes();
    }

    /** Goggles: the base's name, state and stress, then what it is set to make. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        ItemStack filter = filter();
        tooltip.add(Component.literal("    ").append(filter.isEmpty()
            ? Component.translatable("createevenmorerecipes.lathe.any").withStyle(ChatFormatting.GRAY)
            : Component.translatable("createevenmorerecipes.lathe.making", filter.getHoverName()).withStyle(ChatFormatting.AQUA)));
        return true;
    }

    /** The filter sits on the west face of the bed (the side away from the tool rest), clear of the chuck. */
    private static class FrontSlot extends ValueBoxTransform.Sided {

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 3.5, 15.5);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return direction == Direction.WEST;
        }
    }

    /** Wood shavings fly off the chuck while it turns. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(6) != 0)
            return;
        double x = worldPosition.getX() + 0.3 + random.nextDouble() * 0.4;
        double z = worldPosition.getZ() + 0.3 + random.nextDouble() * 0.4;
        level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_PLANKS.defaultBlockState()),
            x, worldPosition.getY() + 0.9, z, (random.nextDouble() - 0.5) * 0.1, 0.08, (random.nextDouble() - 0.5) * 0.1);
    }
}

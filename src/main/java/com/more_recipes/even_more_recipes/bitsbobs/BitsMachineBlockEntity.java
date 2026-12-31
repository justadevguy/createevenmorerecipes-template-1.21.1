package com.more_recipes.even_more_recipes.bitsbobs;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The shared block entity of the Bits & Bobs machines (Washer Punch, Cold Header, ... Plating Barrel): a
 * Workshop-base machine turned by a shaft from below. One input slot takes the stock (a sheet or an ingot) and one run
 * turns one unit of it into a batch of small parts. Because one metal makes many forms, a <b>filter</b> on the top face
 * picks the product by the recipe's first result; with no filter the recipe that matches first by id runs.
 * <p>
 * Stress per RPM differs per machine ({@link BitsBobs#stressOf}); every recipe's {@code processing_time} is at 16 RPM.
 */
public class BitsMachineBlockEntity extends WorkshopMachineBlockEntity<BitsRecipe> {

    /** The default layout (two input slots, six output slots); the Kitting Bench has four input slots, see {@link BitsBobs#layoutOf}. */
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 6);

    private final WorkshopRecipeType recipeType;
    private FilteringBehaviour filtering;

    public BitsMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, WorkshopRecipeType recipeType,
                                  MachineLayout layout, boolean compressed) {
        super(type, pos, state, compressed, layout);
        this.recipeType = recipeType;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return recipeType;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP))
            .forRecipes()
            .withCallback(filter -> researchSoon());
        behaviours.add(filtering);
    }

    /** The filter changed: have the base look for the recipe again (an unchanged slot write marks the inputs changed). */
    private void researchSoon() {
        if (level == null || level.isClientSide || inputInv == null)
            return;
        for (int slot = 0; slot < inputInv.getSlots(); slot++) {
            ItemStack stack = inputInv.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                inputInv.setStackInSlot(slot, stack);
                return;
            }
        }
    }

    // ---- Recipes ------------------------------------------------------------------------------------------------

    private @Nullable RecipeManager sortedFor;
    private List<RecipeHolder<BitsRecipe>> sorted = List.of();

    /** By recipe id, so with no filter the first match by id runs. */
    @Override
    protected List<RecipeHolder<BitsRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (sortedFor != manager) {
            List<RecipeHolder<BitsRecipe>> all = new ArrayList<>(super.recipes());
            all.sort(Comparator.comparing(holder -> holder.id().toString()));
            sorted = List.copyOf(all);
            sortedFor = manager;
        }
        return sorted;
    }

    private boolean filterAllows(BitsRecipe recipe) {
        if (filtering == null || filtering.getFilter().isEmpty())
            return true;
        var results = recipe.getRollableResults();
        return !results.isEmpty() && filtering.test(results.get(0).getStack());
    }

    @Override
    protected boolean matches(BitsRecipe recipe) {
        return filterAllows(recipe) && super.matches(recipe);
    }

    @Override
    protected void onRunsCompleted(BitsRecipe recipe, int runs) {
        if (level != null)
            machineSound(SoundEvents.ANVIL_HIT, SoundSource.BLOCKS, 0.25f, 1.6f + level.random.nextFloat() * 0.4f);
    }

    // ---- Hand interaction ---------------------------------------------------------------------------------------

    public boolean accepts(ItemStack stack) {
        return canInsert(0, stack);
    }

    /** The product filter on top (empty when none). */
    public ItemStack filter() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }

    /** Server: a click with stock fills the input slots. */
    public void insertFrom(Player player, InteractionHand hand) {
        ItemStack rest = player.getItemInHand(hand).copy();
        for (int slot = 0; slot < inputInv.getSlots() && !rest.isEmpty(); slot++)
            rest = itemHandler().insertItem(slot, rest, false);
        if (!player.isCreative())
            player.setItemInHand(hand, rest);
        notifyUpdate();
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    /** Sparks fly off the die while it works. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(4) != 0)
            return;
        double angle = random.nextDouble() * Math.PI * 2;
        level.addParticle(ParticleTypes.CRIT, worldPosition.getX() + 0.5 + Math.cos(angle) * 0.3,
            worldPosition.getY() + 0.55, worldPosition.getZ() + 0.5 + Math.sin(angle) * 0.3,
            Math.cos(angle) * 0.08, 0.05, Math.sin(angle) * 0.08);
    }
}

package com.more_recipes.even_more_recipes.trolley;

import java.util.List;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * The Trolley Assembler: builds the trolley set in its filter slot from the parts in the inventory it faces and sends it
 * onto the rail. It uses the crafting recipes themselves, so their gates hold.
 */
public class TrolleyAssemblerBlockEntity extends LoadingStationBlockEntity {

    /** Ticks one trolley takes. */
    public static final int ASSEMBLE_TICKS = 40;

    private FilteringBehaviour filtering;
    private int timer = ASSEMBLE_TICKS;

    public TrolleyAssemblerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform(
            (state, side) -> side == (state.getValue(LoadingStationBlock.FACING) == Direction.UP ? Direction.NORTH : Direction.UP)));
        behaviours.add(filtering);
    }

    @Override
    protected boolean passThrough() {
        return true;
    }

    @Override
    protected boolean cargoConditions() {
        return false;
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        return 0;
    }

    @Override
    protected void work() {
        dispatch();
    }

    @Override
    protected void serverTick() {
        super.serverTick();
        if (!held.isEmpty() || --timer > 0)
            return;
        timer = ASSEMBLE_TICKS;
        IItemHandler inventory = inventory();
        if (inventory == null || filtering.getFilter().isEmpty() || level.hasNeighborSignal(worldPosition))
            return;
        ItemStack made = assemble(inventory);
        if (!made.isEmpty()) {
            held = made;
            moved++;
            notifyChange();
        }
    }

    private ItemStack assemble(IItemHandler inventory) {
        for (RecipeHolder<CraftingRecipe> holder : level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            ItemStack result = holder.value().getResultItem(level.registryAccess());
            if (!(result.getItem() instanceof TrolleyItem) || !filtering.test(result))
                continue;
            int[] uses = plan(holder.value(), inventory);
            if (uses == null)
                continue;
            for (int slot = 0; slot < uses.length; slot++)
                if (uses[slot] > 0)
                    inventory.extractItem(slot, uses[slot], false);
            return result.copy();
        }
        return ItemStack.EMPTY;
    }

    /** How many items to take from each slot for the recipe, or null when a part is missing. */
    private static int[] plan(CraftingRecipe recipe, IItemHandler inventory) {
        int[] uses = new int[inventory.getSlots()];
        for (Ingredient ingredient : recipe.getIngredients()) {
            if (ingredient.isEmpty())
                continue;
            boolean found = false;
            for (int slot = 0; slot < uses.length && !found; slot++) {
                ItemStack stack = inventory.extractItem(slot, uses[slot] + 1, true);
                // A used trolley (upgrades, cargo, paint) is never melted down into a new one.
                if (stack.getCount() > uses[slot] && ingredient.test(stack)
                    && !(stack.getItem() instanceof TrolleyItem && !stack.getComponentsPatch().isEmpty())) {
                    uses[slot]++;
                    found = true;
                }
            }
            if (!found)
                return null;
        }
        return uses;
    }
}

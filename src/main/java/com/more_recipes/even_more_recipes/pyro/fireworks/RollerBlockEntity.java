package com.more_recipes.even_more_recipes.pyro.fireworks;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.trades.TradeBlockEntity;
import com.more_recipes.even_more_recipes.trades.TradeRecipe;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base of the Star Roller and the Rocket Roller (guide {@code pyro.md}, chat 3): a Trades machine whose recipe fixes the casing /
 * shape and whose product is then built from everything else in the input slots. A slot the recipe does not use must hold an "extra"
 * ({@link #isExtra}; anything else, e.g. a different shape item, stops that recipe from matching, so the right recipe is the one that
 * names every non-extra item in the slots). One run takes the recipe's items and one item of every extra slot. The result is built by
 * {@link #build} from a copy of the recipe's result (the template) and the items in the slots.
 */
public abstract class RollerBlockEntity extends TradeBlockEntity {

    protected RollerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineLayout layout) {
        super(type, pos, state, layout);
    }

    /** True for an item that may sit in a slot the recipe does not use (it changes the product). */
    protected abstract boolean isExtra(ItemStack stack);

    /** Extra limits (e.g. the number of stars a casing holds); {@code extras} are the stacks of the unused slots. */
    protected boolean extrasAllowed(ItemStack template, List<ItemStack> extras) {
        return true;
    }

    /** The product: {@code template} is a fresh copy of the recipe's result, {@code inputs} one stack per non-empty input slot. */
    protected abstract ItemStack build(ItemStack template, List<ItemStack> inputs);

    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        return isExtra(stack) || super.canInsert(slot, stack);
    }

    @Override
    protected boolean matches(TradeRecipe recipe) {
        int[] used = plan(recipe.getIngredients());
        if (used == null)
            return false;
        List<ItemStack> extras = new ArrayList<>();
        for (int slot = 0; slot < used.length; slot++) {
            ItemStack stack = inputInv.getStackInSlot(slot);
            if (stack.isEmpty() || used[slot] > 0)
                continue;
            if (!isExtra(stack))
                return false;
            extras.add(stack);
        }
        return extrasAllowed(recipe.getRollableResults().get(0).getStack(), extras);
    }

    @Override
    protected List<ItemStack> consume(TradeRecipe recipe) {
        int[] used = plan(recipe.getIngredients());
        if (used != null)
            for (int slot = 0; slot < used.length; slot++)
                if (used[slot] == 0 && !inputInv.getStackInSlot(slot).isEmpty())
                    inputInv.extractItem(slot, 1, false);
        return super.consume(recipe);
    }

    @Override
    protected List<ItemStack> rollItemResults(TradeRecipe recipe) {
        List<ItemStack> inputs = new ArrayList<>();
        for (int slot = 0; slot < inputInv.getSlots(); slot++)
            if (!inputInv.getStackInSlot(slot).isEmpty())
                inputs.add(inputInv.getStackInSlot(slot));
        return List.of(build(recipe.getRollableResults().get(0).getStack(), inputs));
    }
}

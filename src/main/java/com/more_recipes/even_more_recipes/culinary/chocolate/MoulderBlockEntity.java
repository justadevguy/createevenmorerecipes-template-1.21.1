package com.more_recipes.even_more_recipes.culinary.chocolate;

import java.util.List;

import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.culinary.kitchen.StationBlockEntity;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** The Chocolate Moulder: like any station, but a mould stays in its slot. */
public class MoulderBlockEntity extends StationBlockEntity {

    public MoulderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Station station) {
        super(type, pos, state, station);
    }

    public MoulderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Station station, boolean compressed) {
        super(type, pos, state, station, compressed);
    }

    @Override
    protected List<ItemStack> consume(StandardProcessingRecipe<SingleRecipeInput> recipe) {
        int[] used = plan(recipe.getIngredients());
        if (used != null)
            for (int slot = 0; slot < used.length; slot++)
                if (used[slot] > 0 && !inputInv.getStackInSlot(slot).is(Chocolate.MOULDS))
                    inputInv.extractItem(slot, used[slot], false);
        var fluids = recipe.getFluidIngredients();
        if (!fluids.isEmpty() && inputTank != null)
            inputTank.drain(fluids.get(0).amount(), IFluidHandler.FluidAction.EXECUTE);
        return List.of();
    }
}

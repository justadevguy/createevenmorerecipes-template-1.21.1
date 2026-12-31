package com.more_recipes.even_more_recipes.gasworks.dehydrator;

import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemMachineBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Gas Dehydrator: a desiccant column (the catalyst slot, worn not consumed) heated from below to regenerate it.
 * Recipe type {@code gas_drying}.
 */
public class GasDehydratorBlockEntity extends ChemMachineBlockEntity {

    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(2, 0, true, ChemCore.TANK);

    public GasDehydratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, ChemRecipe.Kind.GAS_DRYING, LAYOUT, true);
    }
}

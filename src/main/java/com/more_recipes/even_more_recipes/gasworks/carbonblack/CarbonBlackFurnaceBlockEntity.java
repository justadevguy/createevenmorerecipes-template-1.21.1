package com.more_recipes.even_more_recipes.gasworks.carbonblack;

import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemMachineBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Carbon Black Furnace: burns gas short of air into Carbon Black. Recipe type {@code gas_pyrolysis}. */
public class CarbonBlackFurnaceBlockEntity extends ChemMachineBlockEntity {

    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(1, 1, false, ChemCore.TANK);

    public CarbonBlackFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, ChemRecipe.Kind.GAS_PYROLYSIS, LAYOUT, true);
    }
}

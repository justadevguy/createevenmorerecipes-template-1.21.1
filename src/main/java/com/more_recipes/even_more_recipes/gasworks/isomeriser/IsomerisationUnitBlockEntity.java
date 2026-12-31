package com.more_recipes.even_more_recipes.gasworks.isomeriser;

import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemMachineBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Isomerisation Unit: rearranges Butane into Isobutane over a Zeolite Catalyst. Recipe type {@code isomerising}. */
public class IsomerisationUnitBlockEntity extends ChemMachineBlockEntity {

    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(1, 0, true, ChemCore.TANK);

    public IsomerisationUnitBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, ChemRecipe.Kind.ISOMERISING, LAYOUT, true);
    }
}

package com.more_recipes.even_more_recipes.fluids.cracker;

import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemMachineBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Steam Cracker (S4): a non-kinetic vessel heated from below (Superheated, or Ultra for recipes with
 * {@code "ultra": true}). Two fill-only input tanks, four drain-only output tanks (4000 mB each) and 9 output slots.
 * Recipe type {@code steam_cracking}; progress is 1 per tick.
 */
public class SteamCrackerBlockEntity extends ChemMachineBlockEntity {

    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(4, 9, false, ChemCore.TANK);

    public SteamCrackerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, ChemRecipe.Kind.STEAM_CRACKING, LAYOUT, true);
    }
}

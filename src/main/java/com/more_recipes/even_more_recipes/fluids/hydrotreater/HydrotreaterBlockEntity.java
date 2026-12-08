package com.more_recipes.even_more_recipes.fluids.hydrotreater;

import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Hydrotreater (S3): kinetic (16 SU per RPM), heated from below. Two fill-only input tanks (4000 mB each), a
 * catalyst slot (Zeolite Catalyst, 1 durability per run, not consumed) and two drain-only output tanks. Recipe type
 * {@code hydrotreating}. Everything else is in {@link ChemCore}.
 */
public class HydrotreaterBlockEntity extends ChemKineticBlockEntity {

    public static final double STRESS = 16;
    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(2, 0, true, ChemCore.TANK);

    public HydrotreaterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, ChemRecipe.Kind.HYDROTREATING, LAYOUT, 1f);
    }
}

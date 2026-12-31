package com.more_recipes.even_more_recipes.fluids.heavy;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Propane Deasphalter: kinetic Steel extractor, Pressurised, no heat; Asphaltene comes out as an item (recipe type {@code deasphalting}). */
public class PropaneDeasphalterBlockEntity extends ChemKineticBlockEntity implements CompressedMachine {

    public static final double STRESS = 12;
    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(1, 4, false, ChemCore.TANK);
    public static final ChemCore.Layout COMPRESSED_LAYOUT = new ChemCore.Layout(1, 8, false, ChemCore.TANK * 8);

    private final boolean compressed;

    public PropaneDeasphalterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, ChemRecipe.Kind.DEASPHALTING, ChemCore.layout(compressed, state, LAYOUT, COMPRESSED_LAYOUT),
            ChemCore.speed(compressed, state));
        this.compressed = compressed;
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }
}

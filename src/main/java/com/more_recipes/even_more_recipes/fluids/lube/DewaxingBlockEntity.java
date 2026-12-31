package com.more_recipes.even_more_recipes.fluids.lube;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Dewaxing Unit: chills the wax out of Lube Cut with Toluene (recipe type {@code dewaxing}). */
public class DewaxingBlockEntity extends ChemKineticBlockEntity implements CompressedMachine {

    public static final double STRESS = 8;
    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(2, 1, false, ChemCore.TANK);
    public static final ChemCore.Layout COMPRESSED_LAYOUT = new ChemCore.Layout(2, 2, false, ChemCore.TANK * 8);

    private final boolean compressed;

    public DewaxingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, ChemRecipe.Kind.DEWAXING, ChemCore.layout(compressed, state, LAYOUT, COMPRESSED_LAYOUT),
            ChemCore.speed(compressed, state));
        this.compressed = compressed;
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }
}

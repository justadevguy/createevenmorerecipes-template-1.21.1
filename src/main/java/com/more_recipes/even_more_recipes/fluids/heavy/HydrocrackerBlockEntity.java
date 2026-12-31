package com.more_recipes.even_more_recipes.fluids.heavy;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Hydrocracker: kinetic Steel, Superheated below, High pressure, Zeolite Catalyst slot (recipe type {@code hydrocracking}). */
public class HydrocrackerBlockEntity extends ChemKineticBlockEntity implements CompressedMachine {

    public static final double STRESS = 24;
    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(3, 0, true, ChemCore.TANK);
    public static final ChemCore.Layout COMPRESSED_LAYOUT = new ChemCore.Layout(3, 0, true, ChemCore.TANK * 8);

    private final boolean compressed;

    public HydrocrackerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, ChemRecipe.Kind.HYDROCRACKING, ChemCore.layout(compressed, state, LAYOUT, COMPRESSED_LAYOUT),
            ChemCore.speed(compressed, state));
        this.compressed = compressed;
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }
}

package com.more_recipes.even_more_recipes.fluids.reformer;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Catalytic Reformer (and Compressed Catalytic Reformer): kinetic (16 SU/RPM, Compressed 128), heated from
 * below, two 4000 mB fill-only input tanks (Compressed 32000), catalyst slot (Zeolite Catalyst, wears 1 per run),
 * and two drain-only output tanks. Upgrades Naphtha, Methanol, and Fuel Oil into Gasoline and aromatics.
 */
public class ReformerBlockEntity extends ChemKineticBlockEntity implements CompressedMachine {

    public static final double STRESS = 16;
    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(2, 0, true, ChemCore.TANK);
    public static final ChemCore.Layout COMPRESSED_LAYOUT = new ChemCore.Layout(2, 0, true, ChemCore.TANK * 8);

    private final boolean compressed;

    public ReformerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, ChemRecipe.Kind.REFORMING, ChemCore.layout(compressed, state, LAYOUT, COMPRESSED_LAYOUT),
            ChemCore.speed(compressed, state));
        this.compressed = compressed;
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }
}

package com.more_recipes.even_more_recipes.oilworks.blending;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Fuel Blending Tank (and Compressed): kinetic (12 SU/RPM, Compressed 96), unheated, two 4000 mB fill-only tanks
 * (Compressed 32000: a base fuel and an additive, both fluids) and one drain-only output tank. Recipe type
 * {@code fuel_blending}.
 */
public class BlendingTankBlockEntity extends ChemKineticBlockEntity implements CompressedMachine {

    public static final double STRESS = 12;
    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(1, 0, false, ChemCore.TANK);
    public static final ChemCore.Layout COMPRESSED_LAYOUT = new ChemCore.Layout(1, 0, false, ChemCore.TANK * 8);

    private final boolean compressed;

    public BlendingTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, ChemRecipe.Kind.FUEL_BLENDING, ChemCore.layout(compressed, state, LAYOUT, COMPRESSED_LAYOUT),
            ChemCore.speed(compressed, state));
        this.compressed = compressed;
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }
}

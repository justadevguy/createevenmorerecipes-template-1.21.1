package com.more_recipes.even_more_recipes.oilworks.fcc;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Fluid Catalytic Cracker (and Compressed): kinetic (24 SU/RPM, Compressed 192), Superheated from below, two 4000 mB
 * fill-only input tanks (Compressed 32000), a Zeolite Catalyst slot (wears 1 per run), four drain-only output tanks
 * and a small Petroleum Coke buffer (3 slots, Compressed 6). Recipe type {@code catalytic_cracking}.
 */
public class CatalyticCrackerBlockEntity extends ChemKineticBlockEntity implements CompressedMachine {

    public static final double STRESS = 24;
    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(4, 3, true, ChemCore.TANK);
    public static final ChemCore.Layout COMPRESSED_LAYOUT = new ChemCore.Layout(4, 6, true, ChemCore.TANK * 8);

    private final boolean compressed;

    public CatalyticCrackerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, ChemRecipe.Kind.CATALYTIC_CRACKING, ChemCore.layout(compressed, state, LAYOUT, COMPRESSED_LAYOUT),
            ChemCore.speed(compressed, state));
        this.compressed = compressed;
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }
}

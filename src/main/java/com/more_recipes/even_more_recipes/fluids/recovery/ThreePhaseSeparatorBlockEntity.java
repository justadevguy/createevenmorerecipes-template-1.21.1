package com.more_recipes.even_more_recipes.fluids.recovery;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Three-Phase Separator (and Compressed): kinetic (8 SU/RPM, Compressed 64), splits Live Crude into crude, gas and Produced Water. */
public class ThreePhaseSeparatorBlockEntity extends ChemKineticBlockEntity implements CompressedMachine {

    public static final double STRESS = 8;
    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(3, 0, false, ChemCore.TANK);
    public static final ChemCore.Layout COMPRESSED_LAYOUT = new ChemCore.Layout(3, 0, false, ChemCore.TANK * 8);

    private final boolean compressed;

    public ThreePhaseSeparatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, ChemRecipe.Kind.THREE_PHASE_SEPARATING, ChemCore.layout(compressed, state, LAYOUT, COMPRESSED_LAYOUT),
            ChemCore.speed(compressed, state));
        this.compressed = compressed;
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }
}

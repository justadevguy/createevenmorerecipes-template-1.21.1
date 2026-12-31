package com.more_recipes.even_more_recipes.oilworks.amine;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemMachineBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Amine Treater (and Compressed): a non-kinetic Steel scrubber heated from below (sweetening needs no heat,
 * regenerating Rich Amine needs Heated). Two 4000 mB fill-only tanks (Compressed 32000) and two drain-only output
 * tanks. Progress is 1 per tick (Compressed 2). Recipe type {@code amine_treating}.
 */
public class AmineTreaterBlockEntity extends ChemMachineBlockEntity implements CompressedMachine {

    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(2, 0, false, ChemCore.TANK);
    public static final ChemCore.Layout COMPRESSED_LAYOUT = new ChemCore.Layout(2, 0, false, ChemCore.TANK * 8);

    private final boolean compressed;

    public AmineTreaterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, ChemRecipe.Kind.AMINE_TREATING, ChemCore.layout(compressed, state, LAYOUT, COMPRESSED_LAYOUT), true);
        this.compressed = compressed;
    }

    @Override
    protected float rate() {
        return compressionTier().speedFactor();
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }
}

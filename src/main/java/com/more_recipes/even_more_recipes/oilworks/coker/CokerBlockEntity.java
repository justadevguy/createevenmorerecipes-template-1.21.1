package com.more_recipes.even_more_recipes.oilworks.coker;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemMachineBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Delayed Coker (and Compressed): a non-kinetic Cast Iron drum heated from below (its recipes need Superheated). Two
 * 4000 mB fill-only tanks (Compressed 32000), two drain-only output tanks and an output buffer of 4 slots (Compressed 8)
 * for Petroleum Coke. Progress is 1 per tick (Compressed 2). Recipe type {@code delayed_coking}.
 */
public class CokerBlockEntity extends ChemMachineBlockEntity implements CompressedMachine {

    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(2, 4, false, ChemCore.TANK);
    public static final ChemCore.Layout COMPRESSED_LAYOUT = new ChemCore.Layout(2, 8, false, ChemCore.TANK * 8);

    private final boolean compressed;

    public CokerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, ChemRecipe.Kind.DELAYED_COKING, ChemCore.layout(compressed, state, LAYOUT, COMPRESSED_LAYOUT), true);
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

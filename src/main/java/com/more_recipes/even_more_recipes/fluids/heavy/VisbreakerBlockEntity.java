package com.more_recipes.even_more_recipes.fluids.heavy;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemMachineBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Visbreaker: a non-kinetic Cast Iron furnace coil heated from below (recipe type {@code visbreaking}). */
public class VisbreakerBlockEntity extends ChemMachineBlockEntity implements CompressedMachine {

    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(3, 0, false, ChemCore.TANK);
    public static final ChemCore.Layout COMPRESSED_LAYOUT = new ChemCore.Layout(3, 0, false, ChemCore.TANK * 8);

    private final boolean compressed;

    public VisbreakerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, ChemRecipe.Kind.VISBREAKING, ChemCore.layout(compressed, state, LAYOUT, COMPRESSED_LAYOUT),
            true);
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

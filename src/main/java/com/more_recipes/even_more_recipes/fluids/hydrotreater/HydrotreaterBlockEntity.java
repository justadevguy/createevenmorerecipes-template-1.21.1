package com.more_recipes.even_more_recipes.fluids.hydrotreater;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Hydrotreater (S3): kinetic (16 SU per RPM), heated from below. Two fill-only input tanks (4000 mB each), a
 * catalyst slot (Zeolite Catalyst, 1 durability per run, not consumed) and two drain-only output tanks. Recipe type
 * {@code hydrotreating}. The Compressed one works twice as fast, with 8x the tanks and stress.
 * Everything else is in {@link ChemCore}.
 */
public class HydrotreaterBlockEntity extends ChemKineticBlockEntity implements CompressedMachine {

    public static final double STRESS = 16;
    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(2, 0, true, ChemCore.TANK);
    public static final ChemCore.Layout COMPRESSED_LAYOUT = new ChemCore.Layout(2, 0, true, ChemCore.TANK * 8);

    private final boolean compressed;

    public HydrotreaterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, ChemRecipe.Kind.HYDROTREATING,
            ChemCore.layout(compressed, state, LAYOUT, COMPRESSED_LAYOUT), ChemCore.speed(compressed, state));
        this.compressed = compressed;
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }
}

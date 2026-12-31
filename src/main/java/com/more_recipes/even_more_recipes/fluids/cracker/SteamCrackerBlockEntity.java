package com.more_recipes.even_more_recipes.fluids.cracker;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemMachineBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Steam Cracker (S4): a non-kinetic vessel heated from below (Superheated, or Ultra for recipes with
 * {@code "ultra": true}). Two fill-only input tanks, four drain-only output tanks (4000 mB each) and 9 output slots.
 * Recipe type {@code steam_cracking}; progress is 1 per tick.
 * The Compressed one works twice as fast, with 8x the tanks and 18 output slots.
 */
public class SteamCrackerBlockEntity extends ChemMachineBlockEntity implements CompressedMachine {

    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(4, 9, false, ChemCore.TANK);
    public static final ChemCore.Layout COMPRESSED_LAYOUT = new ChemCore.Layout(4, 18, false, ChemCore.TANK * 8);

    private final boolean compressed;

    public SteamCrackerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, ChemRecipe.Kind.STEAM_CRACKING,
            ChemCore.layout(compressed, state, LAYOUT, COMPRESSED_LAYOUT), true);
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

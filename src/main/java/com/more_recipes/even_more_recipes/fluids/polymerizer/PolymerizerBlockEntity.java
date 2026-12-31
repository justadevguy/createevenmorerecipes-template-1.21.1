package com.more_recipes.even_more_recipes.fluids.polymerizer;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Polymerizer (S5): kinetic (12 SU per RPM), two fill-only input tanks (4000 mB each), 9 output slots, heated from
 * below for the recipes that ask (Bakelite). Recipe type {@code polymerizing}: 200 ticks at 64 RPM.
 * <p>
 * The {@code compressed} flag is designed in for F10 (8x tanks, 18 output slots, {@value CompressedMachine#SPEED_MULTIPLIER}x
 * speed); no compressed block is registered yet.
 */
public class PolymerizerBlockEntity extends ChemKineticBlockEntity implements CompressedMachine {

    public static final double STRESS = 12;
    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(0, 9, false, ChemCore.TANK);
    public static final ChemCore.Layout COMPRESSED_LAYOUT = new ChemCore.Layout(0, 18, false, ChemCore.TANK * 8);

    private final boolean compressed;

    public PolymerizerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, ChemRecipe.Kind.POLYMERIZING, ChemCore.layout(compressed, state, LAYOUT, COMPRESSED_LAYOUT),
            ChemCore.speed(compressed, state));
        this.compressed = compressed;
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    /** Speed factor with a Cold Plate at CHILLED or colder on any side (Fluid Expansion, "Cold"). */
    public static final float COLD_BOOST = 1.25f;

    /** Best Cold Plate level around the block, rescanned on lazy tick (never per tick). */
    private ColdLevel cold = ColdLevel.NONE;

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide)
            cold = ColdLevel.around(level, worldPosition);
    }

    public float coldBoost() {
        return cold.satisfies(ColdLevel.CHILLED) ? COLD_BOOST : 1.0f;
    }

    @Override
    protected float rateFactor() {
        return coldBoost();
    }
}

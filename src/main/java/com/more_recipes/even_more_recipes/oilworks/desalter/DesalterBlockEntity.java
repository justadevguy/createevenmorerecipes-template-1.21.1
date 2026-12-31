package com.more_recipes.even_more_recipes.oilworks.desalter;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemKineticBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Desalter (and Compressed): kinetic (8 SU/RPM, Compressed 64) and NEEDS at least {@value #MIN_RPM} RPM (an
 * electrostatic wash needs the mixing: below it the machine waits). Two 4000 mB fill-only tanks (Compressed 32000),
 * two drain-only output tanks, no heat. Recipe type {@code desalting}.
 */
public class DesalterBlockEntity extends ChemKineticBlockEntity implements CompressedMachine {

    public static final double STRESS = 8;
    public static final float MIN_RPM = 32;
    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(2, 0, false, ChemCore.TANK);
    public static final ChemCore.Layout COMPRESSED_LAYOUT = new ChemCore.Layout(2, 0, false, ChemCore.TANK * 8);

    private final boolean compressed;

    public DesalterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, ChemRecipe.Kind.DESALTING, ChemCore.layout(compressed, state, LAYOUT, COMPRESSED_LAYOUT),
            ChemCore.speed(compressed, state));
        this.compressed = compressed;
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    /** Below the minimum speed the machine waits for power. */
    @Override
    protected @Nullable ChemCore.State forcedState() {
        return Math.abs(getSpeed()) < MIN_RPM ? ChemCore.State.NEEDS_POWER : null;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean shown = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.oilworks.desalter.min_rpm",
            (int) MIN_RPM)));
        return shown;
    }
}

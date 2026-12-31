package com.more_recipes.even_more_recipes.fluids.prilling;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemMachineBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;
import com.more_recipes.even_more_recipes.fluids.steelb.TowerBase;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Prilling Tower base (S6): two fill-only input tanks (4000 mB), 9 output slots, non-kinetic. It counts the Prilling
 * Tower Segments stacked on top of it (1 to {@value #MAX_SEGMENTS}); a run gives {@code 2 + segments} times the recipe's
 * item result and needs at least one segment. The scan runs on lazy ticks (10), neighbour changes and when a segment
 * is placed or changes; the count is cached. The
 * Compressed base works twice as fast, with 8x the tanks and 18 output slots, under the same segments.
 */
public class PrillingTowerBlockEntity extends ChemMachineBlockEntity implements TowerBase, CompressedMachine {

    public static final int MAX_SEGMENTS = 5;
    public static final ChemCore.Layout LAYOUT = new ChemCore.Layout(0, 9, false, ChemCore.TANK);
    public static final ChemCore.Layout COMPRESSED_LAYOUT = new ChemCore.Layout(0, 18, false, ChemCore.TANK * 8);

    private final boolean compressed;
    private int segments;

    public PrillingTowerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, ChemRecipe.Kind.PRILLING,
            ChemCore.layout(compressed, state, LAYOUT, COMPRESSED_LAYOUT), false);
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

    @Override
    public int segments() {
        return segments;
    }

    /** Output multiplier of a run: 2 plus the segments. */
    @Override
    protected int itemScale() {
        return 2 + segments;
    }

    @Override
    protected @Nullable ChemCore.State forcedState() {
        return segments < 1 ? ChemCore.State.NEEDS_SEGMENT : null;
    }

    @Override
    protected void serverScan() {
        int found = 0;
        while (found < MAX_SEGMENTS && level.getBlockState(worldPosition.above(found + 1)).is(PrillingTowers.SEGMENT.get()))
            found++;
        if (found != segments) {
            segments = found;
            core.recheck();
            markDirty();
        }
    }

    @Override
    protected void goggleExtras(List<Component> tooltip) {
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.prilling_tower.segments",
            segments, MAX_SEGMENTS, 2 + segments)));
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Segments", segments);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        segments = compound.getInt("Segments");
        super.read(compound, registries, clientPacket);
    }
}

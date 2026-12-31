package com.more_recipes.even_more_recipes.trades.water;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Moves one grille every {@link #step(float)} ticks while the shaft turns: down into free space when there is no redstone signal
 * and the stock is not empty, up into the stock when there is one. The column is at most {@link #MAX_REACH} blocks. When nothing
 * is left to do it settles and stops looking until a neighbour, the speed or the stock changes (no per-tick scans).
 */
public class PortcullisWinchBlockEntity extends KineticBlockEntity {

    public static final int MAX_STORED = 32;
    public static final int MAX_REACH = 16;
    /** Ticks per grille at 1 RPM; the step is this divided by the speed (at least {@link #MIN_STEP}). */
    public static final int STEP_BASE = 96;
    public static final int MIN_STEP = 4;

    private int stored;
    private int counter;
    private boolean settled;

    public PortcullisWinchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static int step(float speed) {
        return Math.max(MIN_STEP, Math.round(STEP_BASE / Math.max(1.0F, Math.abs(speed))));
    }

    public int stored() {
        return stored;
    }

    /** Adds up to {@code count} grilles to the stock and returns how many fitted. */
    public int store(int count) {
        int added = Math.max(0, Math.min(count, MAX_STORED - stored));
        stored += added;
        wake();
        setChanged();
        return added;
    }

    public void take(int count) {
        stored = Math.max(0, stored - count);
        wake();
        setChanged();
    }

    public void wake() {
        settled = false;
    }

    @Override
    public void onSpeedChanged(float previousSpeed) {
        super.onSpeedChanged(previousSpeed);
        wake();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || settled)
            return;
        float speed = Math.abs(getSpeed());
        if (speed < 1.0F || isOverStressed() || ++counter < step(speed))
            return;
        counter = 0;
        Axis axis = getBlockState().getValue(PortcullisWinchBlock.HORIZONTAL_FACING).getAxis();
        PortcullisGrilleBlock grille = Waterworks.PORTCULLIS_GRILLE.get();
        int length = 0;
        while (length < MAX_REACH && level.getBlockState(worldPosition.below(length + 1)).is(grille))
            length++;
        if (level.hasNeighborSignal(worldPosition)) {
            if (length == 0 || stored >= MAX_STORED) {
                settled = true;
                return;
            }
            level.removeBlock(worldPosition.below(length), false);
            stored++;
        } else {
            BlockPos next = worldPosition.below(length + 1);
            if (stored == 0 || length >= MAX_REACH || !(level.getBlockState(next).isAir() || level.getBlockState(next).canBeReplaced())) {
                settled = true;
                return;
            }
            level.setBlock(next, grille.defaultBlockState().setValue(PortcullisGrilleBlock.AXIS, axis == Axis.Z ? Axis.Z : Axis.X), 3);
            stored--;
        }
        level.playSound(null, worldPosition, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.6F, 0.8F);
        setChanged();
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level != null && !level.isClientSide && stored > 0)
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                new ItemStack(Waterworks.PORTCULLIS_GRILLE.get(), stored));
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Stored", stored);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        stored = compound.getInt("Stored");
    }
}

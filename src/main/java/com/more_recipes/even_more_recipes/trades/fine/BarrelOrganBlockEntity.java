package com.more_recipes.even_more_recipes.trades.fine;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Plays the roll inside one note every {@link #step(float)} ticks while the shaft turns. One counter per organ, no scans; the
 * redstone check happens once per note. Constants are quoted in lang, the JEI page and the guide.
 */
public class BarrelOrganBlockEntity extends KineticBlockEntity {

    /** Ticks per note at 1 RPM; the step is this divided by the speed (at least {@link #MIN_STEP}). */
    public static final int STEP_BASE = 160;
    public static final int MIN_STEP = 2;

    private ItemStack roll = ItemStack.EMPTY;
    private int index;
    private int counter;
    private int lastProgress;

    public BarrelOrganBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static int step(float speed) {
        return Math.max(MIN_STEP, Math.round(STEP_BASE / Math.max(1.0F, Math.abs(speed))));
    }

    public ItemStack roll() {
        return roll;
    }

    public void insert(ItemStack one) {
        roll = one;
        index = 0;
        counter = 0;
        setChanged();
        notifyUpdate();
    }

    public ItemStack take() {
        ItemStack out = roll;
        roll = ItemStack.EMPTY;
        index = 0;
        counter = 0;
        refreshProgress();
        setChanged();
        notifyUpdate();
        return out;
    }

    /** 0 to 15: how far into the tune it is (the comparator output). */
    public int progress() {
        int[] tune = OrganTunes.of(roll);
        return tune == null ? 0 : Math.min(15, index * 16 / tune.length);
    }

    private void refreshProgress() {
        int progress = progress();
        if (level != null && progress != lastProgress) {
            lastProgress = progress;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || roll.isEmpty())
            return;
        float speed = Math.abs(getSpeed());
        if (speed < 1.0F || isOverStressed() || ++counter < step(speed))
            return;
        counter = 0;
        int[] tune = OrganTunes.of(roll);
        if (tune == null || server.hasNeighborSignal(worldPosition))
            return;
        int note = tune[index];
        if (note >= 0) {
            float pitch = (float) Math.pow(2.0, (note - 12) / 12.0);
            server.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.BLOCKS, 1.0F, pitch);
            server.sendParticles(ParticleTypes.NOTE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.2, worldPosition.getZ() + 0.5,
                0, note / 24.0, 0.0, 0.0, 1.0);
        }
        index = (index + 1) % tune.length;
        refreshProgress();
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level != null && !level.isClientSide && !roll.isEmpty())
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, roll);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        if (!roll.isEmpty())
            compound.put("Roll", roll.save(registries));
        compound.putInt("Index", index);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        roll = compound.contains("Roll") ? ItemStack.parseOptional(registries, compound.getCompound("Roll")) : ItemStack.EMPTY;
        index = compound.getInt("Index");
    }
}

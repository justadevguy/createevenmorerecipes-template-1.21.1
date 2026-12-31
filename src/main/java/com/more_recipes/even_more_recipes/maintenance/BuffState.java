package com.more_recipes.even_more_recipes.maintenance;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * The Maintenance buffs on one block entity: per channel the grade and the game time it lasts until. Saved as the
 * compound {@code CemrBuffs} (also in client packets). The cap cache, the fuel accumulator and the refresh time are
 * not saved: they are rebuilt on demand.
 */
public final class BuffState {

    public static final String NBT_KEY = "CemrBuffs";
    public static final String EXT_KEY = "CemrExt";

    private final @Nullable BuffGrade[] grades = new BuffGrade[BuffChannel.VALUES.length];
    private final long[] until = new long[BuffChannel.VALUES.length];

    /** Speed cap, cached for {@link MachineBuffs#CAP_CACHE_TICKS}. */
    float capCache = MachineBuffs.BASE_CAP;
    long capCheckedAt = Long.MIN_VALUE;
    /** Fuel Economy: fraction of a fuel tick carried over. */
    float fuelCarry;
    /** Byproduct-free generic fractional carry (cutting wear). */
    float wearCarry;
    /** Server: game time at which a stress / capacity / pressure change must be pushed (0 = none pending). */
    long refreshAt;
    /** Server, not saved: game time a heater last used fuel ({@link MachineBuffs#running}; B12 Oxygen Lance). */
    long lastBurn = Long.MIN_VALUE;
    /**
     * Extension boost (Extensions update): the speed factor an adjacent Extension block grants, offered by the
     * extension every {@value MachineBuffs#EXTENSION_REFRESH_TICKS} ticks. Server: valid until {@link #extUntil};
     * client: valid until the server syncs 1 (a change is sent, a refresh is not). Counts inside the speed cap.
     */
    float extFactor = 1;
    /** Server, not saved: game time the extension's offer runs out. */
    long extUntil;
    /** Server, not saved: the extension that made the offer. */
    @Nullable BlockPos extSource;

    public @Nullable BuffGrade grade(BuffChannel channel) {
        return grades[channel.ordinal()];
    }

    public long until(BuffChannel channel) {
        return until[channel.ordinal()];
    }

    /** The grade active at {@code now}, or null. */
    public @Nullable BuffGrade active(BuffChannel channel, long now) {
        BuffGrade grade = grades[channel.ordinal()];
        return grade != null && now <= until[channel.ordinal()] ? grade : null;
    }

    public void set(BuffChannel channel, @Nullable BuffGrade grade, long gameTime) {
        grades[channel.ordinal()] = grade;
        until[channel.ordinal()] = grade == null ? 0 : gameTime;
        capCheckedAt = Long.MIN_VALUE;
    }

    public boolean isEmpty() {
        for (BuffGrade grade : grades)
            if (grade != null)
                return false;
        return true;
    }

    /** True while any channel is active at {@code now}. */
    public boolean anyActive(long now) {
        for (BuffChannel channel : BuffChannel.VALUES)
            if (active(channel, now) != null)
                return true;
        return false;
    }

    public float extension() {
        return extFactor;
    }

    /**
     * An extension offers {@code factor} until {@code until}. The best offer wins (extensions do not stack); the
     * current source may always change or withdraw its own. Returns true when the effective factor changed (the host
     * must then sync the client).
     */
    boolean offerExtension(BlockPos source, float factor, long until, long now) {
        boolean valid = extFactor > 1 && now <= extUntil && extSource != null;
        boolean mine = source.equals(extSource);
        if (valid && !mine && factor <= extFactor)
            return false;
        if (!valid && factor <= 1)
            return false;
        float old = extFactor;
        extFactor = factor > 1 ? factor : 1;
        extUntil = factor > 1 ? until : 0;
        extSource = factor > 1 ? source : null;
        return Math.abs(old - extFactor) > 1e-4f;
    }

    /** Server: the extension at {@code source} is gone. True when that changed the factor. */
    boolean releaseExtension(BlockPos source) {
        if (extFactor <= 1 || !source.equals(extSource))
            return false;
        extFactor = 1;
        extUntil = 0;
        extSource = null;
        return true;
    }

    public void write(CompoundTag tag) {
        if (extFactor > 1)
            tag.putFloat(EXT_KEY, extFactor);
        CompoundTag buffs = new CompoundTag();
        for (BuffChannel channel : BuffChannel.VALUES) {
            BuffGrade grade = grades[channel.ordinal()];
            if (grade == null)
                continue;
            CompoundTag entry = new CompoundTag();
            entry.putString("Grade", grade.id());
            entry.putLong("Until", until[channel.ordinal()]);
            buffs.put(channel.name(), entry);
        }
        if (!buffs.isEmpty())
            tag.put(NBT_KEY, buffs);
    }

    public void read(CompoundTag tag) {
        // After a reload the offer is expired (extUntil 0): the server clears it on the first tick unless the extension
        // offers again; the client keeps what the server sent.
        extFactor = tag.contains(EXT_KEY) ? Math.max(1, tag.getFloat(EXT_KEY)) : 1;
        CompoundTag buffs = tag.getCompound(NBT_KEY);
        for (BuffChannel channel : BuffChannel.VALUES) {
            BuffGrade grade = null;
            long time = 0;
            if (buffs.contains(channel.name())) {
                CompoundTag entry = buffs.getCompound(channel.name());
                grade = BuffGrades.byId(entry.getString("Grade"));
                if (grade != null && grade.channel() != channel)
                    grade = null;
                time = entry.getLong("Until");
            }
            grades[channel.ordinal()] = grade;
            until[channel.ordinal()] = grade == null ? 0 : time;
        }
        capCheckedAt = Long.MIN_VALUE;
    }
}

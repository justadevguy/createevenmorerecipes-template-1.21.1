package com.more_recipes.even_more_recipes.maintenance;

import org.jetbrains.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;

/**
 * The Maintenance buffs on one block entity: per channel the grade and the game time it lasts until. Saved as the
 * compound {@code CemrBuffs} (also in client packets). The cap cache, the fuel accumulator and the refresh time are
 * not saved: they are rebuilt on demand.
 */
public final class BuffState {

    public static final String NBT_KEY = "CemrBuffs";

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

    public void write(CompoundTag tag) {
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

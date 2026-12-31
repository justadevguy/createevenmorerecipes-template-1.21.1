package com.more_recipes.even_more_recipes.travel.rope;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.nbt.CompoundTag;

/** The four ropeway carriers. Speeds in blocks per tick; numbers are copied into the lang text by the generator. */
public final class CarrierTier {
    /** Every carrier by item id; filled by the constructor, so it must stay above the constants. */
    private static final Map<String, CarrierTier> BY_ID = new HashMap<>();

    public static final CarrierTier CHAIRLIFT = new CarrierTier("chairlift", 0.5f, 1, false, false);
    public static final CarrierTier GONDOLA = new CarrierTier("gondola", 0.6f, 4, false, false);
    public static final CarrierTier CARGO_BUCKET = new CarrierTier("cargo_bucket", 0.75f, 0, false, true);
    public static final CarrierTier EXPRESS = new CarrierTier("express_gondola", 1.5f, 4, true, false);

    public static final float MIN_RPM = 16;
    public static final float RPM_PER_SPEED = 64;

    public final String id;
    public final float maxSpeed;
    public final int seats;
    public final boolean steelOnly;
    public final boolean cargo;

    public CarrierTier(String id, float maxSpeed, int seats, boolean steelOnly, boolean cargo) {
        this.id = id;
        this.maxSpeed = maxSpeed;
        this.seats = seats;
        this.steelOnly = steelOnly;
        this.cargo = cargo;
        BY_ID.put(id, this);
    }

    /** The carrier saved in `tag`; saves from before the ids held an index. */
    static CarrierTier read(CompoundTag tag) {
        CarrierTier tier = BY_ID.get(tag.getString("TierId"));
        if (tier != null)
            return tier;
        CarrierTier[] old = { CHAIRLIFT, GONDOLA, CARGO_BUCKET, EXPRESS };
        return old[Math.clamp(tag.getInt("Tier"), 0, old.length - 1)];
    }

    public float speed(float rpm) {
        float abs = Math.abs(rpm);
        return abs < MIN_RPM ? 0 : Math.min(maxSpeed, abs / RPM_PER_SPEED);
    }
}

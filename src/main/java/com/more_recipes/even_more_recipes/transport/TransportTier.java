package com.more_recipes.even_more_recipes.transport;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * The five metal tiers of the Transportation and Storage update (Bronze, Cast Iron, Steel, Titanium, Blazesteel) and every number
 * that scales with them. The lang text and {@code guide/systems/transport.md} quote these numbers: change them together.
 */
public enum TransportTier {
    //          id           name          chute: motion, extract   funnel: cooldown, amount   tunnel   belt   vault: width, length, slots   depot: stack, speed
    BRONZE("bronze", "Bronze", 1.5f, 32, 6, 8, 8, 1.25f, 3, 9, 20, 2, 1.5f),
    CAST_IRON("cast_iron", "Cast Iron", 2.5f, 48, 5, 16, 6, 1.5f, 4, 12, 22, 4, 2f),
    STEEL("steel", "Steel", 4f, 64, 4, 32, 5, 1.75f, 5, 15, 24, 8, 2.5f),
    TITANIUM("titanium", "Titanium", 6f, 64, 3, 48, 3, 2f, 6, 18, 28, 12, 3f),
    BLAZESTEEL("blazesteel", "Blazesteel", 9f, 64, 2, 64, 2, 2.5f, 7, 21, 32, 16, 4f);

    public final String id;
    public final String displayName;
    /** Chute item speed relative to Create's chute. */
    public final float chuteMotion;
    /** Items a chute takes per extraction from an inventory (Create's chute: 16). */
    public final int chuteExtract;
    /** Ticks between two funnel transfers (Create's funnels: 8). */
    public final int funnelCooldown;
    /** Items a funnel moves per transfer when no filter count is set (Create's brass funnel: 1). */
    public final int funnelAmount;
    /** Ticks a tunnel waits before it splits a stack (Create's brass tunnel: 10). */
    public final int tunnelTimer;
    /** Belt speed relative to Create's belt (stage 2). */
    public final float beltSpeed;
    /** Vault: the widest square cross-section, the longest run, and slots per block (Create's vault: 3, 9, 20). */
    public final int vaultWidth;
    public final int vaultLength;
    public final int vaultSlots;
    /** Depot: items a depot holds as one stack, in multiples of a stack (stage 3). */
    public final int depotStacks;
    /** Depot: how fast an item settles in the middle where it can be processed or passed on (Create's depot: 1; 4 or more is instant). */
    public final float depotSpeed;

    TransportTier(String id, String displayName, float chuteMotion, int chuteExtract, int funnelCooldown, int funnelAmount,
                  int tunnelTimer, float beltSpeed, int vaultWidth, int vaultLength, int vaultSlots, int depotStacks, float depotSpeed) {
        this.id = id;
        this.displayName = displayName;
        this.chuteMotion = chuteMotion;
        this.chuteExtract = chuteExtract;
        this.funnelCooldown = funnelCooldown;
        this.funnelAmount = funnelAmount;
        this.tunnelTimer = tunnelTimer;
        this.beltSpeed = beltSpeed;
        this.vaultWidth = vaultWidth;
        this.vaultLength = vaultLength;
        this.vaultSlots = vaultSlots;
        this.depotStacks = depotStacks;
        this.depotSpeed = depotSpeed;
    }

    /** Share of the remaining distance to the middle an item covers per tick (Create's depot: a quarter). */
    public float depotStep() {
        return Math.min(1f, depotSpeed / 4f);
    }

    /** Ticks an item takes from the edge until it can be processed or passed on (Create's depot: 8). */
    public int depotSettleTicks() {
        float step = depotStep();
        float diff = .5f;
        int ticks = 0;
        while (diff >= 1 / 16f) {
            diff -= diff * step;
            ticks++;
        }
        return ticks;
    }

    public BlockBehaviour.Properties properties() {
        BlockBehaviour.Properties base = BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
            .sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
        return switch (this) {
            case BRONZE -> base.mapColor(MapColor.COLOR_ORANGE).strength(3.0f, 6.0f);
            case CAST_IRON -> base.mapColor(MapColor.COLOR_BLACK).strength(3.5f, 6.0f);
            case STEEL -> base.mapColor(MapColor.COLOR_GRAY).strength(4.0f, 6.0f);
            case TITANIUM -> base.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(4.5f, 7.0f);
            case BLAZESTEEL -> base.mapColor(MapColor.COLOR_ORANGE).strength(5.0f, 8.0f);
        };
    }

    /** The dye a belt of this tier is tinted with (a tier belt is a dyed Create belt; a dye or water changes it). */
    public DyeColor beltDye() {
        return switch (this) {
            case BRONZE -> DyeColor.BROWN;
            case CAST_IRON -> DyeColor.BLACK;
            case STEEL -> DyeColor.GRAY;
            case TITANIUM -> DyeColor.LIGHT_BLUE;
            case BLAZESTEEL -> DyeColor.ORANGE;
        };
    }

    /** The registry id of a block of this tier: {@code bronze_chute}. */
    public String id(String what) {
        return id + "_" + what;
    }

    public static TransportTier of(String id) {
        for (TransportTier t : values())
            if (t.id.equals(id))
                return t;
        throw new IllegalArgumentException(id);
    }
}

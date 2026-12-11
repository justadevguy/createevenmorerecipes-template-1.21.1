package com.more_recipes.even_more_recipes.traps;

import java.util.UUID;

import javax.annotation.Nullable;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.Team;

/**
 * Shared ownership and friendly-fire filtering for traps.
 */
public final class TrapOwnership {

    private TrapOwnership() {}

    public enum TrapFilterMode {
        HOSTILES_ONLY("hostiles_only"),
        NON_ALLIES("non_allies"),
        EVERYONE("everyone");

        public final String id;

        TrapFilterMode(String id) {
            this.id = id;
        }

        public TrapFilterMode next() {
            TrapFilterMode[] values = values();
            return values[(ordinal() + 1) % values.length];
        }

        public static TrapFilterMode byName(String name) {
            for (TrapFilterMode m : values()) {
                if (m.name().equals(name) || m.id.equals(name)) {
                    return m;
                }
            }
            return HOSTILES_ONLY;
        }
    }

    /**
     * Returns true if {@code target} should be affected by a trap with the given filter mode and owner.
     */
    public static boolean shouldTarget(Level level, TrapFilterMode mode, @Nullable UUID owner, Entity target) {
        if (!(target instanceof LivingEntity living) || !living.isAlive() || target.isSpectator()) {
            return false;
        }
        if (target instanceof Player p && p.isCreative()) {
            return false;
        }
        return switch (mode) {
            case HOSTILES_ONLY -> target instanceof Enemy;
            case NON_ALLIES -> {
                if (owner == null) {
                    yield true;
                }
                if (owner.equals(target.getUUID())) {
                    yield false;
                }
                Player ownerPlayer = level.getPlayerByUUID(owner);
                if (ownerPlayer != null) {
                    Team ownerTeam = ownerPlayer.getTeam();
                    Team targetTeam = target.getTeam();
                    if (ownerTeam != null && targetTeam != null && ownerTeam.isAlliedTo(targetTeam)) {
                        yield false;
                    }
                }
                yield true;
            }
            case EVERYONE -> true;
        };
    }
}

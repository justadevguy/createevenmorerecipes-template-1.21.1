package com.more_recipes.even_more_recipes.mobkit;

import java.util.List;

import net.minecraft.world.BossEvent;

/** One line of tools/tables/enemies_table.py. */
public record MobSpec(String id, String base, int shell, int spots, double health, double armor, double speed, double damage,
                      double knockback, double scale, int xp, String holds, BossEvent.BossBarColor boss, List<Power> powers) {
    /** One entry of "does": its name and the values after it. */
    public record Power(String kind, List<Object> args) {
        public int i(int n) {
            return ((Number) args.get(n)).intValue();
        }

        public double d(int n) {
            return ((Number) args.get(n)).doubleValue();
        }

        public String s(int n) {
            return (String) args.get(n);
        }
    }

    public static Power p(String kind, Object... args) {
        return new Power(kind, List.of(args));
    }

    public Power power(String kind) {
        for (Power one : powers)
            if (one.kind().equals(kind))
                return one;
        return null;
    }
}

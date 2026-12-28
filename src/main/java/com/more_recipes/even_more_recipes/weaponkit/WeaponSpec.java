package com.more_recipes.even_more_recipes.weaponkit;

import java.util.List;

/** One set of tools/tables/weapons_table.py. */
public record WeaponSpec(String set, String material, int durability, float speed, float bonus, int enchant, String mines,
                         boolean fireproof, List<String> pieces, List<Hit> hits) {
    /** One entry of "on_hit": its name and the values after it. */
    public record Hit(String kind, List<Object> args) {
        public double d(int n) {
            return ((Number) args.get(n)).doubleValue();
        }

        public int i(int n) {
            return ((Number) args.get(n)).intValue();
        }

        public String s(int n) {
            return (String) args.get(n);
        }
    }

    public static Hit h(String kind, Object... args) {
        return new Hit(kind, List.of(args));
    }
}

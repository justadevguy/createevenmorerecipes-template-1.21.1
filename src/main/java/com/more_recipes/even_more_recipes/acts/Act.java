package com.more_recipes.even_more_recipes.acts;

import java.util.List;

/** One entry of an action list: what the trigger table, the enemy table's "attack" and the item hooks do (tools/tables/acts.py). */
public record Act(String kind, List<Object> args) {
    public static Act a(String kind, Object... args) {
        return new Act(kind, List.of(args));
    }

    public int i(int n) {
        return ((Number) args.get(n)).intValue();
    }

    public double d(int n) {
        return ((Number) args.get(n)).doubleValue();
    }

    public String s(int n) {
        return (String) args.get(n);
    }

    @SuppressWarnings("unchecked")
    public List<Act> acts(int n) {
        return (List<Act>) args.get(n);
    }
}

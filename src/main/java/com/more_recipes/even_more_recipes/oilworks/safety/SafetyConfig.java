package com.more_recipes.even_more_recipes.oilworks.safety;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Oil Works safety settings (COMMON config {@code createevenmorerecipes-oilworks-safety.toml}). */
public final class SafetyConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue FLASH_FIRE;
    public static final ModConfigSpec.BooleanValue BLOCK_DAMAGE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Flash Fire: flammable vapour from leaks and open pipe ends ignites near fire, lava or a lit burner.")
            .push("flash_fire");
        FLASH_FIRE = b.comment("Turn Flash Fire on or off.").define("enabled", true);
        BLOCK_DAMAGE = b.comment("Whether a gas flash explosion destroys blocks (otherwise it only burns and hurts).")
            .define("blockDamage", false);
        b.pop();
        SPEC = b.build();
    }

    private SafetyConfig() {}

    /** Config values are only readable after the config loaded; before that Flash Fire is on, blocks are safe. */
    public static boolean flashFire() {
        try {
            return FLASH_FIRE.get();
        } catch (IllegalStateException e) {
            return true;
        }
    }

    public static boolean blockDamage() {
        try {
            return BLOCK_DAMAGE.get();
        } catch (IllegalStateException e) {
            return false;
        }
    }
}

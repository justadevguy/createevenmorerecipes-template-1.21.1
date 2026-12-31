package com.more_recipes.even_more_recipes.pyro;

import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Pyro settings (COMMON, file {@code createevenmorerecipes-pyro.toml}). One line per setting. */
public final class PyroConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue EXPLOSIVE_BLOCK_DAMAGE = BUILDER
        .comment("Whether the Trench Charge, Terrace Charge and Dynamite Stick break blocks. Off: they still make noise and hurt entities, but the world stays whole.")
        .define("explosiveBlockDamage", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private PyroConfig() {}

    /** Called once from the mod constructor (via {@code Pyro.register}). */
    public static void register() {
        ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.COMMON, SPEC, "createevenmorerecipes-pyro.toml");
    }

    /** True when our charges may break blocks; the default (true) if the file is not loaded yet. */
    public static boolean blockDamage() {
        try {
            return EXPLOSIVE_BLOCK_DAMAGE.get();
        } catch (IllegalStateException e) {
            return true;
        }
    }
}

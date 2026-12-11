package com.more_recipes.even_more_recipes.fluids2.charge;

import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Blasting Charge settings (COMMON, file {@code createevenmorerecipes-fluids2.toml}). One line per setting. */
public final class ChargeConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue BREAKS_BLOCKS = BUILDER
        .comment("False makes a Blasting Charge only hurt entities and never break blocks (servers with land claims)")
        .define("blastingChargeBreaksBlocks", true);
    public static final ModConfigSpec.DoubleValue ENTITY_DAMAGE = BUILDER
        .comment("Damage a Blasting Charge deals to living entities within 3 blocks")
        .defineInRange("blasting_charge_entity_damage", 6.0, 0.0, 100.0);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private ChargeConfig() {}

    /** Called once from the mod constructor. */
    public static void register() {
        ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.COMMON, SPEC, "createevenmorerecipes-fluids2.toml");
    }

    public static boolean breaksBlocks() {
        try {
            return BREAKS_BLOCKS.get();
        } catch (IllegalStateException e) {
            return true;
        }
    }

    public static float entityDamage() {
        try {
            return ENTITY_DAMAGE.get().floatValue();
        } catch (IllegalStateException e) {
            return 6f;
        }
    }
}

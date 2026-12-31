package com.more_recipes.even_more_recipes.hardware.upgrade;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.neoforged.neoforge.registries.DeferredItem;

/** Table lines written by tools/tables/gen_upgrades.py: never edit them by hand, add an entry to tools/tables/upgrades_table.py instead. */
public final class GeneratedUpgrades {

    /** Every table upgrade, for the creative tab. */
    public static final List<DeferredItem<MachineUpgradeItem>> ITEMS = new ArrayList<>();

    private GeneratedUpgrades() {}

    /** Registers everything; called once by the mod constructor. */
    public static void init() {
        // <table>
        upgrade("vibration_motor", MachineUpgradeItem.Kind.MOTOR, 1.5f, 1.5f, 0, false, 1f, 0f, 1f, "kinetic_sifter", "deck_sifter", "rotary_screen", "shaker_table");
        upgrade("stainless_kit", MachineUpgradeItem.Kind.SPECIAL, 1f, 1f, 0, false, 1f, 0f, 1.15f);
        upgrade("electrical_lens_kit", MachineUpgradeItem.Kind.LENS, 1f, 1f, 0, false, 0.5f, 0f, 1f);
        upgrade("weathering_seal_kit", MachineUpgradeItem.Kind.SEAL, 1f, 0.95f, 0, false, 1f, 0f, 1f);
        upgrade("armour_flywheel_kit", MachineUpgradeItem.Kind.FLYWHEEL, 1f, 1.05f, 0, false, 1f, 0f, 1f);
        upgrade("white_iron_gear_kit", MachineUpgradeItem.Kind.GEARSET, 1.3f, 1.2f, 0, false, 1f, 0f, 1f);
        upgrade("silal_bearing_kit", MachineUpgradeItem.Kind.BEARING, 1f, 0.8f, 0, false, 1f, 0f, 1f);
        upgrade("precision_bearing_kit", MachineUpgradeItem.Kind.BEARING, 1f, 0.45f, 0, false, 1f, 0f, 1f);
        upgrade("balanced_flywheel_kit", MachineUpgradeItem.Kind.FLYWHEEL, 1f, 0.9f, 0, false, 1f, 0f, 1f);
        upgrade("balanced_spindle_kit", MachineUpgradeItem.Kind.MOTOR, 2.0f, 1.0f, 0, false, 1f, 0f, 1f);
        upgrade("calibrated_gearset", MachineUpgradeItem.Kind.GEARSET, 2.6f, 0.95f, 0, false, 1f, 0f, 1f);
        upgrade("dread_gearset", MachineUpgradeItem.Kind.GEARSET, 2.2f, 0.75f, 0, false, 1f, 0f, 1f);
        upgrade("dread_lens", MachineUpgradeItem.Kind.LENS, 1f, 1f, 0, false, 1f, 0f, 1.25f);
        upgrade("dread_flywheel", MachineUpgradeItem.Kind.FLYWHEEL, 1f, 0.85f, 0, false, 1f, 0f, 1f);
        upgrade("dread_bearing", MachineUpgradeItem.Kind.BEARING, 1.35f, 0.8f, 0, false, 1f, 0f, 1f);
        // </table>
    }

    private static void upgrade(String id, MachineUpgradeItem.Kind kind, float speed, float stress, int push, boolean pulls, float minRpm, float cap,
                                float yield, String... machines) {
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerItem(id,
            props -> new MachineUpgradeItem(props.stacksTo(16), kind, speed, stress, push, pulls, minRpm, cap).yields(yield).only(machines)));
    }
}

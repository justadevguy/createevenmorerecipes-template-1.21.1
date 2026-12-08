package com.more_recipes.even_more_recipes.hardware.upgrade;

/**
 * A Tuning Crystal: a Machine Upgrade of kind {@link MachineUpgradeItem.Kind#CRYSTAL} with no speed or stress
 * change, only a {@link CrystalEffect}. Fitted like any upgrade, into its own slots (see {@link MachineUpgradeState#check}).
 */
public class TuningCrystalItem extends MachineUpgradeItem {

    private final CrystalEffect effect;

    public TuningCrystalItem(Properties properties, CrystalEffect effect) {
        super(properties.stacksTo(16), Kind.CRYSTAL, 1, 1, 0, false);
        this.effect = effect;
    }

    public CrystalEffect effect() {
        return effect;
    }
}

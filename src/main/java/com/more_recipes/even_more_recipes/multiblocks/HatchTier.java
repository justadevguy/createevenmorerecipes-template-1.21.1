package com.more_recipes.even_more_recipes.multiblocks;

import net.minecraft.util.StringRepresentable;

/**
 * Upgradeable tier for shared Grand Multiblock hatches/ports. Upgrading a hatch in place with a
 * {@link HatchUpgradeItem} multiplies throughput, tank capacity, and speed bonus without rebuilding the shell.
 */
public enum HatchTier implements StringRepresentable {
    CAST_IRON("cast_iron", "Cast Iron", 1),
    STEEL("steel", "Steel", 2),
    TITANIUM("titanium", "Titanium", 4),
    CARBON_STEEL("carbon_steel", "Carbon Steel", 6),
    BLAZESTEEL("blazesteel", "Blazesteel", 8),
    CRYOSTEEL("cryosteel", "Cryosteel", 10);

    public final String id;
    public final String displayName;
    public final int multiplier;

    HatchTier(String id, String displayName, int multiplier) {
        this.id = id;
        this.displayName = displayName;
        this.multiplier = multiplier;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public boolean canUpgradeTo(HatchTier target) {
        return target.ordinal() > this.ordinal();
    }
}

package com.more_recipes.even_more_recipes.logext.vault;

/** Implemented by Create's {@code ItemVaultBlockEntity} through {@code ItemVaultBlockEntityMixin}: the extensions on it. */
public interface VaultExtHolder {

    /** The extension state of this vault block entity (create it on first use). Only the controller's is used. */
    VaultExt logext$vaultExt();
}

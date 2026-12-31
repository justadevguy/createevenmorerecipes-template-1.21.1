package com.more_recipes.even_more_recipes.frontier;

/**
 * Shared progression tier for Frontier machines that upgrade Base -> Calloy -> Compressed.
 */
public enum FrontierTier {
    BASE,
    CALLOY,
    COMPRESSED;

    public boolean isCalloy() {
        return this == CALLOY;
    }

    public boolean isCompressed() {
        return this == COMPRESSED;
    }
}

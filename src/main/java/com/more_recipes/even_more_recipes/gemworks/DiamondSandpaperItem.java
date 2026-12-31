package com.more_recipes.even_more_recipes.gemworks;

import com.simibubi.create.content.equipment.sandPaper.SandPaperItem;

/**
 * A Create sandpaper with 8x the durability (64 uses, patched in by {@link Gemworks}). Being a {@link SandPaperItem} it
 * polishes by hand, the Deployer accepts it ({@code instanceof SandPaperItem}), and it scrapes and unwaxes blocks like
 * Create's.
 */
public class DiamondSandpaperItem extends SandPaperItem {
    public DiamondSandpaperItem(Properties properties) {
        super(properties);
    }
}

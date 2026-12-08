package com.more_recipes.even_more_recipes.quartz.extras;

import com.simibubi.create.content.equipment.sandPaper.SandPaperItem;

/**
 * A Create sandpaper with 4x the durability (32 uses, patched in by {@link QuartzExtras}). Being a
 * {@link SandPaperItem} it polishes by hand, the Deployer accepts it ({@code instanceof SandPaperItem}), and it
 * scrapes and unwaxes blocks like Create's.
 */
public class QuartzSandpaperItem extends SandPaperItem {
    public QuartzSandpaperItem(Properties properties) {
        super(properties);
    }
}

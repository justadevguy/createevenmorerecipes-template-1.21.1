package com.more_recipes.even_more_recipes.network.crate;

import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.box.PackageStyles;
import com.simibubi.create.content.logistics.box.PackageStyles.PackageStyle;

/**
 * A 27-slot package (see {@link CargoCrates}). Being a {@link PackageItem}, every Create system that handles packages
 * (addresses, unpacking, chain conveyors, package entities, Stock Ticker orders) handles it too.
 */
public class CargoCrateItem extends PackageItem {

    /** Create's 12x12 cardboard size, so the box and its chain rigging line up with Create's models. */
    public static final PackageStyle STYLE = new PackageStyle("cargo", 12, 12, 23f, false);

    public CargoCrateItem(Properties properties) {
        super(properties, STYLE);
        // PackageItem's constructor put us in Create's pool of random boxes for ordinary packagers: take us out.
        PackageStyles.STANDARD_BOXES.remove(this);
    }

    @Override
    public String getDescriptionId() {
        return getOrCreateDescriptionId();
    }
}

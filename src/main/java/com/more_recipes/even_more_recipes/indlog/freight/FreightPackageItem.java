package com.more_recipes.even_more_recipes.indlog.freight;

import com.more_recipes.even_more_recipes.network.crate.CargoCrateItem;
import com.more_recipes.even_more_recipes.network.crate.CargoCrates;
import com.simibubi.create.content.logistics.box.PackageStyles.PackageStyle;

/** The package of one freight_table.py entry: a flat box of its own look and slot count. More than 27 slots makes it heavy freight. */
public class FreightPackageItem extends CargoCrateItem {

    public FreightPackageItem(Properties properties, String id, int slots) {
        super(properties, new PackageStyle(id, 12, 12, 23f, false), slots);
    }

    @Override
    public boolean isFreight() {
        return slots() > CargoCrates.SLOTS;
    }
}

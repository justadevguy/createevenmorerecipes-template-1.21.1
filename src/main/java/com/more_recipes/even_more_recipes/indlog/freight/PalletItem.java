package com.more_recipes.even_more_recipes.indlog.freight;

import com.more_recipes.even_more_recipes.network.crate.CargoCrateItem;
import com.simibubi.create.content.logistics.box.PackageStyles.PackageStyle;

/**
 * A freight package of one item type, wrapped by the Pallet Wrapper: 108 slots, so up to 6,912 of a stackable item.
 * Freight like the Freight Container.
 */
public class PalletItem extends CargoCrateItem {

    public static final int SLOTS = 108;
    public static final PackageStyle STYLE = new PackageStyle("pallet", 12, 12, 23f, false);

    public PalletItem(Properties properties) {
        super(properties, STYLE, SLOTS);
    }

    @Override
    public boolean isFreight() {
        return true;
    }
}

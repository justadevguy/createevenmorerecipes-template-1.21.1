package com.more_recipes.even_more_recipes.indlog.freight;

import com.more_recipes.even_more_recipes.network.crate.CargoCrateItem;
import com.simibubi.create.content.logistics.box.PackageStyles.PackageStyle;

/**
 * An 81-slot freight package packed by the Container Packager: three Cargo Crates' worth. A {@link CargoCrateItem}, so
 * it rides the heavy lane (Reinforced Chain, Cargo and Freight ports), but freight: only Freight ports and the Freight
 * Postbox hold it.
 */
public class FreightContainerItem extends CargoCrateItem {

    public static final int SLOTS = 81;
    public static final PackageStyle STYLE = new PackageStyle("container", 12, 12, 23f, false);

    public FreightContainerItem(Properties properties) {
        super(properties, STYLE, SLOTS);
    }

    @Override
    public boolean isFreight() {
        return true;
    }
}

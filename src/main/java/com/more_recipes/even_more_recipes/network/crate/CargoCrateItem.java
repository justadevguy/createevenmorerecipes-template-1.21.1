package com.more_recipes.even_more_recipes.network.crate;

import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.box.PackageStyles;
import com.simibubi.create.content.logistics.box.PackageStyles.PackageStyle;

/**
 * A heavy package (see {@link CargoCrates}): the Cargo Crate has 27 slots; Industrial Logistics' Freight Container and
 * Pallet extend it with more slots and count as freight (only Freight ports take them). Being a {@link PackageItem},
 * every Create system that handles packages (addresses, unpacking, chain conveyors, package entities, Stock Ticker
 * orders) handles it too, and being a {@code CargoCrateItem} it rides the heavy lane ({@link CargoCrates#isCrate}).
 */
public class CargoCrateItem extends PackageItem {

    /** Create's 12x12 cardboard size, so the box and its chain rigging line up with Create's models. */
    public static final PackageStyle STYLE = new PackageStyle("cargo", 12, 12, 23f, false);

    private final int slots;

    public CargoCrateItem(Properties properties) {
        this(properties, STYLE, CargoCrates.SLOTS);
    }

    protected CargoCrateItem(Properties properties, PackageStyle style, int slots) {
        super(properties, style);
        this.slots = slots;
        // PackageItem's constructor put us in Create's pool of random boxes for ordinary packagers: take us out.
        PackageStyles.STANDARD_BOXES.remove(this);
    }

    /** How many stacks this package holds. */
    public int slots() {
        return slots;
    }

    /** Freight only travels through Freight ports (never Cargo ports, Package Tubes or Package Cannons). */
    public boolean isFreight() {
        return false;
    }

    @Override
    public String getDescriptionId() {
        return getOrCreateDescriptionId();
    }
}

package com.more_recipes.even_more_recipes.transport.belt;

import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.simibubi.create.content.kinetics.belt.item.BeltConnectorItem;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

/** A Belt Connector whose belts are of a metal tier: faster, and tinted. Its use is Create's own. */
public class TierBeltConnectorItem extends BeltConnectorItem {

    public final TransportTier tier;

    public TierBeltConnectorItem(Properties properties, TransportTier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BeltTierContext.set(tier);
        try {
            return super.useOn(context);
        } finally {
            BeltTierContext.set(null);
        }
    }
}

package com.more_recipes.even_more_recipes.postal.link;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Link Tag: the name a renamed Name Tag gave a Stock Link (also the Priority and Reserve Links), added to Create's
 * {@code PackagerLinkBlockEntity} by {@code PackagerLinkBlockEntityMixin}. Saved and synced with the link, shown in its
 * goggles, by the Link Lantern and by the Stock Link Compass.
 */
public interface LinkLabelHolder {

    /** Longest label kept (longer names are cut). */
    int MAX_LENGTH = 32;

    @Nullable String postal$label();

    void postal$setLabel(@Nullable String label);

    /** The label of a link block entity, or null (not a link, or no label). */
    static @Nullable String labelOf(@Nullable BlockEntity be) {
        return be instanceof LinkLabelHolder holder ? holder.postal$label() : null;
    }
}

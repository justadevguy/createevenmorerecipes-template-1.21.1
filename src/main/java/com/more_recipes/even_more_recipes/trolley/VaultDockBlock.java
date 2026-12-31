package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Vault Dock and the Compressed Vault Dock: a {@link LoadingStationBlock} that works against an Item Vault only, in bulk. */
public class VaultDockBlock extends LoadingStationBlock {

    private final boolean compressed;

    public VaultDockBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    public boolean compressed() {
        return compressed;
    }

    @Override
    public BlockEntityType<? extends LoadingStationBlockEntity> getBlockEntityType() {
        return Trolleys.VAULT_DOCK_BE.get();
    }
}

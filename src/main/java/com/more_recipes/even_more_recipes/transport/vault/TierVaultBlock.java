package com.more_recipes.even_more_recipes.transport.vault;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.simibubi.create.content.logistics.vault.ItemVaultBlock;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** A Create Item Vault in a metal tier (bigger multiblock, more slots per block). Same connectivity, own block entity type. */
public class TierVaultBlock extends ItemVaultBlock {

    public final TransportTier tier;
    private final Supplier<? extends BlockEntityType<? extends ItemVaultBlockEntity>> type;

    public TierVaultBlock(Properties properties, TransportTier tier, Supplier<? extends BlockEntityType<? extends ItemVaultBlockEntity>> type) {
        super(properties);
        this.tier = tier;
        this.type = type;
    }

    @Override
    public BlockEntityType<? extends ItemVaultBlockEntity> getBlockEntityType() {
        return type.get();
    }
}

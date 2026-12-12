package com.more_recipes.even_more_recipes.transport.vault;

import com.more_recipes.even_more_recipes.mixin.ItemVaultBlockEntityAccessor;
import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** A Create vault block entity with a tier: slots per block and the largest multiblock come from the {@link TransportTier}. */
public class TierVaultBlockEntity extends ItemVaultBlockEntity {

    public final TransportTier tier;

    public TierVaultBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, TransportTier tier) {
        super(type, pos, state);
        this.tier = tier;
        inventory = new ItemStackHandler(tier.vaultSlots) {
            @Override
            protected void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
                updateComparators();
                level.blockEntityChanged(worldPosition);
            }
        };
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<? extends TierVaultBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.exposed());
    }

    /** What other blocks see. Locked Vaults filter this. */
    protected IItemHandler exposed() {
        ((ItemVaultBlockEntityAccessor) this).createevenmorerecipes$initCapability();
        return itemCapability == null ? null : itemCapability.getCapability();
    }

    @Override
    public int getMaxLength(net.minecraft.core.Direction.Axis longAxis, int width) {
        if (longAxis == net.minecraft.core.Direction.Axis.Y)
            return getMaxWidth();
        return Math.min(width * 3, tier.vaultLength);
    }

    @Override
    public int getMaxWidth() {
        return tier.vaultWidth;
    }

    /** Items the whole multiblock holds of one kind / its capacity (for the fill Display Source and comparators). */
    public int totalSlots() {
        ItemVaultBlockEntity c = getControllerBE();
        return c == null ? 0 : c.getInventoryOfBlock().getSlots() * c.getWidth() * c.getWidth() * c.getHeight();
    }
}

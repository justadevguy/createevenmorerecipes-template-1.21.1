package com.more_recipes.even_more_recipes.transport.vault;

import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.more_recipes.even_more_recipes.util.InsertOnlyItemHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

public class LockedVaultBlockEntity extends TierVaultBlockEntity {

    public LockedVaultBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, TransportTier.STEEL);
    }

    /** The block asked about decides: a powered block of the vault gives nothing out. */
    @Override
    protected IItemHandler exposed() {
        IItemHandler inner = super.exposed();
        if (inner == null || !getBlockState().hasProperty(LockedVaultBlock.LOCKED) || !getBlockState().getValue(LockedVaultBlock.LOCKED))
            return inner;
        return new InsertOnlyItemHandler(inner);
    }
}

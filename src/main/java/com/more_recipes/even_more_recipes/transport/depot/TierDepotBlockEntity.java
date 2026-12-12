package com.more_recipes.even_more_recipes.transport.depot;

import com.more_recipes.even_more_recipes.mixin.DepotBehaviourAccessor;
import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.simibubi.create.content.logistics.depot.DepotBehaviour;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public class TierDepotBlockEntity extends DepotBlockEntity {

    public final TransportTier tier;

    public TierDepotBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, TransportTier tier) {
        super(type, pos, state);
        this.tier = tier;
        // the behaviours exist after super(): swap in the bigger buffer (the tier field is not set while they are built)
        DepotBehaviour depot = BlockEntityBehaviour.get(this, DepotBehaviour.TYPE);
        if (depot != null)
            ((DepotBehaviourAccessor) depot).createevenmorerecipes$setOutputBuffer(new ItemStackHandler(bufferSlots(tier)) {
                @Override
                protected void onContentsChanged(int slot) {
                    notifyUpdate();
                }
            });
    }

    /** Create's buffer holds 8 stacks; a metal depot holds 8 plus twice its tier number. */
    public static int bufferSlots(TransportTier tier) {
        return 8 + 2 * tier.depotStacks;
    }

    public static IItemHandler handler(TierDepotBlockEntity be) {
        DepotBehaviour depot = BlockEntityBehaviour.get(be, DepotBehaviour.TYPE);
        return depot == null ? null : depot.itemHandler;
    }
}

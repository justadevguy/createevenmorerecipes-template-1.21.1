package com.more_recipes.even_more_recipes.transport.funnel;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.logistics.funnel.BeltFunnelBlock;
import com.simibubi.create.content.logistics.funnel.FunnelBlock;
import com.simibubi.create.content.logistics.funnel.FunnelBlockEntity;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * The belt-mounted shape of a metal funnel. Create's {@link BeltFunnelBlock} wants its parent as a Registrate {@link BlockEntry}; a
 * detached entry around our own registry holder does the same job without registering anything with Create.
 */
public class TierBeltFunnelBlock extends BeltFunnelBlock {

    /** Create's own instance refuses other mods; this one is never attached to an event bus, so it registers nothing. */
    private static final CreateRegistrate OWNER = CreateRegistrate.create(CreateEvenMoreRecipes.MODID);

    private final Supplier<? extends BlockEntityType<? extends FunnelBlockEntity>> blockEntityType;

    public TierBeltFunnelBlock(Properties properties, DeferredHolder<Block, ? extends FunnelBlock> parent,
                               Supplier<? extends BlockEntityType<? extends FunnelBlockEntity>> blockEntityType) {
        super(entry(parent), properties);
        this.blockEntityType = blockEntityType;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockEntry<? extends FunnelBlock> entry(DeferredHolder<Block, ? extends FunnelBlock> parent) {
        return new BlockEntry(OWNER, parent);
    }

    @Override
    public BlockEntityType<? extends FunnelBlockEntity> getBlockEntityType() {
        return blockEntityType.get();
    }
}

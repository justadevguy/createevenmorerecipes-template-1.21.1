package com.more_recipes.even_more_recipes.multiblocks;

import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * The item of a hatch that orders from a network: click a Stock Link to tune it, then place it. Create's own item casts
 * its block to {@code IBE} while tuning, which a hatch block is not, so the tuning is done here.
 */
public class SupplyHatchItem extends LogisticallyLinkedBlockItem {

    private final HatchRole role;

    public SupplyHatchItem(Block block, Properties properties, HatchRole role) {
        super(block, properties);
        this.role = role;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        LogisticallyLinkedBehaviour link =
            BlockEntityBehaviour.get(level, context.getClickedPos(), LogisticallyLinkedBehaviour.TYPE);
        if (player == null || player.isShiftKeyDown() || link == null)
            return super.useOn(context);
        if (level.isClientSide || !link.mayInteractMessage(player))
            return InteractionResult.SUCCESS;
        CompoundTag tag = context.getItemInHand()
            .getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();
        tag.putUUID("Freq", link.freqId);
        BlockEntity.addEntityType(tag, GrandMultiblocks.HATCH_BE.get(role).get());
        context.getItemInHand().set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
        player.displayClientMessage(CreateLang.translateDirect("logistically_linked.tuned"), true);
        return InteractionResult.SUCCESS;
    }
}

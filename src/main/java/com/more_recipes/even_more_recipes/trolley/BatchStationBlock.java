package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The Batch Station: a fixed Load station; an empty-hand click steps the batch size, a filter on top picks the item. */
public class BatchStationBlock extends WorkshopBlock {

    public BatchStationBlock(Properties properties) {
        super(properties, StationMode.LOAD, false, () -> Trolleys.BATCH_BE.get());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !(level.getBlockEntity(pos) instanceof BatchStationBlockEntity station))
            return InteractionResult.PASS;
        if (!level.isClientSide)
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.batch.size", station.stepSize()), true);
        return InteractionResult.SUCCESS;
    }
}

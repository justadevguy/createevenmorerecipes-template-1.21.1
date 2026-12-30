package com.more_recipes.even_more_recipes.dread;

import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Shows the nearest Gauntlet's round and the nearest player's pacts and best score: use it, or read it with a Display Link. */
public class DreadMonitorBlock extends Block implements IBE<DreadMonitorBlockEntity> {
    public DreadMonitorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, monitor -> monitor.lines().forEach(line -> player.displayClientMessage(line, false)));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<DreadMonitorBlockEntity> getBlockEntityClass() {
        return DreadMonitorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DreadMonitorBlockEntity> getBlockEntityType() {
        return DreadSpire.MONITOR.type();
    }
}

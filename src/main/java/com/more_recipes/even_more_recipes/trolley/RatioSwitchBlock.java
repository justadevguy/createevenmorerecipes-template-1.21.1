package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Ratio Switch: every Nth trolley leaves through the marked exit (a wrench click on a face marks it), the others
 * through the other connections. An empty hand click steps N through 2, 3, 4, 5, 8 and 10.
 */
public class RatioSwitchBlock extends ExitSwitchBlock<RatioSwitchBlockEntity> {

    public RatioSwitchBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, ratio -> {
                int next = ratio.cycleRatio();
                player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.ratio.set", next), true);
            });
        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<RatioSwitchBlockEntity> getBlockEntityClass() {
        return RatioSwitchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RatioSwitchBlockEntity> getBlockEntityType() {
        return Trolleys.RATIO_BE.get();
    }
}

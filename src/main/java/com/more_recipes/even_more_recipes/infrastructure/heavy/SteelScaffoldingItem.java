package com.more_recipes.even_more_recipes.infrastructure.heavy;

import org.jetbrains.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** A copy of vanilla's {@code ScaffoldingBlockItem}: placing on a scaffold extends the stack of scaffolds, up to the Steel reach (12). */
public class SteelScaffoldingItem extends BlockItem {

    public SteelScaffoldingItem(SteelScaffoldingBlock block, Properties properties) {
        super(block, properties);
    }

    @Nullable
    @Override
    public BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
        BlockPos clicked = context.getClickedPos();
        Level level = context.getLevel();
        BlockState state = level.getBlockState(clicked);
        SteelScaffoldingBlock block = (SteelScaffoldingBlock) getBlock();
        if (!state.is(block))
            return block.getDistance(level, clicked) == SteelScaffoldingBlock.UNSTABLE ? null : context;
        Direction direction;
        if (context.isSecondaryUseActive())
            direction = context.isInside() ? context.getClickedFace().getOpposite() : context.getClickedFace();
        else
            direction = context.getClickedFace() == Direction.UP ? context.getHorizontalDirection() : Direction.UP;
        int steps = 0;
        BlockPos.MutableBlockPos cursor = clicked.mutable().move(direction);
        while (steps < SteelScaffoldingBlock.UNSTABLE) {
            if (!level.isClientSide && !level.isInWorldBounds(cursor)) {
                Player player = context.getPlayer();
                int maxHeight = level.getMaxBuildHeight();
                if (player instanceof ServerPlayer serverPlayer && cursor.getY() >= maxHeight)
                    serverPlayer.sendSystemMessage(
                        Component.translatable("build.tooHigh", maxHeight - 1).withStyle(ChatFormatting.RED), true);
                break;
            }
            state = level.getBlockState(cursor);
            if (!state.is(block)) {
                if (state.canBeReplaced(context))
                    return BlockPlaceContext.at(context, cursor, direction);
                break;
            }
            cursor.move(direction);
            if (direction.getAxis().isHorizontal())
                steps++;
        }
        return null;
    }

    @Override
    protected boolean mustSurvive() {
        return false;
    }
}

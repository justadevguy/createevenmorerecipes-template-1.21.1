package com.more_recipes.even_more_recipes.travel.station;

import com.more_recipes.even_more_recipes.travel.Journeys;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A table showing the lines around it: it reads the nearest Boarding Station within {@link Journeys#TRANSFER_RANGE}
 * blocks and draws every station reachable from it. Looks things up only on a click.
 */
public class RouteMapTableBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 14, 16);

    public RouteMapTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server) {
            BlockPos station = null;
            for (BlockPos near : Journeys.nearby(level, pos))
                if (station == null || near.distSqr(pos) < station.distSqr(pos))
                    station = near;
            if (station == null)
                server.displayClientMessage(Component.translatable(Stations.TEXT + "no_station", Journeys.TRANSFER_RANGE)
                    .withStyle(ChatFormatting.GOLD), true);
            else
                RouteMapPackets.open(server, pos, station);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}

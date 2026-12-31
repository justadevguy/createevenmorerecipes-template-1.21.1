package com.more_recipes.even_more_recipes.travel;

import com.more_recipes.even_more_recipes.trolley.OverheadRailBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * A seat the player hangs under an Overhead Rail. Click a rail to ride it the way you look; click a Boarding Station to
 * pick a destination (the block handles that); sneak-click a station to stock it with the seat.
 */
public class RiderSeatItem extends Item {

    private final SeatTier tier;

    public RiderSeatItem(Properties properties, SeatTier tier) {
        super(properties);
        this.tier = tier;
    }

    public SeatTier tier() {
        return tier;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null)
            return InteractionResult.PASS;
        boolean station = level.getBlockEntity(pos) instanceof BoardingStationBlockEntity;
        boolean rail = level.getBlockState(pos).getBlock() instanceof OverheadRailBlock;
        if (!station && !rail)
            return InteractionResult.PASS;
        if (!(player instanceof ServerPlayer server))
            return InteractionResult.SUCCESS;
        if (station) {
            BoardingStationBlockEntity be = (BoardingStationBlockEntity) level.getBlockEntity(pos);
            if (player.isShiftKeyDown())
                be.store(context.getItemInHand(), server);
            else
                RiderPackets.openPicker(server, be);
        } else {
            Rides.freeRide(server, pos, context.getHand());
        }
        return InteractionResult.CONSUME;
    }
}

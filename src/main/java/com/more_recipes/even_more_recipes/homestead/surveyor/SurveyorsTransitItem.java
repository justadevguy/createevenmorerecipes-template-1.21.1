package com.more_recipes.even_more_recipes.homestead.surveyor;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Measures exact Euclidean distance, horizontal span, and ΔY elevation between two points (SableCompat-aware).
 */
public class SurveyorsTransitItem extends Item {

    private static final String KEY = "homestead_surveyor_anchor";

    public SurveyorsTransitItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockPos pos = context.getClickedPos();
        var data = player.getPersistentData();
        if (!data.contains(KEY)) {
            data.putLong(KEY, pos.asLong());
            player.displayClientMessage(Component.translatable(
                "createevenmorerecipes.homestead.transit.marked", pos.getX(), pos.getY(), pos.getZ()), true);
            return InteractionResult.SUCCESS;
        }

        BlockPos first = BlockPos.of(data.getLong(KEY));
        data.remove(KEY);
        double dist = Math.sqrt(SableCompat.distanceSqr(level, first, pos));
        int dy = pos.getY() - first.getY();
        player.displayClientMessage(Component.translatable(
            "createevenmorerecipes.homestead.transit.measure",
            String.format("%.1f", dist), dy), true);
        return InteractionResult.SUCCESS;
    }
}

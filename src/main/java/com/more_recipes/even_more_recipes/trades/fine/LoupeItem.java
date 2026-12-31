package com.more_recipes.even_more_recipes.trades.fine;

import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** The Loupe (Lens Grinder): right-click a block for its hardness and blast resistance in the action bar. */
public class LoupeItem extends Item {

    public static final int COOLDOWN = 10;

    public LoupeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (!level.isClientSide && player != null) {
            BlockPos pos = context.getClickedPos();
            BlockState state = level.getBlockState(pos);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trades.loupe", state.getBlock().getName(),
                String.format(Locale.ROOT, "%.1f", state.getDestroySpeed(level, pos)),
                String.format(Locale.ROOT, "%.1f", state.getBlock().getExplosionResistance())), true);
            player.getCooldowns().addCooldown(this, COOLDOWN);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}

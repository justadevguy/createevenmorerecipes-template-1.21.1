package com.more_recipes.even_more_recipes.siege;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A war horn: blown in a village it calls that line's siege down on it, and is spent. */
public class SiegeHornItem extends Item {
    private final SiegeSpec spec;

    public SiegeHornItem(SiegeSpec spec, Properties properties) {
        super(properties);
        this.spec = spec;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer server) {
            player.getCooldowns().addCooldown(this, 60);
            if (!Sieges.start(server, spec))
                return InteractionResultHolder.fail(stack);
            stack.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}

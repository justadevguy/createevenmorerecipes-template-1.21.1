package com.more_recipes.even_more_recipes.dread;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Right-click a Dread mob to take one of its modifiers away. */
public class DreadWardItem extends Item {

    public DreadWardItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Mob mob))
            return InteractionResult.PASS;
        // Modifiers live in persistent data, which clients do not have: the server decides
        if (player.level().isClientSide)
            return InteractionResult.CONSUME;
        if (!DreadMobs.ward(mob))
            return InteractionResult.PASS;
        stack.consume(1, player);
        player.level().playSound(null, mob.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 1.6F);
        return InteractionResult.SUCCESS;
    }
}

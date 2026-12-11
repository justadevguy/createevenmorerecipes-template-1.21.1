package com.more_recipes.even_more_recipes.homestead.lighting;

import java.util.List;

import com.more_recipes.even_more_recipes.homestead.HomesteadAdvancements;

import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Fires a colored signal flare rocket from the player's inventory/offhand into the sky.
 */
public class FlareTubeItem extends Item {

    public FlareTubeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack tube = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(tube);
        }

        int color = findFlareColor(player);
        if (color == 0) {
            return InteractionResultHolder.pass(tube);
        }

        if (!level.isClientSide) {
            ItemStack rocketStack = new ItemStack(Items.FIREWORK_ROCKET);
            FireworkExplosion explosion = new FireworkExplosion(
                FireworkExplosion.Shape.LARGE_BALL,
                IntList.of(color),
                IntList.of(0xFFFFFF),
                true, true);
            rocketStack.set(DataComponents.FIREWORKS, new Fireworks(2, List.of(explosion)));

            Vec3 eye = player.getEyePosition();
            Vec3 look = player.getLookAngle();
            FireworkRocketEntity rocket = new FireworkRocketEntity(level, eye.x + look.x, eye.y + look.y, eye.z + look.z, rocketStack);
            rocket.setDeltaMovement(look.x * 0.6, Math.max(0.75, look.y * 0.8 + 0.5), look.z * 0.6);
            level.addFreshEntity(rocket);
            level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.0f, 0.9f);

            if (!player.isCreative()) {
                tube.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
            if (player instanceof ServerPlayer sp) {
                HomesteadAdvancements.FLARE_FIRED.get().trigger(sp);
            }
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(tube, level.isClientSide);
    }

    private static int findFlareColor(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            int color = 0;
            if (s.is(HomesteadLighting.SIGNAL_FLARE_RED.get())) color = 0xFF2B2B;
            else if (s.is(HomesteadLighting.SIGNAL_FLARE_AMBER.get())) color = 0xFFAA1D;
            else if (s.is(HomesteadLighting.SIGNAL_FLARE_GREEN.get())) color = 0x2EE65B;
            if (color != 0) {
                if (!player.isCreative()) s.shrink(1);
                return color;
            }
        }
        return player.isCreative() ? 0xFFAA1D : 0;
    }
}

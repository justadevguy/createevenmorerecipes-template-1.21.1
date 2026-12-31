package com.more_recipes.even_more_recipes.pyro.safety;

import com.more_recipes.even_more_recipes.fluids2.propellant.Propellants;
import com.more_recipes.even_more_recipes.fluids2.propellant.ThrownFlask;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The Flare Gun: fires a Flare Cartridge (off hand first, then the inventory; free in creative) as the same projectile a thrown
 * cartridge is, only {@link #VELOCITY} instead of 0.8 and with little spread, so it lands far off and leaves a Signal Flare there
 * (Glowing on mobs nearby). {@link #DURABILITY} shots, {@link #COOLDOWN} tick cooldown.
 */
public class FlareGunItem extends Item {

    public static final int DURABILITY = 128;
    public static final int COOLDOWN = 20;
    public static final float VELOCITY = 3.0f;

    public FlareGunItem(Properties properties) {
        super(properties.durability(DURABILITY));
    }

    private static ItemStack ammo(Player player) {
        ItemStack off = player.getOffhandItem();
        if (off.is(Propellants.FLARE_CARTRIDGE.get()))
            return off;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(Propellants.FLARE_CARTRIDGE.get()))
                return s;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand);
        boolean creative = player.getAbilities().instabuild;
        ItemStack ammo = ammo(player);
        if (ammo.isEmpty() && !creative) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.translatable("createevenmorerecipes.pyro.flare_gun_empty"), true);
            return InteractionResultHolder.fail(gun);
        }
        if (!level.isClientSide) {
            ThrownFlask shot = new ThrownFlask(level, player);
            shot.setItem(new ItemStack(Propellants.FLARE_CARTRIDGE.get()));
            shot.shootFromRotation(player, player.getXRot(), player.getYRot(), 0f, VELOCITY, 0.25f);
            level.addFreshEntity(shot);
            if (!creative) {
                ammo.shrink(1);
                gun.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
            player.getCooldowns().addCooldown(this, COOLDOWN);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1f, 0.8f);
        return InteractionResultHolder.sidedSuccess(gun, level.isClientSide);
    }
}

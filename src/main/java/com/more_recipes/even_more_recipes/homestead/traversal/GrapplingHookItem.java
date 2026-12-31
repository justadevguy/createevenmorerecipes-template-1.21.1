package com.more_recipes.even_more_recipes.homestead.traversal;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Pulls the player toward a targeted block (SableCompat-aware). Higher tiers reach further, pull harder and recover
 * sooner.
 */
public class GrapplingHookItem extends Item {

    public enum Tier {
        IRON(20, 1.15, 30),
        STEEL(32, 1.6, 25),
        TITANIUM(48, 2.1, 20);

        final double range;
        final double pull;
        final int cooldown;

        Tier(double range, double pull, int cooldown) {
            this.range = range;
            this.pull = pull;
            this.cooldown = cooldown;
        }
    }

    private final Tier tier;

    public GrapplingHookItem(Properties properties) {
        this(properties, Tier.IRON);
    }

    public GrapplingHookItem(Properties properties, Tier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(stack);
        }
        HitResult hit = player.pick(tier.range, 0.0f, false);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        BlockHitResult bhr = (BlockHitResult) hit;
        Vec3 target = Vec3.atCenterOf(bhr.getBlockPos());
        double distSq = SableCompat.distanceSqr(level, player.position(), target);
        if (distSq > (tier.range + 2) * (tier.range + 2)) {
            return InteractionResultHolder.pass(stack);
        }

        Vec3 delta = target.subtract(player.position()).normalize().scale(tier.pull);
        player.setDeltaMovement(delta.x, Math.max(0.45, delta.y + 0.25), delta.z);
        player.hurtMarked = true;
        player.fallDistance = 0;

        if (!level.isClientSide) {
            level.playSound(null, player.blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 0.8f, 1.2f);
            if (!player.isCreative()) {
                stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
            player.getCooldowns().addCooldown(this, tier.cooldown);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}

package com.more_recipes.even_more_recipes.steelworks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Industrial flamethrower that projects a short-range jet of flame.
 */
public class FlamethrowerItem extends Item {
    public FlamethrowerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            Vec3 look = player.getLookAngle();
            Vec3 origin = player.getEyePosition();
            for (int i = 1; i <= 5; i++) {
                Vec3 p = origin.add(look.scale(i * 1.1));
                serverLevel.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 4, 0.15, 0.15, 0.15, 0.02);
                AABB box = new AABB(p, p).inflate(0.9);
                for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, box)) {
                    if (target != player) {
                        target.igniteForSeconds(4);
                        target.hurt(serverLevel.damageSources().inFire(), 4.0f);
                    }
                }
            }
            level.playSound(null, BlockPos.containing(origin), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.8f, 0.9f);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            player.getCooldowns().addCooldown(this, 8);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}

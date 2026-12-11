package com.more_recipes.even_more_recipes.traps.tools;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.traps.TrapTier;
import com.more_recipes.even_more_recipes.traps.blocks.DisarmableTrap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Handheld scanner that detects armed mines and traps within range, pinging and marking them with particles.
 */
public class MineDetectorItem extends Item {

    public final TrapTier tier;
    public final int radius;

    public MineDetectorItem(TrapTier tier, int radius, Properties properties) {
        super(properties);
        this.tier = tier;
        this.radius = radius;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel server) {
            BlockPos center = player.blockPosition();
            int found = 0;
            double closestSq = Double.MAX_VALUE;
            Vec3 playerPos = player.position();
            int rSq = radius * radius;

            for (BlockPos pos : BlockPos.betweenClosed(
                    center.offset(-radius, -3, -radius),
                    center.offset(radius, 3, radius))) {
                BlockState state = level.getBlockState(pos);
                if (state.getBlock() instanceof DisarmableTrap disarmable && disarmable.isArmed(state)) {
                    double dSq = SableCompat.distanceSqr(level, playerPos, Vec3.atCenterOf(pos));
                    if (dSq <= rSq) {
                        found++;
                        if (dSq < closestSq) {
                            closestSq = dSq;
                        }
                        server.sendParticles(ParticleTypes.GLOW, pos.getX() + 0.5, pos.getY() + 0.6,
                                pos.getZ() + 0.5, 6, 0.15, 0.25, 0.15, 0.01);
                    }
                }
            }

            if (found > 0) {
                float pitch = (float) Math.max(0.7, Math.min(1.8, 1.8 - Math.sqrt(closestSq) / radius));
                level.playSound(null, center, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.8f, pitch);
                player.displayClientMessage(
                        Component.translatable("createevenmorerecipes.traps.detector.found", found), true);
            } else {
                level.playSound(null, center, SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 0.4f, 0.8f);
                player.displayClientMessage(
                        Component.translatable("createevenmorerecipes.traps.detector.clear"), true);
            }
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}

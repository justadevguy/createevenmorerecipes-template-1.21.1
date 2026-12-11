package com.more_recipes.even_more_recipes.homestead.prospecting;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.homestead.HomesteadAdvancements;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

/**
 * Right-click rock to ping for nearby ore blocks within a bounded 6-block radius (40-tick cooldown, zero per-tick scans).
 */
public class ProspectorPickItem extends Item {

    private static final int RADIUS = 6;

    public ProspectorPickItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResult.PASS;

        if (!level.isClientSide) {
            BlockPos origin = context.getClickedPos();
            BlockPos nearest = null;
            double bestDistSq = Double.MAX_VALUE;
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

            for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                for (int dy = -RADIUS; dy <= RADIUS; dy++) {
                    for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                        cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                        BlockState state = level.getBlockState(cursor);
                        if (state.is(Tags.Blocks.ORES)) {
                            double d2 = SableCompat.distanceSqr(level, origin, cursor);
                            if (d2 < bestDistSq) {
                                bestDistSq = d2;
                                nearest = cursor.immutable();
                            }
                        }
                    }
                }
            }

            if (nearest != null) {
                int dist = (int) Math.round(Math.sqrt(bestDistSq));
                player.displayClientMessage(Component.translatable(
                    "createevenmorerecipes.homestead.prospector.found",
                    level.getBlockState(nearest).getBlock().getName(), dist), true);
                level.playSound(null, origin, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 1.15f);
                if (level instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.END_ROD,
                        origin.getX() + 0.5, origin.getY() + 0.8, origin.getZ() + 0.5,
                        8, 0.25, 0.25, 0.25, 0.02);
                }
                if (player instanceof ServerPlayer sp) {
                    HomesteadAdvancements.PROSPECTOR_PING.get().trigger(sp);
                }
            } else {
                player.displayClientMessage(Component.translatable("createevenmorerecipes.homestead.prospector.none"), true);
                level.playSound(null, origin, SoundEvents.STONE_HIT, SoundSource.PLAYERS, 0.6f, 0.8f);
            }

            if (!player.isCreative()) {
                context.getItemInHand().hurtAndBreak(1, player,
                    context.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                        ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
            player.getCooldowns().addCooldown(this, 40);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}

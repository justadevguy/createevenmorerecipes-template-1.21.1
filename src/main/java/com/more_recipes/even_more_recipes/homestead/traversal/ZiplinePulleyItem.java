package com.more_recipes.even_more_recipes.homestead.traversal;

import com.more_recipes.even_more_recipes.homestead.HomesteadAdvancements;
import com.more_recipes.even_more_recipes.travel.zip.Ziplines;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

/**
 * Right-click a Cable Anchor to ride its cable, or a Rope or Rope Bridge to launch across on a hand zipline.
 */
public class ZiplinePulleyItem extends Item {

    private static final ResourceLocation ROPE_BLOCK_ID = ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "rope");

    public ZiplinePulleyItem(Properties properties) {
        super(properties);
    }

    /** Whether this pulley climbs cables by itself. */
    protected boolean powered() {
        return false;
    }

    protected void wear(Player player, ItemStack stack) {
        stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        BlockPos pos = context.getClickedPos();
        Block ropeBlock = BuiltInRegistries.BLOCK.get(ROPE_BLOCK_ID);
        var state = level.getBlockState(pos);
        if (state.getBlock() instanceof com.more_recipes.even_more_recipes.travel.zip.CableAnchorBlock) {
            if (!level.isClientSide && Ziplines.ride(level, pos, player, context.getItemInHand(), powered())) {
                level.playSound(null, pos, SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 0.9f, 1.3f);
                if (!player.isCreative())
                    wear(player, context.getItemInHand());
                if (player instanceof ServerPlayer sp)
                    HomesteadAdvancements.ZIPLINE_RIDE.get().trigger(sp);
                player.getCooldowns().addCooldown(this, 20);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!state.is(ropeBlock) && !state.is(HomesteadTraversal.ROPE_BRIDGE.get())) {
            return InteractionResult.PASS;
        }
        Vec3 look = player.getLookAngle().normalize().scale(1.35);
        player.setDeltaMovement(look.x, Math.max(0.15, look.y * 0.6), look.z);
        player.hurtMarked = true;
        if (!level.isClientSide) {
            level.playSound(null, pos, SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 0.9f, 1.3f);
            if (!player.isCreative()) {
                wear(player, context.getItemInHand());
            }
            if (player instanceof ServerPlayer sp) {
                HomesteadAdvancements.ZIPLINE_RIDE.get().trigger(sp);
            }
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}

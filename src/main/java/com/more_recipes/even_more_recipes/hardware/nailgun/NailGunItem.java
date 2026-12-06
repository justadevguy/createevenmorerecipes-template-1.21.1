package com.more_recipes.even_more_recipes.hardware.nailgun;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** A Nail Gun, Rivet Gun or Bolt Driver. */
public class NailGunItem extends Item {

    public final NailGuns.GunType type;

    public NailGunItem(Properties properties, NailGuns.GunType type) {
        super(properties);
        this.type = type;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player player = ctx.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (!ctx.getLevel().isClientSide) {
            NailGuns.fire(type, player, ctx.getItemInHand(), ctx.getClickedPos(), ctx.getClickedFace());
        }
        return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide);
    }

    /** Bolt Driver: reaches past the normal range, so a click on air (or a far block) lands here. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (type.reach <= 0) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide && player instanceof ServerPlayer) {
            BlockHitResult hit = reachTarget(player, type.reach);
            if (hit != null) {
                NailGuns.fire(type, player, stack, hit.getBlockPos(), hit.getDirection());
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** The block the player looks at within {@code reach}, validated against the player's global position. */
    public static BlockHitResult reachTarget(Player player, int reach) {
        HitResult hr = player.pick(reach, 1.0F, false);
        if (!(hr instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return null;
        }
        // The hit may sit in a Sable sub-level's plot: compare through SableCompat, with a little slack.
        double max = reach + 1.5;
        if (SableCompat.distanceSqr(player.level(), player.getEyePosition(), hit.getLocation()) > max * max) {
            return null;
        }
        return hit;
    }
}

package com.more_recipes.even_more_recipes.ruins;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Hold use to fire a hook at a block within 32 and reel yourself to it. */
public class GrapnelItem extends Item {
    private static final int RANGE = 32;
    private static final String ANCHOR = "cemr_grapnel";

    public GrapnelItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 60;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Vec3 eye = player.getEyePosition();
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(RANGE)),
            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK)
            return InteractionResultHolder.fail(stack);
        CompoundTag anchor = new CompoundTag();
        anchor.putLong("pos", hit.getBlockPos().asLong());
        anchor.putDouble("x", hit.getLocation().x);
        anchor.putDouble("y", hit.getLocation().y);
        anchor.putDouble("z", hit.getLocation().z);
        player.getPersistentData().put(ANCHOR, anchor);
        player.startUsingItem(hand);
        if (!level.isClientSide)
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        level.playSound(player, player.blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 1.0F, 0.8F);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int left) {
        CompoundTag anchor = user.getPersistentData().getCompound(ANCHOR);
        if (anchor.isEmpty())
            return;
        Vec3 hook = SableCompat.toGlobal(level, BlockPos.of(anchor.getLong("pos")),
            new Vec3(anchor.getDouble("x"), anchor.getDouble("y"), anchor.getDouble("z")));
        Vec3 pull = hook.subtract(user.position().add(0, user.getBbHeight() / 2, 0));
        user.fallDistance = 0;
        if (pull.length() > 1.5) // the owner's client moves the player; the server only forgives the fall
            user.setDeltaMovement(pull.normalize().scale(Math.min(1.0, pull.length() * 0.25 + 0.3)));
        if (level instanceof ServerLevel server && left % 2 == 0)
            for (double along = 1; along < pull.length(); along += 1.0) {
                Vec3 at = user.position().add(0, 1, 0).add(pull.normalize().scale(along));
                server.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 1, 0, 0, 0, 0);
            }
    }
}

package com.more_recipes.even_more_recipes.gasworks.acetylene;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;

/**
 * The Cutting Torch: right-click a metal block (metal, copper, anvil or chain sound, up to {@link #MAX_HARDNESS}) to cut
 * it loose at once; it drops only its normal loot. Hitting a mob sets it alight.
 */
public class CuttingTorchItem extends AcetyleneToolItem {

    public static final int CUT_COST = 25;
    public static final int HIT_COST = 10;
    public static final float MAX_HARDNESS = 10f;
    private static final int COOLDOWN = 10;

    public CuttingTorchItem(Properties properties) {
        super(properties);
    }

    private static boolean cuttable(Level level, BlockPos pos, BlockState state, Player player) {
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0 || hardness > MAX_HARDNESS)
            return false;
        SoundType sound = state.getSoundType(level, pos, player);
        return sound == SoundType.METAL || sound == SoundType.NETHERITE_BLOCK || sound == SoundType.ANVIL
            || sound == SoundType.CHAIN || sound == SoundType.COPPER || sound == SoundType.COPPER_BULB
            || sound == SoundType.COPPER_GRATE;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        BlockState state = level.getBlockState(pos);
        // A tank of Acetylene is refilled from, never cut.
        InteractionResult filled = refill(level, pos, context.getClickedFace(), stack);
        if (filled != InteractionResult.PASS)
            return filled;
        if (player == null || !cuttable(level, pos, state, player) || !player.mayUseItemAt(pos, context.getClickedFace(), stack)
            || !level.mayInteract(player, pos))
            return InteractionResult.PASS;
        boolean creative = player.getAbilities().instabuild;
        if (!creative && contents(stack).getAmount() < CUT_COST)
            return InteractionResult.PASS;
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer serverPlayer))
            return InteractionResult.SUCCESS;
        if (CommonHooks.fireBlockBreak(level, serverPlayer.gameMode.getGameModeForPlayer(), serverPlayer, pos, state).isCanceled())
            return InteractionResult.FAIL;
        spend(stack, creative, CUT_COST);
        server.sendParticles(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0);
        server.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.6f, 1.6f);
        server.destroyBlock(pos, !creative, player);
        player.getCooldowns().addCooldown(this, COOLDOWN);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean creative = attacker instanceof Player p && p.getAbilities().instabuild;
        if (!target.fireImmune() && spend(stack, creative, HIT_COST))
            target.setRemainingFireTicks(80);
        return super.hurtEnemy(stack, target, attacker);
    }
}

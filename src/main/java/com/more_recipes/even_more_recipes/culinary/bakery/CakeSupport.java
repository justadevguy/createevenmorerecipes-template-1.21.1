package com.more_recipes.even_more_recipes.culinary.bakery;

import org.joml.Vector3f;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/** Rules every placed cake shares (Bakery chat 3): what it may stand on, the Cake Dome guard and the birthday confetti. */
public final class CakeSupport {

    private static final Vector3f[] CONFETTI = {new Vector3f(0.98f, 0.45f, 0.65f), new Vector3f(0.4f, 0.75f, 0.98f),
        new Vector3f(0.98f, 0.85f, 0.3f), new Vector3f(0.5f, 0.88f, 0.55f)};

    private CakeSupport() {}

    /** A cake stands on any solid top or on a Cake Stand (whose plate is not a full block). */
    public static boolean canSit(LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return below.isSolid() || below.getBlock() instanceof CakeStandBlock;
    }

    /** True (with a hint on the action bar) when a Cake Dome covers the cake at {@code pos}: it cannot be eaten or cut. */
    public static boolean blockedByDome(Level level, BlockPos pos, Player player) {
        BlockState below = level.getBlockState(pos.below());
        if (!(below.getBlock() instanceof CakeStandBlock) || !below.getValue(CakeStandBlock.DOMED))
            return false;
        if (!level.isClientSide)
            player.displayClientMessage(Component.translatable("createevenmorerecipes.cake_stand.domed"), true);
        return true;
    }

    /** A burst of coloured dust and a twinkle above the cake at {@code pos}. */
    public static void confetti(ServerLevel level, BlockPos pos) {
        for (Vector3f colour : CONFETTI)
            level.sendParticles(new DustParticleOptions(colour, 1.2f), pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 8, 0.3, 0.3, 0.3, 0.1);
        level.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.BLOCKS, 0.8f, 1.1f);
    }
}

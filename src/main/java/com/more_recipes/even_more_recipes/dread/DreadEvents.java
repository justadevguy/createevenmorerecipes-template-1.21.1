package com.more_recipes.even_more_recipes.dread;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** What happens halfway through a Dread wave: darkness, spikes from the floor, or a ring of dread closing in. */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class DreadEvents {
    private static final double RANGE = 18;
    private static final int RING_TICKS = 240;

    private record Ring(ServerLevel level, Vec3 centre, long start) {
    }

    private static final List<Ring> RINGS = new ArrayList<>();

    private DreadEvents() {
    }

    static void start(ServerLevel level, BlockPos spawner, int which) {
        Vec3 centre = Vec3.atCenterOf(spawner);
        List<ServerPlayer> near = level.players().stream().filter(player -> !player.isSpectator() && !player.isCreative()
            && SableCompat.distanceSqr(level, player.position(), centre) <= RANGE * RANGE).toList();
        if (near.isEmpty())
            return;
        String name = switch (Math.floorMod(which, 3)) {
            case 0 -> "darkness";
            case 1 -> "spikes";
            default -> "walls";
        };
        for (ServerPlayer player : near)
            player.displayClientMessage(Component.translatable("createevenmorerecipes.dread.event." + name), true);
        level.playSound(null, spawner, SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 2.0F, 0.7F);
        switch (name) {
            case "darkness" -> near.forEach(player -> player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200)));
            case "spikes" -> near.forEach(player -> spikes(level, player));
            default -> RINGS.add(new Ring(level, centre, level.getGameTime()));
        }
    }

    /** Evoker fangs around and under a player: each gives its own short warning. */
    private static void spikes(ServerLevel level, ServerPlayer player) {
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.PI / 6;
            double reach = i % 2 == 0 ? 1.2 : 2.6;
            level.addFreshEntity(new EvokerFangs(level, player.getX() + Math.cos(angle) * reach, player.getY(),
                player.getZ() + Math.sin(angle) * reach, (float) angle, 10 + i * 3, null));
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (RINGS.isEmpty() || !(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 5 != 0)
            return;
        RINGS.removeIf(ring -> ring.level() == level && tick(ring));
    }

    private static boolean tick(Ring ring) {
        ServerLevel level = ring.level();
        long age = level.getGameTime() - ring.start();
        double radius = 12 - 8 * Math.min(1.0, age / (double) RING_TICKS);
        for (int i = 0; i < 32; i++) {
            double angle = i * Math.PI / 16;
            level.sendParticles(ParticleTypes.WITCH, ring.centre().x + Math.cos(angle) * radius, ring.centre().y,
                ring.centre().z + Math.sin(angle) * radius, 2, 0, 0.5, 0, 0);
        }
        if (age % 20 == 0)
            for (ServerPlayer player : level.players()) {
                double d = SableCompat.distanceSqr(level, player.position(), ring.centre());
                if (!player.isCreative() && !player.isSpectator() && d > radius * radius && d <= RANGE * RANGE)
                    player.hurt(level.damageSources().magic(), 2.0F);
            }
        return age >= RING_TICKS;
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        RINGS.clear();
    }
}

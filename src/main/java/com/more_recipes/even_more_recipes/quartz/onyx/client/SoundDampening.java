package com.more_recipes.even_more_recipes.quartz.onyx.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.quartz.onyx.Onyx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

/** The Sound Dampener: block sounds starting within {@link #RADIUS} blocks of a loaded one play at {@link #FACTOR} volume. */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID, value = Dist.CLIENT)
public final class SoundDampening {

    public static final double RADIUS = 8;
    public static final float FACTOR = 0.1f;

    private SoundDampening() {}

    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        SoundInstance sound = event.getSound();
        if (sound == null || sound.getSource() != SoundSource.BLOCKS || sound.isRelative()
            || sound.getAttenuation() == SoundInstance.Attenuation.NONE || sound instanceof Dampened)
            return;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || Onyx.DAMPENERS.isEmpty(level))
            return;
        if (Onyx.DAMPENERS.anyWithin(level, new Vec3(sound.getX(), sound.getY(), sound.getZ()), RADIUS))
            event.setSound(sound instanceof TickableSoundInstance tickable ? new DampenedTickable(tickable) : new Dampened(sound));
    }

    /** A sound with its volume scaled; everything else is the original's. */
    private static class Dampened implements SoundInstance {
        protected final SoundInstance inner;

        Dampened(SoundInstance inner) {
            this.inner = inner;
        }

        @Override
        public ResourceLocation getLocation() {
            return inner.getLocation();
        }

        @Override
        public WeighedSoundEvents resolve(SoundManager manager) {
            return inner.resolve(manager);
        }

        @Override
        public Sound getSound() {
            return inner.getSound();
        }

        @Override
        public SoundSource getSource() {
            return inner.getSource();
        }

        @Override
        public boolean isLooping() {
            return inner.isLooping();
        }

        @Override
        public boolean isRelative() {
            return inner.isRelative();
        }

        @Override
        public int getDelay() {
            return inner.getDelay();
        }

        @Override
        public float getVolume() {
            return inner.getVolume() * FACTOR;
        }

        @Override
        public float getPitch() {
            return inner.getPitch();
        }

        @Override
        public double getX() {
            return inner.getX();
        }

        @Override
        public double getY() {
            return inner.getY();
        }

        @Override
        public double getZ() {
            return inner.getZ();
        }

        @Override
        public Attenuation getAttenuation() {
            return inner.getAttenuation();
        }

        @Override
        public boolean canStartSilent() {
            return inner.canStartSilent();
        }

        @Override
        public boolean canPlaySound() {
            return inner.canPlaySound();
        }
    }

    private static final class DampenedTickable extends Dampened implements TickableSoundInstance {
        DampenedTickable(TickableSoundInstance inner) {
            super(inner);
        }

        @Override
        public boolean isStopped() {
            return ((TickableSoundInstance) inner).isStopped();
        }

        @Override
        public void tick() {
            ((TickableSoundInstance) inner).tick();
        }
    }
}

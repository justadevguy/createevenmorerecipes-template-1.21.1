package com.more_recipes.even_more_recipes.fluids2.medical;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** The Stim Shot's crash: Weakness for 10 s once its Speed has run out (the end time is kept on the player). */
public final class MedicalEvents {

    public static final String CRASH_KEY = "createevenmorerecipes_stim_crash";
    public static final int CRASH_TICKS = 200;

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || player.tickCount % 20 != 0)
            return;
        CompoundTag data = player.getPersistentData();
        if (!data.contains(CRASH_KEY))
            return;
        if (player.level().getGameTime() < data.getLong(CRASH_KEY))
            return;
        data.remove(CRASH_KEY);
        if (player.isAlive())
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, CRASH_TICKS, 0));
    }
}

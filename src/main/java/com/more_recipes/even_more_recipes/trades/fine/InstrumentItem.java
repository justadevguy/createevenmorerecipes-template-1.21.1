package com.more_recipes.even_more_recipes.trades.fine;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * A hand-held instrument (Luthier's Bench): right-click plays one note of a note block instrument. The pitch follows where the player
 * looks: straight down is the lowest note, straight up the highest (two octaves, {@link #NOTES} semitones).
 */
public class InstrumentItem extends Item {

    public static final int NOTES = 24;
    public static final int COOLDOWN = 4;

    private final Holder<SoundEvent> sound;

    public InstrumentItem(Properties properties, Holder<SoundEvent> sound) {
        super(properties);
        this.sound = sound;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            int note = Mth.clamp(Math.round((90.0F - player.getXRot()) / 180.0F * NOTES), 0, NOTES);
            float pitch = (float) Math.pow(2.0, (note - 12) / 12.0);
            server.playSound(null, player.getX(), player.getY(), player.getZ(), sound.value(), SoundSource.PLAYERS, 1.0F, pitch);
            server.sendParticles(ParticleTypes.NOTE, player.getX(), player.getY() + 2.2, player.getZ(), 0, note / (double) NOTES, 0.0, 0.0, 1.0);
            player.getCooldowns().addCooldown(this, COOLDOWN);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}

package com.more_recipes.even_more_recipes.fluids2.medical;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** The Pharmacy's medical items (Fluid Expansion II X5, Line 11): quick, stackable healing and cleansing. */
public class MedicalItem extends Item {

    public enum Kind {
        /** Regeneration II 7.5 s, clears Slowness. */
        BANDAGE(32, false),
        /** Clears Poison, Wither, Nausea and Hunger. Returns the bottle. */
        ANTIDOTE_VIAL(32, true),
        /** Speed II 20 s and Regeneration I 10 s, then Weakness 10 s (see {@link MedicalEvents}). */
        STIM_SHOT(16, false),
        /** Absorption I and Regeneration I 30 s. Returns the bottle. */
        TONIC_FLASK(32, true),
        /** Six uses: Regeneration IV 5 s and cleanses. */
        MEDKIT(60, false);

        final int useTicks;
        final boolean bottle;

        Kind(int useTicks, boolean bottle) {
            this.useTicks = useTicks;
            this.bottle = bottle;
        }
    }

    public static final int MEDKIT_USES = 6;

    private final Kind kind;

    public MedicalItem(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return kind.useTicks;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return kind == Kind.BANDAGE || kind == Kind.MEDKIT ? UseAnim.BOW : kind == Kind.STIM_SHOT ? UseAnim.SPEAR : UseAnim.DRINK;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level.isClientSide)
            return stack;
        boolean creative = entity instanceof Player player && player.getAbilities().instabuild;
        switch (kind) {
            case BANDAGE -> {
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 150, 1));
                entity.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            }
            case ANTIDOTE_VIAL -> cleanse(entity);
            case STIM_SHOT -> {
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400, 1));
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
                if (entity instanceof Player player)
                    player.getPersistentData().putLong(MedicalEvents.CRASH_KEY, level.getGameTime() + 400);
            }
            case TONIC_FLASK -> {
                entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600, 0));
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 0));
            }
            case MEDKIT -> {
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 3));
                cleanse(entity);
                entity.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            }
        }
        level.playSound(null, entity.blockPosition(), kind.bottle ? SoundEvents.GENERIC_DRINK : SoundEvents.ARMOR_EQUIP_LEATHER.value(),
            SoundSource.PLAYERS, 1f, 1f);
        if (creative)
            return stack;
        if (kind == Kind.MEDKIT) {
            stack.hurtAndBreak(1, (ServerLevel) level, entity, item -> {});
            return stack;
        }
        stack.shrink(1);
        if (kind.bottle) {
            ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
            if (stack.isEmpty())
                return bottle;
            if (entity instanceof Player player && !player.getInventory().add(bottle))
                player.drop(bottle, false);
        }
        return stack;
    }

    private static void cleanse(LivingEntity entity) {
        entity.removeEffect(MobEffects.POISON);
        entity.removeEffect(MobEffects.WITHER);
        entity.removeEffect(MobEffects.CONFUSION);
        entity.removeEffect(MobEffects.HUNGER);
    }
}

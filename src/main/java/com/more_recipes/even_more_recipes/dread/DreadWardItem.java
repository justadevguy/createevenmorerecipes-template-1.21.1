package com.more_recipes.even_more_recipes.dread;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Right-click a Dread mob to take modifiers away: one, all of them, one from each near it, or one plus a hold. */
public class DreadWardItem extends Item {

    public enum Kind { PLAIN, GREATER, WIDE, BINDING }

    private final Kind kind;

    public DreadWardItem(Kind kind, Item.Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Mob mob))
            return InteractionResult.PASS;
        // Modifiers live in persistent data, which clients do not have: the server decides
        if (player.level().isClientSide)
            return InteractionResult.CONSUME;
        if (!use(mob))
            return InteractionResult.PASS;
        stack.consume(1, player);
        player.level().playSound(null, mob.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 1.6F);
        return InteractionResult.SUCCESS;
    }

    private boolean use(Mob mob) {
        boolean stripped = DreadMobs.ward(mob);
        if (kind == Kind.GREATER)
            while (DreadMobs.ward(mob))
                stripped = true;
        else if (kind == Kind.WIDE)
            for (Mob near : mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(8), other -> other != mob))
                stripped |= DreadMobs.ward(near);
        else if (kind == Kind.BINDING && stripped) {
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 6));
            mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1));
        }
        return stripped;
    }
}

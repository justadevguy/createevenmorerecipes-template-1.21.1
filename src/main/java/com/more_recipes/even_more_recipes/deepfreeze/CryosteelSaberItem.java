package com.more_recipes.even_more_recipes.deepfreeze;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

/**
 * The Cryosteel Saber: a sword whose edge freezes. Each hit adds {@link #CHILL_TICKS} ticks of freeze (140 is fully frozen,
 * so a third quick hit finds a frozen target), slows it, and a hit on a fully frozen target shatters the ice for
 * {@link #SHATTER_DAMAGE} extra damage and thaws it. Freeze-immune mobs take plain sword damage.
 */
public class CryosteelSaberItem extends SwordItem {

    public static final int DURABILITY = 2000;
    /** Ticks of freeze added per hit. */
    public static final int CHILL_TICKS = 60;
    /** Extra damage when the target is fully frozen. */
    public static final float SHATTER_DAMAGE = 6.0f;

    public static final SimpleTier TIER = new SimpleTier(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, DURABILITY, 8.0F, 3.0F, 16,
        () -> Ingredient.of(ItemTags.create(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "gated/ingots/cryosteel"))));

    public CryosteelSaberItem(Properties properties) {
        super(TIER, properties.attributes(SwordItem.createAttributes(TIER, 4, -2.0F)));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (!(attacker.level() instanceof ServerLevel level) || FreezeBurst.isImmune(target))
            return result;
        target.clearFire();
        if (target.isFullyFrozen()) {
            target.setTicksFrozen(0);
            float bonus = target.getType().is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES) ? SHATTER_DAMAGE * 2 : SHATTER_DAMAGE;
            target.hurt(level.damageSources().magic(), bonus);
            level.sendParticles(ParticleTypes.ITEM_SNOWBALL, target.getX(), target.getY(0.5), target.getZ(), 24, 0.3, 0.4, 0.3, 0.1);
            level.playSound(null, target.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0f, 1.3f);
        } else {
            target.setTicksFrozen(Math.min(target.getTicksRequiredToFreeze(), target.getTicksFrozen() + CHILL_TICKS));
            target.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
            level.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY(0.5), target.getZ(), 8, 0.25, 0.3, 0.25, 0.05);
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes.cryosteel_saber").withStyle(ChatFormatting.GRAY));
    }
}

package com.more_recipes.even_more_recipes.fluids2.drinks;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * A bottled or mugged drink ({@link Fluids2Drinks}): drunk over 32 ticks, applies its effects (server side) and hands the
 * Glass Bottle or Mug back. Three alcoholic drinks within {@value #NAUSEA_WINDOW} ticks add Nausea for 10 seconds (a
 * counter in the player's persistent data; no mixin).
 */
public class FluidDrinkItem extends Item {

    public static final int USE_TICKS = 32;
    /** Three alcoholic drinks within this many ticks give Nausea. */
    public static final int NAUSEA_WINDOW = 600;
    public static final int NAUSEA_DRINKS = 3;
    public static final int NAUSEA_TICKS = 200;
    private static final String COUNTER = "createevenmorerecipes_drinks";

    private final Fluids2Drinks.Drink drink;

    public FluidDrinkItem(Properties properties, Fluids2Drinks.Drink drink) {
        super(properties);
        this.drink = drink;
    }

    public Fluids2Drinks.Drink drink() {
        return drink;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return USE_TICKS;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack container = new ItemStack(drink.container());
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide)
            applyEffects(drink, entity);
        if (result.isEmpty())
            return container;
        if (entity instanceof Player player && !player.hasInfiniteMaterials()) {
            if (!player.getInventory().add(container))
                player.drop(container, false);
        }
        return result;
    }

    /** The effects of one serving of {@code drink}; also used by the Waterskin (Frontier + Workshop expansion). */
    public static void applyEffects(Fluids2Drinks.Drink drink, LivingEntity entity) {
        if (drink.clearsAll())
            entity.removeAllEffects();
        if (drink.clearsNausea())
            entity.removeEffect(MobEffects.CONFUSION);
        for (Fluids2Drinks.Effect effect : drink.effects())
            entity.addEffect(new MobEffectInstance(effect.effect(), effect.seconds() * 20, effect.amplifier()));
        if (drink.alcoholic() && entity instanceof Player player && countDrink(player, entity.level().getGameTime()))
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, NAUSEA_TICKS, 0));
    }

    /** Records an alcoholic drink; true if this is the third within the window (the counter starts over then). */
    static boolean countDrink(Player player, long now) {
        CompoundTag data = player.getPersistentData();
        CompoundTag tag = data.getCompound(COUNTER);
        long start = tag.getLong("Start");
        int count = tag.getInt("Count");
        if (count == 0 || now - start > NAUSEA_WINDOW || now < start) {
            start = now;
            count = 0;
        }
        count++;
        boolean sick = count >= NAUSEA_DRINKS;
        tag.putLong("Start", start);
        tag.putInt("Count", sick ? 0 : count);
        data.put(COUNTER, tag);
        return sick;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (drink.alcoholic())
            tooltip.add(Component.translatable("createevenmorerecipes.drink.alcoholic").withStyle(ChatFormatting.DARK_PURPLE));
        if (drink.clearsAll())
            tooltip.add(Component.translatable("createevenmorerecipes.drink.clears_all").withStyle(ChatFormatting.AQUA));
        if (drink.clearsNausea())
            tooltip.add(Component.translatable("createevenmorerecipes.drink.clears_nausea").withStyle(ChatFormatting.AQUA));
        for (Fluids2Drinks.Effect effect : drink.effects()) {
            MobEffectInstance instance = new MobEffectInstance(effect.effect(), effect.seconds() * 20, effect.amplifier());
            MutableComponent name = Component.translatable(instance.getDescriptionId());
            if (instance.getAmplifier() > 0)
                name = Component.translatable("potion.withAmplifier", name,
                    Component.translatable("potion.potency." + instance.getAmplifier()));
            name = Component.translatable("potion.withDuration", name, MobEffectUtil.formatDuration(instance, 1f, 20f));
            tooltip.add(name.withStyle(effect.effect().value().getCategory().getTooltipFormatting()));
        }
    }
}

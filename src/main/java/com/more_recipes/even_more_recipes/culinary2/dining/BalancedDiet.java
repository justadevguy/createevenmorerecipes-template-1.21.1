package com.more_recipes.even_more_recipes.culinary2.dining;

import java.util.List;
import java.util.Set;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.eating.WellFed;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Balanced Diet (Culinary II chat 5): when the last {@value WellFed#WINDOW} foods (the Well Fed list) cover {@value #MIN_GROUPS} or more
 * of the six {@link FoodGroup}s, eating gives the Balanced Diet effect for 5 minutes: level I at 4 groups, II at 5, III at 6 (+5% speed and
 * +1 armour per level, nothing else). It is separate from Well Fed (which stays capped at level IV) and only runs when a food is finished.
 * The numbers are {@code BALANCED_*} in {@code tools/culinary2/culinary2_table.py}.
 */
public final class BalancedDiet {

    public static final int MIN_GROUPS = 4;
    public static final int TICKS = 6000;
    public static final int MAX_LEVEL = 3;

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<MobEffect, BalancedDietEffect> EFFECT = EFFECTS.register("balanced_diet", BalancedDietEffect::new);

    private BalancedDiet() {}

    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
    }

    /** The level the groups give (0 = none). */
    public static int level(int groups) {
        return groups < MIN_GROUPS ? 0 : Math.min(MAX_LEVEL, groups - MIN_GROUPS + 1);
    }

    /** Called on the server after {@code WellFed} has updated the recent-foods list for {@code eaten}. */
    public static void onEaten(ServerPlayer player, ItemStack eaten) {
        if (!WellFed.counts(eaten))
            return;
        List<ResourceLocation> recent = player.getData(WellFed.RECENT_FOODS);
        Set<FoodGroup> groups = FoodGroup.of(recent);
        int level = level(groups.size());
        if (level <= 0)
            return;
        player.addEffect(new MobEffectInstance(EFFECT, TICKS, level - 1, false, true, true));
        player.displayClientMessage(Component.translatable("createevenmorerecipes.balanced_diet.gain", level, groups.size()), true);
    }
}

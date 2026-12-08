package com.more_recipes.even_more_recipes.quartz.ember;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Breaking (or wrenching) a Blaze Burner that holds an Ember Lining, or an Extreme Blaze Burner that holds an Ember
 * Core, drops the fitting too. Applied to the burners' loot tables (data/createevenmorerecipes/loot_modifiers).
 */
public class EmberLootModifier extends LootModifier {

    public static final MapCodec<EmberLootModifier> CODEC = RecordCodecBuilder.mapCodec(
        instance -> codecStart(instance).apply(instance, EmberLootModifier::new));

    public EmberLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!(context.getParamOrNull(LootContextParams.BLOCK_ENTITY) instanceof BlazeBurnerBlockEntity burner))
            return loot;
        if (burner instanceof ExtremeBlazeBurnerBlockEntity extreme) {
            if (extreme.hasEmberCore())
                loot.add(new ItemStack(Ember.EMBER_CORE.get()));
        } else if (EmberLining.isLined(burner)) {
            loot.add(new ItemStack(Ember.EMBER_LINING.get()));
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}

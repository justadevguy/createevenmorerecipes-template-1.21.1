package com.more_recipes.even_more_recipes.culinary2.dining;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Balanced Diet: a small speed boost (+5% per level) and a little armour (+1 per level). Levels I to III, see {@link BalancedDiet}. */
public class BalancedDietEffect extends MobEffect {

    public BalancedDietEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x7CC64A);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "effect.balanced_diet.speed"),
            0.05, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.ARMOR, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "effect.balanced_diet.armor"),
            1.0, AttributeModifier.Operation.ADD_VALUE);
    }
}

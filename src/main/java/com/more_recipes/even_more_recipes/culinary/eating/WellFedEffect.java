package com.more_recipes.even_more_recipes.culinary.eating;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Well Fed: one extra heart (2 max health) per level. The level comes from how varied your last meals were ({@link WellFed}). */
public class WellFedEffect extends MobEffect {

    public WellFedEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xE8B04A);
        addAttributeModifier(Attributes.MAX_HEALTH, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "effect.well_fed"),
            2.0, AttributeModifier.Operation.ADD_VALUE);
    }
}

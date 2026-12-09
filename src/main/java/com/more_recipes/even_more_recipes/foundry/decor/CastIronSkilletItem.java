package com.more_recipes.even_more_recipes.foundry.decor;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.block.Block;

/**
 * The Cast Iron Skillet: a heavy pan used as a sword. 640 durability, 7 attack damage, attack speed 1.0 (-3.0), one
 * more point of attack knockback, repaired with Cast Iron ingots; every hit rings like a bell.
 */
public class CastIronSkilletItem extends SwordItem {

    private static final TagKey<Item> CAST_IRON_INGOTS = ItemTags.create(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "gated/ingots/cast_iron"));

    public static final Tier TIER = new Tier() {
        @Override
        public int getUses() {
            return 640;
        }

        @Override
        public float getSpeed() {
            return 6.0f;
        }

        @Override
        public float getAttackDamageBonus() {
            return 0.0f;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return BlockTags.INCORRECT_FOR_IRON_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
            return 10;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(CAST_IRON_INGOTS);
        }
    };

    public CastIronSkilletItem(Properties properties) {
        super(TIER, properties.attributes(attributes()));
    }

    /** 6 on top of the player's 1 is 7 damage in total; -3.0 on top of the base 4.0 is 1.0 attack speed. */
    private static ItemAttributeModifiers attributes() {
        return SwordItem.createAttributes(TIER, 6, -3.0f).withModifierAdded(Attributes.ATTACK_KNOCKBACK,
            new AttributeModifier(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "cast_iron_skillet_knockback"), 1.0,
                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (!target.level().isClientSide)
            target.level().playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.ANVIL_LAND,
                SoundSource.PLAYERS, 0.5f, 1.6f);
        return result;
    }
}

package com.more_recipes.even_more_recipes.frontier2.gear;

import java.util.List;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.ChatFormatting;

/**
 * An arrow with a metal head (Copper, Galvanized, Calloy): a vanilla {@link Arrow} entity with a higher base damage
 * (vanilla arrows 2.0). Never infinite: the Infinity enchantment would make metal out of nothing.
 */
public class MetalArrowItem extends ArrowItem {

    public final double damage;

    public MetalArrowItem(Properties properties, double damage) {
        super(properties);
        this.damage = damage;
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, ItemStack weapon) {
        Arrow arrow = new Arrow(level, shooter, ammo.copyWithCount(1), weapon);
        arrow.setBaseDamage(damage);
        return arrow;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        Projectile projectile = super.asProjectile(level, pos, stack, direction);
        if (projectile instanceof Arrow arrow)
            arrow.setBaseDamage(damage);
        return projectile;
    }

    @Override
    public boolean isInfinite(ItemStack ammo, ItemStack bow, LivingEntity livingEntity) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("createevenmorerecipes.metal_arrow.damage", String.valueOf(damage))
            .withStyle(ChatFormatting.DARK_GREEN));
    }
}

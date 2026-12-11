package com.more_recipes.even_more_recipes.homestead.materials;

import java.util.function.Consumer;

import javax.annotation.Nullable;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Consumable drink/salve item with optional server-side effect on completion.
 */
public class HomesteadConsumableItem extends Item {

    private final UseAnim anim;
    @Nullable
    private final Consumer<LivingEntity> onConsume;

    public HomesteadConsumableItem(Properties properties, UseAnim anim, @Nullable Consumer<LivingEntity> onConsume) {
        super(properties);
        this.anim = anim;
        this.onConsume = onConsume;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return anim;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && onConsume != null) {
            onConsume.accept(entity);
        }
        return super.finishUsingItem(stack, level, entity);
    }
}

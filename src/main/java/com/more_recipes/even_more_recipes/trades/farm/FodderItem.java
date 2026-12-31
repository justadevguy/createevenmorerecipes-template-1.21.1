package com.more_recipes.even_more_recipes.trades.farm;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Animal Fodder: right-click any animal. An adult that can breed goes into love mode (like its own breeding food); a baby grows
 * up faster (like vanilla feeding). One fodder is used per animal. It is no food for the Feeding Trough (that asks the animal).
 */
public class FodderItem extends Item {

    public FodderItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Animal animal))
            return InteractionResult.PASS;
        boolean baby = animal.isBaby();
        if (!baby && (animal.getAge() != 0 || animal.isInLove() || !animal.canFallInLove()))
            return InteractionResult.PASS;
        if (!player.level().isClientSide) {
            if (baby)
                animal.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-animal.getAge()), true);
            else
                animal.setInLove(player);
            stack.consume(1, player);
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }
}

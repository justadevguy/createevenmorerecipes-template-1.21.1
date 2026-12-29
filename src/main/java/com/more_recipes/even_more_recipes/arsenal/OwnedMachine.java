package com.more_recipes.even_more_recipes.arsenal;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import javax.annotation.Nullable;

/** A machine a player built: it belongs to them, never hurts players or pets, and folds back into its item. */
public abstract class OwnedMachine extends TamableAnimal {
    protected OwnedMachine(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
    }

    /** The item it came from. */
    protected abstract Item kit();

    /** What mends it, a tenth of a stack at a time. */
    protected boolean isRepair(ItemStack stack) {
        return stack.is(Tags.Items.INGOTS_IRON);
    }

    static void shield(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof OwnedMachine machine && event.getSource().getEntity() instanceof Player player
            && machine.isOwnedBy(player))
            event.setCanceled(true);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    @Nullable
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob mate) {
        return null;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    public ItemStack fold() {
        ItemStack stack = new ItemStack(kit());
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putFloat("health", getHealth()));
        return stack;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isOwnedBy(player))
            return InteractionResult.PASS;
        if (isRepair(stack) && getHealth() < getMaxHealth()) {
            if (!level().isClientSide) {
                heal(getMaxHealth() / 5);
                stack.consume(1, player);
                playSound(SoundEvents.ANVIL_USE, 0.6F, 1.6F);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!stack.isEmpty())
            return InteractionResult.PASS;
        if (!level().isClientSide) {
            if (player.isShiftKeyDown()) {
                player.getInventory().placeItemBackInInventory(fold());
                discard();
            } else {
                setOrderedToSit(!isOrderedToSit());
                setInSittingPose(isOrderedToSit());
                getNavigation().stop();
                setTarget(null);
                player.displayClientMessage(Component.translatable(CreateEvenMoreRecipes.MODID + ".machine."
                    + (isOrderedToSit() ? "stay" : "follow")), true);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** A wrecked machine is not lost: its kit drops, badly damaged. */
    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide && isTame()) {
            setHealth(getMaxHealth() / 4);
            spawnAtLocation(fold());
            setHealth(0);
        }
        super.die(source);
    }
}

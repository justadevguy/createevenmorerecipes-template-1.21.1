package com.more_recipes.even_more_recipes.homestead.materials;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Handles the HONED_USES data component: +20% mining speed, +1.5 attack damage,
 * and decrements uses on block break or melee hit.
 */
public final class HonedEvents {

    private HonedEvents() {}

    public static int getHonedUses(ItemStack stack) {
        Integer uses = stack.get(HomesteadMaterials.HONED_USES.get());
        return uses == null ? 0 : Math.max(0, uses);
    }

    public static void decrementUse(ItemStack stack) {
        int uses = getHonedUses(stack);
        if (uses <= 1) {
            stack.remove(HomesteadMaterials.HONED_USES.get());
        } else {
            stack.set(HomesteadMaterials.HONED_USES.get(), uses - 1);
        }
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        ItemStack held = event.getEntity().getMainHandItem();
        if (getHonedUses(held) > 0) {
            event.setNewSpeed(event.getOriginalSpeed() * 1.20f);
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player == null || player.isCreative()) return;
        ItemStack held = player.getMainHandItem();
        if (getHonedUses(held) > 0) {
            decrementUse(held);
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        ItemStack held = player.getMainHandItem();
        if (getHonedUses(held) > 0) {
            event.setAmount(event.getAmount() + 1.5f);
            if (!player.isCreative()) {
                decrementUse(held);
            }
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        int uses = getHonedUses(event.getItemStack());
        if (uses > 0) {
            event.getToolTip().add(Component.translatable("tooltip.createevenmorerecipes.honed", uses)
                .withStyle(ChatFormatting.GOLD));
        }
    }
}

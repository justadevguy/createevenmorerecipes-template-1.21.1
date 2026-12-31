package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.entity.player.AnvilRepairEvent;

/** The anvil recipes of the trolley upgrades and Route Cards: a trolley on the left, an upgrade on the right, one level and one upgrade item. */
public final class TrolleyUpgradeEvents {

    private TrolleyUpgradeEvents() {}

    public static void onAnvil(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (left.getItem() instanceof TrolleyItem && right.getItem() instanceof RouteCardItem) {
            routeCard(event, left, right);
            return;
        }
        if (left.getItem() instanceof TrolleyItem && right.getItem() instanceof PriorityTagItem) {
            priorityTag(event, left, right);
            return;
        }
        if (!(left.getItem() instanceof TrolleyItem) || !(right.getItem() instanceof TrolleyUpgradeItem item))
            return;
        if (!TrolleyUpgrades.canInstall(left, right)) {
            event.setCanceled(true); // the same or a better one is on it, a blank plate or filter, or a tanker (no slots for a rack)
            return;
        }
        ItemStack out = left.copy();
        TrolleyUpgrades.change(out, item.upgrade().family(), right);
        String name = event.getName();
        if (name != null && !name.isBlank())
            out.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        event.setOutput(out);
        event.setCost(1);
        event.setMaterialCost(1);
    }

    /** The trolley was taken out of the anvil: the player gets the upgrade that was replaced (a lower tier, the old plate or filter) back. */
    public static void onTaken(AnvilRepairEvent event) {
        if (event.getEntity().level().isClientSide || !(event.getLeft().getItem() instanceof TrolleyItem)
            || !(event.getRight().getItem() instanceof TrolleyUpgradeItem item))
            return;
        ItemStack old = TrolleyUpgrades.installed(event.getLeft(), item.upgrade().family());
        if (!old.isEmpty())
            event.getEntity().getInventory().placeItemBackInInventory(old);
    }

    /** A trolley and a Priority Tag: the trolley gets the tag's level (the tag is used up); the same level is refused. */
    private static void priorityTag(AnvilUpdateEvent event, ItemStack left, ItemStack right) {
        int level = PriorityTagItem.levelOf(right);
        if (TrolleyItem.priorityOf(left) == level) {
            event.setCanceled(true);
            return;
        }
        ItemStack out = left.copy();
        out.set(Trolleys.PRIORITY.get(), level);
        String name = event.getName();
        if (name != null && !name.isBlank())
            out.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        event.setOutput(out);
        event.setCost(1);
        event.setMaterialCost(1);
    }

    /** A trolley and a Route Card: the trolley gets the card's route (the card is used up); a blank card clears the trolley's route. */
    private static void routeCard(AnvilUpdateEvent event, ItemStack left, ItemStack right) {
        RouteData card = Routes.of(right);
        boolean blank = card == null || card.isEmpty();
        if (blank && !Routes.routed(left)) {
            event.setCanceled(true);
            return;
        }
        ItemStack out = left.copy();
        Routes.set(out, blank ? null : card.restarted());
        String name = event.getName();
        if (name != null && !name.isBlank())
            out.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        event.setOutput(out);
        event.setCost(1);
        event.setMaterialCost(1);
    }
}

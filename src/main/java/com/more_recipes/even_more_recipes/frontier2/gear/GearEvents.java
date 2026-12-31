package com.more_recipes.even_more_recipes.frontier2.gear;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingGetProjectileEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The Quiver feeds bows and crossbows without a mixin: when the player has no arrow of his own ({@link LivingGetProjectileEvent}
 * ammo empty) the first fitting arrow stack of a Quiver in the inventory is handed out as a COPY. Vanilla shrinks that copy when
 * the arrow is drawn (bows on release, crossbows when loading); at the end of the player's tick the shrink is moved to the real
 * Quiver. A lookup that never draws (starting to pull a bow) leaves the copy untouched, so nothing is lost. Infinity and creative
 * never shrink the copy either, so they cost nothing.
 */
public final class GearEvents {

    private record Pending(ItemStack copy, int original, ItemStack quiver) {}

    private static final Map<UUID, List<Pending>> PENDING = new HashMap<>();

    private GearEvents() {}

    @SubscribeEvent
    public static void onGetProjectile(LivingGetProjectileEvent event) {
        if (!(event.getEntity() instanceof Player player) || !event.getProjectileItemStack().isEmpty())
            return;
        ItemStack weapon = event.getProjectileWeaponItemStack();
        if (!(weapon.getItem() instanceof ProjectileWeaponItem item))
            return;
        Predicate<ItemStack> supported = item.getAllSupportedProjectiles(weapon);
        for (ItemStack quiver : quivers(player)) {
            PouchItem pouch = (PouchItem) quiver.getItem();
            for (ItemStack arrow : PouchItem.read(quiver, pouch.size())) {
                if (arrow.isEmpty() || !supported.test(arrow))
                    continue;
                ItemStack copy = arrow.copy();
                event.setProjectileItemStack(copy);
                if (!player.level().isClientSide)
                    PENDING.computeIfAbsent(player.getUUID(), k -> new ArrayList<>()).add(new Pending(copy, copy.getCount(), quiver));
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (PENDING.isEmpty() || event.getEntity().level().isClientSide)
            return;
        List<Pending> list = PENDING.remove(event.getEntity().getUUID());
        if (list == null)
            return;
        for (Pending pending : list) {
            int used = pending.original() - pending.copy().getCount();
            if (used > 0)
                take(pending.quiver(), pending.copy(), used);
        }
    }

    /** Removes {@code amount} arrows like {@code sample} from the Quiver. */
    private static void take(ItemStack quiver, ItemStack sample, int amount) {
        if (!(quiver.getItem() instanceof PouchItem pouch))
            return;
        List<ItemStack> items = PouchItem.read(quiver, pouch.size());
        for (ItemStack stack : items) {
            if (amount <= 0)
                break;
            if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, sample)) {
                int n = Math.min(amount, stack.getCount());
                stack.shrink(n);
                amount -= n;
            }
        }
        PouchItem.write(quiver, items);
    }

    private static List<ItemStack> quivers(Player player) {
        List<ItemStack> quivers = new ArrayList<>();
        for (ItemStack stack : player.getInventory().offhand)
            if (stack.is(Gear.QUIVER.get()))
                quivers.add(stack);
        for (ItemStack stack : player.getInventory().items)
            if (stack.is(Gear.QUIVER.get()))
                quivers.add(stack);
        return quivers;
    }
}

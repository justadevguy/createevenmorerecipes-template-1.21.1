package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.transport.Transport;
import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.more_recipes.even_more_recipes.transport.router.RouterKind;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Info pages of the Transportation and Storage update. The numbers come from {@link TransportTier} and {@link RouterKind}
 * through the lang arguments; the fixed ones in the text (16 items every 4 ticks, 9 slots, 75% fill, 15 stacks) are copied
 * by hand from {@code RouterKind}, {@code RouterBlockEntity}, {@code VaultSorterBlockEntity} and {@code StackSensorBlockEntity}:
 * change both together.
 */
final class TransportJEI {

    private static final String KEY = "createevenmorerecipes.info.transport.";

    private TransportJEI() {}

    private static void info(DeferredItem<? extends Item> item, String key, Object... args) {
        INFO.add(new ItemStack(item.get()), Component.translatable(KEY + key, args));
    }

    private static final Registry INFO = new Registry();

    private static final class Registry {
        IRecipeRegistration registration;

        void add(ItemStack stack, Component text) {
            registration.addIngredientInfo(stack, VanillaTypes.ITEM_STACK, text);
        }
    }

    static void registerRecipes(IRecipeRegistration registration) {
        INFO.registration = registration;
        for (TransportTier t : TransportTier.values()) {
            String name = t.displayName;
            info(Transport.SMART_CHUTE_ITEMS.get(t), "filtered_chute", name, fmt(t.chuteMotion), t.chuteExtract);
            if (t != TransportTier.STEEL)
                info(Transport.CHUTE_ITEMS.get(t), "chute", name, fmt(t.chuteMotion), t.chuteExtract);
            info(Transport.FUNNEL_ITEMS.get(t), "funnel", name, t.funnelCooldown, t.funnelAmount);
            info(Transport.TUNNEL_ITEMS.get(t), "tunnel", name, t.tunnelTimer);
            info(Transport.BELT_CONNECTORS.get(t), "belt", name, fmt(t.beltSpeed));
            info(Transport.VAULT_ITEMS.get(t), "vault", name, t.vaultWidth, t.vaultLength, t.vaultSlots);
            info(Transport.DEPOT_ITEMS.get(t), "depot", name, 8 + 2 * t.depotStacks, t.depotSettleTicks());
        }
        info(Transport.LOCKED_VAULT_ITEM, "locked_vault");
        info(Transport.VAULT_INTERFACE_ITEM, "vault_interface");
        info(Transport.VAULT_SORTER_ITEM, "vault_sorter");
        info(Transport.STACK_SENSOR_ITEM, "stack_counter_sensor");
        for (RouterKind kind : RouterKind.values())
            info(Transport.ROUTER_ITEMS.get(kind), kind.id);
    }

    private static String fmt(float value) {
        return value == (int) value ? Integer.toString((int) value) : Float.toString(value);
    }
}

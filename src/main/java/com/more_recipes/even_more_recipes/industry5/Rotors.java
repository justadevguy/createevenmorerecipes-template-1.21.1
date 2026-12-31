package com.more_recipes.even_more_recipes.industry5;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/** Industry V chat 3: the rotors of the turbines. A click fits a balanced rotor, a sneaking empty hand takes it back. */
public final class Rotors {

    public static final DeferredItem<RotorItem> STEEL = rotor("steel_rotor", 0.25f, 7200);
    public static final DeferredItem<RotorItem> TITANIUM = rotor("titanium_rotor", 0.40f, 14400);
    public static final DeferredItem<RotorItem> CARBON_STEEL = rotor("carbon_steel_rotor", 0.60f, 21600);

    private Rotors() {}

    private static DeferredItem<RotorItem> rotor(String id, float bonus, int seconds) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id, properties -> new RotorItem(properties.durability(seconds), bonus,
            () -> BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "unbalanced_" + id))));
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, Rotors::onRightClickBlock);
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(STEEL.toStack());
        items.add(TITANIUM.toStack());
        items.add(CARBON_STEEL.toStack());
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player.isSpectator() || !(event.getLevel().getBlockEntity(event.getPos()) instanceof RotorHost host) || !host.takesRotor())
            return;
        ItemStack held = event.getItemStack();
        InteractionResult result = null;
        if (held.getItem() instanceof RotorItem && !player.isShiftKeyDown())
            result = fit(player, event.getHand(), host, event.getPos());
        else if (held.isEmpty() && player.isShiftKeyDown() && event.getHand() == InteractionHand.MAIN_HAND && !host.rotor().isEmpty())
            result = remove(player, host);
        if (result != null) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    /** Fits the held rotor; one already in the turbine goes back to the player. */
    public static InteractionResult fit(Player player, InteractionHand hand, RotorHost host, BlockPos pos) {
        if (player.level().isClientSide)
            return InteractionResult.SUCCESS;
        ItemStack held = player.getItemInHand(hand);
        ItemStack old = host.rotor().stack();
        host.rotor().set(held.copyWithCount(1));
        if (!player.getAbilities().instabuild)
            held.shrink(1);
        if (!old.isEmpty())
            player.getInventory().placeItemBackInInventory(old);
        host.rotorChanged();
        player.displayClientMessage(Component.translatable("createevenmorerecipes.rotor.installed", host.rotor().stack().getHoverName()), true);
        if (player.level() instanceof ServerLevel level)
            FanAdvancements.awardNear(level, pos.getCenter(), "industry5/fit_rotor");
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult remove(Player player, RotorHost host) {
        if (player.level().isClientSide)
            return InteractionResult.SUCCESS;
        ItemStack back = host.rotor().stack();
        host.rotor().set(ItemStack.EMPTY);
        host.rotorChanged();
        player.getInventory().placeItemBackInInventory(back);
        return InteractionResult.SUCCESS;
    }
}

package com.more_recipes.even_more_recipes.fitting;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Table fittings and wearing parts (tools/tables/fittings_table.py): right-click a machine to fit one, sneak with an empty hand to take it
 * out. Works on every {@link Fittable}: Workshop machines, devices with a work cycle and area devices.
 */
public final class Fittings {

    static final String KEY = "createevenmorerecipes.fitting.";
    /** Machine id to the slots it cannot work without. */
    static final Map<String, Set<String>> REQUIRED = new HashMap<>();

    private Fittings() {}

    public static void register() {
        GeneratedFittings.init();
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, Fittings::onRightClickBlock);
    }

    static void require(String slot, String... machines) {
        for (String machine : machines)
            REQUIRED.computeIfAbsent(machine, m -> new LinkedHashSet<>()).add(slot);
    }

    /** For the game tests: a part in every slot the machine cannot work without. */
    public static void fitRequired(FittingState state) {
        for (String slot = state.missing(); slot != null; slot = state.missing())
            for (var item : GeneratedFittings.ITEMS)
                if (item.get().slot().equals(slot) && state.fits(item.get()) && state.fit(item.toStack()))
                    break;
    }

    /** The plain machine's id: tier twins share their base's fittings. */
    static String machineId(Block block) {
        return FittingItem.idOf(block).replaceFirst("^(super)?compressed_", "");
    }

    public static MutableComponent needs(String slot) {
        return Component.translatable(KEY + "needs", Component.translatable(KEY + "slot." + slot));
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        boolean fit = stack.getItem() instanceof FittingItem && !player.isShiftKeyDown();
        boolean take = stack.isEmpty() && player.isShiftKeyDown() && event.getHand() == InteractionHand.MAIN_HAND;
        if (player.isSpectator() || !fit && !take)
            return;
        BlockEntity be = event.getLevel().getBlockEntity(event.getPos());
        FittingState state = be instanceof Fittable fittable ? fittable.fittings() : null;
        if (state == null || take && state.isEmpty())
            return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getLevel().isClientSide)
            return;
        if (take) {
            ItemStack back = state.removeLast();
            player.displayClientMessage(Component.translatable(KEY + "removed", back.getHoverName()), true);
            player.getInventory().placeItemBackInInventory(back);
        } else if (!((FittingItem) stack.getItem()).fits(be.getBlockState().getBlock())) {
            player.displayClientMessage(Component.translatable(KEY + "other_machine"), true);
        } else if (!state.fit(stack)) {
            player.displayClientMessage(Component.translatable(KEY + "taken"), true);
        } else {
            player.displayClientMessage(Component.translatable(KEY + "fitted", stack.getHoverName()), true);
            if (!player.getAbilities().instabuild)
                stack.shrink(1);
        }
    }
}

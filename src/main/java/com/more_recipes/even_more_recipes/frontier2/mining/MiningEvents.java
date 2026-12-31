package com.more_recipes.even_more_recipes.frontier2.mining;

import com.more_recipes.even_more_recipes.frontier2.Frontier2Fluids;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/** A Lamp Oil bucket right-clicked tops up a Miner's Headlamp (worn, or in the other hand) that has room for a bucket. */
public final class MiningEvents {

    public static final int BUCKET = 1000;

    private MiningEvents() {}

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack held = event.getItemStack();
        if (!held.is(Frontier2Fluids.LAMP_OIL.bucket().get()))
            return;
        Player player = event.getEntity();
        ItemStack lamp = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!(lamp.getItem() instanceof MinersHeadlampItem)) {
            InteractionHand other = event.getHand() == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            lamp = player.getItemInHand(other);
            if (!(lamp.getItem() instanceof MinersHeadlampItem))
                return;
        }
        FluidStack oil = MinersHeadlampItem.contents(lamp);
        if (oil.getAmount() + BUCKET > MinersHeadlampItem.CAPACITY)
            return;
        if (!event.getLevel().isClientSide) {
            MinersHeadlampItem.setContents(lamp, new FluidStack(Frontier2Fluids.LAMP_OIL.source().get(), oil.getAmount() + BUCKET));
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
                ItemStack empty = new ItemStack(Items.BUCKET);
                if (held.isEmpty())
                    player.setItemInHand(event.getHand(), empty);
                else if (!player.getInventory().add(empty))
                    player.drop(empty, false);
            }
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        event.setCanceled(true);
    }
}

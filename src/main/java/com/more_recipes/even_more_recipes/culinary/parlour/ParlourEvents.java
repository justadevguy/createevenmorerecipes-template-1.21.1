package com.more_recipes.even_more_recipes.culinary.parlour;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Vanilla skips a block when a sneaking player holds something: a Vending Machine's owner sets prices exactly that way. */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class ParlourEvents {

    private ParlourEvents() {}

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity().isSecondaryUseActive()
                && event.getLevel().getBlockEntity(event.getPos()) instanceof VendingMachineBlockEntity be
                && be.isOwner(event.getEntity()))
            event.setUseBlock(TriState.TRUE);
    }
}

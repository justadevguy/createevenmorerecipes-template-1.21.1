package com.more_recipes.even_more_recipes.dread.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.dread.DreadSigils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID, value = Dist.CLIENT)
public final class DreadTooltips {
    private DreadTooltips() {
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        String sigil = event.getItemStack().get(DreadSigils.SIGIL.get());
        if (sigil != null)
            event.getToolTip().add(1, Component.translatable("item.createevenmorerecipes.sigil_" + sigil)
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}

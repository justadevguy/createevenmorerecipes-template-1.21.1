package com.more_recipes.even_more_recipes.millworks.kitchen.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.millworks.kitchen.CookingRangeMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * The Cooking Range's screen (texture {@code textures/gui/cooking_range.png}, from {@code tools/millworks/gen_kitchen.py}):
 * skillet and fuel slots on the left, the six cooking slots, a progress arrow, the six outputs. The arrow shows the
 * furthest cooking slot; the flame shows the fuel left (full while the heat comes from below).
 */
public class CookingRangeScreen extends AbstractContainerScreen<CookingRangeMenu> {

    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "textures/gui/cooking_range.png");

    public CookingRangeScreen(CookingRangeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int width = menu.progress() * CookingRangeMenu.ARROW_W / 100;
        if (width > 0)
            graphics.blit(TEXTURE, leftPos + CookingRangeMenu.ARROW_X, topPos + CookingRangeMenu.ARROW_Y, 176, 0, width,
                CookingRangeMenu.ARROW_H);
        float fuel = menu.heatedFromBelow() ? 1f : menu.burnFraction();
        int height = Math.round(fuel * CookingRangeMenu.FLAME_SIZE);
        if (height > 0)
            graphics.blit(TEXTURE, leftPos + CookingRangeMenu.FLAME_X, topPos + CookingRangeMenu.FLAME_Y + CookingRangeMenu.FLAME_SIZE - height,
                176, 16 + CookingRangeMenu.FLAME_SIZE - height, CookingRangeMenu.FLAME_SIZE, height);
    }
}

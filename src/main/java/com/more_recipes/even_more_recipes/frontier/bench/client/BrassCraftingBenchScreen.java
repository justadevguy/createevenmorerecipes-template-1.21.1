package com.more_recipes.even_more_recipes.frontier.bench.client;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.bench.BrassCraftingBenchBlockEntity;
import com.more_recipes.even_more_recipes.frontier.bench.BrassCraftingBenchMenu;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;

/**
 * The Brass Crafting Bench's screen (texture {@code textures/gui/crafting_bench.png}, from
 * {@code tools/frontier/gen_crafting_bench.py}): the 3x3 grid, a progress arrow, the pattern lock button and the output
 * buffer. Clicking an empty grid slot (with an empty cursor) disables it, clicking a disabled one enables it again.
 */
public class BrassCraftingBenchScreen extends AbstractContainerScreen<BrassCraftingBenchMenu> {

    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "textures/gui/crafting_bench.png");

    public BrassCraftingBenchScreen(BrassCraftingBenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
        inventoryLabelY = imageHeight - 94;
    }

    private boolean over(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= leftPos + x && mouseX < leftPos + x + w && mouseY >= topPos + y && mouseY < topPos + y + h;
    }

    private boolean overButton(double mouseX, double mouseY) {
        return over(mouseX, mouseY, BrassCraftingBenchMenu.BUTTON_X, BrassCraftingBenchMenu.BUTTON_Y,
            BrassCraftingBenchMenu.BUTTON_W, BrassCraftingBenchMenu.BUTTON_H);
    }

    private boolean overArrow(double mouseX, double mouseY) {
        return over(mouseX, mouseY, BrassCraftingBenchMenu.ARROW_X, BrassCraftingBenchMenu.ARROW_Y,
            BrassCraftingBenchMenu.ARROW_W, BrassCraftingBenchMenu.ARROW_H);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int width = menu.progress() * BrassCraftingBenchMenu.ARROW_W / BrassCraftingBenchBlockEntity.PROGRESS_PER_CRAFT;
        if (width > 0)
            graphics.blit(TEXTURE, leftPos + BrassCraftingBenchMenu.ARROW_X, topPos + BrassCraftingBenchMenu.ARROW_Y, 176, 16,
                width, BrassCraftingBenchMenu.ARROW_H);
        for (int i = 0; i < BrassCraftingBenchBlockEntity.GRID_SLOTS; i++) {
            if (!menu.isDisabled(i))
                continue;
            Slot slot = menu.slots.get(i);
            graphics.blit(TEXTURE, leftPos + slot.x, topPos + slot.y, 176, 68, 16, 16);
        }
        boolean hover = overButton(mouseX, mouseY);
        graphics.blit(TEXTURE, leftPos + BrassCraftingBenchMenu.BUTTON_X, topPos + BrassCraftingBenchMenu.BUTTON_Y,
            hover ? 196 : 176, menu.isLocked() ? 50 : 32, BrassCraftingBenchMenu.BUTTON_W, BrassCraftingBenchMenu.BUTTON_H);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        if (!menu.getCarried().isEmpty())
            return;
        if (overButton(mouseX, mouseY)) {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable("createevenmorerecipes.crafting_bench.lock"));
            lines.add(Component.translatable(menu.isLocked() ? "createevenmorerecipes.crafting_bench.lock.on"
                : "createevenmorerecipes.crafting_bench.lock.off").withStyle(menu.isLocked() ? ChatFormatting.GOLD : ChatFormatting.GRAY));
            lines.add(Component.translatable("createevenmorerecipes.crafting_bench.lock.hint").withStyle(ChatFormatting.DARK_GRAY));
            graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
        } else if (overArrow(mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("createevenmorerecipes.crafting_bench.status",
                Component.translatable("createevenmorerecipes.crafting_bench.status." + menu.status().name().toLowerCase())),
                mouseX, mouseY);
        } else if (hoveredSlot != null && hoveredSlot.index < BrassCraftingBenchBlockEntity.GRID_SLOTS && !hoveredSlot.hasItem()) {
            graphics.renderTooltip(font, Component.translatable(menu.isDisabled(hoveredSlot.index)
                ? "createevenmorerecipes.crafting_bench.slot.enable" : "createevenmorerecipes.crafting_bench.slot.disable"),
                mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && overButton(mouseX, mouseY)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int mouseButton, ClickType type) {
        if (slot != null && slot.index < BrassCraftingBenchBlockEntity.GRID_SLOTS && !slot.hasItem() && !minecraft.player.isSpectator()
            && (type == ClickType.PICKUP || type == ClickType.QUICK_MOVE)
            && (menu.isDisabled(slot.index) || menu.getCarried().isEmpty())) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, slot.index + 1);
            return;
        }
        super.slotClicked(slot, slotId, mouseButton, type);
    }
}

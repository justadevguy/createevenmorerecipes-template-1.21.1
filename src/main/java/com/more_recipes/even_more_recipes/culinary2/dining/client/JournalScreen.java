package com.more_recipes.even_more_recipes.culinary2.dining.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.more_recipes.even_more_recipes.culinary2.dining.FoodJournal;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The Food Journal screen (Culinary II chat 5): every food of the {@code culinary_foods} tag as an icon, found ones in colour and the rest
 * dark, with a scroll wheel. The list of eaten foods is the synced player attachment; nothing is sent from here.
 */
public class JournalScreen extends Screen {

    private static final int COLUMNS = 12;
    private static final int ROWS = 7;
    private static final int CELL = 20;
    private static final int WIDTH = COLUMNS * CELL + 20;
    private static final int HEIGHT = ROWS * CELL + 56;

    private final List<ItemStack> foods = new ArrayList<>();
    private final Set<ResourceLocation> found = new HashSet<>();
    private int scroll;

    public JournalScreen() {
        super(Component.translatable("createevenmorerecipes.journal.title"));
    }

    @Override
    protected void init() {
        foods.clear();
        BuiltInRegistries.ITEM.getTag(FoodJournal.FOODS).ifPresent(set -> set.stream().map(holder -> holder.value())
            .sorted(Comparator.comparing((Item item) -> BuiltInRegistries.ITEM.getKey(item).getPath()))
            .forEach(item -> foods.add(new ItemStack(item))));
        found.clear();
        if (minecraft != null && minecraft.player != null)
            found.addAll(minecraft.player.getData(FoodJournal.ENTRIES));
    }

    private int maxScroll() {
        return Math.max(0, (foods.size() + COLUMNS - 1) / COLUMNS - ROWS);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(scrollY)));
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        g.fill(left - 2, top - 2, left + WIDTH + 2, top + HEIGHT + 2, 0xFF3B2A1A);
        g.fill(left, top, left + WIDTH, top + HEIGHT, 0xF0E8D8B8);
        g.drawString(font, title, left + 10, top + 8, 0x3B2A1A, false);
        Component count = Component.translatable("createevenmorerecipes.journal.count", found.size(), foods.size());
        g.drawString(font, count, left + WIDTH - 10 - font.width(count), top + 8, 0x5A3A1A, false);
        int gridLeft = left + 10;
        int gridTop = top + 24;
        ItemStack hovered = null;
        boolean hoveredFound = false;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                int index = (row + scroll) * COLUMNS + col;
                if (index >= foods.size())
                    break;
                ItemStack stack = foods.get(index);
                int x = gridLeft + col * CELL + 2;
                int y = gridTop + row * CELL + 2;
                boolean has = found.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()));
                g.fill(x - 2, y - 2, x + 18, y + 18, has ? 0x40FFFFFF : 0x30000000);
                g.renderItem(stack, x, y);
                if (!has)
                    g.fill(x, y, x + 16, y + 16, 0xE0201810);
                if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
                    hovered = stack;
                    hoveredFound = has;
                }
            }
        }
        int next = nextMilestone();
        Component footer = next < 0 ? Component.translatable("createevenmorerecipes.journal.done")
            : Component.translatable(next == FoodJournal.HAT_MILESTONE ? "createevenmorerecipes.journal.next_hat" : "createevenmorerecipes.journal.next", next);
        g.drawString(font, footer.copy().withStyle(ChatFormatting.DARK_GRAY), left + 10, top + HEIGHT - 16, 0x5A3A1A, false);
        if (hovered != null) {
            if (hoveredFound)
                g.renderTooltip(font, hovered, mouseX, mouseY);
            else
                g.renderTooltip(font, Component.translatable("createevenmorerecipes.journal.unknown"), mouseX, mouseY);
        }
    }

    private int nextMilestone() {
        for (int milestone : FoodJournal.MILESTONES)
            if (found.size() < milestone)
                return milestone;
        return -1;
    }
}

package com.more_recipes.even_more_recipes.quartz.rose.client;

import com.more_recipes.even_more_recipes.quartz.rose.QuartzSequencerBlockEntity;
import com.more_recipes.even_more_recipes.quartz.rose.QuartzSequencerMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * The Quartz Sequencer's screen, drawn with plain fills (no texture): 16 columns of 15 segments, a "0" strip under
 * each, the current step outlined. Click or drag a column to set its strength (the top segment is 15), right click
 * sets 0. Buttons: Clear and Reset (back to step 1).
 */
public class QuartzSequencerScreen extends AbstractContainerScreen<QuartzSequencerMenu> {

    private static final int STEPS = QuartzSequencerBlockEntity.STEPS;
    private static final int COL_X = 8, COL_W = 10, COL_PITCH = 11;
    private static final int BAR_TOP = 30, SEGMENT = 5, SEGMENTS = 15, BAR_BOTTOM = BAR_TOP + SEGMENT * SEGMENTS;
    private static final int ZERO_TOP = BAR_BOTTOM + 2, ZERO_BOTTOM = ZERO_TOP + 6;

    private static final int PANEL = 0xFFC6C6C6, DARK = 0xFF373737, LIT = 0xFFE07A95, LIT_CURRENT = 0xFFFFC6D4;
    private static final int DIM = 0xFF8A2F47, OUTLINE = 0xFFFFFFFF;

    public QuartzSequencerScreen(QuartzSequencerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = COL_X * 2 + COL_PITCH * STEPS - 1;
        imageHeight = 146;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.translatable("createevenmorerecipes.quartz_sequencer.clear"),
            b -> send(QuartzSequencerMenu.CLEAR)).bounds(leftPos + 8, topPos + 122, 70, 16).build());
        addRenderableWidget(Button.builder(Component.translatable("createevenmorerecipes.quartz_sequencer.reset"),
            b -> send(QuartzSequencerMenu.RESET)).bounds(leftPos + 82, topPos + 122, 90, 16).build());
    }

    private void send(int id) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    /** Column under the mouse, or -1. */
    private int column(double mouseX) {
        double x = mouseX - leftPos - COL_X;
        if (x < 0)
            return -1;
        int col = (int) (x / COL_PITCH);
        return col < STEPS && x - col * COL_PITCH < COL_W ? col : -1;
    }

    /** Strength for a mouse height, or -1 outside the bars. */
    private int strengthAt(double mouseY) {
        double y = mouseY - topPos;
        if (y >= ZERO_TOP - 1 && y < ZERO_BOTTOM)
            return 0;
        if (y < BAR_TOP - 6 || y >= BAR_BOTTOM)
            return -1;
        return Math.max(1, Math.min(SEGMENTS, (int) Math.ceil((BAR_BOTTOM - y) / SEGMENT)));
    }

    private boolean set(double mouseX, double mouseY, int button) {
        int col = column(mouseX);
        int value = button == 1 ? (strengthAt(mouseY) >= 0 ? 0 : -1) : strengthAt(mouseY);
        if (col < 0 || value < 0)
            return false;
        if (menu.strength(col) != value) {
            menu.setLocal(col, value);
            send(col * 16 + value);
        }
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if ((button == 0 || button == 1) && set(mouseX, mouseY, button))
            return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if ((button == 0 || button == 1) && set(mouseX, mouseY, button))
            return true;
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x0 = leftPos, y0 = topPos;
        graphics.fill(x0, y0, x0 + imageWidth, y0 + imageHeight, 0xFF000000);
        graphics.fill(x0 + 1, y0 + 1, x0 + imageWidth - 1, y0 + imageHeight - 1, PANEL);
        int current = menu.step();
        for (int i = 0; i < STEPS; i++) {
            int x = x0 + COL_X + i * COL_PITCH;
            int s = menu.strength(i);
            boolean cur = i == current;
            if (cur)
                graphics.fill(x - 1, y0 + BAR_TOP - 3, x + COL_W + 1, y0 + ZERO_BOTTOM + 2, OUTLINE);
            graphics.fill(x, y0 + BAR_TOP - 1, x + COL_W, y0 + BAR_BOTTOM, DARK);
            for (int r = 1; r <= s; r++) {
                int top = y0 + BAR_BOTTOM - r * SEGMENT;
                graphics.fill(x, top, x + COL_W, top + SEGMENT - 1, cur ? LIT_CURRENT : (r > 12 ? LIT : DIM));
            }
            graphics.fill(x, y0 + ZERO_TOP, x + COL_W, y0 + ZERO_BOTTOM, s == 0 ? (cur ? LIT_CURRENT : DIM) : DARK);
            // step number, half size, centred under the column
            String label = String.valueOf(i + 1);
            graphics.pose().pushPose();
            graphics.pose().translate(x + COL_W / 2f - font.width(label) / 4f, y0 + ZERO_BOTTOM + 4, 0);
            graphics.pose().scale(0.5f, 0.5f, 1f);
            graphics.drawString(font, label, 0, 0, cur ? 0xFF000000 : 0xFF555555, false);
            graphics.pose().popPose();
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 6, 0xFF404040, false);
        graphics.drawString(font, Component.translatable("createevenmorerecipes.quartz_sequencer.hint"), 8, 17, 0xFF707070, false);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        int col = column(mouseX);
        double y = mouseY - topPos;
        if (col >= 0 && y >= BAR_TOP - 6 && y < ZERO_BOTTOM)
            graphics.renderTooltip(font, Component.translatable("createevenmorerecipes.quartz_sequencer.tooltip",
                col + 1, menu.strength(col)), mouseX, mouseY);
    }
}

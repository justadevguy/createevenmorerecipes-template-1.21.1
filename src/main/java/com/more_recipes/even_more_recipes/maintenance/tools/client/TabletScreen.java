package com.more_recipes.even_more_recipes.maintenance.tools.client;

import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.more_recipes.even_more_recipes.maintenance.tools.TabletScan;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Maintenance Tablet's report: one row per machine (icon, name, position, speed / cap) with each channel it takes
 * and the time left; rows with something under a minute are red (and outlined in the world by {@link TabletClient}).
 */
public class TabletScreen extends Screen {

    private static final String KEY = "createevenmorerecipes.maintenance.tablet.";
    private static final int WIDTH = 320;
    private static final int ROW = 24;
    private static final int LIST_TOP = 30;

    private final TabletScan scan;
    private int scroll;

    public TabletScreen(TabletScan scan) {
        super(Component.translatable("item.createevenmorerecipes.maintenance_tablet"));
        this.scan = scan;
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int visibleRows() {
        return Math.max(1, (height - LIST_TOP - 30) / ROW);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Mth.clamp(scroll - (int) Math.signum(scrollY), 0, Math.max(0, scan.entries().size() - visibleRows()));
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int x = left();
        int rows = Math.min(visibleRows(), scan.entries().size());
        g.fill(x - 6, 8, x + WIDTH + 6, LIST_TOP + rows * ROW + 16, 0xE0101418);
        g.renderOutline(x - 6, 8, WIDTH + 12, LIST_TOP + rows * ROW + 8, 0xFF6B7A8F);
        int low = 0;
        for (TabletScan.Entry e : scan.entries())
            if (e.low())
                low++;
        g.drawString(font, Component.translatable(KEY + "title", scan.entries().size(), TabletScan.RANGE)
            .withStyle(ChatFormatting.GOLD), x, 14, 0xFFFFFF);
        if (low > 0)
            g.drawString(font, Component.translatable(KEY + "low", low).withStyle(ChatFormatting.RED),
                x + WIDTH - font.width(Component.translatable(KEY + "low", low)), 14, 0xFFFFFF);
        for (int i = 0; i < rows; i++)
            renderRow(g, scan.entries().get(i + scroll), x, LIST_TOP + i * ROW);
        if (scan.entries().size() > rows)
            g.drawCenteredString(font, Component.translatable(KEY + "scroll", scroll + 1, scroll + rows, scan.entries().size())
                .withStyle(ChatFormatting.DARK_GRAY), width / 2, LIST_TOP + rows * ROW + 2, 0xFFFFFF);
    }

    private void renderRow(GuiGraphics g, TabletScan.Entry e, int x, int y) {
        BlockState state = Block.stateById(e.stateId());
        g.renderItem(new ItemStack(state.getBlock()), x, y + 2);
        MutableComponent name = state.getBlock().getName().copy().withStyle(e.low() ? ChatFormatting.RED : ChatFormatting.WHITE);
        g.drawString(font, name, x + 20, y + 1, 0xFFFFFF);
        String at = e.pos().getX() + ", " + e.pos().getY() + ", " + e.pos().getZ();
        g.drawString(font, Component.literal(at).withStyle(ChatFormatting.DARK_GRAY), x + 24 + font.width(name), y + 1, 0xFFFFFF);
        Component speed = Component.translatable(KEY + "speed", Lubrications.formatFactor(e.speed()),
            Lubrications.formatFactor(e.cap())).withStyle(ChatFormatting.AQUA);
        g.drawString(font, speed, x + WIDTH - font.width(speed), y + 1, 0xFFFFFF);
        int cx = x + 20;
        if (e.lube() >= 0)
            cx = chip(g, cx, y + 12, Component.translatable(KEY + "lube"), e.lube(), ChatFormatting.GOLD);
        for (BuffChannel channel : BuffChannel.VALUES) {
            int ticks = channel.ordinal() < e.channels().length ? e.channels()[channel.ordinal()] : -1;
            if (ticks < 0 || ticks == 0 && (channel == BuffChannel.COOLDOWN || channel == BuffChannel.GOVERNOR
                || channel == BuffChannel.HYPER))
                continue;
            cx = chip(g, cx, y + 12, Component.translatable(KEY + "short." + channel.name().toLowerCase(java.util.Locale.ROOT)),
                ticks, channel.color());
        }
    }

    private int chip(GuiGraphics g, int x, int y, Component label, int ticks, ChatFormatting color) {
        MutableComponent text = label.copy().withStyle(ticks > 0 ? color : ChatFormatting.DARK_GRAY);
        if (ticks > 0)
            text.append(Component.literal(" " + MachineBuffs.time(ticks))
                .withStyle(ticks < TabletScan.LOW_TICKS ? ChatFormatting.RED : ChatFormatting.GRAY));
        if (x + font.width(text) > left() + WIDTH)
            return x;
        g.drawString(font, text, x, y, 0xFFFFFF);
        return x + font.width(text) + 6;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

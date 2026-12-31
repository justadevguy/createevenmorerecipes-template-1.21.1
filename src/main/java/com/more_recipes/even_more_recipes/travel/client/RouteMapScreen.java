package com.more_recipes.even_more_recipes.travel.client;

import java.util.List;

import com.more_recipes.even_more_recipes.travel.station.RouteMapPackets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A north-up map of the stations reachable from the one beside a Route Map Table. */
public class RouteMapScreen extends Screen {

    private static final int HALF = 100;
    private static final int[] CHANGE_COLOURS = {0xFF4CB86B, 0xFFE0B93C, 0xFFE07B3C, 0xFFD6503C};

    private final List<RouteMapPackets.Stop> stops;

    private RouteMapScreen(RouteMapPackets.Map data) {
        super(Component.translatable("createevenmorerecipes.station.map"));
        this.stops = data.stops();
    }

    public static void open(RouteMapPackets.Map data) {
        Minecraft.getInstance().setScreen(new RouteMapScreen(data));
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        int x = width / 2;
        int y = height / 2;
        graphics.fill(x - HALF - 10, y - HALF - 10, x + HALF + 10, y + HALF + 10, 0xFF5A3D22);
        graphics.fill(x - HALF - 6, y - HALF - 6, x + HALF + 6, y + HALF + 6, 0xFFE8D9AE);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int far = 16;
        for (RouteMapPackets.Stop stop : stops)
            far = Math.max(far, Math.max(Math.abs(stop.dx()), Math.abs(stop.dz())));
        double scale = (HALF - 14) / (double) far;
        int homeX = screenX(stops.get(0), scale);
        int homeY = screenY(stops.get(0), scale);
        for (int i = 1; i < stops.size(); i++)
            line(graphics, homeX, homeY, screenX(stops.get(i), scale), screenY(stops.get(i), scale), colour(stops.get(i)));
        RouteMapPackets.Stop hovered = null;
        for (int i = stops.size() - 1; i >= 0; i--) {
            RouteMapPackets.Stop stop = stops.get(i);
            int x = screenX(stop, scale);
            int y = screenY(stop, scale);
            int size = i == 0 ? 4 : 3;
            graphics.fill(x - size, y - size, x + size, y + size, 0xFF2A2018);
            graphics.fill(x - size + 1, y - size + 1, x + size - 1, y + size - 1, i == 0 ? 0xFF3C7BD6 : colour(stop));
            if (stops.size() <= 12 || i == 0)
                graphics.drawString(font, stop.name(), x - font.width(stop.name()) / 2, y + size + 1, 0xFF2A2018, false);
            if (Math.abs(mouseX - x) <= size + 1 && Math.abs(mouseY - y) <= size + 1)
                hovered = stop;
        }
        graphics.drawString(font, "N", width / 2 - 3, height / 2 - HALF - 3, 0xFFD6503C, false);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - HALF - 22, 0xFFFFFF);
        if (hovered != null)
            graphics.renderTooltip(font, List.of(
                Component.literal(hovered.name()).getVisualOrderText(),
                Component.translatable("createevenmorerecipes.station.map_row", hovered.blocks(), hovered.changes())
                    .getVisualOrderText()), mouseX, mouseY);
    }

    private int screenX(RouteMapPackets.Stop stop, double scale) {
        return width / 2 + (int) Math.round(stop.dx() * scale);
    }

    private int screenY(RouteMapPackets.Stop stop, double scale) {
        return height / 2 + (int) Math.round(stop.dz() * scale);
    }

    private static int colour(RouteMapPackets.Stop stop) {
        return CHANGE_COLOURS[Math.min(stop.changes(), CHANGE_COLOURS.length - 1)];
    }

    private static void line(GuiGraphics graphics, int x1, int y1, int x2, int y2, int colour) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        for (int i = 0; i <= steps; i++) {
            int x = x1 + (x2 - x1) * i / Math.max(1, steps);
            int y = y1 + (y2 - y1) * i / Math.max(1, steps);
            graphics.fill(x, y, x + 1, y + 1, colour);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

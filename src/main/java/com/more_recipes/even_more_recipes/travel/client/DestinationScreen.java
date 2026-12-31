package com.more_recipes.even_more_recipes.travel.client;

import com.more_recipes.even_more_recipes.travel.RiderPackets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** A list of reachable stations as buttons, eight to a page. */
public class DestinationScreen extends Screen {

    private static final int PER_PAGE = 8;

    private final RiderPackets.Open data;
    private int page;

    private DestinationScreen(RiderPackets.Open data) {
        super(Component.translatable("createevenmorerecipes.travel.picker", data.name()));
        this.data = data;
    }

    public static void open(RiderPackets.Open data) {
        Minecraft.getInstance().setScreen(new DestinationScreen(data));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int top = height / 2 - 100;
        int from = page * PER_PAGE;
        for (int i = from; i < Math.min(from + PER_PAGE, data.destinations().size()); i++) {
            RiderPackets.Destination stop = data.destinations().get(i);
            Component row = stop.changes() == 0
                ? Component.translatable("createevenmorerecipes.travel.picker_row", stop.name(), stop.blocks())
                : Component.translatable("createevenmorerecipes.travel.picker_row_change", stop.name(), stop.blocks(), stop.changes());
            addRenderableWidget(Button.builder(row,
                button -> {
                    PacketDistributor.sendToServer(new RiderPackets.Ride(data.station(), stop.pos()));
                    onClose();
                }).bounds(x, top + 22 * (i - from), 200, 20).build());
        }
        if (data.destinations().size() > PER_PAGE) {
            int pages = (data.destinations().size() + PER_PAGE - 1) / PER_PAGE;
            addRenderableWidget(Button.builder(Component.literal("<"), button -> turn(pages - 1, pages))
                .bounds(x, top + 22 * PER_PAGE, 98, 20).build());
            addRenderableWidget(Button.builder(Component.literal(">"), button -> turn(1, pages))
                .bounds(x + 102, top + 22 * PER_PAGE, 98, 20).build());
        }
    }

    private void turn(int step, int pages) {
        page = (page + step) % pages;
        rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 114, 0xFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

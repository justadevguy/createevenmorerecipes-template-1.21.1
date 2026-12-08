package com.more_recipes.even_more_recipes.smart_pump.client;

import com.more_recipes.even_more_recipes.smart_pump.RedstoneMode;
import com.more_recipes.even_more_recipes.smart_pump.SmartPumpBlockEntity;
import com.more_recipes.even_more_recipes.smart_pump.SmartPumpPackets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The Smart Mechanical Pump's settings: invert the fluid filter, the redstone rule, and the three numbers (flow limit
 * of Limited mode, batch of Metered mode, target of Stock Demand mode). No container; the settings are sent when the
 * screen closes. The filter, demand item and mode are the pump's value boxes in the world.
 */
public class SmartPumpScreen extends Screen {

    private static final String K = "createevenmorerecipes.smart_pump.screen.";
    private static final int WIDTH = 220;
    private static final int ROW = 22;

    private final BlockPos pos;
    private boolean invert;
    private RedstoneMode redstone;
    private int maxRate = 1;
    private boolean valid;

    private Button invertButton;
    private Button redstoneButton;
    private EditBox flowBox;
    private EditBox batchBox;
    private EditBox targetBox;

    /** Opens the screen for the pump at {@code pos} (client only). */
    public static void open(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(pos) instanceof SmartPumpBlockEntity)
            mc.setScreen(new SmartPumpScreen(pos));
    }

    private SmartPumpScreen(BlockPos pos) {
        super(Component.translatable(K + "title"));
        this.pos = pos;
    }

    private SmartPumpBlockEntity pump() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.level.getBlockEntity(pos) instanceof SmartPumpBlockEntity pump ? pump : null;
    }

    @Override
    protected void init() {
        SmartPumpBlockEntity pump = pump();
        if (pump == null) {
            onClose();
            return;
        }
        valid = true;
        invert = pump.isInvert();
        redstone = pump.getRedstoneMode();
        maxRate = pump.maxRate();

        int left = (width - WIDTH) / 2;
        int top = height / 2 - 84;
        invertButton = addRenderableWidget(Button.builder(invertText(), b -> {
            invert = !invert;
            b.setMessage(invertText());
        }).bounds(left, top + 12, WIDTH, 20).build());
        redstoneButton = addRenderableWidget(Button.builder(redstoneText(), b -> {
            redstone = redstone.next();
            b.setMessage(redstoneText());
        }).bounds(left, top + 12 + ROW, WIDTH, 20).build());

        flowBox = numberBox(left, top + 12 + 2 * ROW + 22, pump.getFlowLimit(), 7);
        batchBox = numberBox(left, top + 12 + 2 * ROW + 52, pump.getMeterBatch(), 5);
        targetBox = numberBox(left, top + 12 + 2 * ROW + 82, pump.getDemandTarget(), 6);

        addRenderableWidget(Button.builder(Component.translatable(K + "done"), b -> onClose())
            .bounds(left, top + 12 + 2 * ROW + 104, WIDTH, 20).build());
    }

    private EditBox numberBox(int left, int y, int value, int maxLength) {
        EditBox box = new EditBox(font, left, y, WIDTH, 16, Component.empty());
        box.setMaxLength(maxLength);
        box.setFilter(s -> s.matches("\\d*"));
        box.setValue(String.valueOf(value));
        return addRenderableWidget(box);
    }

    private Component invertText() {
        return Component.translatable(K + "invert", Component.translatable(K + (invert ? "on" : "off")));
    }

    private Component redstoneText() {
        return Component.translatable(K + "redstone", Component.translatable(redstone.langKey()));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int left = (width - WIDTH) / 2;
        int top = height / 2 - 84;
        graphics.drawCenteredString(font, title, width / 2, top, 0xFFFFFF);
        graphics.drawString(font, Component.translatable(K + "flow_limit", maxRate), left, flowBox.getY() - 10, 0xA0A0A0);
        graphics.drawString(font, Component.translatable(K + "meter_batch", SmartPumpBlockEntity.MAX_METER_BATCH),
            left, batchBox.getY() - 10, 0xA0A0A0);
        graphics.drawString(font, Component.translatable(K + "demand_target", SmartPumpBlockEntity.MAX_DEMAND_TARGET),
            left, targetBox.getY() - 10, 0xA0A0A0);
    }

    private static int parse(EditBox box, int min, int max, int fallback) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(box.getValue().trim())));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    public void removed() {
        super.removed();
        SmartPumpBlockEntity pump = valid ? pump() : null;
        if (pump == null)
            return;
        PacketDistributor.sendToServer(new SmartPumpPackets.Configure(pos, invert, redstone.ordinal(),
            parse(flowBox, 1, maxRate, pump.getFlowLimit()),
            parse(batchBox, 1, SmartPumpBlockEntity.MAX_METER_BATCH, pump.getMeterBatch()),
            parse(targetBox, 1, SmartPumpBlockEntity.MAX_DEMAND_TARGET, pump.getDemandTarget())));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

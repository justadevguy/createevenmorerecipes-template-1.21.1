package com.more_recipes.even_more_recipes.kinetic.goggles.client;

import java.util.List;
import java.util.Locale;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.kinetic.goggles.GogglesPackets.NetworkGraph;
import com.more_recipes.even_more_recipes.kinetic.goggles.GogglesPackets.WatchNetwork;
import com.more_recipes.even_more_recipes.kinetic.goggles.KineticGoggles;
import com.more_recipes.even_more_recipes.kinetic.goggles.NetworkWatch;
import com.more_recipes.even_more_recipes.kinetic.stats.KineticNetworkStats;
import com.more_recipes.even_more_recipes.kinetic.stats.KineticNetworkStats.Consumer;
import com.more_recipes.even_more_recipes.kinetic.stats.KineticNetworkStats.Snapshot;
import com.more_recipes.even_more_recipes.kinetic.storage.AccumulatorKind;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.equipment.goggles.GoggleOverlayRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBox;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.simibubi.create.infrastructure.config.CClient;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.gui.element.BoxElement;
import net.createmod.catnip.outliner.Outliner;
import net.createmod.catnip.theme.Color;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Client side of the Kinetic Goggles: the worn 3D model, the watch request (once per second while looking at a
 * kinetic block with the goggles on) and the power graph panel. The panel is a GUI layer that sits on the opposite
 * side of the crosshair from Create's goggle tooltip, mirrored through Create's own overlay offsets. It only does
 * work while the goggles are worn and a kinetic block is targeted, and only draws a cached server answer.
 */
public final class KineticGogglesClient {

    /** The 3D goggles drawn on the head (a steel copy of Create's partial). */
    public static final PartialModel WORN_MODEL = PartialModel.of(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/kinetic_goggles"));

    /** Ticks between two watch requests. */
    private static final int REQUEST_TICKS = 20;
    /** Ticks the panel takes to slide in. */
    private static final int FADE_TICKS = 8;

    private static final String KEY = "createevenmorerecipes.kinetic_goggles.hud.";

    // ---- state --------------------------------------------------------------------------------------------------

    /** The last answer, with the game tick it arrived. */
    private record Cached(NetworkGraph graph, Snapshot snapshot) {}

    private static Cached cached;
    private static int ticksSinceRequest = REQUEST_TICKS;
    /** Ticks the player has been looking at a kinetic block through the goggles (drives the slide-in). */
    private static int lookTicks;
    /** The kinetic block currently targeted with the goggles on, or null. */
    private static BlockPos target;
    private static long targetNetwork;
    private static boolean targetHasNetwork;

    private KineticGogglesClient() {}

    // ---- hooks --------------------------------------------------------------------------------------------------

    /** Client mod construction: the partial exists before models load, and the item swaps to the 3D model on a head. */
    public static void init() {
        CreateClient.MODEL_SWAPPER.getCustomItemModels().register(KineticGoggles.ITEM.getId(), KineticGogglesModel::new);
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(KineticGogglesClient::registerLayers);
        NeoForge.EVENT_BUS.addListener(KineticGogglesClient::onClientTick);
    }

    private static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR,
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "kinetic_goggles_graph"),
            KineticGogglesClient::renderPanel);
    }

    /** Server answer (called on the main thread). */
    public static void accept(NetworkGraph graph) {
        cached = new Cached(graph, graph.snapshot());
    }

    // ---- watching -----------------------------------------------------------------------------------------------

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        target = null;
        if (mc.player == null || mc.level == null || !KineticGoggles.isWearing(mc.player)
            || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            lookTicks = 0;
            if (mc.player == null || !KineticGoggles.isWearing(mc.player))
                cached = null;
            return;
        }
        BlockPos pos = GoggleOverlayRenderer.proxiedOverlayPosition(mc.level, hit.getBlockPos());
        if (!(mc.level.getBlockEntity(pos) instanceof KineticBlockEntity be)) {
            lookTicks = 0;
            return;
        }
        target = pos;
        targetHasNetwork = be.hasNetwork();
        targetNetwork = targetHasNetwork ? be.network : 0;
        lookTicks++;
        if (ticksSinceRequest < REQUEST_TICKS)
            ticksSinceRequest++;
        if (ticksSinceRequest >= REQUEST_TICKS && targetHasNetwork) {
            ticksSinceRequest = 0;
            PacketDistributor.sendToServer(new WatchNetwork(pos));
        }
    }

    // ---- drawing ------------------------------------------------------------------------------------------------

    private static final int GRAPH_HEIGHT = 36;
    private static final int MIN_WIDTH = 120;
    private static final int LINE_AQUA = 0xFF55FFFF;
    private static final int LINE_RED = 0xFFFF5555;

    private static void renderPanel(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (target == null || cached == null || mc.options.hideGui || mc.gameMode == null
            || mc.gameMode.getPlayerMode() == GameType.SPECTATOR)
            return;
        // Same rule as Create's tooltip: a value box being edited hides the overlay.
        for (Outliner.OutlineEntry entry : Outliner.getInstance().getOutlines().values()) {
            if (entry.isAlive() && entry.getOutline() instanceof ValueBox box && !box.isPassive)
                return;
        }
        NetworkGraph graph = cached.graph();
        // The answer is for a network: any block of it will do, and otherwise it has to be for this very block.
        if (!(targetHasNetwork && targetNetwork == graph.networkId()) && !target.equals(graph.pos()))
            return;

        Font font = mc.font;
        Snapshot s = cached.snapshot();

        // ---- content ---------------------------------------------------------------------------------------------
        float usage = s.usage();
        ChatFormatting usageColour = s.overstressed() ? ChatFormatting.RED : usage >= .9f ? ChatFormatting.GOLD : ChatFormatting.AQUA;
        Component title = Component.literal("    ").append(Component.translatable(KEY + "title")).withStyle(ChatFormatting.GRAY);
        Component usageLine = Component.translatable(KEY + "usage",
            Component.literal(percent(usage)).withStyle(usageColour)).withStyle(ChatFormatting.GRAY);
        Component stressLine = Component.translatable(KEY + "stress",
            Component.literal(su(s.stress())).withStyle(ChatFormatting.AQUA),
            Component.literal(su(s.capacity())).withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.GRAY);
        Component startLabel = Component.translatable(KEY + "start", NetworkWatch.WINDOW).withStyle(ChatFormatting.DARK_GRAY);
        Component nowLabel = Component.translatable(KEY + "now").withStyle(ChatFormatting.DARK_GRAY);
        Component topHeader = Component.translatable(KEY + "top").withStyle(ChatFormatting.GRAY);
        Component storedLine = s.accumulators() > 0
            ? Component.translatable(KEY + "stored", Component.literal(percent(s.storedFraction())).withStyle(ChatFormatting.AQUA),
                Component.literal(String.format(Locale.ROOT, "%,.0f", AccumulatorKind.suMinutes(s.stored()))).withStyle(ChatFormatting.AQUA),
                Component.literal(String.format(Locale.ROOT, "%,.0f", AccumulatorKind.suMinutes(s.storage()))).withStyle(ChatFormatting.AQUA))
                .withStyle(ChatFormatting.GRAY)
            : null;

        int width = MIN_WIDTH;
        for (Component c : List.of(title, usageLine, stressLine, topHeader))
            width = Math.max(width, font.width(c));
        if (storedLine != null)
            width = Math.max(width, font.width(storedLine));
        List<Consumer> top = s.topConsumers();
        Component[] names = new Component[top.size()];
        Component[] values = new Component[top.size()];
        for (int i = 0; i < names.length; i++) {
            names[i] = Component.literal("  ").append(top.get(i).block().getName()).withStyle(ChatFormatting.DARK_GRAY);
            values[i] = Component.literal(su(top.get(i).stress()) + " su").withStyle(ChatFormatting.AQUA);
            width = Math.max(width, font.width(names[i]) + 8 + font.width(values[i]));
        }

        int yUsage = 12, yStress = 22, yGraph = 34, yLabels = yGraph + GRAPH_HEIGHT + 2;
        int end = yLabels + 8;
        int yTop = end + 4;
        if (names.length > 0)
            end = yTop + 10 * names.length + 8;
        int yStored = end + 4;
        if (storedLine != null)
            end = yStored + 8;
        int height = end;

        // ---- placement: opposite side of the crosshair from Create's tooltip -----------------------------------
        CClient cfg = AllConfigs.client();
        int screenW = g.guiWidth(), screenH = g.guiHeight();
        int offX = cfg.overlayOffsetX.get(), offY = cfg.overlayOffsetY.get();
        int left = offX >= 0 ? screenW / 2 - offX - 12 - width : screenW / 2 - offX + 12;
        int top0 = screenH / 2 + offY - 12;
        left = Mth.clamp(left, 8, Math.max(8, screenW - width - 8));
        top0 = Mth.clamp(top0, 8, Math.max(8, screenH - height - 8));

        float fade = Mth.clamp((lookTicks + delta.getGameTimeDeltaPartialTick(false)) / FADE_TICKS, 0, 1);
        Color bg = useCustom(cfg) ? new Color(cfg.overlayBackgroundColor.get()) : BoxElement.COLOR_VANILLA_BACKGROUND.scaleAlpha(.75f);
        Color borderTop = useCustom(cfg) ? new Color(cfg.overlayBorderColorTop.get()) : BoxElement.COLOR_VANILLA_BORDER.getFirst().copy();
        Color borderBottom = useCustom(cfg) ? new Color(cfg.overlayBorderColorBot.get()) : BoxElement.COLOR_VANILLA_BORDER.getSecond().copy();

        PoseStack pose = g.pose();
        pose.pushPose();
        // Slides in from the side it sits on, like Create's tooltip.
        pose.translate(Math.pow(1 - fade, 3) * -Math.signum(offX + .5f) * 8, 0, 400);

        drawBox(g, left, top0, width, height, scale(bg.getRGB(), fade), scale(borderTop.getRGB(), fade), scale(borderBottom.getRGB(), fade));

        // Create draws its goggles icon over the tooltip's top-left corner, over the indented first line.
        g.renderItem(new ItemStack(KineticGoggles.ITEM.get()), left - 2, top0 - 4);

        g.drawString(font, title, left, top0, 0xFFFFFF, true);
        g.drawString(font, usageLine, left, top0 + yUsage, 0xFFFFFF, true);
        g.drawString(font, stressLine, left, top0 + yStress, 0xFFFFFF, true);
        drawGraph(g, font, graph, left, top0 + yGraph, width);
        g.drawString(font, startLabel, left, top0 + yLabels, 0xFFFFFF, true);
        g.drawString(font, nowLabel, left + width - font.width(nowLabel), top0 + yLabels, 0xFFFFFF, true);
        if (names.length > 0) {
            g.drawString(font, topHeader, left, top0 + yTop, 0xFFFFFF, true);
            for (int i = 0; i < names.length; i++) {
                int ly = top0 + yTop + 10 + 10 * i;
                g.drawString(font, names[i], left, ly, 0xFFFFFF, true);
                g.drawString(font, values[i], left + width - font.width(values[i]), ly, 0xFFFFFF, true);
            }
        }
        if (storedLine != null)
            g.drawString(font, storedLine, left, top0 + yStored, 0xFFFFFF, true);
        pose.popPose();
    }

    private static boolean useCustom(CClient cfg) {
        return cfg.overlayCustomColor.get();
    }

    /** Multiplies an ARGB colour's alpha. */
    private static int scale(int argb, float factor) {
        int alpha = Math.round((argb >>> 24) * factor);
        return (alpha << 24) | (argb & 0xFFFFFF);
    }

    /** Create's tooltip box (RemovedGuiUtils.drawHoveringText) around content at (x, y) of the given size. */
    private static void drawBox(GuiGraphics g, int x, int y, int w, int h, int bg, int borderStart, int borderEnd) {
        g.fillGradient(x - 3, y - 4, x + w + 3, y - 3, 0, bg, bg);
        g.fillGradient(x - 3, y + h + 3, x + w + 3, y + h + 4, 0, bg, bg);
        g.fillGradient(x - 3, y - 3, x + w + 3, y + h + 3, 0, bg, bg);
        g.fillGradient(x - 4, y - 3, x - 3, y + h + 3, 0, bg, bg);
        g.fillGradient(x + w + 3, y - 3, x + w + 4, y + h + 3, 0, bg, bg);
        g.fillGradient(x - 3, y - 2, x - 2, y + h + 2, 0, borderStart, borderEnd);
        g.fillGradient(x + w + 2, y - 2, x + w + 3, y + h + 2, 0, borderStart, borderEnd);
        g.fillGradient(x - 3, y - 3, x + w + 3, y - 2, 0, borderStart, borderStart);
        g.fillGradient(x - 3, y + h + 2, x + w + 3, y + h + 3, 0, borderEnd, borderEnd);
    }

    /**
     * Usage over the last minute, one column per second, newest at the right. The 100% line is dashed, the part of
     * the graph above it is tinted red and so is any usage above it.
     */
    private static void drawGraph(GuiGraphics g, Font font, NetworkGraph graph, int x, int y, int w) {
        int h = GRAPH_HEIGHT;
        int slots = NetworkWatch.WINDOW;
        int n = graph.capacity().length;
        float[] usage = new float[n];
        float peak = 0;
        for (int i = 0; i < n; i++) {
            usage[i] = KineticNetworkStats.usage(graph.capacity()[i], graph.stress()[i]);
            peak = Math.max(peak, Float.isInfinite(usage[i]) ? 4f : usage[i]);
        }
        float scaleMax = Mth.clamp(peak * 1.05f, 1.25f, 4f);
        int y100 = y + h - Math.round(h / scaleMax);

        g.fill(x, y, x + w, y + h, 0x50000000);
        g.fill(x, y, x + w, y100, 0x30FF4040);
        for (int dx = 0; dx < w; dx += 4)
            g.fill(x + dx, y100, Math.min(x + dx + 2, x + w), y100 + 1, 0xA0FF6060);
        if (y100 - 6 >= y) {
            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(x + 2, y100 - 6, 0);
            pose.scale(.5f, .5f, 1);
            g.drawString(font, "100%", 0, 0, 0xFFFF8080, false);
            pose.popPose();
        }

        int prevY = -1;
        for (int i = 0; i < n; i++) {
            int slot = slots - n + i;
            int x0 = x + Math.round(slot * (float) w / slots), x1 = x + Math.round((slot + 1) * (float) w / slots);
            float u = Float.isInfinite(usage[i]) ? scaleMax : Math.min(usage[i], scaleMax);
            int py = y + h - Math.round(u / scaleMax * h);
            py = Mth.clamp(py, y, y + h - 1);
            int base = Math.max(py, y100);
            g.fill(x0, base, x1, y + h, 0x4055FFFF);
            if (py < y100)
                g.fill(x0, py, x1, y100, 0xA0FF4040);
            int line = usage[i] > 1 ? LINE_RED : LINE_AQUA;
            g.fill(x0, py, x1, py + 1, line);
            if (prevY >= 0 && prevY != py)
                g.fill(x0, Math.min(py, prevY), x0 + 1, Math.max(py, prevY) + 1, line);
            prevY = py;
        }
        // Axes
        g.fill(x, y + h, x + w, y + h + 1, 0xFF555555);
        g.fill(x - 1, y, x, y + h + 1, 0xFF555555);
    }

    private static String percent(float fraction) {
        return Float.isInfinite(fraction) ? "∞" : String.format(Locale.ROOT, "%.0f%%", fraction * 100);
    }

    private static String su(float value) {
        return String.format(Locale.ROOT, "%,.0f", value);
    }
}

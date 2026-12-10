package com.more_recipes.even_more_recipes.maintenance.tools.client;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.maintenance.tools.MaintenanceTools;
import com.more_recipes.even_more_recipes.maintenance.tools.TabletScan;

import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Client side of B8a: the Kit's chest screen, the Tablet's report screen and its outlines. */
public final class TabletClient {

    /** How long flagged machines stay outlined (ticks). */
    public static final int OUTLINE_TICKS = 200;

    private static final List<BlockPos> OUTLINED = new ArrayList<>();
    private static int outlineTicks;

    private TabletClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(TabletClient::registerScreens);
        NeoForge.EVENT_BUS.addListener(TabletClient::onClientTick);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(MaintenanceTools.KIT_MENU.get(), ContainerScreen::new);
    }

    /** From the scan packet's handler. */
    public static void accept(TabletScan scan) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            OUTLINED.clear();
            for (TabletScan.Entry entry : scan.entries())
                if (entry.low())
                    OUTLINED.add(entry.pos());
            outlineTicks = OUTLINED.isEmpty() ? 0 : OUTLINE_TICKS;
            mc.setScreen(new TabletScreen(scan));
        });
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        if (outlineTicks <= 0)
            return;
        outlineTicks--;
        for (BlockPos pos : OUTLINED)
            Outliner.getInstance().showAABB("cemr_tablet_" + pos.asLong(), new AABB(pos))
                .colored(0xFF5555).lineWidth(1 / 16f);
        if (outlineTicks == 0)
            OUTLINED.clear();
    }
}

package com.more_recipes.even_more_recipes.network.monitor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import com.more_recipes.even_more_recipes.network.port.ProductionPortBlockEntity;
import com.more_recipes.even_more_recipes.network.port.ProductionPorts;
import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.packagerLink.RequestPromise;
import com.simibubi.create.content.logistics.packagerLink.RequestPromiseQueue;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.ValueListDisplaySource;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.createmod.catnip.data.IntAttached;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * What a Display Link on a Network Monitor shows, picked by its Mode:
 * <ul>
 * <li>Production Ports: each port on the network, items it sent in the last minute, its product and status;</li>
 * <li>Orders: items ordered and not yet arrived, from Factory Gauges and Production Ports alike;</li>
 * <li>Summary: stock, item types, linked inventories, ports (and how many wait for stock), items on the way.</li>
 * </ul>
 */
public class NetworkMonitorDisplaySource extends ValueListDisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.network_monitor.";

    @Override
    protected Stream<IntAttached<MutableComponent>> provideEntries(DisplayLinkContext context, int maxRows) {
        if (!(context.getSourceBlockEntity() instanceof NetworkMonitorBlockEntity monitor))
            return Stream.empty();
        UUID network = monitor.network();
        return (switch (context.sourceConfig().getInt("Mode")) {
            case 1 -> orders(network);
            case 2 -> summary(network);
            default -> ports(network);
        }).stream().limit(maxRows);
    }

    public static List<IntAttached<MutableComponent>> ports(UUID network) {
        List<IntAttached<MutableComponent>> entries = new ArrayList<>();
        for (ProductionPortBlockEntity port : ProductionPorts.on(network)) {
            ItemStack product = port.product();
            MutableComponent name = product.isEmpty()
                ? Component.translatable(KEY + "no_product")
                : product.getHoverName().copy();
            name.append(" - ").append(Component.translatable(
                "createevenmorerecipes.production_port.status." + port.status().name().toLowerCase()));
            entries.add(IntAttached.with(port.producedLastMinute(), name));
        }
        entries.sort(Comparator.comparingInt((IntAttached<MutableComponent> e) -> e.getFirst()).reversed());
        return entries;
    }

    public static List<IntAttached<MutableComponent>> orders(UUID network) {
        InventorySummary pending = new InventorySummary();
        RequestPromiseQueue queue = Create.LOGISTICS.getQueuedPromises(network);
        if (queue != null)
            for (RequestPromise promise : queue.flatten(false))
                pending.add(promise.promisedStack.stack, promise.promisedStack.count);
        for (ProductionPortBlockEntity port : ProductionPorts.on(network))
            for (RequestPromise promise : port.promises())
                pending.add(promise.promisedStack.stack, promise.promisedStack.count);
        List<IntAttached<MutableComponent>> entries = new ArrayList<>();
        for (BigItemStack stack : pending.getStacksByCount())
            entries.add(IntAttached.with(stack.count, stack.stack.getHoverName().copy()));
        return entries;
    }

    public static List<IntAttached<MutableComponent>> summary(UUID network) {
        InventorySummary stock = LogisticsManager.getSummaryOfNetwork(network, false);
        List<ProductionPortBlockEntity> ports = ProductionPorts.on(network);
        int waiting = 0;
        int onTheWay = 0;
        int made = 0;
        for (ProductionPortBlockEntity port : ports) {
            if (port.status() == ProductionPortBlockEntity.Status.MISSING)
                waiting++;
            for (RequestPromise promise : port.promises())
                onTheWay += promise.promisedStack.count;
            made += port.producedLastMinute();
        }
        RequestPromiseQueue queue = Create.LOGISTICS.getQueuedPromises(network);
        if (queue != null)
            for (RequestPromise promise : queue.flatten(false))
                onTheWay += promise.promisedStack.count;
        return List.of(
            IntAttached.with(stock.getTotalCount(), Component.translatable(KEY + "stock")),
            IntAttached.with(stock.getStacks().size(), Component.translatable(KEY + "item_types")),
            IntAttached.with(stock.contributingLinks, Component.translatable(KEY + "links")),
            IntAttached.with(ports.size(), Component.translatable(KEY + "ports")),
            IntAttached.with(waiting, Component.translatable(KEY + "waiting")),
            IntAttached.with(onTheWay, Component.translatable(KEY + "on_the_way")),
            IntAttached.with(made, Component.translatable(KEY + "made")));
    }

    @Override
    protected boolean valueFirst() {
        return true;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 40;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        if (isFirstLine) {
            addFullNumberConfig(builder);
            return;
        }
        builder.addSelectionScrollInput(0, 120, (si, label) -> si
            .forOptions(List.of(Component.translatable(KEY + "mode.ports"), Component.translatable(KEY + "mode.orders"),
                Component.translatable(KEY + "mode.summary")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}

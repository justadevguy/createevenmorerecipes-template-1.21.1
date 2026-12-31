package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.more_recipes.even_more_recipes.supply.FluidStock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.filter.FilterItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Gauge Station: a Restock Station whose order is read from the Factory Gauges mounted on it (item and target amount
 * of every gauge; the network and address of the first one, gauges of other networks are ignored). Mounted here the
 * gauges are not on a Packager and feed no other gauge, so Create itself orders nothing for them.
 */
public class GaugeStationBlockEntity extends RestockStationBlockEntity {

    private List<TrolleyOrder.Line> lastLines = List.of();

    public GaugeStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The active gauges mounted on this block that have an item and an amount. */
    private List<FactoryPanelBehaviour> gauges() {
        List<FactoryPanelBehaviour> gauges = new ArrayList<>();
        if (level == null)
            return gauges;
        for (Direction side : Direction.values()) {
            BlockPos at = worldPosition.relative(side);
            if (!level.isLoaded(at) || !(level.getBlockEntity(at) instanceof FactoryPanelBlockEntity panels)
                || FactoryPanelBlock.connectedDirection(panels.getBlockState()) != side)
                continue;
            for (FactoryPanelBehaviour gauge : panels.panels.values())
                if (gauge.isActive() && !gauge.getFilter().isEmpty() && !(gauge.getFilter().getItem() instanceof FilterItem)
                    && !FluidStock.is(gauge.getFilter()) && gauge.getAmount() > 0)
                    gauges.add(gauge);
        }
        return gauges;
    }

    @Override
    protected TrolleyOrder order() {
        UUID network = null;
        TrolleyOrder order = TrolleyOrder.EMPTY;
        for (FactoryPanelBehaviour gauge : gauges()) {
            if (network == null)
                network = gauge.network;
            if (network == null || !network.equals(gauge.network))
                continue;
            ItemStack item = gauge.getFilter();
            TrolleyOrder next = order.with(item, gauge.getAmount() * (gauge.upTo ? 1 : item.getMaxStackSize()));
            if (next != null)
                order = next;
        }
        if (!order.lines().equals(lastLines)) {
            lastLines = order.lines();
            resetStock();
        }
        return new TrolleyOrder(Optional.ofNullable(network), order.lines());
    }

    @Override
    protected String ticketAddress() {
        for (FactoryPanelBehaviour gauge : gauges())
            if (!gauge.recipeAddress.isBlank())
                return gauge.recipeAddress;
        return "";
    }

    @Override
    protected List<Component> ticketLines() {
        List<Component> lines = new ArrayList<>();
        TrolleyOrder order = order();
        if (order.lines().isEmpty())
            lines.add(Component.translatable("createevenmorerecipes.trolley.gauge.none").withStyle(ChatFormatting.DARK_GRAY));
        for (TrolleyOrder.Line line : order.lines())
            lines.add(Component.translatable("createevenmorerecipes.trolley.order_ticket.line", line.count(), line.item().getHoverName())
                .withStyle(ChatFormatting.GRAY));
        String address = ticketAddress();
        if (!address.isEmpty())
            lines.add(Component.translatable("createevenmorerecipes.logistics2.tube.last", address).withStyle(ChatFormatting.AQUA));
        return lines;
    }
}

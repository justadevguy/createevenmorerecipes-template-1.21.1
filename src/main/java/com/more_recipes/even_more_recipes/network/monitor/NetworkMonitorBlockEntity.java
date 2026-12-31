package com.more_recipes.even_more_recipes.network.monitor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.ChatFormatting;
import com.more_recipes.even_more_recipes.supply.FluidStock;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Holds the network the monitor watches. The item stores it as {@code Freq}, as Create's linked items do. */
public class NetworkMonitorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** A sample every 10 seconds, half an hour kept. */
    public static final int INTERVAL = 200;
    public static final int SAMPLES = 180;

    private UUID network;
    private final List<Integer> in = new ArrayList<>();
    private final List<Integer> out = new ArrayList<>();
    private final List<Integer> levels = new ArrayList<>();
    private ItemStack watched = ItemStack.EMPTY;
    private InventorySummary previous;
    private int timer;
    private int inPerMinute;
    private int outPerMinute;

    public NetworkMonitorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        network = UUID.randomUUID();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public UUID network() {
        return network;
    }

    public void tune(UUID network) {
        this.network = network;
        previous = null;
        in.clear();
        out.clear();
        levels.clear();
        inPerMinute = outPerMinute = 0;
        notifyUpdate();
    }

    /** The stack whose level the graph draws; asking for it again stops it. */
    public void watch(ItemStack stack) {
        watched = ItemStack.isSameItemSameComponents(stack, watched) ? ItemStack.EMPTY : stack.copyWithCount(1);
        levels.clear();
        notifyUpdate();
    }

    public int inPerMinute() {
        return inPerMinute;
    }

    public int outPerMinute() {
        return outPerMinute;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || ++timer % INTERVAL != 0)
            return;
        sample();
    }

    /** Items (not fluids) that arrived at and left the network since the last sample. */
    private void sample() {
        InventorySummary now = LogisticsManager.getSummaryOfNetwork(network, false).copy();
        InventorySummary before = previous;
        previous = now;
        if (before == null)
            return;
        long arrived = 0;
        long left = 0;
        for (BigItemStack entry : now.getStacks())
            if (!FluidStock.is(entry.stack))
                arrived += Math.max(0, entry.count - before.getCountOf(entry.stack));
        for (BigItemStack entry : before.getStacks())
            if (!FluidStock.is(entry.stack))
                left += Math.max(0, entry.count - now.getCountOf(entry.stack));
        push(in, (int) Math.min(Integer.MAX_VALUE, arrived));
        push(out, (int) Math.min(Integer.MAX_VALUE, left));
        if (!watched.isEmpty())
            push(levels, now.getCountOf(watched));
        int perMinute = 1200 / INTERVAL;
        inPerMinute = in.subList(Math.max(0, in.size() - perMinute), in.size()).stream().mapToInt(Integer::intValue).sum();
        outPerMinute = out.subList(Math.max(0, out.size() - perMinute), out.size()).stream().mapToInt(Integer::intValue).sum();
        setChanged();
        sendData();
    }

    private static void push(List<Integer> list, int value) {
        list.add(value);
        if (list.size() > SAMPLES)
            list.remove(0);
    }

    /** The graph's data for the screen. */
    public void history(CompoundTag tag) {
        tag.putIntArray("In", in);
        tag.putIntArray("Out", out);
        tag.putIntArray("Level", levels);
        if (!watched.isEmpty())
            tag.put("Watched", watched.save(level.registryAccess()));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(
            "createevenmorerecipes.network_monitor.throughput", inPerMinute, outPerMinute)
            .withStyle(ChatFormatting.GRAY)));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putUUID("Freq", network);
        tag.putInt("InPerMinute", inPerMinute);
        tag.putInt("OutPerMinute", outPerMinute);
        if (!clientPacket) {
            tag.putIntArray("In", in);
            tag.putIntArray("Out", out);
            tag.putIntArray("Level", levels);
            if (!watched.isEmpty())
                tag.put("Watched", watched.save(registries));
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.hasUUID("Freq"))
            network = tag.getUUID("Freq");
        inPerMinute = tag.getInt("InPerMinute");
        outPerMinute = tag.getInt("OutPerMinute");
        if (!clientPacket) {
            fill(in, tag.getIntArray("In"));
            fill(out, tag.getIntArray("Out"));
            fill(levels, tag.getIntArray("Level"));
            watched = ItemStack.parseOptional(registries, tag.getCompound("Watched"));
        }
    }

    private static void fill(List<Integer> list, int[] values) {
        list.clear();
        for (int value : values)
            list.add(value);
    }
}

package com.more_recipes.even_more_recipes.kinetic.monitor;

import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.kinetic.stats.KineticNetworkHistory;
import com.more_recipes.even_more_recipes.kinetic.stats.KineticNetworkStats;
import com.more_recipes.even_more_recipes.kinetic.stats.KineticNetworkStats.Snapshot;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Kinetic Monitor: measures the network it sits on. Every {@value #SAMPLE_TICKS} ticks it takes a
 * {@link KineticNetworkStats} snapshot (read by its Display Source and synced for goggles) and adds a sample to a
 * {@link KineticNetworkHistory}; goggles show the last minute's lowest, mean and highest usage. Its comparator output
 * is usage x 15 (15 when overstressed), updated every {@value #COMPARATOR_TICKS} ticks from the stress and capacity
 * Create pushes into every member.
 */
public class KineticMonitorBlockEntity extends KineticBlockEntity {

    public static final int SAMPLE_TICKS = 20;
    public static final int COMPARATOR_TICKS = 4;
    /** Samples in the goggles' window: 60 samples of 20 ticks, one minute. */
    public static final int WINDOW = 60;

    private final KineticNetworkHistory history = new KineticNetworkHistory();
    private Snapshot snapshot = Snapshot.EMPTY;
    private KineticNetworkHistory.UsageSummary window = KineticNetworkHistory.UsageSummary.NONE;
    private int comparator;

    public KineticMonitorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public Snapshot snapshot() {
        return snapshot;
    }

    public KineticNetworkHistory history() {
        return history;
    }

    public int comparatorLevel() {
        return comparator;
    }

    /** Usage from Create's own per-member fields (always current). */
    public float liveUsage() {
        return KineticNetworkStats.usage(capacity, stress);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long now = level.getGameTime();
        if (now % COMPARATOR_TICKS == 0)
            updateComparator();
        if (Math.floorMod(now + worldPosition.hashCode(), SAMPLE_TICKS) == 0) {
            snapshot = KineticNetworkStats.snapshot(this);
            history.add(snapshot.capacity(), snapshot.stress());
            window = history.usage(WINDOW);
            sendData();
        }
    }

    private void updateComparator() {
        float usage = hasNetwork() ? liveUsage() : 0;
        int value;
        if (isOverStressed() || usage >= 1)
            value = 15;
        else if (usage <= 0)
            value = 0;
        else
            value = Math.max(1, Math.min(15, Math.round(usage * 15)));
        if (value != comparator) {
            comparator = value;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Comparator", comparator);
        if (clientPacket) {
            compound.put("Snapshot", snapshot.write());
            compound.putInt("WindowSamples", window.samples());
            compound.putFloat("WindowMin", window.min());
            compound.putFloat("WindowAvg", window.avg());
            compound.putFloat("WindowMax", window.max());
        }
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        comparator = compound.getInt("Comparator");
        if (clientPacket && compound.contains("Snapshot")) {
            snapshot = Snapshot.read(compound.getCompound("Snapshot"));
            window = new KineticNetworkHistory.UsageSummary(compound.getInt("WindowSamples"), compound.getFloat("WindowMin"),
                compound.getFloat("WindowAvg"), compound.getFloat("WindowMax"));
        }
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    private static final String KEY = "createevenmorerecipes.kinetic_monitor.";

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Snapshot s = snapshot;
        float usage = s.usage();
        ChatFormatting colour = s.overstressed() ? ChatFormatting.RED : usage >= .9f ? ChatFormatting.GOLD : ChatFormatting.AQUA;
        line(tooltip, Component.translatable(KEY + "usage", Component.literal(percent(usage)).withStyle(colour),
            Component.literal(su(s.stress()) + " / " + su(s.capacity()) + " su").withStyle(ChatFormatting.AQUA)));
        line(tooltip, Component.translatable(KEY + "rpm",
            Component.literal(String.format(Locale.ROOT, "%.0f", Math.abs(s.rpm()))).withStyle(ChatFormatting.AQUA)));
        line(tooltip, Component.translatable(KEY + "size", Component.literal(String.valueOf(s.sources())).withStyle(ChatFormatting.AQUA),
            Component.literal(String.valueOf(s.size())).withStyle(ChatFormatting.AQUA)));
        if (window.samples() > 0)
            line(tooltip, Component.translatable(KEY + "window", window.samples(),
                Component.literal(percent(window.min())).withStyle(ChatFormatting.AQUA),
                Component.literal(percent(window.avg())).withStyle(ChatFormatting.AQUA),
                Component.literal(percent(window.max())).withStyle(ChatFormatting.AQUA)));
        if (s.accumulators() > 0)
            line(tooltip, Component.translatable(KEY + "storage", s.accumulators(),
                Component.literal(percent(s.storedFraction())).withStyle(ChatFormatting.AQUA)));
        if (s.overstressed())
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "overstressed"))
                .withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
        if (!s.topConsumers().isEmpty()) {
            line(tooltip, Component.translatable(KEY + "top"));
            for (KineticNetworkStats.Consumer consumer : s.topConsumers())
                tooltip.add(Component.literal("      ").append(consumer.block().getName())
                    .append(Component.literal(" " + su(consumer.stress()) + " su").withStyle(ChatFormatting.AQUA))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        return true;
    }

    private static void line(List<Component> tooltip, Component text) {
        tooltip.add(Component.literal("    ").append(text).withStyle(ChatFormatting.GRAY));
    }

    static String percent(float fraction) {
        return Float.isInfinite(fraction) ? "∞" : String.format(Locale.ROOT, "%.0f%%", fraction * 100);
    }

    static String su(float value) {
        return String.format(Locale.ROOT, "%,.0f", value);
    }
}

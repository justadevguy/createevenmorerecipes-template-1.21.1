package com.more_recipes.even_more_recipes.kinetic.wireless;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler.Frequency;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.createmod.catnip.data.Couple;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Kinetic Transmitter: an ordinary member of the network it sits on, whose stress impact is the load its receivers
 * actually carry. That makes stress conserved: power used at a receiver shows up as load here.
 * <p>
 * Every {@value #REFRESH} ticks (and the tick after its speed changes, or a receiver joins) it:
 * <ol>
 * <li>works out the network's spare capacity without its own wireless load (capacity minus everyone else's stress, from
 * the fields Create pushes into every member), and splits it evenly among the receivers that want power;</li>
 * <li>hands each loaded receiver its share ({@link KineticReceiverBlockEntity#applyOffer}), which returns the load that
 * receiver carries;</li>
 * <li>sets its impact to the sum, per RPM.</li>
 * </ol>
 * Because the spare leaves out its own load, a change in that load never changes what it offers: no feedback. Receivers
 * report in by position each refresh ({@link #report}); a report not renewed within {@value #REPORT_TTL} ticks
 * (receiver unloaded or broken) is dropped. Nothing here holds another block entity.
 */
public class KineticTransmitterBlockEntity extends KineticBlockEntity {

    public static final int REFRESH = 10;
    public static final int REPORT_TTL = 40;

    /** A receiver linked here: whether it wants power (linked, no loop) and when it last said so. */
    private record Report(boolean wants, long time) {}

    // Set in addBehaviours, which runs inside Create's constructor (no initialiser).
    private WirelessLinkBehaviour link;

    /** SU per RPM put on the network: the receivers' load over this block's speed. */
    private float impact;
    private final Map<BlockPos, Report> reports = new HashMap<>();
    private boolean refreshSoon;

    // Goggle values (synced).
    private int receivers;
    private float load;
    private float spare;
    private boolean dirtySync;

    public KineticTransmitterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        link = new WirelessLinkBehaviour(this, true, this::frequencyChanged);
        behaviours.add(link);
    }

    public WirelessLinkBehaviour link() {
        return link;
    }

    public Couple<Frequency> frequency() {
        return link.frequency();
    }

    private void frequencyChanged() {
        // Receivers that heard the old frequency drop out on their next refresh; their reports expire.
        refreshSoon = true;
    }

    // ---- Kinetics -----------------------------------------------------------------------------------------------

    @Override
    public float calculateStressApplied() {
        lastStressApplied = impact;
        return impact;
    }

    @Override
    public void onSpeedChanged(float previousSpeed) {
        super.onSpeedChanged(previousSpeed);
        // Called during Create's propagation: only flag it, the refresh runs in tick.
        refreshSoon = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (refreshSoon || Math.floorMod(level.getGameTime() + worldPosition.hashCode(), REFRESH) == 0)
            refresh();
        if (dirtySync) {
            dirtySync = false;
            sendData();
        }
    }

    /** A receiver linked to this transmitter checks in (server). */
    public void report(BlockPos receiver, boolean wants) {
        Report previous = reports.put(receiver.immutable(), new Report(wants, level.getGameTime()));
        if (previous == null || previous.wants() != wants)
            refreshSoon = true;
    }

    /** A receiver went away or switched to another transmitter. */
    public void forget(BlockPos receiver) {
        if (reports.remove(receiver) != null)
            refreshSoon = true;
    }

    /** The positions of the receivers that want power from this transmitter (for the loop check). */
    public List<BlockPos> activeReceivers() {
        return reports.entrySet().stream().filter(e -> e.getValue().wants()).map(Map.Entry::getKey).toList();
    }

    /** The network's spare capacity in SU, leaving out this transmitter's own wireless load. Never negative. */
    public float spareCapacity() {
        float speed = Math.abs(getTheoreticalSpeed());
        if (!hasNetwork() || speed == 0)
            return 0;
        float own = impact * speed;
        return Math.max(0, capacity - (stress - own));
    }

    private int wanting() {
        int n = 0;
        for (Report report : reports.values())
            if (report.wants())
                n++;
        return n;
    }

    /** One receiver's share of the spare capacity, in SU (rounded down so the sum never exceeds it). */
    public float currentOffer() {
        return (float) Math.floor(spareCapacity() / Math.max(1, wanting()));
    }

    private void refresh() {
        refreshSoon = false;
        WirelessNetwork.add(level, frequency(), worldPosition);
        long now = level.getGameTime();
        reports.values().removeIf(r -> now - r.time() > REPORT_TTL);

        float offer = currentOffer();
        float total = 0;
        for (var it = reports.entrySet().iterator(); it.hasNext();) {
            var entry = it.next();
            BlockPos pos = entry.getKey();
            if (!level.isLoaded(pos)) {
                it.remove();
                continue;
            }
            if (!(level.getBlockEntity(pos) instanceof KineticReceiverBlockEntity receiver) || receiver.isRemoved()) {
                it.remove();
                continue;
            }
            total += receiver.applyOffer(this, entry.getValue().wants() ? offer : 0);
        }
        setLoad(total);

        int count = wanting();
        float newSpare = spareCapacity();
        if (count != receivers || Math.abs(newSpare - spare) > Math.max(1, spare * 0.01f)
            || Math.abs(total - load) > Math.max(1, load * 0.01f))
            dirtySync = true;
        receivers = count;
        spare = newSpare;
        load = total;
        KineticWirelessBlock.setLinked(this, count > 0);
    }

    /** Sets the impact from the receivers' load in SU, damped: only a change of over 1% (or to or from 0) is applied. */
    private void setLoad(float su) {
        float speed = Math.abs(getTheoreticalSpeed());
        float value = speed == 0 ? 0 : su / speed;
        float current = impact * speed;
        boolean change = (value == 0) != (impact == 0) || Math.abs(su - current) > Math.max(0.5f, current * 0.01f);
        if (!change)
            return;
        impact = value;
        if (hasNetwork())
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
        setChanged();
    }

    @Override
    public void remove() {
        super.remove();
        reports.clear();
    }

    // ---- Saving -------------------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Impact", impact);
        if (clientPacket) {
            compound.putInt("Receivers", receivers);
            compound.putFloat("Load", load);
            compound.putFloat("Spare", spare);
        }
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        impact = compound.getFloat("Impact");
        if (clientPacket) {
            receivers = compound.getInt("Receivers");
            load = compound.getFloat("Load");
            spare = compound.getFloat("Spare");
        }
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    public int receiverCount() {
        return receivers;
    }

    public float wirelessLoad() {
        return load;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        line(tooltip, Component.translatable("createevenmorerecipes.kinetic_wireless.receivers",
            Component.literal(String.valueOf(receivers)).withStyle(ChatFormatting.AQUA)), ChatFormatting.GRAY);
        line(tooltip, Component.translatable("createevenmorerecipes.kinetic_wireless.load",
            Component.literal(su(load)).withStyle(ChatFormatting.AQUA)), ChatFormatting.GRAY);
        line(tooltip, Component.translatable("createevenmorerecipes.kinetic_wireless.spare",
            Component.literal(su(spare)).withStyle(spare > 0 ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY)),
            ChatFormatting.GRAY);
        if (receivers > 0)
            line(tooltip, Component.translatable("createevenmorerecipes.kinetic_wireless.share",
                Component.literal(su((float) Math.floor(spare / receivers))).withStyle(ChatFormatting.AQUA)),
                ChatFormatting.DARK_GRAY);
        if (getSpeed() == 0)
            line(tooltip, Component.translatable("createevenmorerecipes.kinetic_wireless.not_turning"), ChatFormatting.GOLD);
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    static String su(float value) {
        return String.format(Locale.ROOT, "%,.0f su", value);
    }

    static void line(List<Component> tooltip, Component text, ChatFormatting colour) {
        tooltip.add(Component.literal("    ").append(text).withStyle(colour));
    }
}

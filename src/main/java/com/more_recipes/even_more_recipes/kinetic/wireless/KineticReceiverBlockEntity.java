package com.more_recipes.even_more_recipes.kinetic.wireless;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.quartz.ender.EnderAmplifier;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The Kinetic Receiver: a generator that turns at its transmitter's speed and offers that transmitter's share of
 * spare capacity (see {@link KineticTransmitterBlockEntity}).
 * <p>
 * <b>Linking.</b> Every {@value #REFRESH} ticks (and the tick after its frequency changes or its transmitter's speed
 * changes) it looks up the loaded transmitters on its frequency in {@link WirelessNetwork}, takes the nearest within
 * {@value WirelessNetwork#RANGE} blocks (same level; {@code SableCompat.distanceSqr}, so sub-levels measure globally),
 * and reports in to it. It only ever keeps the transmitter's position.
 * <p>
 * <b>No free energy.</b> It is disabled ("Loop detected") when what it drives can reach its own transmitter: its own
 * network contains the transmitter, or that network holds another transmitter whose active receivers drive a network
 * that does, and so on, up to {@value #LOOP_DEPTH} hops. Only receivers that currently want power count as links, and
 * block entities tick one after another, so of two receivers closing a loop the first to notice backs off and the other
 * keeps running. It is also disabled when its transmitter's network is not <i>grounded</i>: powered by a real generator
 * somewhere up the chain of links, not only by power that comes back round through this receiver. That second check
 * catches the loops the first can't see, such as the moment a loop's outside source stops and a receiver that has no
 * network yet would close it.
 * <p>
 * <b>Create's pitfalls</b>, as with the Flywheel Accumulator's backup mode:
 * <ul>
 * <li>Stopping (transmitter gone, stopped, out of range, loop) waits {@value #STOP_DELAY} ticks and checks again: Create
 * re-propagates a changed network within a tick or two (a Gearshift flipping re-attaches next tick), and a receiver
 * that stopped and restarted for that would flicker its whole line.</li>
 * <li>A change of direction always stops first and restarts on a later refresh, never flips in place: Create breaks a
 * generator that is turned against its own direction while something else drives it.</li>
 * <li>It never starts within {@value #HOLDOFF} ticks of losing a mechanical source, and never starts against the
 * direction something else already drives it ("Driven the other way").</li>
 * </ul>
 * Stopping is Create's own "generator stopped" path, so the line halts without breaking anything.
 */
public class KineticReceiverBlockEntity extends GeneratingKineticBlockEntity {

    public static final int REFRESH = 10;
    public static final int STOP_DELAY = 4;
    public static final int HOLDOFF = 3;
    public static final int LOAD_GRACE = 40;
    public static final int LOOP_DEPTH = 8;

    public enum Status {
        NO_TRANSMITTER, OUT_OF_RANGE, LOOP, IDLE, CONFLICT, LINKED;

        public String key() {
            return "createevenmorerecipes.kinetic_wireless.status." + name().toLowerCase(Locale.ROOT);
        }
    }

    // Set in addBehaviours, which runs inside Create's constructor (no initialiser).
    private WirelessLinkBehaviour link;

    /** The speed this receiver generates (0: off). */
    private float genSpeed;
    /** The capacity it offers, in SU (its transmitter's share of spare capacity). */
    private float offered;
    private Status status = Status.NO_TRANSMITTER;
    @Nullable
    private BlockPos transmitterPos;
    private float distance;

    private boolean refreshSoon;
    /** Ticks until a pending stop is confirmed (-1: none). */
    private int stopTimer = -1;
    private int holdoff;
    private int grace;
    private boolean dirtySync;
    /** Quartz Q9: a fitted Ender Amplifier lifts this receiver's hearing range to {@link EnderAmplifier#RANGE}. */
    private boolean enderAmplifier;

    public KineticReceiverBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        link = new WirelessLinkBehaviour(this, false, () -> refreshSoon = true);
        behaviours.add(link);
    }

    /** How far this receiver hears a transmitter: {@link WirelessNetwork#RANGE}, or the Ender Amplifier's when fitted. */
    public int range() {
        return enderAmplifier ? EnderAmplifier.RANGE : WirelessNetwork.RANGE;
    }

    public boolean hasEnderAmplifier() {
        return enderAmplifier;
    }

    /** Fits the Ender Amplifier (server); false if one is already fitted. */
    public boolean fitEnderAmplifier() {
        if (enderAmplifier)
            return false;
        enderAmplifier = true;
        refreshSoon = true;
        setChanged();
        sendData();
        return true;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (enderAmplifier && level != null)
            net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, EnderAmplifier.stack());
    }

    public WirelessLinkBehaviour link() {
        return link;
    }

    public Status status() {
        return status;
    }

    public float offered() {
        return offered;
    }

    @Nullable
    public BlockPos transmitterPos() {
        return transmitterPos;
    }

    /** True while it wants power from a transmitter (linked, no loop, the transmitter turning). */
    public boolean wantsPower() {
        return status == Status.LINKED;
    }

    // ---- Kinetics -----------------------------------------------------------------------------------------------

    @Override
    public float getGeneratedSpeed() {
        return genSpeed;
    }

    @Override
    public float calculateAddedStressCapacity() {
        float value = genSpeed != 0 ? offered / Math.abs(genSpeed) : 0;
        lastCapacityProvided = value;
        return value;
    }

    @Override
    public float calculateStressApplied() {
        lastStressApplied = 0;
        return 0;
    }

    @Override
    public void initialize() {
        super.initialize();
        if (level == null || level.isClientSide)
            return;
        grace = LOAD_GRACE;
        refreshSoon = true;
        // Loaded while generating: re-assert the source, as Create's motors do.
        if (genSpeed != 0 && !hasSource())
            updateGeneratedRotation();
    }

    @Override
    public void removeSource() {
        boolean had = hasSource();
        super.removeSource();
        if (had && level != null && !level.isClientSide)
            holdoff = HOLDOFF;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (holdoff > 0 && --holdoff == 0)
            refreshSoon = true;
        if (grace > 0)
            grace--;
        if (stopTimer > 0 && --stopTimer == 0)
            refreshSoon = true;
        if (refreshSoon || Math.floorMod(level.getGameTime() + worldPosition.hashCode(), REFRESH) == 0)
            refresh();
        if (dirtySync) {
            dirtySync = false;
            sendData();
            setChanged();
        }
    }

    // ---- Linking ------------------------------------------------------------------------------------------------

    private void refresh() {
        refreshSoon = false;
        KineticTransmitterBlockEntity transmitter = null;
        Status next;
        float nearest = Float.MAX_VALUE;
        List<KineticTransmitterBlockEntity> candidates = WirelessNetwork.on(level, link.frequency());
        for (KineticTransmitterBlockEntity candidate : candidates) {
            double d2 = SableCompat.distanceSqr(level, worldPosition, candidate.getBlockPos());
            if (d2 > (double) range() * range() || d2 >= (double) nearest * nearest)
                continue;
            nearest = (float) Math.sqrt(d2);
            transmitter = candidate;
        }

        if (transmitter == null && grace > 0 && genSpeed != 0)
            // Just loaded: the transmitter's chunk may not be in yet. Keep turning for a moment.
            return;

        float target = 0;
        if (transmitter == null) {
            next = candidates.isEmpty() ? Status.NO_TRANSMITTER : Status.OUT_OF_RANGE;
        } else {
            float speed = transmitter.getSpeed();
            if (speed == 0) {
                next = Status.IDLE;
            } else if (loops(transmitter) || !grounded(transmitter, new HashSet<>(), 0)) {
                next = Status.LOOP;
            } else if (genSpeed == 0 && hasSource() && getTheoreticalSpeed() != 0
                && Math.signum(getTheoreticalSpeed()) != Math.signum(speed)) {
                next = Status.CONFLICT;
            } else {
                next = Status.LINKED;
                target = speed;
            }
        }

        BlockPos newPos = transmitter == null ? null : transmitter.getBlockPos().immutable();
        if (transmitterPos != null && !transmitterPos.equals(newPos) && level.isLoaded(transmitterPos)
            && level.getBlockEntity(transmitterPos) instanceof KineticTransmitterBlockEntity old)
            old.forget(worldPosition);
        if (newPos == null ? transmitterPos != null : !newPos.equals(transmitterPos))
            dirtySync = true;
        transmitterPos = newPos;
        float newDistance = transmitter == null ? 0 : nearest;
        if (Math.abs(newDistance - distance) >= 1)
            dirtySync = true;
        distance = newDistance;

        if (next != status) {
            if (next == Status.LOOP && level instanceof ServerLevel server)
                FanAdvancements.awardNear(server, Vec3.atCenterOf(worldPosition), "kinetic/wireless_loop");
            status = next;
            dirtySync = true;
        }
        if (transmitter != null)
            transmitter.report(worldPosition, wantsPower());

        applyTarget(target, transmitter);
        KineticWirelessBlock.setLinked(this, wantsPower() && genSpeed != 0);
    }

    /**
     * True when what this receiver drives can reach {@code transmitter}: its own network holds it, or holds another
     * transmitter whose active receivers drive a network that does, and so on (breadth first, {@value #LOOP_DEPTH}
     * hops).
     */
    private boolean loops(KineticTransmitterBlockEntity transmitter) {
        if (!hasNetwork())
            return false;
        Long target = transmitter.network;
        if (target == null)
            return false;
        if (target.equals(network))
            return true;
        List<KineticTransmitterBlockEntity> all = WirelessNetwork.all(level);
        Set<Long> visited = new HashSet<>();
        visited.add(network);
        ArrayDeque<Long> frontier = new ArrayDeque<>();
        frontier.add(network);
        for (int depth = 0; depth < LOOP_DEPTH && !frontier.isEmpty(); depth++) {
            ArrayDeque<Long> nextFrontier = new ArrayDeque<>();
            for (Long id : frontier) {
                for (KineticTransmitterBlockEntity other : all) {
                    if (!id.equals(other.network))
                        continue;
                    if (other == transmitter)
                        return true;
                    for (BlockPos pos : other.activeReceivers()) {
                        if (pos.equals(worldPosition) || !level.isLoaded(pos))
                            continue;
                        if (!(level.getBlockEntity(pos) instanceof KineticReceiverBlockEntity receiver) || !receiver.wantsPower()
                            || receiver.network == null)
                            continue;
                        if (receiver.network.equals(target))
                            return true;
                        if (visited.add(receiver.network))
                            nextFrontier.add(receiver.network);
                    }
                }
            }
            frontier = nextFrontier;
        }
        return false;
    }

    /**
     * True when the transmitter's network is powered by something real: a generator that is not a receiver, a receiver
     * (other than this one) whose own transmitter's network is grounded, or capacity from unloaded parts of the
     * network. A receiver whose power would only come back round through itself (a closed loop that its own output
     * check can't see, e.g. because it isn't turning yet) is not grounded. Untraceable links (a receiver whose
     * transmitter is unloaded, or a chain deeper than {@value #LOOP_DEPTH}) get the benefit of the doubt.
     */
    private boolean grounded(KineticTransmitterBlockEntity transmitter, Set<Long> visited, int depth) {
        if (!transmitter.hasNetwork())
            return false;
        if (depth > LOOP_DEPTH)
            return true;
        if (!visited.add(transmitter.network))
            return false;
        KineticNetwork net = transmitter.getOrCreateNetwork();
        float loaded = 0;
        for (KineticBlockEntity source : List.copyOf(net.sources.keySet())) {
            if (source.isRemoved() || !net.sources.containsKey(source))
                continue;
            loaded += net.getActualCapacityOf(source);
            if (source instanceof KineticReceiverBlockEntity receiver) {
                if (receiver == this || receiver.genSpeed == 0)
                    continue;
                BlockPos pos = receiver.transmitterPos;
                if (pos == null || !level.isLoaded(pos))
                    return true;
                if (level.getBlockEntity(pos) instanceof KineticTransmitterBlockEntity next && grounded(next, visited, depth + 1))
                    return true;
                continue;
            }
            if (source.getGeneratedSpeed() != 0)
                return true;
        }
        return net.calculateCapacity() - loaded > 1;
    }

    private void applyTarget(float target, @Nullable KineticTransmitterBlockEntity transmitter) {
        boolean stopping = genSpeed != 0 && (target == 0 || Math.signum(target) != Math.signum(genSpeed));
        if (stopping) {
            if (stopTimer < 0) {
                stopTimer = STOP_DELAY;
                return;
            }
            if (stopTimer > 0)
                return;
            stopTimer = -1;
            stop();
            return;
        }
        stopTimer = -1;
        if (target == genSpeed || target == 0)
            return;
        if (genSpeed == 0) {
            if (holdoff > 0)
                return;
            genSpeed = target;
            offered = transmitter == null ? 0 : transmitter.currentOffer();
        } else {
            genSpeed = target;
        }
        reActivateSource = false;
        updateGeneratedRotation();
        dirtySync = true;
    }

    /** Create's own path for a generator whose speed drops to 0: the line halts, nothing breaks. */
    private void stop() {
        genSpeed = 0;
        offered = 0;
        reActivateSource = false;
        if (hasNetwork())
            getOrCreateNetwork().sources.remove(this);
        updateGeneratedRotation();
        dirtySync = true;
    }

    /**
     * The transmitter hands this receiver its share of spare capacity (SU) and asks what load it carries. Drops apply
     * at once (so the source never pays for capacity it no longer has); rises only past 1%, so small swings in the
     * source network don't ripple through every receiver.
     */
    float applyOffer(KineticTransmitterBlockEntity transmitter, float offer) {
        if (genSpeed == 0 || transmitterPos == null || !transmitterPos.equals(transmitter.getBlockPos()))
            return 0;
        // The transmitter's speed may have changed since this receiver last looked.
        if (transmitter.getSpeed() != genSpeed)
            refreshSoon = true;
        offer = Math.max(0, offer);
        if (offer < offered - 0.5f || offer > offered * 1.01f + 0.5f) {
            offered = offer;
            if (hasNetwork())
                notifyStressCapacityChange(calculateAddedStressCapacity());
            dirtySync = true;
        }
        return carriedLoad(offer);
    }

    /**
     * The load this receiver carries, in SU: all of its network's stress when it is the only source, otherwise the
     * stress times its share of the capacity; capped at {@code cap}. A stalled (overstressed) network does no work and
     * carries nothing, so overloading the far side never overloads the source side.
     */
    private float carriedLoad(float cap) {
        if (genSpeed == 0 || !hasNetwork() || overStressed || capacity <= 0)
            return 0;
        KineticNetwork net = getOrCreateNetwork();
        float own = net.sources.containsKey(this) ? net.getActualCapacityOf(this) : 0;
        float share = stress * Math.min(1, own / capacity);
        return Math.max(0, Math.min(share, cap));
    }

    @Override
    public void remove() {
        if (level != null && !level.isClientSide && transmitterPos != null && level.isLoaded(transmitterPos)
            && level.getBlockEntity(transmitterPos) instanceof KineticTransmitterBlockEntity transmitter)
            transmitter.forget(worldPosition);
        super.remove();
    }

    // ---- Saving -------------------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("GeneratedSpeed", genSpeed);
        compound.putFloat("Offered", offered);
        compound.putString("Status", status.name());
        if (enderAmplifier)
            compound.putBoolean("EnderAmplifier", true);
        if (transmitterPos != null)
            compound.put("Transmitter", NbtUtils.writeBlockPos(transmitterPos));
        if (clientPacket)
            compound.putFloat("Distance", distance);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        genSpeed = compound.getFloat("GeneratedSpeed");
        offered = compound.getFloat("Offered");
        try {
            status = Status.valueOf(compound.getString("Status"));
        } catch (IllegalArgumentException e) {
            status = Status.NO_TRANSMITTER;
        }
        enderAmplifier = compound.getBoolean("EnderAmplifier");
        transmitterPos = NbtUtils.readBlockPos(compound, "Transmitter").orElse(null);
        if (clientPacket)
            distance = compound.getFloat("Distance");
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        ChatFormatting colour = switch (status) {
            case LINKED -> ChatFormatting.GREEN;
            case IDLE -> ChatFormatting.YELLOW;
            case LOOP, CONFLICT -> ChatFormatting.RED;
            case NO_TRANSMITTER, OUT_OF_RANGE -> ChatFormatting.GOLD;
        };
        KineticTransmitterBlockEntity.line(tooltip, Component.translatable(status.key()).withStyle(colour), colour);
        if (transmitterPos != null)
            KineticTransmitterBlockEntity.line(tooltip, Component.translatable("createevenmorerecipes.kinetic_wireless.transmitter",
                Component.literal(transmitterPos.getX() + ", " + transmitterPos.getY() + ", " + transmitterPos.getZ())
                    .withStyle(ChatFormatting.AQUA),
                Component.literal(String.format(Locale.ROOT, "%.0f", distance)).withStyle(ChatFormatting.AQUA)),
                ChatFormatting.GRAY);
        if (genSpeed != 0)
            KineticTransmitterBlockEntity.line(tooltip, Component.translatable("createevenmorerecipes.kinetic_wireless.offered",
                Component.literal(KineticTransmitterBlockEntity.su(offered)).withStyle(ChatFormatting.AQUA)), ChatFormatting.GRAY);
        if (enderAmplifier)
            KineticTransmitterBlockEntity.line(tooltip, Component.translatable("createevenmorerecipes.quartz.ender.amplifier.goggles",
                EnderAmplifier.RANGE), ChatFormatting.DARK_AQUA);
        if (status == Status.LOOP)
            KineticTransmitterBlockEntity.line(tooltip, Component.translatable("createevenmorerecipes.kinetic_wireless.loop_hint"),
                ChatFormatting.DARK_GRAY);
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}

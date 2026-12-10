package com.more_recipes.even_more_recipes.maintenance.tools;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.more_recipes.even_more_recipes.maintenance.tools.client.TabletClient;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server to client: the Maintenance Tablet's report. One {@link Entry} per buffable block of the clicked machine's
 * kinetic network within {@value #RANGE} blocks (at most {@value #MAX_ENTRIES}, nearest first), or the clicked block
 * alone when it has no network (heaters).
 */
public record TabletScan(BlockPos origin, List<Entry> entries) implements CustomPacketPayload {

    public static final int RANGE = 32;
    public static final int MAX_ENTRIES = 64;
    /** A channel (or Lubrication) with less time than this is flagged and outlined. */
    public static final int LOW_TICKS = 1_200;

    public static final Type<TabletScan> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "maintenance_tablet_scan"));

    /**
     * One machine: its block state id, Lubrication ticks left, each channel's ticks left (in {@link BuffChannel}
     * order; -1 when the block does not take it), speed factor and cap.
     */
    public record Entry(BlockPos pos, int stateId, int lube, int[] channels, float speed, float cap) {

        public boolean low() {
            if (lube > 0 && lube < LOW_TICKS)
                return true;
            for (int i = 0; i < channels.length; i++) {
                BuffChannel channel = BuffChannel.VALUES[i];
                if (channel.countsForService() && channel != BuffChannel.OVERDRIVE && channels[i] > 0 && channels[i] < LOW_TICKS)
                    return true;
            }
            return false;
        }

        static void write(RegistryFriendlyByteBuf buf, Entry e) {
            buf.writeBlockPos(e.pos);
            buf.writeVarInt(e.stateId);
            buf.writeVarInt(e.lube);
            buf.writeVarInt(e.channels.length);
            for (int t : e.channels)
                buf.writeVarInt(t + 1);
            buf.writeFloat(e.speed);
            buf.writeFloat(e.cap);
        }

        static Entry read(RegistryFriendlyByteBuf buf) {
            BlockPos pos = buf.readBlockPos();
            int state = buf.readVarInt();
            int lube = buf.readVarInt();
            int n = Math.min(buf.readVarInt(), 32);
            int[] channels = new int[n];
            for (int i = 0; i < n; i++)
                channels[i] = buf.readVarInt() - 1;
            return new Entry(pos, state, lube, channels, buf.readFloat(), buf.readFloat());
        }
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, TabletScan> CODEC = StreamCodec.of((buf, scan) -> {
        buf.writeBlockPos(scan.origin);
        buf.writeVarInt(scan.entries.size());
        for (Entry e : scan.entries)
            Entry.write(buf, e);
    }, buf -> {
        BlockPos origin = buf.readBlockPos();
        int n = Math.min(buf.readVarInt(), MAX_ENTRIES);
        List<Entry> entries = new ArrayList<>(n);
        for (int i = 0; i < n; i++)
            entries.add(Entry.read(buf));
        return new TabletScan(origin, entries);
    });

    @Override
    public Type<TabletScan> type() {
        return TYPE;
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, TabletScan::handle);
    }

    private static void handle(TabletScan scan, IPayloadContext ctx) {
        if (FMLEnvironment.dist.isClient())
            TabletClient.accept(scan);
    }

    /** Whether the Tablet lists {@code be}: anything that takes Lubrication or a buff channel. */
    public static boolean listed(BlockEntity be) {
        if (Lubrications.isMachine(be))
            return true;
        for (BuffChannel channel : BuffChannel.VALUES)
            if (MachineBuffs.accepts(be, channel))
                return true;
        return false;
    }

    /** The report for a click on {@code clicked} (server side), or null when there is nothing to list. */
    public static TabletScan scan(BlockEntity clicked) {
        BlockPos origin = clicked.getBlockPos();
        List<BlockEntity> found = new ArrayList<>();
        if (clicked instanceof KineticBlockEntity kinetic && kinetic.hasNetwork()) {
            long range = (long) RANGE * RANGE;
            for (KineticBlockEntity member : kinetic.getOrCreateNetwork().members.keySet())
                if (!member.isRemoved() && member.getBlockPos().distSqr(origin) <= range && listed(member))
                    found.add(member);
        }
        if (found.isEmpty() && listed(clicked))
            found.add(clicked);
        if (found.isEmpty())
            return null;
        found.sort(Comparator.comparingDouble(be -> be.getBlockPos().distSqr(origin)));
        List<Entry> entries = new ArrayList<>(Math.min(found.size(), MAX_ENTRIES));
        for (BlockEntity be : found.subList(0, Math.min(found.size(), MAX_ENTRIES))) {
            int[] channels = new int[BuffChannel.VALUES.length];
            for (BuffChannel channel : BuffChannel.VALUES)
                channels[channel.ordinal()] = MachineBuffs.accepts(be, channel) ? MachineBuffs.remainingTicks(be, channel) : -1;
            entries.add(new Entry(be.getBlockPos(), Block.getId(be.getBlockState()),
                Lubrications.isMachine(be) ? Lubrications.remainingTicks(be) : -1, channels,
                MachineBuffs.speedFactor(be), MachineBuffs.cap(be)));
        }
        return new TabletScan(origin, entries);
    }
}

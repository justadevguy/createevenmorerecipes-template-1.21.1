package com.more_recipes.even_more_recipes.extension;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The Compressed Extension's block entity: one shaft drives up to {@value #MAX_HOSTS} hosts (any kind but the fan) on the
 * five faces that are not the shaft input. Every host gets the same boost a plain extension would give; the stress is the
 * sum over the hosts it really reaches, at {@value #STRESS_SHARE} of a plain extension each (a minimum of one host's
 * worth while it has none). The Thermal tier multiplies both, like every Thermal extension. Offers go through the same
 * {@code MachineBuffs.offerExtension} as a plain extension, so the speed cap and the "best offer wins" rule hold.
 */
public class CompressedExtensionBlockEntity extends ExtensionBlockEntity {

    public static final int MAX_HOSTS = 5;
    /** What each host costs compared with a plain extension (the saving of the compressed block). */
    public static final float STRESS_SHARE = 0.75f;

    /** The hosts offered to at the last refresh (server), to withdraw offers from hosts that left. */
    private final List<BlockPos> offered = new ArrayList<>();
    /** How many hosts were reached at the last refresh (server), saved and synced: sets the stress and the goggles. */
    private int hostCount;
    private boolean awardedDrive;

    public CompressedExtensionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int hostCount() {
        return hostCount;
    }

    /** The hosts on the five non-input faces right now (both sides: placement of the goggles reads it on the client). */
    public List<BlockEntity> hosts() {
        List<BlockEntity> hosts = new ArrayList<>(MAX_HOSTS);
        if (level == null)
            return hosts;
        Direction input = facing().getOpposite();
        for (Direction direction : Direction.values()) {
            if (direction == input)
                continue;
            BlockEntity host = ExtensionKind.anyHostAt(level, worldPosition, direction);
            if (host != null)
                hosts.add(host);
        }
        return hosts;
    }

    @Override
    public @Nullable BlockEntity host() {
        List<BlockEntity> hosts = hosts();
        return hosts.isEmpty() ? null : hosts.get(0);
    }

    @Override
    protected float stressPerRpm() {
        return super.stressPerRpm() * Math.max(1, hostCount) * STRESS_SHARE;
    }

    @Override
    protected void offerToHosts() {
        List<BlockEntity> hosts = hosts();
        List<BlockPos> now = new ArrayList<>(hosts.size());
        float boost = boost();
        for (BlockEntity host : hosts) {
            now.add(host.getBlockPos());
            MachineBuffs.offerExtension(host, worldPosition, boost);
        }
        for (BlockPos old : offered)
            if (!now.contains(old))
                MachineBuffs.releaseExtension(level.getBlockEntity(old), worldPosition);
        offered.clear();
        offered.addAll(now);
        if (hosts.size() != hostCount) {
            hostCount = hosts.size();
            restress();
            sendData();
        }
        milestones(hostCount);
        if (hostCount >= MAX_HOSTS && !awardedDrive && getSpeed() != 0 && stage() > 0 && level instanceof ServerLevel server) {
            awardedDrive = true;
            FanAdvancements.awardNear(server, Vec3.atCenterOf(worldPosition), "extensions/one_drive");
        }
    }

    @Override
    protected void withdrawOffers() {
        for (BlockPos old : offered)
            MachineBuffs.releaseExtension(level.getBlockEntity(old), worldPosition);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Hosts", hostCount);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        hostCount = tag.getInt("Hosts");
    }

    @Override
    protected void addAttachedTooltip(List<Component> tooltip, BlockEntity ignored) {
        List<BlockEntity> hosts = hosts();
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.extension.compressed.hosts",
            hosts.size(), MAX_HOSTS).withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
        for (BlockEntity host : hosts) {
            float effect = MachineBuffs.isHeater(host) ? MachineBuffs.burnShare(boost()) : boost();
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.extension.compressed.host",
                host.getBlockState().getBlock().getName(), Lubrications.formatFactor(effect))
                .withStyle(ChatFormatting.DARK_GRAY)).forGoggles(tooltip);
        }
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.extension.cap")
            .withStyle(ChatFormatting.DARK_GRAY)).forGoggles(tooltip);
    }
}

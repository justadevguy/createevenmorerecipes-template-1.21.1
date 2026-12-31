package com.more_recipes.even_more_recipes.logext.hub;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.logext.LogExt;
import com.more_recipes.even_more_recipes.logext.LogExtBlockEntity;
import com.more_recipes.even_more_recipes.logext.LogExtLockBlock;
import com.more_recipes.even_more_recipes.logext.gauge.GaugeExt;
import com.more_recipes.even_more_recipes.logext.gauge.GaugeExtPart;
import com.more_recipes.even_more_recipes.logext.link.LinkExt;
import com.more_recipes.even_more_recipes.logext.link.LinkExtPart;
import com.more_recipes.even_more_recipes.logext.vault.VaultExt;
import com.more_recipes.even_more_recipes.logext.vault.VaultExtPart;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Compressed Hub: one block that serves up to {@value #MAX_HOSTS} hosts of any kind touching it (vaults, Stock Links, Factory
 * Gauges, also this mod's own). While shut it does what a Vault Lock, a Link Gate and a Gauge Gate do: the vault gives nothing
 * out, the link answers nothing, no panel of the gauge sends a request. It is shut by its redstone signal or by the lack of one
 * (chosen by scrolling). It registers one stand-in {@link Part} on each host's extension state, so the hosts' hot paths are the
 * same ones the plates use. The hosts are looked up on a neighbour change and every {@value #REFRESH_TICKS} ticks (six
 * neighbours, no area scan). The comparator gives 3 for every host served.
 */
public class LogExtHubBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int MAX_HOSTS = 5;
    public static final int REFRESH_TICKS = 20;
    private static final String KEY = LogExtBlockEntity.KEY;

    /** The stand-in on every host: shut or open with the Hub, nothing else. */
    private final class Part implements VaultExtPart, LinkExtPart, GaugeExtPart {
        @Override
        public boolean isRemoved() {
            return LogExtHubBlockEntity.this.isRemoved();
        }

        @Override
        public boolean locks() {
            return !isRemoved() && shut();
        }

        @Override
        public boolean closes() {
            return !isRemoved() && shut();
        }

        @Override
        public boolean closes(FactoryPanelBehaviour panel) {
            return !isRemoved() && shut();
        }

        @Override
        public boolean filterAccepts(ItemStack stack) {
            return true;
        }
    }

    private final Part part = new Part();
    private final List<BlockEntity> served = new ArrayList<>(MAX_HOSTS);
    private ScrollOptionBehaviour<HubMode> mode;
    /** Block ids of the served hosts, for the goggles (synced). */
    private List<ResourceLocation> hostBlocks = new ArrayList<>();
    private int refreshIn;

    public LogExtHubBlockEntity(BlockPos pos, BlockState state) {
        super(LogExt.HUB_TYPE.get(), pos, state);
        refreshIn = 1 + (pos.hashCode() & 7);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        mode = new ScrollOptionBehaviour<>(HubMode.class, Component.translatable(KEY + "hub.label"), this,
            new CenteredSideValueBoxTransform());
        mode.withCallback(v -> onStateChanged());
        behaviours.add(mode);
    }

    public HubMode mode() {
        return mode == null ? HubMode.SHUT_ON_SIGNAL : mode.get();
    }

    /** Whether the served hosts are shut right now. */
    public boolean shut() {
        return LogExtLockBlock.isPowered(getBlockState()) == (mode() == HubMode.SHUT_ON_SIGNAL);
    }

    public int hostCount() {
        return hostBlocks.size();
    }

    public int comparatorSignal() {
        return Math.min(15, hostBlocks.size() * 3);
    }

    /** The state flipped: let a vault's watchers (Packagers) look again, and tell the comparator. */
    public void onStateChanged() {
        if (level == null || level.isClientSide)
            return;
        for (BlockEntity host : served)
            if (host instanceof ItemVaultBlockEntity vault)
                VaultExt.of(vault).changed();
        setChanged();
        sendData();
    }

    private static BlockEntity hostOf(BlockEntity be) {
        if (be instanceof ItemVaultBlockEntity vault)
            return vault.getControllerBE();
        if (be instanceof PackagerLinkBlockEntity || be instanceof FactoryPanelBlockEntity)
            return be;
        return null;
    }

    private void register(BlockEntity host, boolean add) {
        if (host instanceof ItemVaultBlockEntity vault) {
            if (add)
                VaultExt.of(vault).add(part);
            else
                VaultExt.of(vault).remove(part);
        } else if (host instanceof PackagerLinkBlockEntity link) {
            if (add)
                LinkExt.of(link).add(part);
            else
                LinkExt.of(link).remove(part);
        } else if (host instanceof FactoryPanelBlockEntity gauge) {
            if (add)
                GaugeExt.of(gauge).add(part);
            else
                GaugeExt.of(gauge).remove(part);
        }
    }

    /** Server: look at the six neighbours and (un)register on the hosts that came or went (first {@value #MAX_HOSTS} win). */
    public void refreshHosts() {
        if (level == null || level.isClientSide)
            return;
        List<BlockEntity> want = new ArrayList<>(MAX_HOSTS);
        for (Direction direction : Direction.values()) {
            BlockPos pos = worldPosition.relative(direction);
            if (want.size() >= MAX_HOSTS || !level.hasChunkAt(pos))
                continue;
            BlockEntity host = hostOf(level.getBlockEntity(pos));
            if (host != null && !host.isRemoved() && !want.contains(host))
                want.add(host);
        }
        boolean changed = false;
        for (BlockEntity old : new ArrayList<>(served))
            if (!want.contains(old)) {
                served.remove(old);
                register(old, false);
                changed = true;
            }
        for (BlockEntity host : want)
            if (!served.contains(host)) {
                served.add(host);
                register(host, true);
                changed = true;
            }
        if (changed) {
            hostBlocks = new ArrayList<>();
            for (BlockEntity host : served)
                hostBlocks.add(BuiltInRegistries.BLOCK.getKey(host.getBlockState().getBlock()));
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            setChanged();
            sendData();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --refreshIn > 0)
            return;
        refreshIn = REFRESH_TICKS + (worldPosition.hashCode() & 3);
        refreshHosts();
    }

    @Override
    public void remove() {
        for (BlockEntity host : new ArrayList<>(served))
            register(host, false);
        served.clear();
        super.remove();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        ListTag list = new ListTag();
        for (ResourceLocation id : hostBlocks)
            list.add(StringTag.valueOf(id.toString()));
        tag.put("Hosts", list);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        List<ResourceLocation> loaded = new ArrayList<>();
        ListTag list = tag.getList("Hosts", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
            if (id != null)
                loaded.add(id);
        }
        hostBlocks = loaded;
    }

    /** What a Display Link shows. */
    public List<MutableComponent> readout() {
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable(KEY + "hub.serving", hostBlocks.size(), MAX_HOSTS));
        lines.add(Component.translatable(KEY + (shut() ? "hub.shut" : "hub.open")));
        return lines;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "hub.serving", hostBlocks.size(), MAX_HOSTS)
            .withStyle(ChatFormatting.GRAY)));
        for (ResourceLocation id : hostBlocks)
            tooltip.add(Component.literal("      ").append(BuiltInRegistries.BLOCK.get(id).getName()).withStyle(ChatFormatting.DARK_GRAY));
        boolean shut = shut();
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + (shut ? "hub.shut" : "hub.open"))
            .withStyle(shut ? ChatFormatting.RED : ChatFormatting.GREEN)));
        tooltip.add(Component.literal("    ").append(Component.translatable(mode().getTranslationKey())
            .withStyle(ChatFormatting.DARK_GRAY)));
        return true;
    }
}

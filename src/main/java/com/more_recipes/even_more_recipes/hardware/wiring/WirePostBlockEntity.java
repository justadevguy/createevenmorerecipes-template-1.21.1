package com.more_recipes.even_more_recipes.hardware.wiring;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * BlockEntity for {@link WirePostBlock}: stores up to {@value #MAX_LINKS} linked post positions
 * and propagates Redstone signals on change with zero per-tick polling.
 */
public class WirePostBlockEntity extends BlockEntity {

    public static final int MAX_LINKS = 4;
    public static final int MAX_RANGE_SQR = 24 * 24;

    private final List<BlockPos> links = new ArrayList<>();
    private int networkPower;

    public WirePostBlockEntity(BlockPos pos, BlockState state) {
        super(HardwareWiring.WIRE_POST_BE.get(), pos, state);
    }

    public List<BlockPos> links() {
        return links;
    }

    public int networkPower() {
        return networkPower;
    }

    public boolean addLink(BlockPos target) {
        if (links.size() >= MAX_LINKS || links.contains(target) || target.equals(worldPosition)) {
            return false;
        }
        if (worldPosition.distSqr(target) > MAX_RANGE_SQR) {
            return false;
        }
        links.add(target);
        sync();
        return true;
    }

    public void removeLink(BlockPos target) {
        if (links.remove(target)) {
            sync();
        }
    }

    public void clearLinks(Level level) {
        for (BlockPos other : List.copyOf(links)) {
            if (level.getBlockEntity(other) instanceof WirePostBlockEntity otherBe) {
                otherBe.removeLink(worldPosition);
            }
        }
        if (!links.isEmpty()) {
            links.clear();
            sync();
        }
        recomputeNetwork(level, new HashSet<>());
    }

    public void recomputeNetwork(Level level, Set<BlockPos> visited) {
        if (level.isClientSide) {
            return;
        }
        List<BlockPos> component = new ArrayList<>();
        collectComponent(level, worldPosition, component, visited);
        int maxSignal = 0;
        for (BlockPos p : component) {
            int local = level.getBestNeighborSignal(p);
            if (local > maxSignal) {
                maxSignal = local;
            }
        }
        for (BlockPos p : component) {
            if (level.getBlockEntity(p) instanceof WirePostBlockEntity be && be.networkPower != maxSignal) {
                be.networkPower = maxSignal;
                be.sync();
                level.updateNeighborsAt(p, be.getBlockState().getBlock());
            }
        }
    }

    private static void collectComponent(Level level, BlockPos pos, List<BlockPos> out, Set<BlockPos> visited) {
        if (!visited.add(pos)) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof WirePostBlockEntity be)) {
            return;
        }
        out.add(pos);
        for (BlockPos next : be.links) {
            collectComponent(level, next, out, visited);
        }
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag list = new ListTag();
        for (BlockPos p : links) {
            CompoundTag entry = new CompoundTag();
            entry.put("Pos", NbtUtils.writeBlockPos(p));
            list.add(entry);
        }
        tag.put("Links", list);
        tag.putInt("NetworkPower", networkPower);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        links.clear();
        ListTag list = tag.getList("Links", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            NbtUtils.readBlockPos(list.getCompound(i), "Pos").ifPresent(links::add);
        }
        networkPower = tag.getInt("NetworkPower");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

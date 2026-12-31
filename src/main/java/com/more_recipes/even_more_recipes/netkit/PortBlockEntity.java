package com.more_recipes.even_more_recipes.netkit;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticBlock;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** The taking port does the work: it looks up the giving ports of its network and hands them what its block holds. */
public class PortBlockEntity extends SmartBlockEntity {

    /** Ticks between two moves of items; fluid and redstone move every time the port looks. */
    public static final int ITEM_TICKS = 8;
    private static final int STEP = 4;

    private final List<BlockPos> outlets = new ArrayList<>();
    private int generation = -1;
    private int next;
    private int signal;

    public PortBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int signal() {
        return signal;
    }

    private PortBlock port() {
        return (PortBlock) getBlockState().getBlock();
    }

    private BlockPos faced() {
        return worldPosition.relative(getBlockState().getValue(PortBlock.FACING));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        NetSpec spec = port().spec();
        boolean out = getBlockState().getValue(PortBlock.OUT);
        int every = spec.carries() == NetSpec.Carries.ITEMS ? ITEM_TICKS : STEP;
        if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), every) != 0)
            return;
        if (spec.carries() == NetSpec.Carries.REDSTONE) {
            if (out)
                listen();
        } else if (!out && !level.hasNeighborSignal(worldPosition)) {
            if (spec.carries() == NetSpec.Carries.ITEMS)
                moveItems(spec.rate());
            else
                moveFluid(spec.rate() * every);
        }
    }

    /** A giving redstone port repeats the strongest signal any taking port of the network reads. */
    private void listen() {
        int strongest = 0;
        for (BlockPos pos : ports(false)) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof PortBlock) {
                Direction towards = state.getValue(PortBlock.FACING);
                strongest = Math.max(strongest, level.getSignal(pos.relative(towards), towards));
            }
        }
        if (strongest == signal)
            return;
        signal = strongest;
        setChanged();
        level.setBlock(worldPosition, getBlockState().setValue(PortBlock.POWERED, signal > 0), 2);
        level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        level.updateNeighborsAt(faced(), getBlockState().getBlock());
    }

    private void moveItems(int amount) {
        Direction towards = getBlockState().getValue(PortBlock.FACING);
        IItemHandler source = level.getCapability(Capabilities.ItemHandler.BLOCK, faced(), towards.getOpposite());
        List<BlockPos> giving = ports(true);
        if (source == null || giving.isEmpty())
            return;
        for (int slot = 0; slot < source.getSlots(); slot++) {
            ItemStack offered = source.extractItem(slot, amount, true);
            if (offered.isEmpty())
                continue;
            for (int i = 0; i < giving.size(); i++) {
                BlockPos pos = giving.get(Math.floorMod(next + i, giving.size()));
                IItemHandler target = beyond(Capabilities.ItemHandler.BLOCK, pos);
                if (target == null)
                    continue;
                int fits = offered.getCount() - ItemHandlerHelper.insertItem(target, offered, true).getCount();
                if (fits > 0) {
                    ItemHandlerHelper.insertItem(target, source.extractItem(slot, fits, false), false);
                    next += i + 1;
                    return;
                }
            }
        }
    }

    private void moveFluid(int amount) {
        Direction towards = getBlockState().getValue(PortBlock.FACING);
        IFluidHandler source = level.getCapability(Capabilities.FluidHandler.BLOCK, faced(), towards.getOpposite());
        List<BlockPos> giving = ports(true);
        if (source == null || giving.isEmpty() || !port().spec().accepts(source.drain(amount, IFluidHandler.FluidAction.SIMULATE)))
            return;
        int left = amount;
        for (int i = 0; i < giving.size() && left > 0; i++) {
            IFluidHandler target = beyond(Capabilities.FluidHandler.BLOCK, giving.get(Math.floorMod(next + i, giving.size())));
            if (target != null)
                left -= FluidUtil.tryFluidTransfer(target, source, left, true).getAmount();
        }
        next++;
    }

    /** The handler of the block a giving port faces; null when the port or its block is gone. */
    private <T> T beyond(BlockCapability<T, Direction> capability, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof PortBlock))
            return null;
        Direction towards = state.getValue(PortBlock.FACING);
        BlockPos at = pos.relative(towards);
        return at.equals(faced()) || !level.isLoaded(at) ? null : level.getCapability(capability, at, towards.getOpposite());
    }

    /** The giving (or taking) ports of this network, looked up again only when some network changed. */
    private List<BlockPos> ports(boolean giving) {
        if (generation == NetKit.generation() && level.getGameTime() % 100 != 0)
            return outlets;
        generation = NetKit.generation();
        outlets.clear();
        Block conduit = port().conduit();
        int reach = port().spec().reach();
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        seen.add(worldPosition);
        open.add(worldPosition);
        int pieces = 0;
        while (!open.isEmpty()) {
            BlockPos pos = open.poll();
            BlockState state = level.getBlockState(pos);
            for (Direction side : Direction.values()) {
                if (!PneumaticBlock.connected(state, side))
                    continue;
                BlockPos other = pos.relative(side);
                if (!level.isLoaded(other) || !seen.add(other))
                    continue;
                BlockState found = level.getBlockState(other);
                if (found.is(conduit) && pieces < reach) {
                    pieces++;
                    open.add(other);
                } else if (found.getBlock() instanceof PortBlock port && port.conduit() == conduit
                    && found.getValue(PortBlock.OUT) == giving) {
                    outlets.add(other);
                }
            }
        }
        return outlets;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Signal", signal);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        signal = tag.getInt("Signal");
    }
}

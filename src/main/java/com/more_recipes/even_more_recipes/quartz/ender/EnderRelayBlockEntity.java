package com.more_recipes.even_more_recipes.quartz.ender;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.kinetic.wireless.WirelessLinkBehaviour;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler.Frequency;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.createmod.catnip.data.Couple;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Ender Relay (Quartz Q9, end): a kinetic block (16 SU per RPM, needs {@value #MIN_RPM} RPM, otherwise idle) that
 * faces an inventory or tank. It carries two ghost frequency slots like a Redstone Link (the same
 * {@link WirelessLinkBehaviour} the Kinetic Transmitter uses, so Create draws and sets them). A relay powered by
 * redstone is a <b>sender</b>, an unpowered one a <b>receiver</b>. Every {@value #INTERVAL} ticks (staggered by
 * position) a running sender takes up to {@value #ITEMS_PER_PASS} items from the inventory it faces and up to
 * {@value #FLUID_PER_PASS} mB from the tank it faces, and pushes them into the inventories and tanks faced by the
 * running receivers on the same frequency in the same dimension, taking the receivers in turn (round robin, one
 * rotating start per kind). Loaded relays only, at any distance, so no distance is ever measured and a sub-level
 * needs nothing special: every position is read in its own level's frame.
 * <p>
 * Nothing is created: items and fluid are only moved (a stack a receiver refuses stays in the source). Targets are
 * reached through {@link BlockCapabilityCache}s, one per kind, rebuilt only when the relay turns.
 */
public class EnderRelayBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 16;
    public static final float MIN_RPM = 32;
    public static final int INTERVAL = 10;
    public static final int ITEMS_PER_PASS = 16;
    public static final int FLUID_PER_PASS = 1000;

    // Set in addBehaviours, which runs inside Create's constructor (no initialiser).
    private WirelessLinkBehaviour link;

    /** Powered by redstone: a sender. */
    private boolean sender;
    @Nullable
    private Couple<Frequency> registeredKey;
    private @Nullable BlockCapabilityCache<IItemHandler, Direction> itemCache;
    private @Nullable BlockCapabilityCache<IFluidHandler, Direction> fluidCache;
    private @Nullable Direction cachedFacing;
    private int itemTurn;
    private int fluidTurn;

    // Last pass of a sender (saved and synced for the goggles).
    private int lastItems;
    private int lastFluid;
    private int lastReceivers;
    private boolean syncPending;

    public EnderRelayBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        link = new WirelessLinkBehaviour(this, false, this::reregister, EnderRelaySlot::new);
        behaviours.add(link);
    }

    public WirelessLinkBehaviour link() {
        return link;
    }

    public Couple<Frequency> frequency() {
        return link.frequency();
    }

    private boolean hasFrequency() {
        Couple<Frequency> key = frequency();
        return !key.getFirst().getStack().isEmpty() || !key.getSecond().getStack().isEmpty();
    }

    public boolean isSender() {
        return sender;
    }

    /** Turning fast enough and not overstressed. */
    public boolean isRunning() {
        return Math.abs(getSpeed()) >= MIN_RPM && !overStressed;
    }

    public Direction facing() {
        return getBlockState().getValue(DirectionalKineticBlock.FACING);
    }

    // ---- Registry -----------------------------------------------------------------------------------------------

    /** Files the relay under its current frequency (called when it loads and when the frequency changes). */
    private void reregister() {
        if (level == null || level.isClientSide)
            return;
        if (registeredKey != null)
            EnderRelayNetwork.remove(level, registeredKey, worldPosition);
        registeredKey = null;
        if (hasFrequency()) {
            registeredKey = frequency();
            EnderRelayNetwork.add(level, registeredKey, worldPosition);
        }
        updateSignal();
    }

    private void unregister() {
        if (level != null && !level.isClientSide && registeredKey != null)
            EnderRelayNetwork.remove(level, registeredKey, worldPosition);
        registeredKey = null;
    }

    @Override
    public void remove() {
        unregister();
        super.remove();
    }

    @Override
    public void onChunkUnloaded() {
        unregister();
        super.onChunkUnloaded();
    }

    /** Re-reads the redstone signal (the block calls this on every neighbour update). */
    public void updateSignal() {
        if (level == null || level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(worldPosition);
        if (powered != sender) {
            sender = powered;
            setChanged();
            syncPending = true;
        }
    }

    // ---- Ticking ------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        if (syncPending && server.getGameTime() % 5 == 0) {
            syncPending = false;
            sendData();
        }
        if (Math.floorMod(server.getGameTime() + worldPosition.hashCode(), INTERVAL) != 0)
            return;
        if (!sender || !isRunning() || registeredKey == null)
            return;
        pass(server);
    }

    private void pass(ServerLevel server) {
        List<EnderRelayBlockEntity> receivers = new ArrayList<>();
        for (EnderRelayBlockEntity relay : EnderRelayNetwork.on(server, registeredKey))
            if (relay != this && !relay.sender && relay.isRunning())
                receivers.add(relay);
        int items = 0;
        int fluid = 0;
        if (!receivers.isEmpty()) {
            items = moveItems(receivers);
            fluid = moveFluid(receivers);
        }
        if (items != lastItems || fluid != lastFluid || receivers.size() != lastReceivers) {
            lastItems = items;
            lastFluid = fluid;
            lastReceivers = receivers.size();
            syncPending = true;
        }
        if (items > 0 || fluid > 0)
            server.sendParticles(ParticleTypes.PORTAL, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                worldPosition.getZ() + 0.5, 4, 0.25, 0.1, 0.25, 0.3);
    }

    // ---- Targets ------------------------------------------------------------------------------------------------

    private void buildCaches(ServerLevel server) {
        Direction facing = facing();
        BlockPos target = worldPosition.relative(facing);
        itemCache = BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, server, target, facing.getOpposite());
        fluidCache = BlockCapabilityCache.create(Capabilities.FluidHandler.BLOCK, server, target, facing.getOpposite());
        cachedFacing = facing;
    }

    private void ensureCaches() {
        if (level instanceof ServerLevel server && (itemCache == null || cachedFacing != facing()))
            buildCaches(server);
    }

    /** The inventory this relay faces, or null. */
    private @Nullable IItemHandler items() {
        ensureCaches();
        return itemCache == null ? null : itemCache.getCapability();
    }

    /** The tank this relay faces, or null. */
    private @Nullable IFluidHandler fluids() {
        ensureCaches();
        return fluidCache == null ? null : fluidCache.getCapability();
    }

    // ---- Moving -------------------------------------------------------------------------------------------------

    /** Moves up to {@value #ITEMS_PER_PASS} items from the inventory in front to the receivers' inventories; returns how many. */
    private int moveItems(List<EnderRelayBlockEntity> receivers) {
        IItemHandler source = items();
        if (source == null)
            return 0;
        int budget = ITEMS_PER_PASS;
        int moved = 0;
        int count = receivers.size();
        for (int slot = 0; slot < source.getSlots() && budget > 0; slot++) {
            while (budget > 0) {
                ItemStack peek = source.extractItem(slot, budget, true);
                if (peek.isEmpty())
                    break;
                boolean sent = false;
                for (int i = 0; i < count && !sent; i++) {
                    int index = Math.floorMod(itemTurn + i, count);
                    IItemHandler target = receivers.get(index).items();
                    if (target == null)
                        continue;
                    ItemStack rest = ItemHandlerHelper.insertItemStacked(target, peek.copy(), true);
                    int accepted = peek.getCount() - rest.getCount();
                    if (accepted <= 0)
                        continue;
                    ItemStack taken = source.extractItem(slot, accepted, false);
                    if (taken.isEmpty())
                        continue;
                    ItemStack left = ItemHandlerHelper.insertItemStacked(target, taken, false);
                    if (!left.isEmpty())
                        // The receiver took less than it promised: put the rest back where it came from.
                        ItemHandlerHelper.insertItemStacked(source, left, false);
                    int done = taken.getCount() - left.getCount();
                    budget -= done;
                    moved += done;
                    itemTurn = Math.floorMod(index + 1, count);
                    sent = done > 0;
                }
                if (!sent)
                    break;
            }
        }
        return moved;
    }

    /** Moves up to {@value #FLUID_PER_PASS} mB from the tank in front to the receivers' tanks; returns how much. */
    private int moveFluid(List<EnderRelayBlockEntity> receivers) {
        IFluidHandler source = fluids();
        if (source == null)
            return 0;
        int budget = FLUID_PER_PASS;
        int moved = 0;
        int count = receivers.size();
        // One round is enough: every receiver is offered once.
        for (int attempt = 0; attempt < count && budget > 0; attempt++) {
            FluidStack peek = source.drain(budget, IFluidHandler.FluidAction.SIMULATE);
            if (peek.isEmpty())
                break;
            int index = Math.floorMod(fluidTurn + attempt, count);
            IFluidHandler target = receivers.get(index).fluids();
            if (target == null)
                continue;
            int accepted = target.fill(peek.copy(), IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0)
                continue;
            FluidStack taken = source.drain(peek.copyWithAmount(accepted), IFluidHandler.FluidAction.EXECUTE);
            if (taken.isEmpty())
                continue;
            int filled = target.fill(taken.copy(), IFluidHandler.FluidAction.EXECUTE);
            if (filled < taken.getAmount())
                source.fill(taken.copyWithAmount(taken.getAmount() - filled), IFluidHandler.FluidAction.EXECUTE);
            budget -= filled;
            moved += filled;
            fluidTurn = Math.floorMod(index + 1, count);
        }
        return moved;
    }

    // ---- Saving -------------------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putBoolean("Sender", sender);
        compound.putInt("LastItems", lastItems);
        compound.putInt("LastFluid", lastFluid);
        compound.putInt("LastReceivers", lastReceivers);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        sender = compound.getBoolean("Sender");
        lastItems = compound.getInt("LastItems");
        lastFluid = compound.getInt("LastFluid");
        lastReceivers = compound.getInt("LastReceivers");
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String base = "createevenmorerecipes.quartz.ender.relay.";
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(line(Component.translatable(base + (sender ? "sender" : "receiver")), ChatFormatting.AQUA));
        if (!hasFrequency())
            tooltip.add(line(Component.translatable(base + "no_frequency"), ChatFormatting.GOLD));
        if (!isRunning())
            tooltip.add(line(Component.translatable(base + "too_slow", (int) MIN_RPM), ChatFormatting.GOLD));
        else if (sender && hasFrequency()) {
            if (lastReceivers == 0)
                tooltip.add(line(Component.translatable(base + "no_receivers"), ChatFormatting.GRAY));
            else
                tooltip.add(line(Component.translatable(base + "moved", lastItems, lastFluid, lastReceivers), ChatFormatting.GREEN));
        }
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }
}

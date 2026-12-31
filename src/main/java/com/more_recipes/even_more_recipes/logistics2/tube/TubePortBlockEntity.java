package com.more_recipes.even_more_recipes.logistics2.tube;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNetwork;
import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticPackets;
import com.more_recipes.even_more_recipes.millworks.pneumatic.TubeItem;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.filter.PackageFilterItem;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * A Tube Port. Its Package Filter (top face, north face when it faces up or down) is its address.
 * <ul>
 * <li><b>Receive</b>: takes the packages routed to it into the inventory it faces. A set filter takes the packages
 * whose address matches it (globs as on a Frogport); an empty slot makes it a <i>fallback</i> port that only gets the
 * packages no other port of the network takes (put one against a Frogport to hand everything else to a chain line).
 * A package the inventory cannot hold when it arrives waits here (up to {@value #MAX_PENDING}, retried every
 * {@value #INTERVAL} ticks); while any wait, the port takes no new ones.</li>
 * <li><b>Send</b>: every {@value #INTERVAL} ticks it pulls a package out of the inventory it faces (only packages
 * whose address matches its filter, when one is set) and launches it toward the nearest receiving port that takes it,
 * if the network is powered, has room and such a port is in range. Nothing is taken out otherwise. Redstone pauses it.</li>
 * </ul>
 */
public class TubePortBlockEntity extends PackagePartBlockEntity implements IHaveGoggleInformation {

    /** Ticks between two sends (and two retries of waiting packages). */
    public static final int INTERVAL = 10;
    /** As many as can be in flight, so a full inventory never makes the port drop one. */
    public static final int MAX_PENDING = PackageTubes.MAX_IN_FLIGHT;

    private FilteringBehaviour filtering;
    private final List<ItemStack> pending = new ArrayList<>();
    private long moved;
    private String lastAddress = "";
    private int cooldown = INTERVAL;
    /** Network speed and packages in flight as the client shows them (synced when they change). */
    private float netSpeed;
    private int netFlight;

    public TubePortBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == filterSide(state)))
            .withPredicate(stack -> stack.getItem() instanceof PackageFilterItem)
            .withCallback(stack -> invalidateNetwork());
        behaviours.add(filtering);
    }

    private static Direction filterSide(BlockState state) {
        Direction facing = state.getValue(TubePortBlock.FACING);
        return facing.getAxis() == Direction.Axis.Y ? Direction.NORTH : Direction.UP;
    }

    public PortMode mode() {
        return getBlockState().getValue(TubePortBlock.MODE);
    }

    public boolean hasAddress() {
        return filtering != null && !filtering.getFilter().isEmpty();
    }

    /** The address pattern of the filter ("" for a blank filter or none). */
    public String address() {
        return hasAddress() ? PackageItem.getAddress(filtering.getFilter()) : "";
    }

    public long packagesMoved() {
        return moved;
    }

    public String lastAddress() {
        return lastAddress;
    }

    int comparatorOutput() {
        return Math.min(15, pending.size() * 15 / MAX_PENDING);
    }

    private IItemHandler inventory() {
        Direction facing = getBlockState().getValue(TubePortBlock.FACING);
        return level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing), facing.getOpposite());
    }

    // ---- Receiving ----------------------------------------------------------------------------------------------

    @Override
    protected boolean isTerminal() {
        return true;
    }

    @Override
    protected boolean isFallback() {
        return !hasAddress();
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        if (mode() != PortMode.RECEIVE || !pending.isEmpty() || !PackageItem.isPackage(stack))
            return 0;
        if (hasAddress() && !PackageItem.matchAddress(stack, address()))
            return 0;
        IItemHandler inventory = inventory();
        if (inventory == null)
            return 0;
        ItemStack left = ItemHandlerHelper.insertItem(inventory, stack, true);
        return stack.getCount() - left.getCount();
    }

    @Override
    protected void arrive(TubeItem item) {
        items.remove(item);
        setChanged();
        IItemHandler inventory = mode() == PortMode.RECEIVE ? inventory() : null;
        ItemStack left = inventory == null ? item.stack : ItemHandlerHelper.insertItem(inventory, item.stack, false);
        if (left.getCount() < item.stack.getCount())
            delivered(item.stack);
        if (left.isEmpty()) {
            PneumaticNetwork network = networkIfValid();
            if (network != null)
                network.addFlight(-1);
        } else if (pending.size() < MAX_PENDING) {
            pending.add(left);
            notifyComparator();
        } else {
            // Cannot happen while MAX_PENDING >= the in-flight cap; kept so nothing is ever lost silently.
            ItemStack drop = left;
            if (level instanceof ServerLevel server)
                Containers.dropItemStack(server, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                    worldPosition.getZ() + 0.5, drop);
            PneumaticNetwork network = networkIfValid();
            if (network != null)
                network.addFlight(-1);
        }
    }

    private void delivered(ItemStack stack) {
        moved++;
        lastAddress = PackageItem.getAddress(stack);
    }

    private void retryPending() {
        if (pending.isEmpty())
            return;
        IItemHandler inventory = mode() == PortMode.RECEIVE ? inventory() : null;
        if (inventory == null)
            return;
        for (int i = pending.size() - 1; i >= 0; i--) {
            ItemStack stack = pending.get(i);
            ItemStack left = ItemHandlerHelper.insertItem(inventory, stack, false);
            if (left.getCount() < stack.getCount())
                delivered(stack);
            if (left.isEmpty()) {
                pending.remove(i);
                PneumaticNetwork network = networkIfValid();
                if (network != null)
                    network.addFlight(-1);
            } else {
                pending.set(i, left);
            }
        }
        setChanged();
        notifyComparator();
    }

    private void notifyComparator() {
        if (level != null)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    @Override
    protected int heldCount() {
        return items.size() + pending.size();
    }

    // ---- Sending ------------------------------------------------------------------------------------------------

    @Override
    protected void serverTick() {
        super.serverTick();
        if (--cooldown > 0)
            return;
        cooldown = INTERVAL;
        retryPending();
        if (mode() == PortMode.SEND && !level.hasNeighborSignal(worldPosition))
            trySend();
        syncStats();
    }

    private void trySend() {
        IItemHandler inventory = inventory();
        if (inventory == null)
            return;
        PneumaticNetwork network = null;
        int tried = 0;
        for (int slot = 0; slot < inventory.getSlots() && tried < 4; slot++) {
            ItemStack stack = inventory.extractItem(slot, 1, true);
            if (stack.isEmpty() || !PackageItem.isPackage(stack))
                continue;
            if (hasAddress() && !PackageItem.matchAddress(stack, address()))
                continue;
            if (network == null) {
                network = network();
                if (!network.hasRoom() || network.speed(level) <= 0)
                    return;
            }
            tried++;
            PneumaticNetwork.Plan plan = network.plan(level, this, stack, PackageTubes.RANGE);
            if (plan == null)
                continue;
            ItemStack taken = inventory.extractItem(slot, 1, false);
            if (taken.isEmpty())
                continue;
            TubeItem flight = new TubeItem(level.getRandom().nextLong(), taken, plan.route(), worldPosition,
                Math.min(network.speed(level), plan.cap()), 0f);
            launch(flight);
            network.addFlight(1);
            PneumaticPackets.sendStart((ServerLevel) level, flight);
            return;
        }
    }

    private void syncStats() {
        PneumaticNetwork network = network();
        float speed = network.speed(level);
        int flight = network.inFlight();
        if (speed != netSpeed || flight != netFlight) {
            netSpeed = speed;
            netFlight = flight;
            sendData();
        }
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel server) {
            for (ItemStack stack : pending)
                Containers.dropItemStack(server, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                    worldPosition.getZ() + 0.5, stack);
            pending.clear();
        }
    }

    // ---- Saving and goggles -------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Moved", moved);
        tag.putString("LastAddress", lastAddress);
        if (clientPacket) {
            tag.putFloat("NetSpeed", netSpeed);
            tag.putInt("NetFlight", netFlight);
            tag.putInt("Waiting", pending.size());
        } else if (!pending.isEmpty()) {
            ListTag list = new ListTag();
            for (ItemStack stack : pending)
                list.add(stack.save(registries));
            tag.put("Pending", list);
        }
    }

    private int clientWaiting;

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        moved = tag.getLong("Moved");
        lastAddress = tag.getString("LastAddress");
        if (clientPacket) {
            netSpeed = tag.getFloat("NetSpeed");
            netFlight = tag.getInt("NetFlight");
            clientWaiting = tag.getInt("Waiting");
            return;
        }
        pending.clear();
        for (Tag entry : tag.getList("Pending", Tag.TAG_COMPOUND)) {
            ItemStack stack = ItemStack.parseOptional(registries, (CompoundTag) entry);
            if (!stack.isEmpty())
                pending.add(stack);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(
            "createevenmorerecipes.logistics2.tube.mode." + mode().getSerializedName())).withStyle(ChatFormatting.AQUA));
        Component address = hasAddress()
            ? Component.translatable("createevenmorerecipes.logistics2.tube.address", PackageTubes.shown(address()))
            : Component.translatable(mode() == PortMode.RECEIVE ? "createevenmorerecipes.logistics2.tube.fallback"
                : "createevenmorerecipes.logistics2.tube.sends_all");
        tooltip.add(Component.literal("    ").append(address).withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.pneumatic.speed",
            String.format("%.2f", netSpeed))).withStyle(netSpeed > 0 ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.logistics2.tube.in_flight",
            netFlight, PackageTubes.MAX_IN_FLIGHT)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.logistics2.tube.moved",
            moved)).withStyle(ChatFormatting.GRAY));
        if (clientWaiting > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.logistics2.tube.waiting",
                clientWaiting)).withStyle(ChatFormatting.GOLD));
        return true;
    }
}

package com.more_recipes.even_more_recipes.millworks.pneumatic;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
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
 * A Pneumatic Tube Endpoint. In {@code extract} mode, every {@value #INTERVAL} ticks it looks for a stack in the
 * inventory it faces that matches its filter (empty = anything) and, if the network is powered, has room for it and an
 * insert endpoint that takes some of it, launches it ({@link PneumaticNetwork#plan}); nothing is taken out when
 * nothing accepts it. In {@code insert} mode it accepts the matching stacks that arrive (and lets in only those the
 * inventory can take); what the inventory cannot hold when the stack arrives waits here and is retried every
 * {@value #INTERVAL} ticks.
 */
public class PneumaticEndpointBlockEntity extends PneumaticNodeBlockEntity implements IHaveGoggleInformation {

    /** Ticks between two extractions (and two retries of blocked stacks). */
    public static final int INTERVAL = 20;

    private FilteringBehaviour filtering;
    private final List<ItemStack> pending = new ArrayList<>();
    private long moved;
    private int cooldown = INTERVAL;
    /** Network speed and stacks in flight as the client shows them (synced when they change). */
    private float netSpeed;
    private int netFlight;

    public PneumaticEndpointBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == filterSide(state)));
        behaviours.add(filtering);
    }

    /** The filter sits on the top face (on the north face when the endpoint faces up or down). */
    private static Direction filterSide(BlockState state) {
        Direction facing = state.getValue(PneumaticEndpointBlock.FACING);
        return facing.getAxis() == Direction.Axis.Y ? Direction.NORTH : Direction.UP;
    }

    public EndpointMode mode() {
        return getBlockState().getValue(PneumaticEndpointBlock.MODE);
    }

    public long itemsMoved() {
        return moved;
    }

    private IItemHandler inventory() {
        Direction facing = getBlockState().getValue(PneumaticEndpointBlock.FACING);
        return level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing), facing.getOpposite());
    }

    // ---- Receiving ----------------------------------------------------------------------------------------------

    @Override
    protected boolean isTerminal() {
        return true;
    }

    /** How many of {@code stack} this endpoint would take now (0 unless it is an insert endpoint whose filter matches). */
    @Override
    protected int acceptedCount(ItemStack stack) {
        if (mode() != EndpointMode.INSERT || (filtering != null && !filtering.test(stack)))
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
        IItemHandler inventory = mode() == EndpointMode.INSERT ? inventory() : null;
        ItemStack left = inventory == null ? item.stack : ItemHandlerHelper.insertItem(inventory, item.stack, false);
        moved += item.stack.getCount() - left.getCount();
        if (left.isEmpty()) {
            PneumaticNetwork network = networkIfValid();
            if (network != null)
                network.addFlight(-1);
        } else {
            pending.add(left);
        }
    }

    private void retryPending() {
        if (pending.isEmpty())
            return;
        IItemHandler inventory = mode() == EndpointMode.INSERT ? inventory() : null;
        if (inventory == null)
            return;
        for (int i = pending.size() - 1; i >= 0; i--) {
            ItemStack stack = pending.get(i);
            ItemStack left = ItemHandlerHelper.insertItem(inventory, stack, false);
            moved += stack.getCount() - left.getCount();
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
        if (mode() == EndpointMode.EXTRACT)
            tryExtract();
        syncStats();
    }

    private void tryExtract() {
        IItemHandler inventory = inventory();
        if (inventory == null)
            return;
        PneumaticNetwork network = null;
        int tried = 0;
        for (int slot = 0; slot < inventory.getSlots() && tried < 4; slot++) {
            ItemStack stack = inventory.extractItem(slot, inventory.getStackInSlot(slot).getMaxStackSize(), true);
            if (stack.isEmpty() || !filtering.test(stack))
                continue;
            if (network == null) {
                network = network();
                if (!network.hasRoom() || network.speed(level) <= 0)
                    return;
            }
            tried++;
            PneumaticNetwork.Plan plan = network.plan(level, this, stack);
            if (plan == null)
                continue;
            ItemStack taken = inventory.extractItem(slot, Math.min(stack.getCount(), plan.accepted()), false);
            if (taken.isEmpty())
                continue;
            TubeItem flight = new TubeItem(level.getRandom().nextLong(), taken, plan.route(), worldPosition,
                network.speed(level), 0f);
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
        if (clientPacket) {
            tag.putFloat("NetSpeed", netSpeed);
            tag.putInt("NetFlight", netFlight);
        } else if (!pending.isEmpty()) {
            ListTag list = new ListTag();
            for (ItemStack stack : pending)
                list.add(stack.save(registries));
            tag.put("Pending", list);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        moved = tag.getLong("Moved");
        if (clientPacket) {
            netSpeed = tag.getFloat("NetSpeed");
            netFlight = tag.getInt("NetFlight");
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
            "createevenmorerecipes.millworks.pneumatic.mode." + mode().getSerializedName())).withStyle(ChatFormatting.AQUA));
        if (filtering != null && !filtering.getFilter().isEmpty())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.pneumatic.filter",
                filtering.getFilter().getHoverName())).withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.pneumatic.speed",
            String.format("%.2f", netSpeed))).withStyle(netSpeed > 0 ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.pneumatic.in_flight",
            netFlight, MAX_IN_FLIGHT)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.pneumatic.moved",
            moved)).withStyle(ChatFormatting.GRAY));
        return true;
    }
}

package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.more_recipes.even_more_recipes.millworks.pneumatic.TubeItem;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Coupler: holds a Tractor Trolley and couples the trolleys that arrive behind it; it sends the train on when it is full,
 * or with at least one wagon while powered. Decoupling Yard: takes a train and sends its wagons on one at a time (rear
 * first, each to its own address or Route Card), then the tractor; redstone pauses it.
 */
public class TrainYardBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    private ItemStack held = ItemStack.EMPTY;
    private int cooldown = Trolleys.YARD_INTERVAL;
    /** Trains sent (Coupler) or wagons sent (Decoupling Yard). */
    private long handled;

    public TrainYardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean decoupling() {
        return ((TrainYardBlock) getBlockState().getBlock()).decoupling();
    }

    public boolean holdsTrolley() {
        return !held.isEmpty();
    }

    public ItemStack heldTrolley() {
        return held;
    }

    public int wagons() {
        return Trains.count(held);
    }

    public long handled() {
        return handled;
    }

    int comparatorOutput() {
        return held.isEmpty() ? 0 : Trains.signal(wagons());
    }

    /** Whether {@code stack} may be put here now (by hand or by arriving). */
    boolean canPut(ItemStack stack) {
        if (held.isEmpty())
            return Trains.isTractor(stack) && (decoupling() ? Trains.count(stack) > 0 : Trains.count(stack) < Trolleys.MAX_WAGONS);
        return !decoupling() && Trains.canCouple(held, stack);
    }

    void put(ItemStack stack) {
        if (held.isEmpty())
            held = stack;
        else
            Trains.couple(held, stack);
        cooldown = Trolleys.YARD_INTERVAL;
        notifyChange();
    }

    /** The rear wagon, or the tractor when it has none. */
    ItemStack take() {
        ItemStack taken = Trains.uncouple(held);
        if (taken.isEmpty()) {
            taken = held;
            held = ItemStack.EMPTY;
        }
        notifyChange();
        return taken;
    }

    @Override
    protected boolean isTerminal() {
        return true;
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        if (!(stack.getItem() instanceof TrolleyItem) || isReserved() || routeCheck(stack) < 0 || !canPut(stack))
            return 0;
        return 1;
    }

    @Override
    protected void arrive(TubeItem item) {
        items.remove(item);
        setChanged();
        if (!canPut(item.stack)) {
            dropFlight(item);
            return;
        }
        ItemStack arrived = item.stack.copy();
        Routes.arrived(arrived, worldPosition);
        put(arrived);
        landed();
    }

    @Override
    protected void serverTick() {
        super.serverTick();
        if (--cooldown > 0 || held.isEmpty())
            return;
        cooldown = Trolleys.YARD_INTERVAL;
        boolean powered = level.hasNeighborSignal(worldPosition);
        if (decoupling()) {
            if (!powered)
                decouple();
        } else if (wagons() >= Trolleys.MAX_WAGONS || powered && wagons() > 0) {
            if (launchTrolley(held, destination -> true)) {
                held = ItemStack.EMPTY;
                handled++;
                notifyChange();
            } else {
                cooldown = LoadingStationBlockEntity.RETRY;
            }
        }
    }

    /** Sends the rear wagon on (or the bare tractor); waits when nothing takes it. */
    private void decouple() {
        List<ItemStack> wagons = Trains.wagons(held);
        ItemStack leaving = wagons.isEmpty() ? held : wagons.get(wagons.size() - 1);
        if (!launchTrolley(leaving, destination -> true)) {
            cooldown = LoadingStationBlockEntity.RETRY;
            return;
        }
        if (wagons.isEmpty()) {
            held = ItemStack.EMPTY;
        } else {
            Trains.uncouple(held);
            handled++;
        }
        notifyChange();
    }

    private void notifyChange() {
        setChanged();
        sendData();
        if (level != null)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel server && !held.isEmpty()) {
            Containers.dropItemStack(server, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, held);
            held = ItemStack.EMPTY;
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Handled", handled);
        if (!held.isEmpty())
            tag.put("Held", held.save(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        handled = tag.getLong("Handled");
        held = tag.contains("Held") ? ItemStack.parseOptional(registries, tag.getCompound("Held")) : ItemStack.EMPTY;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(held.isEmpty()
            ? Component.translatable("createevenmorerecipes.trolley.station.waiting")
            : Component.translatable("createevenmorerecipes.trolley.train.wagons", wagons(), Trolleys.MAX_WAGONS))
            .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    ").append(Component.translatable(decoupling()
            ? "createevenmorerecipes.trolley.train.decoupled" : "createevenmorerecipes.trolley.train.sent", handled))
            .withStyle(ChatFormatting.GRAY));
        return true;
    }
}

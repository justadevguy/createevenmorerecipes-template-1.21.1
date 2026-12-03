package com.more_recipes.even_more_recipes.advanced_logistics.requester;

import java.util.List;

import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlockEntity;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.createmod.catnip.codecs.CatnipCodecUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create's requester with {@link AdvancedRequester#ORDERS} order slots. Create's public fields
 * ({@code encodedRequest}, {@code encodedTargetAdress}, {@code allowPartialRequests}) always hold the slot picked
 * by the value box ({@link #editing}), so Create's screen, menu and configuration packet edit that slot unchanged.
 */
public class AdvancedRequesterBlockEntity extends RedstoneRequesterBlockEntity {

    private final PackageOrderWithCrafts[] orders = new PackageOrderWithCrafts[AdvancedRequester.ORDERS];
    private final String[] addresses = new String[AdvancedRequester.ORDERS];
    private final boolean[] partial = new boolean[AdvancedRequester.ORDERS];

    // Set in addBehaviours, which runs inside the super constructor: no initialisers on these.
    private ScrollValueBehaviour slotSelector;
    private int editing;
    private int pendingStrength;

    public AdvancedRequesterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        for (int i = 0; i < AdvancedRequester.ORDERS; i++) {
            orders[i] = PackageOrderWithCrafts.empty();
            addresses[i] = "";
        }
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        slotSelector = new ScrollValueBehaviour(Component.translatable("createevenmorerecipes.advanced_requester.editing"),
            this, new CenteredSideValueBoxTransform((state, d) -> d == Direction.UP))
            .between(1, AdvancedRequester.ORDERS)
            .withCallback(this::selectSlot);
        slotSelector.value = 1;
        behaviours.add(slotSelector);
    }

    /** Stores the edited order back into its slot and loads another one into Create's fields. */
    private void selectSlot(int oneBased) {
        storeEditing();
        editing = oneBased - 1;
        loadSlot(editing);
        notifyUpdate();
    }

    private void storeEditing() {
        orders[editing] = encodedRequest;
        addresses[editing] = encodedTargetAdress;
        partial[editing] = allowPartialRequests;
    }

    private void loadSlot(int slot) {
        encodedRequest = orders[slot];
        encodedTargetAdress = addresses[slot];
        allowPartialRequests = partial[slot];
    }

    public void setOrder(int slot, PackageOrderWithCrafts order, String address) {
        storeEditing();
        orders[slot] = order;
        addresses[slot] = address;
        loadSlot(editing);
        notifyUpdate();
    }

    public PackageOrderWithCrafts getOrder(int slot) {
        storeEditing();
        return orders[slot];
    }

    /**
     * Create sends its one order on the rising edge. We note the edge and send on the next tick, when a signal
     * coming through redstone dust has settled at its final strength.
     */
    @Override
    protected void onRedstonePowerChanged() {
        boolean powered = level.hasNeighborSignal(worldPosition);
        if (redstonePowered == powered)
            return;
        lastRequestSucceeded = false;
        if (powered)
            pendingStrength = Math.max(1, level.getBestNeighborSignal(worldPosition));
        redstonePowered = powered;
        notifyUpdate();
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide || pendingStrength == 0)
            return;
        int strength = level.getBestNeighborSignal(worldPosition);
        send(AdvancedRequester.orderFor(strength > 0 ? strength : pendingStrength));
        pendingStrength = 0;
    }

    /** Sends one slot's order through Create's own request logic (stock check, partial rule, effects). */
    public void send(int slot) {
        storeEditing();
        loadSlot(slot);
        triggerRequest();
        loadSlot(editing);
        notifyUpdate();
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        editing = Math.clamp(slotSelector.getValue() - 1, 0, AdvancedRequester.ORDERS - 1);
        pendingStrength = tag.getInt("PendingStrength");
        ListTag list = tag.getList("Orders", Tag.TAG_COMPOUND);
        for (int i = 0; i < AdvancedRequester.ORDERS; i++) {
            CompoundTag entry = i < list.size() ? list.getCompound(i) : new CompoundTag();
            orders[i] = CatnipCodecUtils.decode(PackageOrderWithCrafts.CODEC, registries, entry.getCompound("Request"))
                .orElse(PackageOrderWithCrafts.empty());
            addresses[i] = entry.getString("Address");
            partial[i] = entry.getBoolean("AllowPartial");
        }
        loadSlot(editing);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        storeEditing();
        super.write(tag, registries, clientPacket);
        tag.putInt("PendingStrength", pendingStrength);
        writeOrders(tag, registries);
    }

    @Override
    public void writeSafe(CompoundTag tag, HolderLookup.Provider registries) {
        storeEditing();
        super.writeSafe(tag, registries);
        writeOrders(tag, registries);
    }

    private void writeOrders(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (int i = 0; i < AdvancedRequester.ORDERS; i++) {
            CompoundTag entry = new CompoundTag();
            entry.put("Request", CatnipCodecUtils.encode(PackageOrderWithCrafts.CODEC, registries, orders[i]).orElseThrow());
            entry.putString("Address", addresses[i]);
            entry.putBoolean("AllowPartial", partial[i]);
            list.add(entry);
        }
        tag.put("Orders", list);
    }
}

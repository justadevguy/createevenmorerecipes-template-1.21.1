package com.more_recipes.even_more_recipes.postal.shop;

import java.util.UUID;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlipData;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlips;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Holds up to 8 Order Slips and sends the selected written one to its network when read (right-click with an empty hand, or a
 * redstone pulse), then selects the next. The slips stay in the lectern. The network comes from the tuned block item
 * ({@code Freq}), like the Order Reader.
 */
public class OrderLecternBlockEntity extends BlockEntity implements NetworkTuned {

    public static final int SLOTS = 8;
    /** Ticks between two sends. */
    public static final int COOLDOWN = 10;

    private final SimpleContainer slips = new SimpleContainer(SLOTS);
    private UUID network = UUID.randomUUID();
    private int selected;
    private boolean powered;
    private long lastSend = -COOLDOWN;
    private boolean loading;

    public OrderLecternBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        slips.addListener(c -> changed());
    }

    @Override
    @Nullable
    public UUID network() {
        return network;
    }

    public SimpleContainer slips() {
        return slips;
    }

    public int selected() {
        return selected;
    }

    public int filled() {
        int count = 0;
        for (int i = 0; i < SLOTS; i++)
            if (!slips.getItem(i).isEmpty())
                count++;
        return count;
    }

    /** Comparator signal: 0 empty, 15 full. */
    public int signal() {
        return Mth.ceil(filled() * 15 / (float) SLOTS);
    }

    /** Puts a slip in the first free slot; false when full or not a slip. */
    public boolean add(ItemStack stack) {
        if (!OrderSlips.isSlip(stack))
            return false;
        for (int i = 0; i < SLOTS; i++) {
            if (slips.getItem(i).isEmpty()) {
                slips.setItem(i, stack.copyWithCount(1));
                return true;
            }
        }
        return false;
    }

    /** Takes the last slip out (empty when none). */
    public ItemStack takeLast() {
        for (int i = SLOTS - 1; i >= 0; i--) {
            ItemStack stack = slips.getItem(i);
            if (!stack.isEmpty()) {
                slips.setItem(i, ItemStack.EMPTY);
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * Sends the selected written slip (or the next written one after it) all or nothing; only a successful send moves the
     * selection on. Returns EMPTY when there is no written slip or the cooldown has not passed.
     */
    public OrderSlips.Result read() {
        if (level == null || level.isClientSide)
            return OrderSlips.Result.EMPTY;
        long now = level.getGameTime();
        if (now - lastSend < COOLDOWN)
            return OrderSlips.Result.EMPTY;
        for (int step = 0; step < SLOTS; step++) {
            int index = (selected + step) % SLOTS;
            OrderSlipData data = OrderSlips.data(slips.getItem(index));
            if (data == null)
                continue;
            lastSend = now;
            OrderSlips.Result result = OrderSlips.send(network, data, false, RequestType.REDSTONE);
            if (result == OrderSlips.Result.SENT) {
                selected = (index + 1) % SLOTS;
                AllSoundEvents.STOCK_TICKER_REQUEST.playOnServer(level, worldPosition);
            } else {
                selected = index;
                AllSoundEvents.DENY.playOnServer(level, worldPosition);
            }
            setChanged();
            return result;
        }
        return OrderSlips.Result.EMPTY;
    }

    /** A neighbour update: a rising redstone edge reads once. */
    public void redstone(boolean nowPowered) {
        if (nowPowered && !powered)
            read();
        if (powered != nowPowered) {
            powered = nowPowered;
            setChanged();
        }
    }

    public void dropSlips() {
        if (level != null)
            Containers.dropContents(level, worldPosition, slips);
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide && !loading) {
            BlockState state = getBlockState();
            boolean has = filled() > 0;
            if (state.hasProperty(OrderLecternBlock.FILLED) && state.getValue(OrderLecternBlock.FILLED) != has)
                level.setBlock(worldPosition, state.setValue(OrderLecternBlock.FILLED, has), 3);
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, slips.getItems(), registries);
        tag.putUUID("Freq", network);
        tag.putInt("Selected", selected);
        tag.putBoolean("Powered", powered);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        loading = true;
        try {
            NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(tag, items, registries);
            for (int i = 0; i < SLOTS; i++)
                slips.setItem(i, items.get(i));
        } finally {
            loading = false;
        }
        if (tag.hasUUID("Freq"))
            network = tag.getUUID("Freq");
        selected = Mth.clamp(tag.getInt("Selected"), 0, SLOTS - 1);
        powered = tag.getBoolean("Powered");
    }
}

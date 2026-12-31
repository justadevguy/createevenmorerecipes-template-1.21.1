package com.more_recipes.even_more_recipes.postal.shop;

import java.util.Objects;
import java.util.UUID;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlipData;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlips;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The block entity of the Shop Counter and the Vending Machine (the two differ only by {@code network}, which only a tuned
 * Vending Machine has). The owner sets one trade (goods for a price, two ghost stacks), fills 9 stock slots and empties 9
 * earnings slots; a customer pays by right-clicking with the price item. Payments go to an adjacent Till of the same owner when
 * there is one, else into the earnings slots. A tuned Vending Machine with an address orders its goods from the network when its
 * stock runs low (see {@link #restockCheck()}).
 */
public class ShopBlockEntity extends BlockEntity implements MenuProvider, NetworkTuned {

    public static final int STOCK = 9;
    public static final int EARNINGS = 9;
    /** The vending machine keeps this many stacks of its goods and reorders below half of that. */
    public static final int TARGET_STACKS = 4;
    /** Ticks between two restock orders, and before trying again after a short network. */
    public static final int RESTOCK_COOLDOWN = 600;
    public static final int RESTOCK_RETRY = 400;

    /** How a sale went. */
    public enum Sale { OK, NO_TRADE, NO_STOCK, NOT_PAID, NO_ROOM }

    private final SimpleContainer stock = new SimpleContainer(STOCK);
    private final SimpleContainer earnings = new SimpleContainer(EARNINGS);
    private final IItemHandler handler = new ShopHandler(this);
    @Nullable
    private UUID owner;
    private String ownerName = "";
    private ItemStack goods = ItemStack.EMPTY;
    private ItemStack price = ItemStack.EMPTY;
    @Nullable
    private UUID network;
    private String address = "";
    private long lastRestock = -RESTOCK_COOLDOWN;
    private boolean loading;

    public ShopBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        stock.addListener(c -> stockChanged());
        earnings.addListener(c -> setChanged());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<ShopBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.handler);
    }

    // ---- owner ----

    public void setOwner(Player player) {
        owner = player.getUUID();
        ownerName = player.getGameProfile().getName();
        setChanged();
    }

    @Nullable
    public UUID owner() {
        return owner;
    }

    public String ownerName() {
        return ownerName;
    }

    /** An unowned shop (dispenser, command) is open to everyone; operators can always manage. */
    public boolean mayManage(Player player) {
        return owner == null || owner.equals(player.getUUID()) || player.hasPermissions(2);
    }

    // ---- trade ----

    public ItemStack goods() {
        return goods;
    }

    public ItemStack price() {
        return price;
    }

    public boolean hasTrade() {
        return !goods.isEmpty() && !price.isEmpty();
    }

    public void setGoods(ItemStack stack) {
        goods = stack.copy();
        stockChanged();
    }

    public void setPrice(ItemStack stack) {
        price = stack.copy();
        setChanged();
        sync();
    }

    public SimpleContainer stock() {
        return stock;
    }

    public SimpleContainer earnings() {
        return earnings;
    }

    /** How many items of the goods are in stock. */
    public int stockCount() {
        return Fit.count(stock, goods);
    }

    /** How many sales the stock can cover. */
    public int salesLeft() {
        return goods.isEmpty() ? 0 : stockCount() / goods.getCount();
    }

    // ---- network (Vending Machine) ----

    @Override
    @Nullable
    public UUID network() {
        return network;
    }

    public String address() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
        setChanged();
        scheduleRestock(20);
    }

    // ---- selling ----

    /** Tries to sell one batch to {@code player}, who paid with {@code held}. Server side. */
    public Sale sell(Player player, ItemStack held) {
        if (!hasTrade())
            return Sale.NO_TRADE;
        if (stockCount() < goods.getCount())
            return Sale.NO_STOCK;
        if (!ItemStack.isSameItemSameComponents(held, price) || held.getCount() < price.getCount())
            return Sale.NOT_PAID;
        TillBlockEntity till = findTill();
        boolean toTill = till != null && till.hasRoomFor(price);
        if (!toTill && Fit.room(earnings, price) < price.getCount())
            return Sale.NO_ROOM;
        if (!player.getAbilities().instabuild)
            held.shrink(price.getCount());
        Fit.take(stock, goods, goods.getCount());
        int left = goods.getCount();
        while (left > 0) {
            int n = Math.min(left, goods.getMaxStackSize());
            player.getInventory().placeItemBackInInventory(goods.copyWithCount(n));
            left -= n;
        }
        ItemStack payment = price.copy();
        if (toTill) {
            ItemStack receipt = till.takePayment(this, player, goods, payment);
            if (!receipt.isEmpty())
                player.getInventory().placeItemBackInInventory(receipt);
        } else {
            earnings.addItem(payment);
        }
        scheduleRestock(20);
        return Sale.OK;
    }

    /** A Till next to this shop that has the same owner (both unowned counts as the same). */
    @Nullable
    private TillBlockEntity findTill() {
        if (level == null)
            return null;
        for (Direction direction : Direction.values())
            if (level.getBlockEntity(worldPosition.relative(direction)) instanceof TillBlockEntity till && Objects.equals(till.owner(), owner))
                return till;
        return null;
    }

    // ---- restock ----

    /** Plans a {@link #restockCheck()} (a block tick) unless one is already waiting. */
    public void scheduleRestock(int delay) {
        if (level instanceof ServerLevel server && network != null && !address.isBlank() && !goods.isEmpty()
            && !server.getBlockTicks().hasScheduledTick(worldPosition, getBlockState().getBlock()))
            server.scheduleTick(worldPosition, getBlockState().getBlock(), Math.max(1, delay));
    }

    /**
     * Orders the goods from the network (to the address of the Packager or Frogport that feeds this machine) when the stock is
     * at or below half of {@link #TARGET_STACKS} stacks, at most once per {@link #RESTOCK_COOLDOWN} ticks; a network that could
     * not fill it is asked again after {@link #RESTOCK_RETRY} ticks. Called from the block's scheduled tick.
     */
    public void restockCheck() {
        if (!(level instanceof ServerLevel) || network == null || address.isBlank() || goods.isEmpty())
            return;
        int want = TARGET_STACKS * goods.getMaxStackSize();
        int have = stockCount();
        if (have * 2 > want)
            return;
        long now = level.getGameTime();
        if (now - lastRestock < RESTOCK_COOLDOWN) {
            scheduleRestock((int) (RESTOCK_COOLDOWN - (now - lastRestock)) + 1);
            return;
        }
        int amount = Math.min(want - have, Fit.room(stock, goods));
        if (amount <= 0)
            return;
        PackageOrderWithCrafts order = PackageOrderWithCrafts.simple(java.util.List.of(new BigItemStack(goods.copyWithCount(1), amount)));
        OrderSlips.Result result = OrderSlips.send(network, new OrderSlipData(order, address), true, RequestType.REDSTONE);
        if (result == OrderSlips.Result.SENT || result == OrderSlips.Result.SENT_PARTIAL) {
            lastRestock = now;
            scheduleRestock(RESTOCK_COOLDOWN + 1);
        } else {
            scheduleRestock(RESTOCK_RETRY);
        }
    }

    // ---- changes and sync ----

    private void stockChanged() {
        setChanged();
        if (level != null && !level.isClientSide && !loading) {
            sync();
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    private void sync() {
        if (level != null && !level.isClientSide && !loading)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        scheduleRestock(100);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        CompoundTag stockTag = new CompoundTag();
        ContainerHelper.saveAllItems(stockTag, stock.getItems(), registries);
        tag.put("Stock", stockTag);
        CompoundTag earningsTag = new CompoundTag();
        ContainerHelper.saveAllItems(earningsTag, earnings.getItems(), registries);
        tag.put("Earnings", earningsTag);
        tag.put("Goods", goods.saveOptional(registries));
        tag.put("Price", price.saveOptional(registries));
        if (owner != null)
            tag.putUUID("Owner", owner);
        tag.putString("OwnerName", ownerName);
        if (network != null)
            tag.putUUID("Freq", network);
        tag.putString("Address", address);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        loading = true;
        try {
            read(tag.getCompound("Stock"), stock, registries);
            read(tag.getCompound("Earnings"), earnings, registries);
        } finally {
            loading = false;
        }
        goods = ItemStack.parseOptional(registries, tag.getCompound("Goods"));
        price = ItemStack.parseOptional(registries, tag.getCompound("Price"));
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        ownerName = tag.getString("OwnerName");
        network = tag.hasUUID("Freq") ? tag.getUUID("Freq") : null;
        address = tag.getString("Address");
    }

    private static void read(CompoundTag tag, SimpleContainer container, HolderLookup.Provider registries) {
        NonNullList<ItemStack> items = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        for (int i = 0; i < items.size(); i++)
            container.setItem(i, items.get(i));
    }

    // ---- menu ----

    @Override
    public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new ShopMenu(id, inventory, this);
    }

    /** Where a Price Board (or Display Link) at {@code pos} reads from: the block behind it, else the one below. */
    @Nullable
    public static ShopBlockEntity find(net.minecraft.world.level.Level level, BlockPos pos, Direction facing) {
        if (level.getBlockEntity(pos.relative(facing.getOpposite())) instanceof ShopBlockEntity shop)
            return shop;
        return level.getBlockEntity(pos.below()) instanceof ShopBlockEntity shop ? shop : null;
    }

    // ---- hopper / Packager / Frogport access ----

    /**
     * Goods of the trade go into the stock slots (a package is opened when everything in it is the goods and fits); only the
     * earnings slots can be taken out.
     */
    private static final class ShopHandler implements IItemHandler {

        private final ShopBlockEntity shop;

        ShopHandler(ShopBlockEntity shop) {
            this.shop = shop;
        }

        @Override
        public int getSlots() {
            return STOCK + EARNINGS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < STOCK ? shop.stock.getItem(slot) : shop.earnings.getItem(slot - STOCK);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot >= STOCK || stack.isEmpty() || shop.goods.isEmpty())
                return stack;
            if (PackageItem.isPackage(stack))
                return slot == 0 ? insertPackage(stack, simulate) : stack;
            if (!ItemStack.isSameItemSameComponents(stack, shop.goods))
                return stack;
            ItemStack existing = shop.stock.getItem(slot);
            int limit = Math.min(stack.getMaxStackSize(), shop.stock.getMaxStackSize());
            if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, stack))
                return stack;
            int space = limit - existing.getCount();
            if (space <= 0)
                return stack;
            int moved = Math.min(space, stack.getCount());
            if (!simulate) {
                if (existing.isEmpty())
                    shop.stock.setItem(slot, stack.copyWithCount(moved));
                else {
                    existing.grow(moved);
                    shop.stock.setChanged();
                }
            }
            return moved >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - moved);
        }

        private ItemStack insertPackage(ItemStack box, boolean simulate) {
            net.neoforged.neoforge.items.ItemStackHandler contents = PackageItem.getContents(box);
            int total = 0;
            for (int i = 0; i < contents.getSlots(); i++) {
                ItemStack inside = contents.getStackInSlot(i);
                if (inside.isEmpty())
                    continue;
                if (!ItemStack.isSameItemSameComponents(inside, shop.goods))
                    return box;
                total += inside.getCount();
            }
            if (total == 0 || Fit.room(shop.stock, shop.goods) < total)
                return box;
            if (!simulate) {
                for (int i = 0; i < contents.getSlots(); i++) {
                    ItemStack inside = contents.getStackInSlot(i);
                    if (!inside.isEmpty())
                        shop.stock.addItem(inside.copy());
                }
            }
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot < STOCK || amount <= 0)
                return ItemStack.EMPTY;
            ItemStack stack = shop.earnings.getItem(slot - STOCK);
            if (stack.isEmpty())
                return ItemStack.EMPTY;
            int moved = Math.min(amount, stack.getCount());
            ItemStack out = stack.copyWithCount(moved);
            if (!simulate) {
                stack.shrink(moved);
                shop.earnings.setItem(slot - STOCK, stack.isEmpty() ? ItemStack.EMPTY : stack);
            }
            return out;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < STOCK && !shop.goods.isEmpty() && ItemStack.isSameItemSameComponents(stack, shop.goods);
        }
    }
}

package com.more_recipes.even_more_recipes.postal.shop;

import java.util.UUID;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.postal.PostalShops;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/**
 * The cash drawer: 9 slots that the shops next to it (same owner) pay into, a roll of paper for receipts, and a tally of the
 * sales. Hoppers, Packagers and Frogports can take the money out of any side but cannot put anything in.
 */
public class TillBlockEntity extends RandomizableContainerBlockEntity {

    public static final int SLOTS = 9;
    public static final int MAX_PAPER = 64;

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    @Nullable
    private UUID owner;
    private String ownerName = "";
    private int paper;
    private long sales;
    private long taken;
    private ItemStack takenItem = ItemStack.EMPTY;

    private final IItemHandler collect = new InvWrapper(this) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    };

    public TillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<TillBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.collect);
    }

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

    /** An unowned till opens for everyone; operators always can. */
    public boolean mayOpen(Player player) {
        return owner == null || owner.equals(player.getUUID()) || player.hasPermissions(2);
    }

    public int paper() {
        return paper;
    }

    public long sales() {
        return sales;
    }

    public long taken() {
        return taken;
    }

    public ItemStack takenItem() {
        return takenItem;
    }

    /** Adds paper from {@code stack} (up to {@link #MAX_PAPER} in the roll); returns how many sheets went in. */
    public int addPaper(ItemStack stack) {
        int moved = Math.min(stack.getCount(), MAX_PAPER - paper);
        if (moved > 0) {
            paper += moved;
            stack.shrink(moved);
            setChanged();
        }
        return moved;
    }

    public boolean hasRoomFor(ItemStack stack) {
        return Fit.room(this, stack) >= stack.getCount();
    }

    /** A shop's payment: into the slots, counted, and a Receipt for the buyer when there is paper (else empty). */
    public ItemStack takePayment(ShopBlockEntity shop, Player buyer, ItemStack goods, ItemStack payment) {
        ItemHandlerHelper.insertItemStacked(new InvWrapper(this), payment, false);
        sales++;
        taken += payment.getCount();
        takenItem = payment.copyWithCount(1);
        ItemStack receipt = ItemStack.EMPTY;
        if (paper > 0 && level != null) {
            paper--;
            receipt = new ItemStack(PostalShops.RECEIPT.get());
            receipt.set(PostalShops.RECEIPT_DATA.get(), new ReceiptData(shop.ownerName().isEmpty() ? "-" : shop.ownerName(),
                goods.copy(), payment.copy(), buyer.getGameProfile().getName(), level.getDayTime() / 24000L));
        }
        setChanged();
        return receipt;
    }

    @Override
    public int getContainerSize() {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return true;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(PostalShops.TILL.get().getDescriptionId());
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new ChestMenu(MenuType.GENERIC_9x1, id, inventory, this, 1);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        if (!tryLoadLootTable(tag))
            ContainerHelper.loadAllItems(tag, items, registries);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        ownerName = tag.getString("OwnerName");
        paper = tag.getInt("Paper");
        sales = tag.getLong("Sales");
        taken = tag.getLong("Taken");
        takenItem = ItemStack.parseOptional(registries, tag.getCompound("TakenItem"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!trySaveLootTable(tag))
            ContainerHelper.saveAllItems(tag, items, registries);
        if (owner != null)
            tag.putUUID("Owner", owner);
        tag.putString("OwnerName", ownerName);
        tag.putInt("Paper", paper);
        tag.putLong("Sales", sales);
        tag.putLong("Taken", taken);
        tag.put("TakenItem", takenItem.saveOptional(registries));
    }
}

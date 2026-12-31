package com.more_recipes.even_more_recipes.culinary.parlour;

import com.more_recipes.even_more_recipes.util.InsertOnlyItemHandler;
import java.util.Arrays;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Four selections (the food it sells and the price of one), the owner's stock of each, and nine slots of earnings. Pipes and
 * hoppers may only restock a selection the owner has set up; nothing takes anything out of it, so nothing can siphon it.
 */
public class VendingMachineBlockEntity extends BlockEntity {

    public static final int SELECTIONS = 4;

    @Nullable
    private UUID owner;
    /** One of each selection's food, kept while it is sold out so it can be restocked. */
    private final ItemStack[] products = empty();
    private final ItemStack[] prices = empty();
    private final ItemStackHandler stock = new ItemStackHandler(SELECTIONS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return !products[slot].isEmpty() && ItemStack.isSameItemSameComponents(products[slot], stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            sync();
        }
    };
    private final ItemStackHandler earnings = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final IItemHandler restock = new InsertOnlyItemHandler(stock);

    public VendingMachineBlockEntity(BlockPos pos, BlockState state) {
        super(Parlour.VENDING_BE.get(), pos, state);
    }

    private static ItemStack[] empty() {
        ItemStack[] stacks = new ItemStack[SELECTIONS];
        Arrays.fill(stacks, ItemStack.EMPTY);
        return stacks;
    }

    private void sync() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
        sync();
    }

    public boolean isOwner(Player player) {
        return owner != null && owner.equals(player.getUUID());
    }

    public ItemStack product(int selection) {
        return products[selection];
    }

    public ItemStack price(int selection) {
        return prices[selection];
    }

    public void setProduct(int selection, ItemStack product) {
        products[selection] = product.isEmpty() ? ItemStack.EMPTY : product.copyWithCount(1);
        sync();
    }

    public void setPrice(int selection, ItemStack price) {
        prices[selection] = price.copy();
        sync();
    }

    public ItemStackHandler stock() {
        return stock;
    }

    public ItemStackHandler earnings() {
        return earnings;
    }

    public IItemHandler restockHandler() {
        return restock;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (owner != null)
            tag.putUUID("Owner", owner);
        for (int i = 0; i < SELECTIONS; i++) {
            if (!products[i].isEmpty())
                tag.put("Product" + i, products[i].save(registries));
            if (!prices[i].isEmpty())
                tag.put("Price" + i, prices[i].save(registries));
        }
        tag.put("Stock", stock.serializeNBT(registries));
        tag.put("Earnings", earnings.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        for (int i = 0; i < SELECTIONS; i++) {
            products[i] = ItemStack.parseOptional(registries, tag.getCompound("Product" + i));
            prices[i] = ItemStack.parseOptional(registries, tag.getCompound("Price" + i));
        }
        stock.deserializeNBT(registries, tag.getCompound("Stock"));
        if (tag.contains("Earnings"))
            earnings.deserializeNBT(registries, tag.getCompound("Earnings"));
    }

    /** Everything but the earnings, which only the server needs. */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = saveWithoutMetadata(registries);
        tag.remove("Earnings");
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

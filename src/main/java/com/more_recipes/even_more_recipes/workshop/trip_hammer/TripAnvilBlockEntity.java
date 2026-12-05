package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import java.util.List;

import javax.annotation.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.logistics.depot.DepotBehaviour;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The standalone Trip Anvil: Create's {@link DepotBlockEntity} (all depot behaviour unchanged) plus the <b>Books
 * slot</b> a Grinding Wheel hammer draws from: up to {@value #BOOK_LIMIT} plain {@code minecraft:book}s.
 * <p>
 * Books go in by hand (click a side face with books), through funnels, chutes, belts and Mechanical Arms (the
 * {@link DirectBeltInputBehaviour} is wrapped) and through the item capability (hoppers): a plain Book offered to an
 * anvil never lands in the depot's main slot except by a click on the top face. They come out only by an empty-hand
 * sneak-click or when the anvil breaks. The capability is the depot's nine slots plus the books slot as slot
 * {@value #BOOK_SLOT}; its main and output slots refuse plain Books.
 */
public class TripAnvilBlockEntity extends DepotBlockEntity implements IHaveGoggleInformation {

    public static final int BOOK_LIMIT = 16;
    public static final int BOOK_SLOT = 9;

    // Assigned after super(): Create's constructor runs addBehaviours first.
    private ItemStackHandler books;
    private IItemHandler handler;

    public TripAnvilBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        books = new ItemStackHandler(1) {
            @Override
            protected void onContentsChanged(int slot) {
                notifyUpdate();
            }

            @Override
            public int getSlotLimit(int slot) {
                return BOOK_LIMIT;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return isBook(stack);
            }
        };
    }

    /** A plain Book (the only thing the Books slot takes). */
    public static boolean isBook(ItemStack stack) {
        return stack.is(Items.BOOK);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        for (int i = 0; i < behaviours.size(); i++)
            if (behaviours.get(i) instanceof DirectBeltInputBehaviour input)
                behaviours.set(i, new BookInput(this, input));
    }

    public ItemStackHandler books() {
        return books;
    }

    /** The item capability: the depot's slots, plus the books slot. */
    public IItemHandler anvilHandler() {
        if (handler == null) {
            DepotBehaviour depot = BlockEntityBehaviour.get(this, DepotBehaviour.TYPE);
            if (depot == null)
                return null;
            handler = new AnvilHandler(depot.itemHandler);
        }
        return handler;
    }

    /** Inserts Books into the books slot; the remainder comes back. */
    public ItemStack insertBooks(ItemStack stack, boolean simulate) {
        return isBook(stack) ? books.insertItem(0, stack, simulate) : stack;
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, books);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Books", books.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        books.deserializeNBT(registries, compound.getCompound("Books"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName().copy().withStyle(ChatFormatting.WHITE)));
        ItemStack inBooks = books.getStackInSlot(0);
        tooltip.add(Component.literal("    ").append(Component.translatable(
            "createevenmorerecipes.trip_anvil.books", inBooks.getCount(), BOOK_LIMIT).withStyle(ChatFormatting.GRAY)));
        return true;
    }

    /** Wraps the depot's belt input: plain Books go to the books slot, everything else to the depot as before. */
    private static class BookInput extends DirectBeltInputBehaviour {
        private final TripAnvilBlockEntity anvil;
        private final DirectBeltInputBehaviour depot;

        BookInput(TripAnvilBlockEntity anvil, DirectBeltInputBehaviour depot) {
            super((SmartBlockEntity) anvil);
            this.anvil = anvil;
            this.depot = depot;
        }

        @Override
        public boolean canInsertFromSide(Direction side) {
            return depot.canInsertFromSide(side);
        }

        @Override
        public boolean isOccupied(Direction side) {
            return depot.isOccupied(side);
        }

        @Override
        public boolean canSupportBeltFunnels() {
            return depot.canSupportBeltFunnels();
        }

        @Override
        public ItemStack handleInsertion(ItemStack stack, Direction side, boolean simulate) {
            return handleInsertion(new TransportedItemStack(stack), side, simulate);
        }

        @Override
        public ItemStack handleInsertion(TransportedItemStack stack, Direction side, boolean simulate) {
            if (isBook(stack.stack))
                return anvil.insertBooks(stack.stack, simulate);
            return depot.handleInsertion(stack, side, simulate);
        }
    }

    /** Slots 0-8: the depot's (plain Books refused); slot 9: the books slot (insert only). */
    private class AnvilHandler implements IItemHandler {
        private final IItemHandler depot;

        AnvilHandler(IItemHandler depot) {
            this.depot = depot;
        }

        @Override
        public int getSlots() {
            return depot.getSlots() + 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == BOOK_SLOT ? books.getStackInSlot(0) : depot.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot == BOOK_SLOT)
                return insertBooks(stack, simulate);
            if (isBook(stack))
                return stack;
            return depot.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == BOOK_SLOT ? ItemStack.EMPTY : depot.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == BOOK_SLOT ? BOOK_LIMIT : depot.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == BOOK_SLOT ? isBook(stack) : !isBook(stack) && depot.isItemValid(slot, stack);
        }
    }
}

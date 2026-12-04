package com.more_recipes.even_more_recipes.logistics_node;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The container behind the Logistics Node / Logistics Filter screen: the player inventory plus one ghost slot for a
 * Create Package Filter (clicking a filter into it copies it, clicking it empty-handed clears it).
 * <p>
 * It edits either a node on a chain conveyor link ({@link #lift} and {@link #connection} set) or the Logistics Filter
 * in the player's main hand (both null; that hotbar slot is locked meanwhile). The screen sends the result in
 * {@link LogisticsNodePackets.Configure} when it closes.
 */
public class LogisticsNodeMenu extends AbstractContainerMenu {

    public static final int FILTER_SLOT_X = 12;
    public static final int FILTER_SLOT_Y = 118;
    public static final int CONTENTS_SLOT_X = 118;
    public static final int INVENTORY_X = 22;
    public static final int INVENTORY_Y = 144;

    @Nullable
    public final BlockPos lift;
    @Nullable
    public final BlockPos connection;
    /** The settings when the screen opened. */
    public final AddressFilter initial;
    private final Container ghost = new SimpleContainer(2);
    private final int heldSlot;

    public LogisticsNodeMenu(int id, Inventory inventory, @Nullable BlockPos lift, @Nullable BlockPos connection,
                             AddressFilter initial) {
        super(LogisticsNodes.MENU.get(), id);
        this.lift = lift;
        this.connection = connection;
        this.initial = initial;
        ghost.setItem(0, initial.filterStack());
        ghost.setItem(1, initial.contents());

        addSlot(new Slot(ghost, 0, FILTER_SLOT_X, FILTER_SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                return false;
            }
        });

        addSlot(new Slot(ghost, 1, CONTENTS_SLOT_X, FILTER_SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                return false;
            }

            @Override
            public boolean isActive() {
                return initial.smart();
            }
        });

        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, col + row * 9 + 9, INVENTORY_X + 8 + col * 18, INVENTORY_Y + 18 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col, INVENTORY_X + 8 + col * 18, INVENTORY_Y + 76));

        heldSlot = isHeldFilter() ? GHOST_SLOTS + 27 + inventory.selected : -1;
    }

    /** Whether this edits the Logistics Filter in the main hand rather than a node on a chain. */
    public boolean isHeldFilter() {
        return lift == null || connection == null;
    }

    public static LogisticsNodeMenu fromNetwork(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        BlockPos lift = null, connection = null;
        if (buf.readBoolean()) {
            lift = buf.readBlockPos();
            connection = buf.readBlockPos();
        }
        return new LogisticsNodeMenu(id, inventory, lift, connection, AddressFilter.STREAM_CODEC.decode(buf));
    }

    public static void writeLinkData(RegistryFriendlyByteBuf buf, BlockPos lift, BlockPos connection, AddressFilter node) {
        buf.writeBoolean(true);
        buf.writeBlockPos(lift);
        buf.writeBlockPos(connection);
        AddressFilter.STREAM_CODEC.encode(buf, node);
    }

    public static void writeHeldData(RegistryFriendlyByteBuf buf, AddressFilter filter) {
        buf.writeBoolean(false);
        AddressFilter.STREAM_CODEC.encode(buf, filter);
    }

    private static final int GHOST_SLOTS = 2;

    /** The Smart node's contents filter. */
    public ItemStack getContents() {
        return ghost.getItem(1);
    }

    public ItemStack getFilter() {
        return ghost.getItem(0);
    }

    private void setFilter(ItemStack stack) {
        ghost.setItem(0, stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1));
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId == 0) {
            ItemStack carried = getCarried();
            if (carried.isEmpty())
                setFilter(ItemStack.EMPTY);
            else if (AddressFilter.isPackageFilter(carried))
                setFilter(carried);
            return;
        }
        if (slotId == 1) {
            if (initial.smart())
                ghost.setItem(1, getCarried().isEmpty() ? ItemStack.EMPTY : getCarried().copyWithCount(1));
            return;
        }
        // The filter being edited stays in the hand.
        if (heldSlot >= 0 && (slotId == heldSlot || clickType == ClickType.SWAP && button == heldSlot - GHOST_SLOTS - 27))
            return;
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index >= GHOST_SLOTS && index != heldSlot) {
            ItemStack stack = slots.get(index).getItem();
            if (AddressFilter.isPackageFilter(stack))
                setFilter(stack);
            else if (initial.smart() && !stack.isEmpty())
                ghost.setItem(1, stack.copyWithCount(1));
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        if (isHeldFilter())
            return player.getMainHandItem().is(LogisticsNodes.FILTER.get());
        return player.level().getBlockEntity(lift) instanceof ChainConveyorBlockEntity be
            && be.connections.contains(connection)
            && LogisticsNodes.distanceToLinkSqr(player.getEyePosition(), lift, connection) <= LogisticsNodes.REACH_SQR;
    }
}

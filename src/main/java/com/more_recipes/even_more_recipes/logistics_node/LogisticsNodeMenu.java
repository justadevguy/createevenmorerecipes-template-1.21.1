package com.more_recipes.even_more_recipes.logistics_node;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachines;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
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
 * Create Package Filter (clicking a filter into it copies it, clicking it empty-handed clears it; a Logistics Filter
 * copies its own Package Filter address, and the screen copies its address list).
 * <p>
 * It edits one of:
 * <ul>
 * <li>a node on a chain conveyor link ({@link #lift} and {@link #connection} set),</li>
 * <li>one route of a Routed machine ({@link #machine} set), which also has a "send output to" address and, on the
 * Assembly Station, a second ghost slot for the item the lane makes (the last slot),</li>
 * <li>the Logistics Filter in the player's main hand (none set; that hotbar slot is locked meanwhile).</li>
 * </ul>
 * The screen sends the result when it closes.
 */
public class LogisticsNodeMenu extends AbstractContainerMenu {

    public static final int FILTER_SLOT_X = 12;
    public static final int FILTER_SLOT_Y = 118;
    public static final int CONTENTS_SLOT_X = 118;
    public static final int RESULT_SLOT_X = 192;
    public static final int INVENTORY_X = 22;
    public static final int INVENTORY_Y = 144;
    /** Extra height of the settings panel for a machine route (its output address row). */
    public static final int MACHINE_EXTRA_HEIGHT = 24;

    private static final byte HELD = 0, LINK = 1, MACHINE = 2;

    /** One route of a Routed machine, as the screen needs it. */
    public record MachineRoute(BlockPos pos, int index, int count, boolean hasOutput, boolean hasResult, Component name,
                               LaneRoute route) {

        private void write(RegistryFriendlyByteBuf buf) {
            buf.writeBlockPos(pos);
            buf.writeVarInt(index);
            buf.writeVarInt(count);
            buf.writeBoolean(hasOutput);
            buf.writeBoolean(hasResult);
            ComponentSerialization.STREAM_CODEC.encode(buf, name);
            LaneRoute.STREAM_CODEC.encode(buf, route);
        }

        private static MachineRoute read(RegistryFriendlyByteBuf buf) {
            return new MachineRoute(buf.readBlockPos(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean(),
                buf.readBoolean(), ComponentSerialization.STREAM_CODEC.decode(buf), LaneRoute.STREAM_CODEC.decode(buf));
        }
    }

    @Nullable
    public final BlockPos lift;
    @Nullable
    public final BlockPos connection;
    @Nullable
    public final MachineRoute machine;
    /** The settings when the screen opened. */
    public final AddressFilter initial;
    /** Package Filter, Smart node contents, Assembly Station lane result. */
    private final Container ghost = new SimpleContainer(3);
    private final int heldSlot;
    /** Index of the result ghost slot, or -1 when the route has no result. */
    public final int resultSlot;

    public LogisticsNodeMenu(int id, Inventory inventory, @Nullable BlockPos lift, @Nullable BlockPos connection,
                             AddressFilter initial) {
        this(id, inventory, lift, connection, null, initial);
    }

    public LogisticsNodeMenu(int id, Inventory inventory, MachineRoute machine) {
        this(id, inventory, null, null, machine, machine.route().filter());
    }

    private LogisticsNodeMenu(int id, Inventory inventory, @Nullable BlockPos lift, @Nullable BlockPos connection,
                              @Nullable MachineRoute machine, AddressFilter initial) {
        super(LogisticsNodes.MENU.get(), id);
        this.lift = lift;
        this.connection = connection;
        this.machine = machine;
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

        int invY = inventoryY();
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, col + row * 9 + 9, INVENTORY_X + 8 + col * 18, invY + 18 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col, INVENTORY_X + 8 + col * 18, invY + 76));

        heldSlot = isHeldFilter() ? GHOST_SLOTS + 27 + inventory.selected : -1;

        if (machine != null && machine.hasResult()) {
            ghost.setItem(2, new ItemStack(machine.route().result()));
            resultSlot = slots.size();
            addSlot(new Slot(ghost, 2, RESULT_SLOT_X, FILTER_SLOT_Y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }

                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }
            });
        } else
            resultSlot = -1;
    }

    /** The item the lane makes (machine routes with a result only). */
    public ItemStack getResult() {
        return ghost.getItem(2);
    }

    /** Whether this edits the Logistics Filter in the main hand rather than a node or a machine route. */
    public boolean isHeldFilter() {
        return machine == null && (lift == null || connection == null);
    }

    /** Top of the player inventory panel. */
    public int inventoryY() {
        return machine == null ? INVENTORY_Y : INVENTORY_Y + MACHINE_EXTRA_HEIGHT;
    }

    public static LogisticsNodeMenu fromNetwork(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        byte kind = buf.readByte();
        if (kind == MACHINE)
            return new LogisticsNodeMenu(id, inventory, MachineRoute.read(buf));
        BlockPos lift = null, connection = null;
        if (kind == LINK) {
            lift = buf.readBlockPos();
            connection = buf.readBlockPos();
        }
        return new LogisticsNodeMenu(id, inventory, lift, connection, AddressFilter.STREAM_CODEC.decode(buf));
    }

    public static void writeLinkData(RegistryFriendlyByteBuf buf, BlockPos lift, BlockPos connection, AddressFilter node) {
        buf.writeByte(LINK);
        buf.writeBlockPos(lift);
        buf.writeBlockPos(connection);
        AddressFilter.STREAM_CODEC.encode(buf, node);
    }

    public static void writeHeldData(RegistryFriendlyByteBuf buf, AddressFilter filter) {
        buf.writeByte(HELD);
        AddressFilter.STREAM_CODEC.encode(buf, filter);
    }

    public static void writeMachineData(RegistryFriendlyByteBuf buf, MachineRoute machine) {
        buf.writeByte(MACHINE);
        machine.write(buf);
    }

    /** Ghost slots before the player inventory (the result slot, if any, comes after it). */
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
            else if (carried.is(LogisticsNodes.FILTER.get()))
                setFilter(AddressFilter.of(carried).filterStack());
            return;
        }
        if (slotId == resultSlot && resultSlot >= 0) {
            ItemStack carried = getCarried();
            ghost.setItem(2, carried.isEmpty() ? ItemStack.EMPTY : new ItemStack(carried.getItem()));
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
        if (index >= GHOST_SLOTS && index != heldSlot && index != resultSlot) {
            ItemStack stack = slots.get(index).getItem();
            if (AddressFilter.isPackageFilter(stack))
                setFilter(stack);
            else if (resultSlot >= 0 && !stack.isEmpty())
                ghost.setItem(2, new ItemStack(stack.getItem()));
            else if (initial.smart() && !stack.isEmpty())
                ghost.setItem(1, stack.copyWithCount(1));
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        if (machine != null)
            return RoutedMachines.reachable(player, machine.pos()) != null;
        if (isHeldFilter())
            return player.getMainHandItem().is(LogisticsNodes.FILTER.get());
        return player.level().getBlockEntity(lift) instanceof ChainConveyorBlockEntity be
            && be.connections.contains(connection)
            && LogisticsNodes.inReach(player, lift, connection);
    }
}

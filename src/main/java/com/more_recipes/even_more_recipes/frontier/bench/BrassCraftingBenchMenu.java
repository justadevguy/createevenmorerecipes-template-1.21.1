package com.more_recipes.even_more_recipes.frontier.bench;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * The Brass Crafting Bench's menu: the 3x3 grid (slots 0-8), the output buffer (9-17, take only), the player's
 * inventory (18-44) and hotbar (45-53). Menu buttons: id 0 toggles the pattern lock, ids 1-9 toggle the disabled state
 * of grid slot id - 1 (the screen sends it when an empty grid slot is clicked, as the vanilla Crafter does). Synced
 * data: progress (0-40), lock, disabled mask, status ordinal.
 */
public class BrassCraftingBenchMenu extends AbstractContainerMenu {

    public static final int GRID_X = 14, GRID_Y = 17;
    public static final int OUT_X = 116, OUT_Y = 17;
    public static final int INV_X = 8, INV_Y = 84, HOTBAR_Y = 142;
    /** Arrow and lock button positions (the screen draws them). */
    public static final int ARROW_X = 80, ARROW_Y = 36, ARROW_W = 22, ARROW_H = 16;
    public static final int BUTTON_X = 81, BUTTON_Y = 56, BUTTON_W = 20, BUTTON_H = 18;

    private static final int GRID_END = 9, OUT_END = 18, INV_END = 45, HOTBAR_END = 54;

    @Nullable
    private final BrassCraftingBenchBlockEntity bench;
    private final ContainerData data;
    private final ContainerLevelAccess access;

    /** Server side. */
    public BrassCraftingBenchMenu(int id, Inventory inventory, BrassCraftingBenchBlockEntity bench) {
        this(id, inventory, bench, bench.grid, bench.output, bench.data,
            ContainerLevelAccess.create(bench.getLevel(), bench.getBlockPos()));
    }

    /** Client side: empty stand-ins for the inventories, filled by the server's slot packets. */
    public static BrassCraftingBenchMenu fromNetwork(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        buf.readBlockPos();
        return new BrassCraftingBenchMenu(id, inventory, null, new ItemStackHandler(BrassCraftingBenchBlockEntity.GRID_SLOTS),
            new ItemStackHandler(BrassCraftingBenchBlockEntity.OUTPUT_SLOTS), new SimpleContainerData(4), ContainerLevelAccess.NULL);
    }

    private BrassCraftingBenchMenu(int id, Inventory inventory, @Nullable BrassCraftingBenchBlockEntity bench, IItemHandler grid,
                                   IItemHandler output, ContainerData data, ContainerLevelAccess access) {
        super(CraftingBenches.MENU.get(), id);
        this.bench = bench;
        this.data = data;
        this.access = access;
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 3; col++)
                addSlot(new GridSlot(grid, row * 3 + col, GRID_X + col * 18, GRID_Y + row * 18));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 3; col++)
                addSlot(new OutputSlot(output, row * 3 + col, OUT_X + col * 18, OUT_Y + row * 18));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, col + row * 9 + 9, INV_X + col * 18, INV_Y + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col, INV_X + col * 18, HOTBAR_Y));
        addDataSlots(data);
    }

    /** 0-40. */
    public int progress() {
        return data.get(0);
    }

    public boolean isLocked() {
        return data.get(1) != 0;
    }

    public boolean isDisabled(int gridSlot) {
        return (data.get(2) >> gridSlot & 1) != 0;
    }

    public BrassCraftingBenchBlockEntity.Status status() {
        BrassCraftingBenchBlockEntity.Status[] all = BrassCraftingBenchBlockEntity.Status.values();
        return all[Math.max(0, Math.min(all.length - 1, data.get(3)))];
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (bench == null || bench.isRemoved())
            return false;
        if (id == 0) {
            bench.toggleLocked();
            return true;
        }
        return id >= 1 && id <= GRID_END && bench.toggleDisabled(id - 1);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem())
            return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < OUT_END) {
            if (!moveItemStackTo(stack, OUT_END, HOTBAR_END, true))
                return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, GRID_END, false)) {
            // The grid will not take it: shuffle between inventory and hotbar instead.
            if (index < INV_END ? !moveItemStackTo(stack, INV_END, HOTBAR_END, false) : !moveItemStackTo(stack, OUT_END, INV_END, false))
                return ItemStack.EMPTY;
        }
        if (stack.isEmpty())
            slot.setByPlayer(ItemStack.EMPTY);
        else
            slot.setChanged();
        if (stack.getCount() == original.getCount())
            return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, pos) -> level.getBlockState(pos).is(CraftingBenches.BENCH.get())
            && SableCompat.distanceSqr(level, Vec3.atCenterOf(pos), player.position()) <= 64, true);
    }

    /** A grid slot: takes nothing while disabled. */
    private class GridSlot extends SlotItemHandler {

        private final int index;

        GridSlot(IItemHandler handler, int index, int x, int y) {
            super(handler, index, x, y);
            this.index = index;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return !isDisabled(index) && super.mayPlace(stack);
        }
    }

    /** The output buffer: take only. */
    private static class OutputSlot extends SlotItemHandler {

        OutputSlot(IItemHandler handler, int index, int x, int y) {
            super(handler, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }
}

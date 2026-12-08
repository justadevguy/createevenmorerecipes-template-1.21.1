package com.more_recipes.even_more_recipes.millworks.kitchen;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * The Cooking Range's menu. Slots: cooking 0-5, outputs 6-11 (take only, pays out the experience), fuel 12, skillet 13,
 * then the player's inventory 14-40 and hotbar 41-49. Synced data: highest cooking progress, burn time left, burn total,
 * flags (1 heated from below, 2 skillet, 4 superheated).
 */
public class CookingRangeMenu extends AbstractContainerMenu {

    public static final int COOK_X = 36, COOK_Y = 17;
    public static final int OUT_X = 116, OUT_Y = 17;
    public static final int SKILLET_X = 8, SKILLET_Y = 17;
    public static final int FUEL_X = 8, FUEL_Y = 53;
    public static final int INV_X = 8, INV_Y = 84, HOTBAR_Y = 142;
    /** Where the screen draws the progress arrow and the flame. */
    public static final int ARROW_X = 92, ARROW_Y = 27, ARROW_W = 22, ARROW_H = 16;
    public static final int FLAME_X = 9, FLAME_Y = 36, FLAME_SIZE = 14;

    private static final int COOK_END = CookingRangeBlockEntity.COOKING_SLOTS;
    private static final int OUT_END = CookingRangeBlockEntity.FUEL_SLOT;
    private static final int RANGE_END = CookingRangeBlockEntity.SLOTS;
    private static final int INV_END = RANGE_END + 27;
    private static final int HOTBAR_END = INV_END + 9;

    @Nullable
    private final CookingRangeBlockEntity range;
    private final ContainerData data;
    private final ContainerLevelAccess access;

    /** Server side. */
    public CookingRangeMenu(int id, Inventory inventory, CookingRangeBlockEntity range) {
        this(id, inventory, range, range.inv, range.data, ContainerLevelAccess.create(range.getLevel(), range.getBlockPos()));
    }

    /** Client side: an empty stand-in for the inventory, filled by the server's slot packets. */
    public static CookingRangeMenu fromNetwork(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        buf.readBlockPos();
        return new CookingRangeMenu(id, inventory, null, new ItemStackHandler(CookingRangeBlockEntity.SLOTS),
            new SimpleContainerData(4), ContainerLevelAccess.NULL);
    }

    private CookingRangeMenu(int id, Inventory inventory, @Nullable CookingRangeBlockEntity range, IItemHandler items,
                             ContainerData data, ContainerLevelAccess access) {
        super(KitchenWorks.COOKING_RANGE_MENU.get(), id);
        this.range = range;
        this.data = data;
        this.access = access;
        for (int row = 0; row < 2; row++)
            for (int col = 0; col < 3; col++)
                addSlot(new SlotItemHandler(items, row * 3 + col, COOK_X + col * 18, COOK_Y + row * 18));
        for (int row = 0; row < 2; row++)
            for (int col = 0; col < 3; col++)
                addSlot(new OutputSlot(items, CookingRangeBlockEntity.FIRST_OUTPUT + row * 3 + col, OUT_X + col * 18, OUT_Y + row * 18));
        addSlot(new SlotItemHandler(items, CookingRangeBlockEntity.FUEL_SLOT, FUEL_X, FUEL_Y));
        addSlot(new SlotItemHandler(items, CookingRangeBlockEntity.SKILLET_SLOT, SKILLET_X, SKILLET_Y));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, col + row * 9 + 9, INV_X + col * 18, INV_Y + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col, INV_X + col * 18, HOTBAR_Y));
        addDataSlots(data);
    }

    /** 0-100. */
    public int progress() {
        return data.get(0);
    }

    /** Burn time left as a fraction of the burn total, 0 to 1. */
    public float burnFraction() {
        int total = data.get(2);
        return total <= 0 ? 0 : Math.min(1f, data.get(1) / (float) total);
    }

    public boolean heatedFromBelow() {
        return (data.get(3) & 1) != 0;
    }

    public boolean hasSkillet() {
        return (data.get(3) & 2) != 0;
    }

    public boolean superheated() {
        return (data.get(3) & 4) != 0;
    }

    public boolean burning() {
        return heatedFromBelow() || data.get(1) > 0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem())
            return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < RANGE_END) {
            if (!moveItemStackTo(stack, RANGE_END, HOTBAR_END, true))
                return ItemStack.EMPTY;
        } else {
            boolean moved = false;
            if (CookingRangeBlockEntity.isSkillet(stack))
                moved = moveItemStackTo(stack, CookingRangeBlockEntity.SKILLET_SLOT, RANGE_END, false);
            if (!moved && CookingRangeBlockEntity.isSmokable(player.level(), stack))
                moved = moveItemStackTo(stack, 0, COOK_END, false);
            if (!moved && CookingRangeBlockEntity.isFuel(stack))
                moved = moveItemStackTo(stack, CookingRangeBlockEntity.FUEL_SLOT, CookingRangeBlockEntity.FUEL_SLOT + 1, false);
            if (!moved) {
                // Nothing here takes it: shuffle between inventory and hotbar instead.
                if (index < INV_END ? !moveItemStackTo(stack, INV_END, HOTBAR_END, false)
                    : !moveItemStackTo(stack, RANGE_END, INV_END, false))
                    return ItemStack.EMPTY;
            }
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
        return access.evaluate((level, pos) -> level.getBlockState(pos).getBlock() == KitchenWorks.COOKING_RANGE.get()
            && SableCompat.distanceSqr(level, Vec3.atCenterOf(pos), player.position()) <= 64, true);
    }

    /** An output slot: nothing can be put in, and taking an item pays out the stored experience. */
    private class OutputSlot extends SlotItemHandler {

        OutputSlot(IItemHandler handler, int index, int x, int y) {
            super(handler, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            if (range != null && !player.level().isClientSide)
                range.giveExperience(player);
            super.onTake(player, stack);
        }
    }
}

package com.more_recipes.even_more_recipes.network.dispatch;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The container behind the Dispatch Core screen: {@link DispatchGoal#MAX_GOALS} ghost slots (clicking with an item sets
 * the goal's item, clicking empty-handed clears it) and the player inventory. The target counts live in {@link #targets},
 * edited by the screen's number boxes; the screen sends everything when it closes ({@link DispatchCorePackets.Configure}).
 */
public class DispatchCoreMenu extends AbstractContainerMenu {

    public static final int COLUMNS = 3;
    public static final int ROWS = 6;
    public static final int CELL_W = 76;
    public static final int GRID_X = 10;
    public static final int GRID_Y = 24;
    public static final int ROW_H = 22;
    public static final int PANEL_HEIGHT = 160;
    public static final int INVENTORY_X = 30;
    public static final int INVENTORY_Y = PANEL_HEIGHT + 4;

    public final BlockPos pos;
    public final int[] targets = new int[DispatchGoal.MAX_GOALS];
    private final Container ghost = new SimpleContainer(DispatchGoal.MAX_GOALS);

    public DispatchCoreMenu(int id, Inventory inventory, BlockPos pos, List<DispatchGoal> goals) {
        super(Dispatch.MENU.get(), id);
        this.pos = pos;
        for (int i = 0; i < DispatchGoal.MAX_GOALS; i++) {
            DispatchGoal goal = i < goals.size() ? goals.get(i) : DispatchGoal.EMPTY;
            ghost.setItem(i, goal.stack());
            targets[i] = goal.target();
        }
        for (int i = 0; i < DispatchGoal.MAX_GOALS; i++)
            addSlot(new GhostSlot(ghost, i, slotX(i), slotY(i)));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, col + row * 9 + 9, INVENTORY_X + 8 + col * 18, INVENTORY_Y + 18 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col, INVENTORY_X + 8 + col * 18, INVENTORY_Y + 76));
    }

    public static int slotX(int goal) {
        return GRID_X + (goal % COLUMNS) * CELL_W;
    }

    public static int slotY(int goal) {
        return GRID_Y + (goal / COLUMNS) * ROW_H;
    }

    public static DispatchCoreMenu fromNetwork(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        List<DispatchGoal> goals = new ArrayList<>();
        for (int i = 0; i < DispatchGoal.MAX_GOALS; i++)
            goals.add(DispatchGoal.STREAM_CODEC.decode(buf));
        return new DispatchCoreMenu(id, inventory, pos, goals);
    }

    public static void writeData(RegistryFriendlyByteBuf buf, BlockPos pos, List<DispatchGoal> goals) {
        buf.writeBlockPos(pos);
        for (int i = 0; i < DispatchGoal.MAX_GOALS; i++)
            DispatchGoal.STREAM_CODEC.encode(buf, i < goals.size() ? goals.get(i) : DispatchGoal.EMPTY);
    }

    /** The goals as the screen edited them. */
    public List<DispatchGoal> goals() {
        List<DispatchGoal> goals = new ArrayList<>();
        for (int i = 0; i < DispatchGoal.MAX_GOALS; i++)
            goals.add(new DispatchGoal(ghost.getItem(i), targets[i]));
        return goals;
    }

    public ItemStack goalItem(int index) {
        return ghost.getItem(index);
    }

    private void setGoal(int index, ItemStack stack) {
        if (stack.isEmpty()) {
            ghost.setItem(index, ItemStack.EMPTY);
            targets[index] = 0;
            return;
        }
        boolean changed = !ItemStack.isSameItem(ghost.getItem(index), stack);
        ghost.setItem(index, stack.copyWithCount(1));
        if (changed || targets[index] <= 0)
            targets[index] = DispatchGoal.DEFAULT_TARGET;
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= 0 && slotId < DispatchGoal.MAX_GOALS) {
            setGoal(slotId, getCarried());
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index >= DispatchGoal.MAX_GOALS) {
            ItemStack stack = slots.get(index).getItem();
            if (stack.isEmpty())
                return ItemStack.EMPTY;
            int free = -1;
            for (int i = 0; i < DispatchGoal.MAX_GOALS; i++) {
                ItemStack existing = ghost.getItem(i);
                if (ItemStack.isSameItem(existing, stack))
                    return ItemStack.EMPTY;
                if (free < 0 && existing.isEmpty())
                    free = i;
            }
            if (free >= 0)
                setGoal(free, stack);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        // Any Dispatch Core block (the Production Planner is one too), as vanilla's stillValid does for a single block.
        return ContainerLevelAccess.create(player.level(), pos).evaluate((level, at) ->
            level.getBlockState(at).getBlock() instanceof DispatchCoreBlock
                && SableCompat.distanceSqr(level, player.position(), net.minecraft.world.phys.Vec3.atCenterOf(at)) <= 64.0, true);
    }

    private static class GhostSlot extends Slot {

        GhostSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }
    }
}

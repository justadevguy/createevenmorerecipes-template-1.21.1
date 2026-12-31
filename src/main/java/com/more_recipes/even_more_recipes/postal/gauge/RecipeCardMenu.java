package com.more_recipes.even_more_recipes.postal.gauge;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.AllRecipeTypes;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * The Recipe Card's encode screen: the vanilla crafting table screen ({@link MenuType#CRAFTING}, so the client opens its own
 * {@code CraftingMenu}; the slot order matches: result 0, grid 1-9, inventory 10-36, hotbar 37-45). Server side the grid holds
 * ghost copies (one of the carried or number-key item; empty hand clears; shift-click from the inventory fills the first free
 * cell), the result is the matching crafting recipe (none for recipes Create keeps out of automation), and nothing is ever
 * taken out. Closing writes grid and result into the card. The card's own hotbar slot is locked while it is open.
 */
public class RecipeCardMenu extends AbstractContainerMenu {

    private final SimpleContainer grid = new SimpleContainer(9);
    private final SimpleContainer result = new SimpleContainer(1);
    private final Player player;
    private final InteractionHand hand;
    private final int lockedSlot;

    public RecipeCardMenu(int id, Inventory inventory, InteractionHand hand) {
        super(MenuType.CRAFTING, id);
        this.player = inventory.player;
        this.hand = hand;
        this.lockedSlot = hand == InteractionHand.MAIN_HAND ? 37 + inventory.selected : -1;
        addSlot(new GhostSlot(result, 0, 124, 35));
        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 3; x++)
                addSlot(new GhostSlot(grid, x + y * 3, 30 + x * 18, 17 + y * 18));
        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 9; x++)
                addSlot(new Slot(inventory, x + y * 9 + 9, 8 + x * 18, 84 + y * 18));
        for (int x = 0; x < 9; x++)
            addSlot(new Slot(inventory, x, 8 + x * 18, 142));
        List<ItemStack> saved = RecipeCardItem.grid(card());
        for (int i = 0; i < 9; i++)
            grid.setItem(i, saved.get(i));
        updateResult();
    }

    private ItemStack card() {
        return player.getItemInHand(hand);
    }

    /** Ghost slots: nothing goes in or out by vanilla rules; {@link #clicked} writes them. */
    private static final class GhostSlot extends Slot {
        GhostSlot(SimpleContainer container, int index, int x, int y) {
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

    @Override
    public void clicked(int slotId, int button, ClickType type, Player player) {
        if (slotId == lockedSlot)
            return;
        if (type == ClickType.SWAP && hand == InteractionHand.MAIN_HAND && button == player.getInventory().selected)
            return;
        if (slotId == 0)
            return;
        if (slotId >= 1 && slotId <= 9) {
            ItemStack ghost = switch (type) {
                case PICKUP, QUICK_MOVE -> getCarried();
                case SWAP -> button >= 0 && button < 9 ? player.getInventory().getItem(button) : ItemStack.EMPTY;
                default -> null;
            };
            if (ghost != null) {
                grid.setItem(slotId - 1, ghost.isEmpty() ? ItemStack.EMPTY : ghost.copyWithCount(1));
                updateResult();
            }
            return;
        }
        super.clicked(slotId, button, type, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 10 || index == lockedSlot)
            return ItemStack.EMPTY;
        ItemStack stack = slots.get(index).getItem();
        if (stack.isEmpty())
            return ItemStack.EMPTY;
        for (int i = 0; i < 9; i++)
            if (grid.getItem(i).isEmpty()) {
                grid.setItem(i, stack.copyWithCount(1));
                updateResult();
                break;
            }
        return ItemStack.EMPTY;
    }

    private void updateResult() {
        Level level = player.level();
        if (level.isClientSide)
            return;
        result.setItem(0, craft(level, gridItems()));
    }

    private List<ItemStack> gridItems() {
        List<ItemStack> items = new ArrayList<>(9);
        for (int i = 0; i < 9; i++)
            items.add(grid.getItem(i));
        return items;
    }

    /** What the 3x3 grid crafts (empty when nothing matches, or Create keeps the recipe out of automation). */
    public static ItemStack craft(Level level, List<ItemStack> items) {
        CraftingInput input = CraftingInput.of(3, 3, items);
        if (input.isEmpty())
            return ItemStack.EMPTY;
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
            .filter(holder -> !AllRecipeTypes.shouldIgnoreInAutomation(holder))
            .map(holder -> holder.value().assemble(input, level.registryAccess()))
            .orElse(ItemStack.EMPTY);
    }

    @Override
    public boolean stillValid(Player player) {
        return card().getItem() instanceof RecipeCardItem;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (player.level().isClientSide || !stillValid(player))
            return;
        RecipeCardItem.write(card(), gridItems(), result.getItem(0));
    }
}

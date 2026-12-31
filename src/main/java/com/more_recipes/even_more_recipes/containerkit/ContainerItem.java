package com.more_recipes.even_more_recipes.containerkit;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

/** The item of a {@link ContainerKit} container; what is inside is its {@code minecraft:container} component. */
public final class ContainerItem extends Item {

    final ContainerSpec spec;
    private final TagKey<Item> holds;

    ContainerItem(Properties properties, ContainerSpec spec, TagKey<Item> holds) {
        super(properties);
        this.spec = spec;
        this.holds = holds;
    }

    public int size() {
        return spec.rows * 9;
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    public boolean accepts(ItemStack stack) {
        if (stack.isEmpty() || !stack.getItem().canFitInsideContainerItems())
            return false;
        if (!spec.food && !spec.tagged)
            return true;
        return spec.food && stack.has(DataComponents.FOOD) || spec.tagged && stack.is(holds);
    }

    public List<ItemStack> read(ItemStack container) {
        ItemContainerContents contents = container.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        List<ItemStack> items = new ArrayList<>(size());
        for (int i = 0; i < size(); i++)
            items.add(i < contents.getSlots() ? contents.getStackInSlot(i).copy() : ItemStack.EMPTY);
        return items;
    }

    void write(ItemStack container, List<ItemStack> items) {
        if (items.stream().allMatch(ItemStack::isEmpty))
            container.remove(DataComponents.CONTAINER);
        else
            container.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
    }

    /** Puts as much of {@code stack} in as fits (the argument is not changed) and returns the rest. */
    public ItemStack insert(ItemStack container, ItemStack stack) {
        if (!accepts(stack))
            return stack;
        List<ItemStack> items = read(container);
        ItemStack left = stack.copy();
        for (ItemStack present : items) {
            if (left.isEmpty())
                break;
            if (ItemStack.isSameItemSameComponents(present, left)) {
                int moved = Math.min(left.getCount(), present.getMaxStackSize() - present.getCount());
                if (moved > 0) {
                    present.grow(moved);
                    left.shrink(moved);
                }
            }
        }
        for (int i = 0; i < items.size() && !left.isEmpty(); i++)
            if (items.get(i).isEmpty())
                items.set(i, left.split(left.getMaxStackSize()));
        if (left.getCount() != stack.getCount())
            write(container, items);
        return left;
    }

    /** Whether a picked up {@code stack} belongs in here. */
    boolean collects(ItemStack container, ItemStack stack) {
        if (spec.food || spec.tagged)
            return accepts(stack);
        return read(container).stream().anyMatch(present -> ItemStack.isSameItem(present, stack));
    }

    /** Takes out the first stack of {@code item}. */
    ItemStack takeStack(ItemStack container, Item item) {
        List<ItemStack> items = read(container);
        for (int i = 0; i < items.size(); i++)
            if (items.get(i).is(item)) {
                ItemStack found = items.set(i, ItemStack.EMPTY);
                write(container, items);
                return found;
            }
        return ItemStack.EMPTY;
    }

    boolean isOpen(Player player, ItemStack container) {
        return player.containerMenu instanceof ContainerKitMenu menu && menu.stack == container;
    }

    // ---- Eating ---------------------------------------------------------------------------------------------------

    /** The slot of the most filling food the player can eat now, or -1. */
    private int meal(Player player, List<ItemStack> items) {
        int best = -1, value = -1;
        for (int i = 0; i < items.size(); i++) {
            FoodProperties food = items.get(i).getFoodProperties(player);
            if (food != null && player.canEat(food.canAlwaysEat()) && food.nutrition() > value) {
                best = i;
                value = food.nutrition();
            }
        }
        return best;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (spec.eats && !player.isSecondaryUseActive() && meal(player, read(stack)) >= 0) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        if (!level.isClientSide)
            player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new ContainerKitMenu(id, inventory, this, stack, hand),
                stack.getHoverName()));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return spec.eats ? UseAnim.EAT : UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        if (!spec.eats || !(entity instanceof Player player))
            return 0;
        List<ItemStack> items = read(stack);
        int slot = meal(player, items);
        FoodProperties food = slot < 0 ? null : items.get(slot).getFoodProperties(player);
        return food == null ? 32 : food.eatDurationTicks();
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level.isClientSide || !(entity instanceof Player player))
            return stack;
        List<ItemStack> items = read(stack);
        int slot = meal(player, items);
        if (slot < 0)
            return stack;
        ItemStack one = items.get(slot).split(1);
        write(stack, items);
        ItemStack left = one.finishUsingItem(level, player);
        // a bowl or bottle goes back into the box, else to the player
        if (!left.isEmpty()) {
            ItemStack rest = insert(stack, left);
            if (!rest.isEmpty() && !player.getInventory().add(rest))
                player.drop(rest, false);
        }
        return stack;
    }

    // ---- Clicks in an inventory -----------------------------------------------------------------------------------

    /** Right-click the container onto a stack to take it in. */
    @Override
    public boolean overrideStackedOnOther(ItemStack container, Slot slot, ClickAction action, Player player) {
        ItemStack other = slot.getItem();
        if (action != ClickAction.SECONDARY || other.isEmpty() || !accepts(other) || !slot.allowModification(player)
            || isOpen(player, container))
            return false;
        int fits = other.getCount() - insert(container.copy(), other).getCount();
        if (fits > 0) {
            insert(container, slot.safeTake(other.getCount(), fits, player));
            player.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 1);
        }
        return true;
    }

    /** Right-click a stack onto the container to put it in. */
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack container, ItemStack other, Slot slot, ClickAction action, Player player,
                                            SlotAccess access) {
        if (action != ClickAction.SECONDARY || other.isEmpty() || !accepts(other) || !slot.allowModification(player)
            || isOpen(player, container))
            return false;
        ItemStack left = insert(container, other);
        if (left.getCount() != other.getCount()) {
            access.set(left);
            player.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 1);
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        long used = read(stack).stream().filter(item -> !item.isEmpty()).count();
        tooltip.add(Component.translatable("createevenmorerecipes.container.contents", used, size()).withStyle(ChatFormatting.GRAY));
    }
}

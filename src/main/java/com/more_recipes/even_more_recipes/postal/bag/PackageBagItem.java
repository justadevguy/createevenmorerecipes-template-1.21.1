package com.more_recipes.even_more_recipes.postal.bag;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.logistics2.locker.ParcelLockerBlockEntity;
import com.more_recipes.even_more_recipes.postal.Postal;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * A bundle for packages (Create's packages do not stack): one slot holds {@link #capacity()} of them, kept in the
 * {@code postal_bag_contents} component. In an inventory, right-click with the bag over a package (or a package over the
 * bag) to put it in, right-click an empty slot to take the last one out. Right-clicking a block that has an item
 * handler (a Frogport, Postbox, Parcel Locker, Package Crate, Packager) hands every package over; sneaking collects
 * packages from it instead. The tiers (Package Bag 8, Bronze 16, Steel 27, Titanium 36) are the same class.
 */
public class PackageBagItem extends Item {

    private final int capacity;

    public PackageBagItem(Properties properties, int capacity) {
        super(properties.stacksTo(1));
        this.capacity = capacity;
    }

    public int capacity() {
        return capacity;
    }

    public static List<ItemStack> packages(ItemStack bag) {
        List<ItemStack> list = new ArrayList<>();
        bag.getOrDefault(Postal.BAG_CONTENTS, ItemContainerContents.EMPTY).nonEmptyItems().forEach(s -> list.add(s.copy()));
        return list;
    }

    public static int count(ItemStack bag) {
        return (int) bag.getOrDefault(Postal.BAG_CONTENTS, ItemContainerContents.EMPTY).nonEmptyStream().count();
    }

    private static void save(ItemStack bag, List<ItemStack> list) {
        if (list.isEmpty())
            bag.remove(Postal.BAG_CONTENTS);
        else
            bag.set(Postal.BAG_CONTENTS, ItemContainerContents.fromItems(list));
    }

    /** Puts one package in; false when the bag is full or the stack is no package. */
    public static boolean tryAdd(ItemStack bag, ItemStack pkg) {
        if (!(bag.getItem() instanceof PackageBagItem item) || !PackageItem.isPackage(pkg))
            return false;
        List<ItemStack> list = packages(bag);
        if (list.size() >= item.capacity)
            return false;
        ItemStack one = pkg.copyWithCount(1);
        list.add(one);
        save(bag, list);
        return true;
    }

    /** Takes the last package out (empty when there is none). */
    public static ItemStack removeLast(ItemStack bag) {
        List<ItemStack> list = packages(bag);
        if (list.isEmpty())
            return ItemStack.EMPTY;
        ItemStack out = list.remove(list.size() - 1);
        save(bag, list);
        return out;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack bag, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY)
            return false;
        ItemStack target = slot.getItem();
        if (target.isEmpty()) {
            ItemStack out = removeLast(bag);
            if (!out.isEmpty()) {
                if (slot.mayPlace(out))
                    slot.safeInsert(out);
                else
                    tryAdd(bag, out);
                player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
            }
            return true;
        }
        if (PackageItem.isPackage(target) && slot.allowModification(player) && tryAdd(bag, target)) {
            slot.remove(1);
            player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
            return true;
        }
        return false;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack bag, ItemStack other, Slot slot, ClickAction action, Player player,
                                            SlotAccess access) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player))
            return false;
        if (other.isEmpty()) {
            ItemStack out = removeLast(bag);
            if (!out.isEmpty()) {
                access.set(out);
                player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
            }
            return true;
        }
        if (PackageItem.isPackage(other) && tryAdd(bag, other)) {
            other.shrink(1);
            player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
            return true;
        }
        return false;
    }

    /** Runs before the block's own use, so a Frogport hands over instead of opening its screen. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack bag, UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        BlockEntity be = level.getBlockEntity(pos);
        IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, state, be, context.getClickedFace());
        if (handler == null || player == null)
            return InteractionResult.PASS;
        if (level.isClientSide())
            return InteractionResult.SUCCESS;
        if (be instanceof ParcelLockerBlockEntity locker && !locker.mayUse(player)) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.postal.bag.not_yours"), true);
            return InteractionResult.FAIL;
        }
        int moved = player.isShiftKeyDown() ? collect(bag, handler) : deliver(bag, handler);
        if (moved > 0)
            level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.PLAYERS, 0.8F, 1.0F);
        player.displayClientMessage(Component.translatable(
            player.isShiftKeyDown() ? "createevenmorerecipes.postal.bag.collected" : "createevenmorerecipes.postal.bag.delivered",
            moved), true);
        return InteractionResult.CONSUME;
    }

    /** Hands the packages to the handler one by one; those it refuses stay in the bag. Returns how many went in. */
    static int deliver(ItemStack bag, IItemHandler handler) {
        List<ItemStack> list = packages(bag);
        List<ItemStack> kept = new ArrayList<>();
        int moved = 0;
        for (ItemStack pkg : list) {
            if (ItemHandlerHelper.insertItem(handler, pkg.copy(), false).isEmpty())
                moved++;
            else
                kept.add(pkg);
        }
        if (moved > 0)
            save(bag, kept);
        return moved;
    }

    /** Takes packages out of the handler until the bag is full. Returns how many came out. */
    static int collect(ItemStack bag, IItemHandler handler) {
        int room = ((PackageBagItem) bag.getItem()).capacity - count(bag);
        int moved = 0;
        for (int slot = 0; slot < handler.getSlots() && moved < room; slot++) {
            ItemStack seen = handler.getStackInSlot(slot);
            if (!PackageItem.isPackage(seen))
                continue;
            ItemStack out = handler.extractItem(slot, 1, false);
            if (out.isEmpty())
                continue;
            if (tryAdd(bag, out))
                moved++;
            else
                ItemHandlerHelper.insertItem(handler, out, false);
        }
        return moved;
    }

    @Override
    public boolean isBarVisible(ItemStack bag) {
        return count(bag) > 0;
    }

    @Override
    public int getBarWidth(ItemStack bag) {
        return Math.min(13, 1 + 12 * count(bag) / capacity);
    }

    @Override
    public int getBarColor(ItemStack bag) {
        return 0xB98B52;
    }

    @Override
    public void appendHoverText(ItemStack bag, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("createevenmorerecipes.postal.bag.count", count(bag), capacity).withStyle(ChatFormatting.GRAY));
        int shown = 0;
        List<ItemStack> list = packages(bag);
        for (ItemStack pkg : list) {
            if (shown++ >= 4) {
                tooltip.add(Component.translatable("createevenmorerecipes.postal.bag.more", list.size() - 4).withStyle(ChatFormatting.DARK_GRAY));
                break;
            }
            String address = PackageItem.getAddress(pkg);
            tooltip.add(Component.literal(" ").append(address == null || address.isBlank()
                ? Component.translatable("createevenmorerecipes.postal.no_address").withStyle(ChatFormatting.DARK_GRAY)
                : Component.literal(address).withStyle(ChatFormatting.GOLD)));
        }
        tooltip.add(Component.translatable("createevenmorerecipes.postal.bag.hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}

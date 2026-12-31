package com.more_recipes.even_more_recipes.postal.stamp;

import java.util.List;

import com.more_recipes.even_more_recipes.postal.Postal;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Re-addresses a package ({@link #USES} uses). The stamp's address is its anvil name when it has one, else the address
 * copied from an Address Book. Use it by right-clicking a package in an inventory with the stamp (or the package over the
 * stamp), or by right-clicking in the air with a package in the other hand. With an Address Book in the other hand, a
 * right-click copies the book's selected address onto the stamp instead; the same click works book-over-stamp in an
 * inventory.
 */
public class AddressStampItem extends Item {

    public static final int USES = 16;

    public AddressStampItem(Properties properties) {
        super(properties.stacksTo(1).durability(USES));
    }

    /** The anvil name if there is one, else the copied address, else "". */
    public static String address(ItemStack stamp) {
        Component name = stamp.get(DataComponents.CUSTOM_NAME);
        if (name != null && !name.getString().isBlank())
            return name.getString().trim();
        String copied = stamp.get(Postal.STAMP_ADDRESS);
        return copied == null ? "" : copied;
    }

    /** Puts the address on the package and uses one charge; false (and a message) when the stamp has no address. */
    public static boolean stamp(ItemStack stamp, ItemStack pkg, Player player) {
        String address = address(stamp);
        if (address.isEmpty()) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.postal.stamp.blank"), true);
            return false;
        }
        PackageItem.addAddress(pkg, address);
        player.playSound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 0.8F, 1.2F);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.postal.stamp.done", address), true);
        stamp.setDamageValue(stamp.getDamageValue() + 1);
        if (stamp.getDamageValue() >= stamp.getMaxDamage()) {
            stamp.shrink(1);
            player.playSound(SoundEvents.ITEM_BREAK, 0.8F, 1.0F);
        }
        return true;
    }

    /** Copies the book's selected address onto the stamp (and drops the anvil name so it shows). */
    public static boolean copyFrom(ItemStack stamp, ItemStack book, Player player) {
        String address = AddressBookItem.data(book).current();
        if (address.isEmpty()) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.postal.book.empty"), true);
            return false;
        }
        stamp.set(Postal.STAMP_ADDRESS, address);
        stamp.remove(DataComponents.CUSTOM_NAME);
        player.playSound(SoundEvents.BOOK_PAGE_TURN, 0.8F, 1.0F);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.postal.stamp.copied", address), true);
        return true;
    }

    /** Stamp carried, the clicked slot holds a package or a book. */
    @Override
    public boolean overrideStackedOnOther(ItemStack stamp, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player))
            return false;
        ItemStack target = slot.getItem();
        if (PackageItem.isPackage(target))
            return stamp(stamp, target, player) || true;
        if (target.getItem() instanceof AddressBookItem)
            return copyFrom(stamp, target, player) || true;
        return false;
    }

    /** Stamp in the slot, a package or a book on the cursor. */
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stamp, ItemStack other, Slot slot, ClickAction action, Player player,
                                            SlotAccess access) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player))
            return false;
        if (PackageItem.isPackage(other))
            return stamp(stamp, other, player) || true;
        if (other.getItem() instanceof AddressBookItem)
            return copyFrom(stamp, other, player) || true;
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stamp = player.getItemInHand(hand);
        ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (PackageItem.isPackage(other)) {
            if (!level.isClientSide())
                stamp(stamp, other, player);
            return InteractionResultHolder.sidedSuccess(stamp, level.isClientSide());
        }
        if (other.getItem() instanceof AddressBookItem) {
            if (!level.isClientSide())
                copyFrom(stamp, other, player);
            return InteractionResultHolder.sidedSuccess(stamp, level.isClientSide());
        }
        return InteractionResultHolder.pass(stamp);
    }

    @Override
    public void appendHoverText(ItemStack stamp, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String address = address(stamp);
        tooltip.add(address.isEmpty()
            ? Component.translatable("createevenmorerecipes.postal.stamp.blank").withStyle(ChatFormatting.GRAY)
            : Component.translatable("createevenmorerecipes.postal.stamp.address", address).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("createevenmorerecipes.postal.stamp.uses", stamp.getMaxDamage() - stamp.getDamageValue())
            .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("createevenmorerecipes.postal.stamp.hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}

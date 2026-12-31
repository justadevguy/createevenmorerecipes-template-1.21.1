package com.more_recipes.even_more_recipes.postal.stamp;

import java.util.List;

import com.more_recipes.even_more_recipes.postal.Postal;
import com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Up to 16 addresses in one item. Right-click a Frogport, Postbox or Parcel Locker to add its address; right-click in the
 * air to select the next one, sneak + right-click in the air to delete the selected one, sneak + scroll to cycle
 * (handled in {@code client/PostalClient} and {@code PostalPackets}). Hold it in the other hand while using an Address
 * Stamp to copy the selected address onto the stamp.
 */
public class AddressBookItem extends Item {

    public AddressBookItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static AddressBookData data(ItemStack book) {
        return book.getOrDefault(Postal.BOOK_DATA, AddressBookData.EMPTY);
    }

    public static void cycle(Player player, ItemStack book, int delta) {
        AddressBookData next = data(book).cycled(delta);
        book.set(Postal.BOOK_DATA, next);
        show(player, next);
    }

    private static void show(Player player, AddressBookData data) {
        player.displayClientMessage(data.addresses().isEmpty()
            ? Component.translatable("createevenmorerecipes.postal.book.empty")
            : Component.translatable("createevenmorerecipes.postal.book.selected", data.current(),
                Math.floorMod(data.selected(), data.addresses().size()) + 1, data.addresses().size()), true);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack book, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof PackagePortBlockEntity port))
            return InteractionResult.PASS;
        if (context.getLevel().isClientSide())
            return InteractionResult.SUCCESS;
        String address = port.getFilterString();
        if (address == null || address.isBlank()) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.postal.book.no_address"), true);
            return InteractionResult.CONSUME;
        }
        AddressBookData before = data(book);
        AddressBookData after = before.with(address);
        book.set(Postal.BOOK_DATA, after);
        if (after == before && !before.addresses().contains(address))
            player.displayClientMessage(Component.translatable("createevenmorerecipes.postal.book.full"), true);
        else {
            player.playSound(SoundEvents.BOOK_PAGE_TURN, 0.8F, 1.0F);
            show(player, after);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack book = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            if (player.isShiftKeyDown()) {
                AddressBookData next = data(book).withoutCurrent();
                book.set(Postal.BOOK_DATA, next);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.postal.book.removed"), true);
            } else
                cycle(player, book, 1);
        }
        return InteractionResultHolder.sidedSuccess(book, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack book, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        AddressBookData data = data(book);
        if (data.addresses().isEmpty())
            tooltip.add(Component.translatable("createevenmorerecipes.postal.book.empty").withStyle(ChatFormatting.GRAY));
        for (int i = 0; i < data.addresses().size(); i++) {
            boolean current = i == Math.floorMod(data.selected(), data.addresses().size());
            tooltip.add(Component.literal((current ? "> " : "  ") + data.addresses().get(i))
                .withStyle(current ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        }
        tooltip.add(Component.translatable("createevenmorerecipes.postal.book.hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}

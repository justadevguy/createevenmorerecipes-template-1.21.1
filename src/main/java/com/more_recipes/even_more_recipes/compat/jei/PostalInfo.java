package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.postal.Postal;
import com.more_recipes.even_more_recipes.postal.PostalMail;
import com.more_recipes.even_more_recipes.postal.PostalShops;
import com.more_recipes.even_more_recipes.postal.frog.PostalFrogs;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI info pages of Vanilla+ Logistics ({@code createevenmorerecipes.info.postal.*}). The numbers in that text (bag sizes 8 / 16 /
 * 27 / 36, stamp uses 16, book addresses 16, bell pulse 8 ticks, crate 27 slots) are copied by hand from {@code Postal},
 * {@code AddressStampItem}, {@code AddressBookData}, {@code DeliveryBellBlock} and {@code PackageCrateBlockEntity}; chat 2: mailbox 9 slots, shelf 6, Parcel Cart 9 and Freight Cart 27 slots, dock step 4 ticks, release after 20 idle ticks / 30 s) are in {@code MailboxBlockEntity}, {@code PackageShelfBlockEntity}, {@code PostalCartEntity}, {@code CartDockBlock}; chat 3: reach 32 / 48 / 64, relay pair range 64, pond 1.5x, Tiered 1.5 / 2 / 3x, whistle radius 32 and 8 lines are in {@code PostalFrogs}, {@code RelayFrogportBlockEntity}, {@code FrogSpeed}, {@code CasingTier}, {@code FrogportWhistleItem}: change them together; chat 4: shop stock 9 / earnings 9 slots, restock at half of 4 stacks every 30 s, lectern 8 slips, catalog 11 lines x 50 pages, till 9 slots / 64 paper are in {@code ShopBlockEntity}, {@code OrderLecternBlockEntity}, {@code StockCatalogItem}, {@code TillBlockEntity}; chat 5: status check 10 ticks, light 7, comparator 15 / 10 / 5 ({@code GaugeStatusBlock(Entity)}), lantern pulse 20 ticks, light 15 ({@code LinkLanternBlock(Entity)}), compass update 20 ticks ({@code StockLinkCompassItem}), label 32 characters ({@code LinkLabelHolder}), copier 9 arrows / 16 blocks (Create's limits).
 */
final class PostalInfo {

    private static final String KEY = "createevenmorerecipes.info.postal.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(Postal.PACKAGE_BAG.toStack(), Component.translatable(KEY + "bag1"), Component.translatable(KEY + "bag2"));
        Component courier = Component.translatable(KEY + "courier");
        registration.addItemStackInfo(Postal.BRONZE_COURIER_BAG.toStack(), courier);
        registration.addItemStackInfo(Postal.STEEL_COURIER_BAG.toStack(), courier);
        registration.addItemStackInfo(Postal.TITANIUM_COURIER_BAG.toStack(), courier);
        registration.addItemStackInfo(Postal.PACKAGE_CRATE_ITEM.toStack(), Component.translatable(KEY + "crate1"), Component.translatable(KEY + "crate2"));
        registration.addItemStackInfo(Postal.ADDRESS_STAMP.toStack(), Component.translatable(KEY + "stamp1"), Component.translatable(KEY + "stamp2"));
        registration.addItemStackInfo(Postal.ADDRESS_BOOK.toStack(), Component.translatable(KEY + "book1"), Component.translatable(KEY + "book2"));
        registration.addItemStackInfo(Postal.DELIVERY_BELL_ITEM.toStack(), Component.translatable(KEY + "bell"));
        // Chat 2: mail + carts
        registration.addItemStackInfo(PostalMail.MAILBOX_ITEM.toStack(), Component.translatable(KEY + "mailbox1"), Component.translatable(KEY + "mailbox2"));
        registration.addItemStackInfo(PostalMail.MAIL_SLOT_ITEM.toStack(), Component.translatable(KEY + "slot"));
        registration.addItemStackInfo(PostalMail.PARCEL_CART.toStack(), Component.translatable(KEY + "parcel1"), Component.translatable(KEY + "parcel2"));
        registration.addItemStackInfo(PostalMail.FREIGHT_CART.toStack(), Component.translatable(KEY + "freight"));
        registration.addItemStackInfo(PostalMail.CART_STOP_RAIL_ITEM.toStack(), Component.translatable(KEY + "rail"));
        registration.addItemStackInfo(PostalMail.CART_DOCK_ITEM.toStack(), Component.translatable(KEY + "dock1"), Component.translatable(KEY + "dock2"));
        registration.addItemStackInfo(PostalMail.PACKAGE_SHELF_ITEM.toStack(), Component.translatable(KEY + "shelf"));
        // Chat 3: frogport family
        Component longTongue = Component.translatable(KEY + "long_tongue");
        registration.addItemStackInfo(PostalFrogs.BRONZE_FROGPORT_ITEM.toStack(), longTongue);
        registration.addItemStackInfo(PostalFrogs.STEEL_FROGPORT_ITEM.toStack(), longTongue);
        registration.addItemStackInfo(PostalFrogs.TITANIUM_FROGPORT_ITEM.toStack(), longTongue);
        registration.addItemStackInfo(PostalFrogs.RELAY_FROGPORT_ITEM.toStack(), Component.translatable(KEY + "relay1"), Component.translatable(KEY + "relay2"));
        registration.addItemStackInfo(PostalFrogs.FROG_POND_ITEM.toStack(), Component.translatable(KEY + "pond"));
        registration.addItemStackInfo(PostalFrogs.FROGPORT_WHISTLE.toStack(), Component.translatable(KEY + "whistle1"), Component.translatable(KEY + "whistle2"));
        registration.addItemStackInfo(PostalFrogs.PAINTED_ITEMS.values().stream().map(i -> i.toStack()).toList(), Component.translatable(KEY + "painted"));
        registration.addItemStackInfo(PostalFrogs.DECOR_ITEMS.stream().map(i -> i.toStack()).toList(), Component.translatable(KEY + "decor"));
        // Chat 4: shops + orders
        registration.addItemStackInfo(PostalShops.SHOP_COUNTER_ITEM.toStack(), Component.translatable(KEY + "counter1"), Component.translatable(KEY + "counter2"));
        registration.addItemStackInfo(PostalShops.VENDING_MACHINE_ITEM.toStack(), Component.translatable(KEY + "vending1"), Component.translatable(KEY + "vending2"));
        registration.addItemStackInfo(PostalShops.PRICE_BOARD_ITEM.toStack(), Component.translatable(KEY + "board"));
        registration.addItemStackInfo(PostalShops.ORDER_LECTERN_ITEM.toStack(), Component.translatable(KEY + "lectern"));
        registration.addItemStackInfo(PostalShops.STOCK_CATALOG.toStack(), Component.translatable(KEY + "catalog"));
        registration.addItemStackInfo(PostalShops.TILL_ITEM.toStack(), Component.translatable(KEY + "till"));
        registration.addItemStackInfo(PostalShops.RECEIPT.toStack(), Component.translatable(KEY + "receipt"));
        // Chat 5: gauges, links, decor
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.postal.PostalGauges.RECIPE_CARD_ITEM.toStack(),
            Component.translatable(KEY + "recipe_card1"), Component.translatable(KEY + "recipe_card2"));
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.postal.PostalGauges.GAUGE_COPIER.toStack(), Component.translatable(KEY + "gauge_copier"));
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.postal.PostalGauges.STOCK_LINK_COMPASS.toStack(), Component.translatable(KEY + "compass"));
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.postal.PostalGauges.GAUGE_STATUS_FRAME.item().toStack(), Component.translatable(KEY + "status_frame"));
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.postal.PostalGauges.LINK_LANTERN.item().toStack(), Component.translatable(KEY + "lantern"));
        registration.addItemStackInfo(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NAME_TAG), Component.translatable(KEY + "link_tag"));
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.postal.PostalGauges.DECOR_ITEMS.stream().map(i -> i.toStack()).toList(),
            Component.translatable(KEY + "postal_decor"));
    }

    private PostalInfo() {}
}

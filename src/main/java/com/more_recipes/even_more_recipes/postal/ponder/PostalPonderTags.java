package com.more_recipes.even_more_recipes.postal.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;

/**
 * The "Postal" Ponder tag (title and description are read by {@code tools/gen_ponder_lang.py}: plain string literals).
 * Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin. Every item with a Postal scene is listed in
 * {@link #POSTAL_ITEMS} (and the painted frogports in {@link #register}): add new ones here as well as in {@link PostalPonderScenes}.
 */
public final class PostalPonderTags {

    public static final ResourceLocation POSTAL = KineticPonder.id("postal");

    private PostalPonderTags() {}

    public static final String[] POSTAL_ITEMS = {
        "package_bag", "bronze_courier_bag", "steel_courier_bag", "titanium_courier_bag", "package_crate", "address_stamp",
        "address_book", "delivery_bell",
        "mailbox", "mail_slot", "package_shelf",
        "parcel_cart", "freight_cart", "cart_dock", "cart_stop_rail",
        "relay_frogport", "frog_pond", "frogport_whistle", "bronze_long_tongue_frogport", "steel_long_tongue_frogport",
        "titanium_long_tongue_frogport", "stone_frog_statue", "mossy_frog_statue", "copper_frog_statue", "golden_frog_statue",
        "wooden_frog_perch", "brass_frog_perch",
        "shop_counter", "vending_machine", "price_board", "order_lectern", "till", "receipt", "stock_catalog",
        "recipe_card", "gauge_status_frame", "gauge_copier", "link_lantern", "stock_link_compass",
        "postal_counter", "pigeonholes", "postal_sign", "sorting_table", "parcel_scale", "postal_lamp_post", "mail_sack",
        "notice_board",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(POSTAL)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("package_crate")), true, false)
            .title("Postal")
            .description("Package bags and crates, mailboxes, carts and docks, relay and long-tongue Frogports, shops and orders, recipe cards, gauge tools and link lanterns")
            .register();

        var postal = helper.addToTag(POSTAL);
        for (String item : POSTAL_ITEMS)
            postal.add(KineticPonder.id(item));
        for (DyeColor dye : DyeColor.values())
            postal.add(KineticPonder.id(dye.getSerializedName() + "_frogport"));
    }
}

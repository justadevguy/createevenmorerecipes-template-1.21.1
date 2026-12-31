package com.more_recipes.even_more_recipes.postal.ponder;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.postal.ponder.scenes.PostalScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;

/**
 * Registers the Postal scenes on the registry ids of the items they explain. Called from {@code KineticPonderScenes.register}:
 * structures are written by {@code tools/ponder/postal.py} (files {@code ponder/postal/<name>.nbt}), text is read by
 * {@code tools/gen_ponder_lang.py} from {@code postal/ponder}. Scene ids are prefixed {@code postal/}.
 */
public final class PostalPonderScenes {

    private PostalPonderScenes() {}

    private static List<ResourceLocation> plain(String... ids) {
        List<ResourceLocation> list = new ArrayList<>();
        for (String name : ids)
            list.add(id(name));
        return list;
    }

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = PostalPonderTags.POSTAL;
        helper.forComponents(plain("package_bag", "bronze_courier_bag", "steel_courier_bag", "titanium_courier_bag", "package_crate",
                "address_stamp", "address_book", "delivery_bell"))
            .addStoryBoard("postal/parcels", PostalScenes::parcels, tag);

        helper.forComponents(plain("mailbox", "mail_slot", "package_shelf"))
            .addStoryBoard("postal/mail", PostalScenes::mail, tag);

        helper.forComponents(plain("parcel_cart", "freight_cart", "cart_dock", "cart_stop_rail"))
            .addStoryBoard("postal/carts", PostalScenes::carts, tag);

        List<ResourceLocation> frogs = plain("relay_frogport", "frog_pond", "frogport_whistle", "bronze_long_tongue_frogport",
            "steel_long_tongue_frogport", "titanium_long_tongue_frogport", "stone_frog_statue", "mossy_frog_statue",
            "copper_frog_statue", "golden_frog_statue", "wooden_frog_perch", "brass_frog_perch");
        for (DyeColor dye : DyeColor.values())
            frogs.add(id(dye.getSerializedName() + "_frogport"));
        helper.forComponents(frogs)
            .addStoryBoard("postal/frogs", PostalScenes::frogs, tag);

        helper.forComponents(plain("shop_counter", "vending_machine", "price_board", "order_lectern", "till", "receipt", "stock_catalog"))
            .addStoryBoard("postal/shops", PostalScenes::shops, tag);

        helper.forComponents(plain("recipe_card", "gauge_status_frame", "gauge_copier", "link_lantern", "stock_link_compass",
                "postal_counter", "pigeonholes", "postal_sign", "sorting_table", "parcel_scale", "postal_lamp_post", "mail_sack",
                "notice_board"))
            .addStoryBoard("postal/gauges", PostalScenes::gauges, tag);
    }
}

package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.more_recipes.even_more_recipes.logistics_node.LogisticsNodes;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** JEI info pages for Logistics II chats 1 to 3. */
public final class Logistics2Info {

    private Logistics2Info() {}

    public static void register(IRecipeRegistration reg) {
        addInfo(reg, Logistics2.PRIORITY_LINK_ITEM.get(), "createevenmorerecipes.info.logistics2.priority_link");
        addInfo(reg, Logistics2.RESERVE_LINK_ITEM.get(), "createevenmorerecipes.info.logistics2.reserve_link");
        addInfo(reg, Logistics2.STOCK_SENSOR_ITEM.get(), "createevenmorerecipes.info.logistics2.stock_sensor");
        addInfo(reg, Logistics2.SORTING_MANIFOLD_ITEM.get(), "createevenmorerecipes.info.logistics2.sorting_manifold");
        addInfo(reg, LogisticsNodes.SWITCH_ITEM.get(), "createevenmorerecipes.info.logistics2.switch_node");
        addInfo(reg, LogisticsNodes.BALANCER_ITEM.get(), "createevenmorerecipes.info.logistics2.balancer_node");
        addInfo(reg, Logistics2.ADDRESS_RELABELER_ITEM.get(), "createevenmorerecipes.info.logistics2.address_relabeler");
        addInfo(reg, Logistics2.PACKAGE_SCANNER_ITEM.get(), "createevenmorerecipes.info.logistics2.package_scanner");
        addInfo(reg, Logistics2.PARCEL_LOCKER_ITEM.get(), "createevenmorerecipes.info.logistics2.parcel_locker");
        addInfo(reg, Logistics2.ORDER_SLIP.get(), "createevenmorerecipes.info.logistics2.order_slip");
        addInfo(reg, Logistics2.ORDER_READER_ITEM.get(), "createevenmorerecipes.info.logistics2.order_reader");
        addInfo(reg, Logistics2.ORDER_REMOTE.get(), "createevenmorerecipes.info.logistics2.order_remote");
        addInfo(reg, Logistics2.FLUID_PACKAGER_ITEM.get(), "createevenmorerecipes.info.logistics2.fluid_packager");
        addInfo(reg, Logistics2.TANK_PORT_ITEM.get(), "createevenmorerecipes.info.logistics2.tank_port");
        addInfo(reg, Logistics2.TANK_LEVEL_GAUGE_ITEM.get(), "createevenmorerecipes.info.logistics2.tank_level_gauge");
        // Chat 4: package tubes. Numbers copied from TubeTier, PackageTubes (16 in flight, range 24) and TubePortBlockEntity.
        for (var tier : com.more_recipes.even_more_recipes.logistics2.tube.TubeTier.values())
            addInfo(reg, com.more_recipes.even_more_recipes.logistics2.tube.PackageTubes.TUBE_ITEMS.get(tier).get(),
                "createevenmorerecipes.info.logistics2." + tier.id);
        addInfo(reg, com.more_recipes.even_more_recipes.logistics2.tube.PackageTubes.JUNCTION_ITEM.get(),
            "createevenmorerecipes.info.logistics2.package_tube_junction");
        addInfo(reg, com.more_recipes.even_more_recipes.logistics2.tube.PackageTubes.PORT_ITEM.get(),
            "createevenmorerecipes.info.logistics2.tube_port");
        addInfo(reg, com.more_recipes.even_more_recipes.logistics2.tube.PackageTubes.BOOSTER_ITEM.get(),
            "createevenmorerecipes.info.logistics2.tube_booster");
        // Chat 5. Numbers copied from NetworkGatewayBlockEntity (STEPS, 10-tick refresh), CannonTier and LandingNetBlockEntity.
        addInfo(reg, com.more_recipes.even_more_recipes.logistics2.gateway.LogisticsGateways.GATEWAY_ITEM.get(),
            "createevenmorerecipes.info.logistics2.network_gateway");
        for (var tier : com.more_recipes.even_more_recipes.logistics2.cannon.CannonTier.values())
            addInfo(reg, com.more_recipes.even_more_recipes.logistics2.cannon.PackageCannons.CANNONS.get(tier).item().get(),
                "createevenmorerecipes.info.logistics2." + tier.id);
        addInfo(reg, com.more_recipes.even_more_recipes.logistics2.cannon.PackageCannons.NET_ITEM.get(),
            "createevenmorerecipes.info.logistics2.landing_net");
    }

    private static void addInfo(IRecipeRegistration reg, ItemLike item, String key) {
        reg.addIngredientInfo(new ItemStack(item), VanillaTypes.ITEM_STACK, Component.translatable(key));
    }
}

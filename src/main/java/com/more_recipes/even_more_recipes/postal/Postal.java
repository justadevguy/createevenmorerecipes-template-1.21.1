package com.more_recipes.even_more_recipes.postal;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.mojang.serialization.Codec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.advanced_logistics.TooltipBlockItem;
import com.more_recipes.even_more_recipes.postal.bag.PackageBagItem;
import com.more_recipes.even_more_recipes.postal.bell.DeliveryBellBlock;
import com.more_recipes.even_more_recipes.postal.crate.PackageCrateBlock;
import com.more_recipes.even_more_recipes.postal.crate.PackageCrateBlockEntity;
import com.more_recipes.even_more_recipes.postal.stamp.AddressBookData;
import com.more_recipes.even_more_recipes.postal.stamp.AddressBookItem;
import com.more_recipes.even_more_recipes.postal.stamp.AddressStampItem;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Vanilla+ Logistics ("Postal"), chat 1, Parcels: Package Bag + Courier Bags (bundle-like holders for Create's
 * unstackable packages), Package Crate, Address Stamp, Address Book and Delivery Bell. Notes: {@code guide/systems/postal.md}.
 * Chat 2 (mail + carts) lives in {@link PostalMail}, chat 3 (frogport family) in {@code postal.frog.PostalFrogs}; later chats add sub-holders the same way (frogport family, shops, gauge helpers).
 */
public final class Postal {

    public static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);

    /** The packages in a bag. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> BAG_CONTENTS =
        COMPONENTS.registerComponentType("postal_bag_contents", b -> b
            .persistent(ItemContainerContents.CODEC).networkSynchronized(ItemContainerContents.STREAM_CODEC));

    /** The address an Address Stamp got from an Address Book. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> STAMP_ADDRESS =
        COMPONENTS.registerComponentType("postal_stamp_address", b -> b
            .persistent(Codec.STRING).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8));

    /** The addresses of an Address Book. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<AddressBookData>> BOOK_DATA =
        COMPONENTS.registerComponentType("postal_book", b -> b
            .persistent(AddressBookData.CODEC).networkSynchronized(AddressBookData.STREAM_CODEC));

    // Bags: 8 / 16 / 27 / 36 packages. The upper tiers are Thermal-gated (recipes in tools/postal/gen_postal_chat1.py).
    public static final DeferredItem<PackageBagItem> PACKAGE_BAG = ITEMS.registerItem(
        "package_bag", props -> new PackageBagItem(props, 8));
    public static final DeferredItem<PackageBagItem> BRONZE_COURIER_BAG = ITEMS.registerItem(
        "bronze_courier_bag", props -> new PackageBagItem(props, 16));
    public static final DeferredItem<PackageBagItem> STEEL_COURIER_BAG = ITEMS.registerItem(
        "steel_courier_bag", props -> new PackageBagItem(props, 27));
    public static final DeferredItem<PackageBagItem> TITANIUM_COURIER_BAG = ITEMS.registerItem(
        "titanium_courier_bag", props -> new PackageBagItem(props, 36));

    // Package Crate
    public static final DeferredBlock<PackageCrateBlock> PACKAGE_CRATE = BLOCKS.registerBlock(
        "package_crate",
        PackageCrateBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL).mapColor(MapColor.COLOR_BROWN).sound(SoundType.WOOD));

    public static final DeferredItem<TooltipBlockItem> PACKAGE_CRATE_ITEM = ITEMS.registerItem(
        "package_crate", props -> new TooltipBlockItem(PACKAGE_CRATE.get(), props.stacksTo(16)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PackageCrateBlockEntity>> PACKAGE_CRATE_BE =
        BLOCK_ENTITY_TYPES.register("package_crate",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new PackageCrateBlockEntity(Postal.PACKAGE_CRATE_BE.get(), pos, state),
                PACKAGE_CRATE.get()).build(null));

    // Stamp and book
    public static final DeferredItem<AddressStampItem> ADDRESS_STAMP = ITEMS.registerItem("address_stamp", AddressStampItem::new);
    public static final DeferredItem<AddressBookItem> ADDRESS_BOOK = ITEMS.registerItem("address_book", AddressBookItem::new);

    // Delivery Bell
    public static final DeferredBlock<DeliveryBellBlock> DELIVERY_BELL = BLOCKS.registerBlock(
        "delivery_bell",
        DeliveryBellBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.BELL).noOcclusion().mapColor(MapColor.GOLD));

    public static final DeferredItem<TooltipBlockItem> DELIVERY_BELL_ITEM = ITEMS.registerItem(
        "delivery_bell", props -> new TooltipBlockItem(DELIVERY_BELL.get(), props));

    private Postal() {}

    /** Called from the mod constructor; loading this class adds the entries above to the shared registers in time. */
    public static void register(IEventBus modEventBus) {
        com.more_recipes.even_more_recipes.postal.frog.PostalFrogs.register(); // before COMPONENTS: it adds one
        PostalShops.register(modEventBus); // before COMPONENTS: it adds two
        PostalGauges.register(); // before COMPONENTS: it adds two
        COMPONENTS.register(modEventBus);
        PostalMail.register(modEventBus);
        modEventBus.addListener(PostalPackets::register);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        PackageCrateBlockEntity.registerCapabilities(event, PACKAGE_CRATE_BE.get());
        PostalMail.registerCapabilities(event);
        PostalShops.registerCapabilities(event);
        com.more_recipes.even_more_recipes.postal.frog.PostalFrogs.registerCapabilities(event);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> items = new java.util.ArrayList<>(List.of(PACKAGE_BAG, BRONZE_COURIER_BAG, STEEL_COURIER_BAG,
            TITANIUM_COURIER_BAG, PACKAGE_CRATE_ITEM, ADDRESS_STAMP, ADDRESS_BOOK, DELIVERY_BELL_ITEM));
        items.addAll(PostalMail.tabItems());
        items.addAll(PostalShops.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.postal.frog.PostalFrogs.tabItems());
        items.addAll(PostalGauges.tabItems());
        return items;
    }
}

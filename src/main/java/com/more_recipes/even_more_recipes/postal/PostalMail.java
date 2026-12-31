package com.more_recipes.even_more_recipes.postal;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.advanced_logistics.TooltipBlockItem;
import com.more_recipes.even_more_recipes.postal.cart.CartDockBlock;
import com.more_recipes.even_more_recipes.postal.cart.CartDockBlockEntity;
import com.more_recipes.even_more_recipes.postal.cart.CartStopRailBlock;
import com.more_recipes.even_more_recipes.postal.cart.PostalCartEntity;
import com.more_recipes.even_more_recipes.postal.cart.PostalCartItem;
import com.more_recipes.even_more_recipes.postal.mail.MailSlotBlock;
import com.more_recipes.even_more_recipes.postal.mail.MailboxBlock;
import com.more_recipes.even_more_recipes.postal.mail.MailboxBlockEntity;
import com.more_recipes.even_more_recipes.postal.shelf.PackageShelfBlock;
import com.more_recipes.even_more_recipes.postal.shelf.PackageShelfBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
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
 * Vanilla+ Logistics, chat 2, Mail + carts: Mailbox, Mail Slot, Parcel Cart, Cart Dock, Cart Stop Rail, Freight Cart and Package
 * Shelf. Notes: {@code guide/systems/postal.md}. Called from {@link Postal}.
 */
public final class PostalMail {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(Registries.ENTITY_TYPE, CreateEvenMoreRecipes.MODID);

    // Mailbox
    public static final DeferredBlock<MailboxBlock> MAILBOX = BLOCKS.registerBlock("mailbox", MailboxBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(2.0F, 4.0F).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredItem<TooltipBlockItem> MAILBOX_ITEM = ITEMS.registerItem("mailbox",
        props -> new TooltipBlockItem(MAILBOX.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MailboxBlockEntity>> MAILBOX_BE =
        BLOCK_ENTITY_TYPES.register("mailbox", () -> BlockEntityType.Builder.of(
            (pos, state) -> new MailboxBlockEntity(PostalMail.MAILBOX_BE.get(), pos, state), MAILBOX.get()).build(null));

    // Mail Slot
    public static final DeferredBlock<MailSlotBlock> MAIL_SLOT = BLOCKS.registerBlock("mail_slot", MailSlotBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F, 4.0F).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredItem<TooltipBlockItem> MAIL_SLOT_ITEM = ITEMS.registerItem("mail_slot",
        props -> new TooltipBlockItem(MAIL_SLOT.get(), props));

    // Carts
    public static final DeferredHolder<EntityType<?>, EntityType<PostalCartEntity>> PARCEL_CART_ENTITY =
        ENTITIES.register("parcel_cart", () -> EntityType.Builder.<PostalCartEntity>of(PostalCartEntity::new, MobCategory.MISC)
            .sized(0.98F, 0.7F).clientTrackingRange(8).build("parcel_cart"));
    public static final DeferredHolder<EntityType<?>, EntityType<PostalCartEntity>> FREIGHT_CART_ENTITY =
        ENTITIES.register("freight_cart", () -> EntityType.Builder.<PostalCartEntity>of(PostalCartEntity::new, MobCategory.MISC)
            .sized(0.98F, 0.7F).clientTrackingRange(8).build("freight_cart"));
    public static final DeferredItem<PostalCartItem> PARCEL_CART = ITEMS.registerItem("parcel_cart",
        props -> new PostalCartItem(props.stacksTo(1), PARCEL_CART_ENTITY::get));
    public static final DeferredItem<PostalCartItem> FREIGHT_CART = ITEMS.registerItem("freight_cart",
        props -> new PostalCartItem(props.stacksTo(1), FREIGHT_CART_ENTITY::get));

    // Cart Stop Rail and Cart Dock
    public static final DeferredBlock<CartStopRailBlock> CART_STOP_RAIL = BLOCKS.registerBlock("cart_stop_rail", CartStopRailBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.POWERED_RAIL));
    public static final DeferredItem<TooltipBlockItem> CART_STOP_RAIL_ITEM = ITEMS.registerItem("cart_stop_rail",
        props -> new TooltipBlockItem(CART_STOP_RAIL.get(), props));
    public static final DeferredBlock<CartDockBlock> CART_DOCK = BLOCKS.registerBlock("cart_dock", CartDockBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    public static final DeferredItem<TooltipBlockItem> CART_DOCK_ITEM = ITEMS.registerItem("cart_dock",
        props -> new TooltipBlockItem(CART_DOCK.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CartDockBlockEntity>> CART_DOCK_BE =
        BLOCK_ENTITY_TYPES.register("cart_dock", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CartDockBlockEntity(PostalMail.CART_DOCK_BE.get(), pos, state), CART_DOCK.get()).build(null));

    // Package Shelf
    public static final DeferredBlock<PackageShelfBlock> PACKAGE_SHELF = BLOCKS.registerBlock("package_shelf", PackageShelfBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredItem<TooltipBlockItem> PACKAGE_SHELF_ITEM = ITEMS.registerItem("package_shelf",
        props -> new TooltipBlockItem(PACKAGE_SHELF.get(), props));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PackageShelfBlockEntity>> PACKAGE_SHELF_BE =
        BLOCK_ENTITY_TYPES.register("package_shelf", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PackageShelfBlockEntity(PostalMail.PACKAGE_SHELF_BE.get(), pos, state), PACKAGE_SHELF.get()).build(null));

    private PostalMail() {}

    /** The crate shown inside a cart (the Freight Cart carries a darker one). */
    public static Block cartDisplayBlock(boolean freight) {
        return Postal.PACKAGE_CRATE.get();
    }

    static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
    }

    static void registerCapabilities(RegisterCapabilitiesEvent event) {
        MailboxBlockEntity.registerCapabilities(event, MAILBOX_BE.get());
        PackageShelfBlockEntity.registerCapabilities(event, PACKAGE_SHELF_BE.get());
    }

    static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(MAILBOX_ITEM, MAIL_SLOT_ITEM, PACKAGE_SHELF_ITEM, PARCEL_CART, FREIGHT_CART, CART_STOP_RAIL_ITEM, CART_DOCK_ITEM);
    }
}

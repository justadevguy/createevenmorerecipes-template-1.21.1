package com.more_recipes.even_more_recipes.advanced_logistics;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.advanced_logistics.portable.PortableStockTicker;
import com.more_recipes.even_more_recipes.advanced_logistics.portable.PortableStockTickerItem;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.common.NeoForge;
import com.more_recipes.even_more_recipes.advanced_logistics.requester.AdvancedRequesterBlock;
import com.more_recipes.even_more_recipes.advanced_logistics.requester.AdvancedRequesterBlockEntity;
import com.more_recipes.even_more_recipes.advanced_logistics.requester.AdvancedRequesterItem;
import com.simibubi.create.content.logistics.redstoneRequester.AutoRequestData;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.more_recipes.even_more_recipes.advanced_logistics.arm.AdvancedArm;
import com.more_recipes.even_more_recipes.advanced_logistics.arm.AdvancedArmBlock;
import com.more_recipes.even_more_recipes.advanced_logistics.arm.AdvancedArmBlockEntity;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import com.more_recipes.even_more_recipes.advanced_logistics.links.AdvancedDisplayLinkBlock;
import com.more_recipes.even_more_recipes.advanced_logistics.links.AdvancedDisplayLinkBlockEntity;
import com.more_recipes.even_more_recipes.advanced_logistics.links.AdvancedDisplayLinkBlockItem;
import com.more_recipes.even_more_recipes.advanced_logistics.links.AdvancedRedstoneLinkBlock;
import com.more_recipes.even_more_recipes.advanced_logistics.links.AdvancedRedstoneLinkBlockEntity;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Advanced logistics blocks, all crafted with the Logistics Mechanism: subclasses of Create's blocks with their own
 * block entity types, widened where Create checks for its own block (see the mixins named in each class).
 */
public final class AdvancedLogistics {

    // Advanced Display Link: Create's Display Link with 4x the reach to its target (see links/AdvancedDisplayLink).
    public static final DeferredBlock<AdvancedDisplayLinkBlock> ADVANCED_DISPLAY_LINK = BLOCKS.registerBlock(
        "advanced_display_link",
        AdvancedDisplayLinkBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.COLOR_PURPLE));

    public static final DeferredItem<AdvancedDisplayLinkBlockItem> ADVANCED_DISPLAY_LINK_ITEM = ITEMS.registerItem(
        "advanced_display_link",
        props -> new AdvancedDisplayLinkBlockItem(ADVANCED_DISPLAY_LINK.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AdvancedDisplayLinkBlockEntity>> ADVANCED_DISPLAY_LINK_BE =
        BLOCK_ENTITY_TYPES.register("advanced_display_link",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new AdvancedDisplayLinkBlockEntity(AdvancedLogistics.ADVANCED_DISPLAY_LINK_BE.get(), pos, state),
                ADVANCED_DISPLAY_LINK.get()).build(null));

    // Advanced Redstone Link: no range limit within a dimension (see links/AdvancedRedstoneLink).
    public static final DeferredBlock<AdvancedRedstoneLinkBlock> ADVANCED_REDSTONE_LINK = BLOCKS.registerBlock(
        "advanced_redstone_link",
        AdvancedRedstoneLinkBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_WOOD).mapColor(MapColor.COLOR_PURPLE).forceSolidOn());

    public static final DeferredItem<TooltipBlockItem> ADVANCED_REDSTONE_LINK_ITEM = ITEMS.registerItem(
        "advanced_redstone_link",
        props -> new TooltipBlockItem(ADVANCED_REDSTONE_LINK.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AdvancedRedstoneLinkBlockEntity>> ADVANCED_REDSTONE_LINK_BE =
        BLOCK_ENTITY_TYPES.register("advanced_redstone_link",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new AdvancedRedstoneLinkBlockEntity(AdvancedLogistics.ADVANCED_REDSTONE_LINK_BE.get(), pos, state),
                ADVANCED_REDSTONE_LINK.get()).build(null));

    // Advanced Mechanical Arm: 3x the reach and 2x the speed of Create's arm (see arm/AdvancedArm).
    public static final DeferredBlock<AdvancedArmBlock> ADVANCED_MECHANICAL_ARM = BLOCKS.registerBlock(
        "advanced_mechanical_arm",
        AdvancedArmBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK).mapColor(MapColor.COLOR_PURPLE));

    // ArmItem sends the selected interaction points to the arm once it is placed.
    public static final DeferredItem<ArmItem> ADVANCED_MECHANICAL_ARM_ITEM = ITEMS.registerItem(
        "advanced_mechanical_arm",
        props -> new ArmItem(ADVANCED_MECHANICAL_ARM.get(), props) {
            @Override
            public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
                super.appendHoverText(stack, context, tooltip, flag);
                TooltipBlockItem.addTooltip(this, tooltip);
            }
        });

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AdvancedArmBlockEntity>> ADVANCED_MECHANICAL_ARM_BE =
        BLOCK_ENTITY_TYPES.register("advanced_mechanical_arm",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new AdvancedArmBlockEntity(AdvancedLogistics.ADVANCED_MECHANICAL_ARM_BE.get(), pos, state),
                ADVANCED_MECHANICAL_ARM.get()).build(null));

    // Advanced Redstone Requester: 8 orders, picked by signal strength (see requester/AdvancedRequester).
    public static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);

    /** Orders encoded onto an Advanced Redstone Requester item, copied into its slots when placed. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<AutoRequestData>>> REQUEST_ORDERS =
        COMPONENTS.registerComponentType("advanced_request_orders", b -> b
            .persistent(AutoRequestData.CODEC.listOf())
            .networkSynchronized(AutoRequestData.STREAM_CODEC.apply(ByteBufCodecs.list())));

    public static final DeferredBlock<AdvancedRequesterBlock> ADVANCED_REDSTONE_REQUESTER = BLOCKS.registerBlock(
        "advanced_redstone_requester",
        AdvancedRequesterBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.COLOR_PURPLE)
            .sound(SoundType.NETHERITE_BLOCK).noOcclusion());

    public static final DeferredItem<AdvancedRequesterItem> ADVANCED_REDSTONE_REQUESTER_ITEM = ITEMS.registerItem(
        "advanced_redstone_requester",
        props -> new AdvancedRequesterItem(ADVANCED_REDSTONE_REQUESTER.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AdvancedRequesterBlockEntity>> ADVANCED_REDSTONE_REQUESTER_BE =
        BLOCK_ENTITY_TYPES.register("advanced_redstone_requester",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new AdvancedRequesterBlockEntity(AdvancedLogistics.ADVANCED_REDSTONE_REQUESTER_BE.get(), pos, state),
                ADVANCED_REDSTONE_REQUESTER.get()).build(null));

    // Portable Stock Ticker: opens a network's request screen anywhere (see portable/PortableStockTicker).
    /** The tuned network, last address and copied categories (see PortableStockTicker#data). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CustomData>> PORTABLE_TICKER_DATA =
        COMPONENTS.registerComponentType("portable_stock_ticker", b -> b
            .persistent(CustomData.CODEC)
            .networkSynchronized(CustomData.STREAM_CODEC));

    public static final DeferredItem<PortableStockTickerItem> PORTABLE_STOCK_TICKER = ITEMS.registerItem(
        "portable_stock_ticker", PortableStockTickerItem::new, new Item.Properties().stacksTo(1));

    private AdvancedLogistics() {}

    /** Called from the mod constructor; loading this class adds the entries above to the shared registers in time. */
    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(PortableStockTicker::onLogout);
    }

    /** Called inside commonSetup's enqueueWork, before the kinetic tooltips are built. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(ADVANCED_MECHANICAL_ARM.get(),
            () -> BlockStressValues.getImpact(AllBlocks.MECHANICAL_ARM.get()) * AdvancedArm.STRESS_MULTIPLIER);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(ADVANCED_DISPLAY_LINK_ITEM, ADVANCED_REDSTONE_LINK_ITEM, ADVANCED_MECHANICAL_ARM_ITEM,
            ADVANCED_REDSTONE_REQUESTER_ITEM, PORTABLE_STOCK_TICKER);
    }
}

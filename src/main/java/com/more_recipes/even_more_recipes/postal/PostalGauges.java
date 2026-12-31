package com.more_recipes.even_more_recipes.postal;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.more_recipes.even_more_recipes.logext.LogExt;
import com.more_recipes.even_more_recipes.logext.LogExtKind;
import com.more_recipes.even_more_recipes.postal.frog.FrogStatueBlock;
import com.more_recipes.even_more_recipes.postal.gauge.GaugeCopierItem;
import com.more_recipes.even_more_recipes.postal.gauge.GaugeStatusBlock;
import com.more_recipes.even_more_recipes.postal.gauge.GaugeStatusBlockEntity;
import com.more_recipes.even_more_recipes.postal.gauge.PostalTools;
import com.more_recipes.even_more_recipes.postal.gauge.RecipeCardItem;
import com.more_recipes.even_more_recipes.postal.link.LinkLanternBlock;
import com.more_recipes.even_more_recipes.postal.link.LinkLanternBlockEntity;
import com.more_recipes.even_more_recipes.postal.link.StockLinkCompassItem;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Vanilla+ Logistics, chat 5, Gauges, links, decor: Recipe Card, Gauge Status Frame, Gauge Copier, Link Tag (a Name Tag on a
 * Stock Link, the label lives in {@code PackagerLinkBlockEntityMixin}), Link Lantern, Stock Link Compass and the eight Postal
 * Decor blocks. The two plates register through {@link LogExt#add(String, LogExtKind, LogExt.BlockFactory,
 * java.util.function.UnaryOperator, LogExt.BlockEntityFactory)}, so they are Logistics Extensions (Display Source, goggles,
 * host lookup). Notes: {@code guide/systems/postal.md}. Called from {@link Postal}.
 */
public final class PostalGauges {

    /** A Recipe Card's grid (slots 0-8) and result (slot 9). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> RECIPE_CARD =
        Postal.COMPONENTS.registerComponentType("postal_recipe_card", b -> b
            .persistent(ItemContainerContents.CODEC).networkSynchronized(ItemContainerContents.STREAM_CODEC));

    /** The network a Stock Link Compass is tuned to. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> COMPASS_NETWORK =
        Postal.COMPONENTS.registerComponentType("postal_compass_network", b -> b
            .persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));

    public static final DeferredItem<RecipeCardItem> RECIPE_CARD_ITEM = ITEMS.registerItem("recipe_card", RecipeCardItem::new);
    public static final DeferredItem<GaugeCopierItem> GAUGE_COPIER = ITEMS.registerItem("gauge_copier", GaugeCopierItem::new);
    public static final DeferredItem<StockLinkCompassItem> STOCK_LINK_COMPASS = ITEMS.registerItem("stock_link_compass",
        StockLinkCompassItem::new);

    public static final LogExt.Entry GAUGE_STATUS_FRAME = LogExt.add("gauge_status_frame", LogExtKind.GAUGE,
        GaugeStatusBlock::new, GaugeStatusBlock::light, GaugeStatusBlockEntity::new);
    public static final LogExt.Entry LINK_LANTERN = LogExt.add("link_lantern", LogExtKind.LINK,
        LinkLanternBlock::new, LinkLanternBlock::light, LinkLanternBlockEntity::new);

    // Postal Decor (FrogStatueBlock: horizontal facing + a shape drawn facing north).
    public static final List<DeferredBlock<FrogStatueBlock>> DECOR = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> DECOR_ITEMS = new ArrayList<>();

    public static final DeferredBlock<FrogStatueBlock> POSTAL_COUNTER = decor("postal_counter", Blocks.OAK_PLANKS, Shapes.block());
    public static final DeferredBlock<FrogStatueBlock> PIGEONHOLES = decor("pigeonholes", Blocks.OAK_PLANKS, Shapes.block());
    public static final DeferredBlock<FrogStatueBlock> POSTAL_SIGN = decor("postal_sign", Blocks.OAK_FENCE,
        Shapes.or(Block.box(7, 0, 7, 9, 16, 9), Block.box(1, 7, 6.5, 15, 15, 9.5)));
    public static final DeferredBlock<FrogStatueBlock> SORTING_TABLE = decor("sorting_table", Blocks.CRAFTING_TABLE,
        Shapes.or(Block.box(0, 13, 0, 16, 16, 16), Block.box(1, 0, 1, 15, 13, 15)));
    public static final DeferredBlock<FrogStatueBlock> PARCEL_SCALE = decor("parcel_scale", Blocks.CHAIN,
        Shapes.or(Block.box(3, 0, 3, 13, 2, 13), Block.box(7, 2, 7, 9, 8, 9), Block.box(2, 8, 2, 14, 9, 14)));
    public static final DeferredBlock<FrogStatueBlock> POSTAL_LAMP_POST = decor("postal_lamp_post", Blocks.LANTERN,
        Shapes.or(Block.box(6, 0, 6, 10, 10, 10), Block.box(4, 10, 4, 12, 16, 12)));
    public static final DeferredBlock<FrogStatueBlock> MAIL_SACK = decor("mail_sack", Blocks.BROWN_WOOL, Block.box(3, 0, 3, 13, 11, 13));
    public static final DeferredBlock<FrogStatueBlock> NOTICE_BOARD = decor("notice_board", Blocks.OAK_PLANKS, Block.box(0, 1, 14, 16, 15, 16));

    private PostalGauges() {}

    private static DeferredBlock<FrogStatueBlock> decor(String id, Block copy, VoxelShape shape) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.ofFullCopy(copy);
        if (shape != Shapes.block())
            props = props.noOcclusion();
        DeferredBlock<FrogStatueBlock> block = BLOCKS.registerBlock(id, p -> new FrogStatueBlock(p, shape), props);
        DECOR.add(block);
        DECOR_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        return block;
    }

    /** Called from {@link Postal#register} before the component register: loading this class adds the entries above. */
    static void register() {
        PostalTools.register();
    }

    static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> items = new ArrayList<>(List.of(RECIPE_CARD_ITEM, GAUGE_COPIER, STOCK_LINK_COMPASS));
        items.addAll(DECOR_ITEMS);
        return items;
    }
}

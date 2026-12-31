package com.more_recipes.even_more_recipes.travel.rail;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;
import java.util.function.Function;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Fast Travel chat 4: the minecart line rails. */
public final class Rails {

    public static final DeferredBlock<SpeedRailBlock> STEEL_SPEED_RAIL =
        rail("steel_speed_rail", p -> new SpeedRailBlock(p, 0.8f, 0.04));
    public static final DeferredBlock<SpeedRailBlock> TITANIUM_EXPRESS_RAIL =
        rail("titanium_express_rail", p -> new SpeedRailBlock(p, 1.2f, 0.1));
    public static final DeferredBlock<TimedStationRailBlock> TIMED_STATION_RAIL =
        rail("timed_station_rail", TimedStationRailBlock::new);
    public static final DeferredBlock<BrakeRailBlock> BRAKE_RAIL = rail("brake_rail", BrakeRailBlock::new);
    public static final DeferredBlock<CartDispenserRailBlock> CART_DISPENSER_RAIL =
        rail("cart_dispenser_rail", CartDispenserRailBlock::new);
    public static final DeferredBlock<CartCatcherRailBlock> CART_CATCHER_RAIL =
        rail("cart_catcher_rail", CartCatcherRailBlock::new);

    private static final List<DeferredItem<BlockItem>> RAIL_ITEMS = List.of(
        ITEMS.registerSimpleBlockItem(STEEL_SPEED_RAIL), ITEMS.registerSimpleBlockItem(TITANIUM_EXPRESS_RAIL),
        ITEMS.registerSimpleBlockItem(TIMED_STATION_RAIL), ITEMS.registerSimpleBlockItem(BRAKE_RAIL),
        ITEMS.registerSimpleBlockItem(CART_DISPENSER_RAIL), ITEMS.registerSimpleBlockItem(CART_CATCHER_RAIL));

    private Rails() {}

    private static <B extends Block> DeferredBlock<B> rail(String name, Function<BlockBehaviour.Properties, B> factory) {
        return BLOCKS.registerBlock(name, factory, BlockBehaviour.Properties.ofFullCopy(Blocks.POWERED_RAIL));
    }

    /** Loading the class adds the blocks and items to our registers. */
    public static void init() {}

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.copyOf(RAIL_ITEMS);
    }
}

package com.more_recipes.even_more_recipes.logistics2.tube;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Logistics II chat 4: Pneumatic Package Tubes (Package Tube in Bronze / Steel / Titanium, Cargo Tube, Package Tube
 * Junction, Tube Port, Tube Booster). They are lane 1 of the Millworks Pneumatic Tube engine
 * ({@code millworks/pneumatic}: network, flights, saving, client drawing; powered by its Air Compressor or an Encased
 * Fan). Notes: {@code guide/systems/logistics2.md}, section "Chat 4".
 */
public final class PackageTubes {

    /** Most packages in flight in one package tube network. */
    public static final int MAX_IN_FLIGHT = 16;
    /** Most parts a package runs after its port or the last Tube Booster. */
    public static final int RANGE = 24;

    private static BlockBehaviour.Properties props(MapColor colour, SoundType sound) {
        return BlockBehaviour.Properties.of().mapColor(colour).sound(sound).strength(2.0f, 6.0f).noOcclusion()
            .requiresCorrectToolForDrops();
    }

    private static MapColor colour(TubeTier tier) {
        return switch (tier) {
            case BRONZE -> MapColor.COLOR_ORANGE;
            case STEEL -> MapColor.COLOR_GRAY;
            case TITANIUM -> MapColor.TERRACOTTA_WHITE;
            case CARGO -> MapColor.COLOR_CYAN;
        };
    }

    public static final Map<TubeTier, DeferredBlock<PackageTubeBlock>> TUBES = new EnumMap<>(TubeTier.class);
    public static final Map<TubeTier, DeferredItem<BlockItem>> TUBE_ITEMS = new EnumMap<>(TubeTier.class);

    static {
        for (TubeTier tier : TubeTier.values()) {
            DeferredBlock<PackageTubeBlock> block = BLOCKS.registerBlock(tier.id,
                p -> new PackageTubeBlock(p, tier), props(colour(tier), SoundType.COPPER));
            TUBES.put(tier, block);
            TUBE_ITEMS.put(tier, ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredBlock<TubeJunctionBlock> JUNCTION =
        BLOCKS.registerBlock("package_tube_junction", TubeJunctionBlock::new, props(MapColor.COLOR_ORANGE, SoundType.COPPER));
    public static final DeferredBlock<TubePortBlock> PORT =
        BLOCKS.registerBlock("tube_port", TubePortBlock::new, props(MapColor.COLOR_BROWN, SoundType.COPPER));
    public static final DeferredBlock<TubeBoosterBlock> BOOSTER =
        BLOCKS.registerBlock("tube_booster", TubeBoosterBlock::new, props(MapColor.COLOR_ORANGE, SoundType.COPPER));

    public static final DeferredItem<BlockItem> JUNCTION_ITEM = ITEMS.registerSimpleBlockItem(JUNCTION);
    public static final DeferredItem<BlockItem> PORT_ITEM = ITEMS.registerSimpleBlockItem(PORT);
    public static final DeferredItem<BlockItem> BOOSTER_ITEM = ITEMS.registerSimpleBlockItem(BOOSTER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PackageTubeBlockEntity>> TUBE_BE =
        BLOCK_ENTITY_TYPES.register("package_tube", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PackageTubeBlockEntity(PackageTubes.TUBE_BE.get(), pos, state),
            TUBES.values().stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TubeJunctionBlockEntity>> JUNCTION_BE =
        BLOCK_ENTITY_TYPES.register("package_tube_junction", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TubeJunctionBlockEntity(PackageTubes.JUNCTION_BE.get(), pos, state), JUNCTION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TubePortBlockEntity>> PORT_BE =
        BLOCK_ENTITY_TYPES.register("tube_port", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TubePortBlockEntity(PackageTubes.PORT_BE.get(), pos, state), PORT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TubeBoosterBlockEntity>> BOOSTER_BE =
        BLOCK_ENTITY_TYPES.register("tube_booster", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TubeBoosterBlockEntity(PackageTubes.BOOSTER_BE.get(), pos, state), BOOSTER.get()).build(null));

    public static final DeferredHolder<DisplaySource, TubePortDisplaySource> PORT_SOURCE =
        Logistics2.DISPLAY_SOURCES.register("tube_port", TubePortDisplaySource::new);

    private PackageTubes() {}

    /** Loading the class adds the blocks, items, block entity types and display source to our registers. */
    public static void init() {}

    /** Called inside commonSetup's enqueueWork. */
    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(PORT.get(), PORT_SOURCE.get());
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> items = new ArrayList<>();
        for (TubeTier tier : TubeTier.values())
            items.add(TUBE_ITEMS.get(tier));
        items.add(JUNCTION_ITEM);
        items.add(PORT_ITEM);
        items.add(BOOSTER_ITEM);
        return items;
    }

    /** An address for a tooltip: the text, or "(no address)" for a blank one. */
    static MutableComponent shown(String address) {
        return address.isBlank() ? Component.translatable("createevenmorerecipes.logistics2.tube.no_address")
            : Component.literal(address);
    }
}

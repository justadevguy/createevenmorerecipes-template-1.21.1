package com.more_recipes.even_more_recipes.millworks.track;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockItem;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackMaterialFactory;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * M6a Tracks: Cast Iron, Bronze and Steel train tracks. Each is a Create {@link TrackMaterial} (put in
 * {@code TrackMaterial.ALL} when this class loads, during mod construction, which is before the block entity type
 * registry event: Create's track block entity type reads {@code TrackMaterial.allBlocks()} lazily then) with its own
 * {@link TrackBlock} and {@link TrackBlockItem}. Trains read no track speed, so these are decorative upgrades with
 * their own look and recipe. See {@code guide/systems/millworks.md}.
 */
public final class MillTracks {

    public static final String CAST_IRON_ID = "cast_iron_track";
    public static final String BRONZE_ID = "bronze_track";
    public static final String STEEL_ID = "steel_track";

    // The three registered blocks reference the materials lazily (at registry time), and the materials reference the
    // blocks lazily (when a train asks for its track block), so the fields can sit in any order.
    public static final DeferredBlock<TrackBlock> CAST_IRON_TRACK = block(CAST_IRON_ID, () -> MillTracks.CAST_IRON);
    public static final DeferredBlock<TrackBlock> BRONZE_TRACK = block(BRONZE_ID, () -> MillTracks.BRONZE);
    public static final DeferredBlock<TrackBlock> STEEL_TRACK = block(STEEL_ID, () -> MillTracks.STEEL);

    public static final DeferredItem<TrackBlockItem> CAST_IRON_TRACK_ITEM = item(CAST_IRON_TRACK);
    public static final DeferredItem<TrackBlockItem> BRONZE_TRACK_ITEM = item(BRONZE_TRACK);
    public static final DeferredItem<TrackBlockItem> STEEL_TRACK_ITEM = item(STEEL_TRACK);

    public static final TrackMaterial CAST_IRON = material("cast_iron", "Cast Iron", CAST_IRON_TRACK,
        "block/cast_iron_sheet_block");
    public static final TrackMaterial BRONZE = material("bronze", "Bronze", BRONZE_TRACK, "block/treated_planks");
    public static final TrackMaterial STEEL = material("steel", "Steel", STEEL_TRACK, "block/steel_sheet_block");

    private MillTracks() {}

    /** Called from {@code Millworks.init()}: loading this class registers everything. */
    public static void init() {}

    public static List<DeferredBlock<TrackBlock>> blocks() {
        return List.of(CAST_IRON_TRACK, BRONZE_TRACK, STEEL_TRACK);
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(CAST_IRON_TRACK_ITEM.get()));
        items.add(new ItemStack(BRONZE_TRACK_ITEM.get()));
        items.add(new ItemStack(STEEL_TRACK_ITEM.get()));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }

    private static DeferredBlock<TrackBlock> block(String name, java.util.function.Supplier<TrackMaterial> material) {
        // Same properties as Create's track (stone-like, metal sound, no occlusion).
        return CreateEvenMoreRecipes.BLOCKS.register(name, () -> material.get().createBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.8F).sound(SoundType.METAL)
                .noOcclusion().forceSolidOn()));
    }

    private static DeferredItem<TrackBlockItem> item(DeferredBlock<TrackBlock> block) {
        return CreateEvenMoreRecipes.ITEMS.register(block.getId().getPath(),
            () -> new TrackBlockItem(block.get(), new Item.Properties()));
    }

    private static TrackMaterial material(String path, String lang, DeferredBlock<TrackBlock> block, String particle) {
        NonNullSupplier<TrackBlock> supplier = block::get;
        return TrackMaterialFactory.make(id(path))
            .lang(lang)
            .block(NonNullSupplier.lazy(() -> supplier))
            .particle(id(particle))
            .standardModels()
            .build();
    }
}

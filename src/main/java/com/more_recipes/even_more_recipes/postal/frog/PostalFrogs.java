package com.more_recipes.even_more_recipes.postal.frog;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.advanced_logistics.TooltipBlockItem;
import com.more_recipes.even_more_recipes.postal.Postal;
import com.simibubi.create.content.logistics.packagePort.PackagePortItem;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Vanilla+ Logistics, chat 3, Frogport family: Long-Tongue Frogports (Bronze 32 / Steel 48 / Titanium 64 reach), Relay Frogport,
 * Frog Pond, Frog Statues and Perches, Frogport Whistle and the 16 Painted Frogports. Notes: {@code guide/systems/postal.md}
 * section "Chat 3". Called from {@link Postal}.
 */
public final class PostalFrogs {

    public static final int BRONZE_REACH = 32;
    public static final int STEEL_REACH = 48;
    public static final int TITANIUM_REACH = 64;

    /** Every frogport skin (block id = model folder of its recoloured partials); read by the client before models load. */
    public static final List<String> SKINS = new ArrayList<>();

    /** The first Relay Frogport a whistle was sneak-used on, waiting for the second. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> WHISTLE_LINK =
        Postal.COMPONENTS.registerComponentType("postal_whistle_link", b -> b
            .persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC));

    // Long-Tongue Frogports
    public static final DeferredBlock<PostalFrogportBlock> BRONZE_FROGPORT = frogport("bronze_long_tongue_frogport", MapColor.TERRACOTTA_ORANGE, BRONZE_REACH);
    public static final DeferredItem<PackagePortItem> BRONZE_FROGPORT_ITEM = frogportItem(BRONZE_FROGPORT);
    public static final DeferredBlock<PostalFrogportBlock> STEEL_FROGPORT = frogport("steel_long_tongue_frogport", MapColor.METAL, STEEL_REACH);
    public static final DeferredItem<PackagePortItem> STEEL_FROGPORT_ITEM = frogportItem(STEEL_FROGPORT);
    public static final DeferredBlock<PostalFrogportBlock> TITANIUM_FROGPORT = frogport("titanium_long_tongue_frogport", MapColor.TERRACOTTA_WHITE, TITANIUM_REACH);
    public static final DeferredItem<PackagePortItem> TITANIUM_FROGPORT_ITEM = frogportItem(TITANIUM_FROGPORT);

    public static final DeferredBlock<PostalFrogportBlock> STAINLESS_FROGPORT = frogport("stainless_long_tongue_frogport", MapColor.METAL, 56);
    public static final DeferredItem<PackagePortItem> STAINLESS_FROGPORT_ITEM = frogportItem(STAINLESS_FROGPORT);

    // Painted Frogports: Create's frogport, its reach and speed, one per dye
    public static final Map<DyeColor, DeferredBlock<PostalFrogportBlock>> PAINTED = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, DeferredItem<PackagePortItem>> PAINTED_ITEMS = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor dye : DyeColor.values()) {
            DeferredBlock<PostalFrogportBlock> block = frogport(dye.getSerializedName() + "_frogport", dye.getMapColor(), 0);
            PAINTED.put(dye, block);
            PAINTED_ITEMS.put(dye, frogportItem(block));
        }
    }

    // Relay Frogport
    public static final DeferredBlock<RelayFrogportBlock> RELAY_FROGPORT = BLOCKS.registerBlock("relay_frogport", RelayFrogportBlock::new,
        frogportProps(MapColor.COLOR_PURPLE));
    public static final DeferredItem<PackagePortItem> RELAY_FROGPORT_ITEM = ITEMS.registerItem("relay_frogport",
        props -> new PackagePortItem(RELAY_FROGPORT.get(), props));

    static {
        SKINS.add("relay_frogport");
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PostalFrogportBlockEntity>> FROGPORT_BE =
        BLOCK_ENTITY_TYPES.register("postal_frogport", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PostalFrogportBlockEntity(PostalFrogs.FROGPORT_BE.get(), pos, state), plainFrogports()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RelayFrogportBlockEntity>> RELAY_FROGPORT_BE =
        BLOCK_ENTITY_TYPES.register("relay_frogport", () -> BlockEntityType.Builder.of(
            (pos, state) -> new RelayFrogportBlockEntity(PostalFrogs.RELAY_FROGPORT_BE.get(), pos, state), RELAY_FROGPORT.get()).build(null));

    // Frog Pond
    public static final DeferredBlock<FrogPondBlock> FROG_POND = BLOCKS.registerBlock("frog_pond", FrogPondBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.MUD_BRICKS).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredItem<TooltipBlockItem> FROG_POND_ITEM = ITEMS.registerItem("frog_pond",
        props -> new TooltipBlockItem(FROG_POND.get(), props));

    // Frog Statues and Perches
    public static final DeferredBlock<FrogStatueBlock> STONE_FROG_STATUE = statue("stone_frog_statue", Blocks.SMOOTH_STONE, FrogStatueBlock.STATUE);
    public static final DeferredBlock<FrogStatueBlock> MOSSY_FROG_STATUE = statue("mossy_frog_statue", Blocks.MOSSY_COBBLESTONE, FrogStatueBlock.STATUE);
    public static final DeferredBlock<FrogStatueBlock> COPPER_FROG_STATUE = statue("copper_frog_statue", Blocks.COPPER_BLOCK, FrogStatueBlock.STATUE);
    public static final DeferredBlock<FrogStatueBlock> GOLDEN_FROG_STATUE = statue("golden_frog_statue", Blocks.GOLD_BLOCK, FrogStatueBlock.STATUE);
    public static final DeferredBlock<FrogStatueBlock> WOODEN_FROG_PERCH = statue("wooden_frog_perch", Blocks.OAK_FENCE, FrogStatueBlock.PERCH);
    public static final DeferredBlock<FrogStatueBlock> BRASS_FROG_PERCH = statue("brass_frog_perch", Blocks.COPPER_BLOCK, FrogStatueBlock.PERCH);
    public static final List<DeferredItem<TooltipBlockItem>> DECOR_ITEMS = List.of(
        decorItem(STONE_FROG_STATUE), decorItem(MOSSY_FROG_STATUE), decorItem(COPPER_FROG_STATUE), decorItem(GOLDEN_FROG_STATUE),
        decorItem(WOODEN_FROG_PERCH), decorItem(BRASS_FROG_PERCH));

    // Frogport Whistle
    public static final DeferredItem<FrogportWhistleItem> FROGPORT_WHISTLE = ITEMS.registerItem("frogport_whistle", FrogportWhistleItem::new);

    private PostalFrogs() {}

    private static BlockBehaviour.Properties frogportProps(MapColor colour) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK).noOcclusion().mapColor(colour).sound(SoundType.NETHERITE_BLOCK);
    }

    private static DeferredBlock<PostalFrogportBlock> frogport(String id, MapColor colour, int reach) {
        SKINS.add(id);
        return BLOCKS.registerBlock(id, props -> new PostalFrogportBlock(props, id, reach), frogportProps(colour));
    }

    /** PackagePortItem asks the client for the target picked on a chain conveyor once the block is placed. */
    private static DeferredItem<PackagePortItem> frogportItem(DeferredBlock<PostalFrogportBlock> block) {
        return ITEMS.registerItem(block.getId().getPath(), props -> new PackagePortItem(block.get(), props));
    }

    private static DeferredBlock<FrogStatueBlock> statue(String id, Block copy, VoxelShape shape) {
        return BLOCKS.registerBlock(id, props -> new FrogStatueBlock(props, shape), BlockBehaviour.Properties.ofFullCopy(copy).noOcclusion());
    }

    private static DeferredItem<TooltipBlockItem> decorItem(DeferredBlock<FrogStatueBlock> block) {
        return ITEMS.registerItem(block.getId().getPath(), props -> new TooltipBlockItem(block.get(), props));
    }

    /** The Long-Tongue and Painted Frogports (the Relay has its own block entity type). */
    public static List<PostalFrogportBlock> plainFrogportList() {
        List<PostalFrogportBlock> blocks = new ArrayList<>(List.of(BRONZE_FROGPORT.get(), STEEL_FROGPORT.get(), TITANIUM_FROGPORT.get(), STAINLESS_FROGPORT.get()));
        for (DeferredBlock<PostalFrogportBlock> block : PAINTED.values())
            blocks.add(block.get());
        return blocks;
    }

    private static Block[] plainFrogports() {
        return plainFrogportList().toArray(Block[]::new);
    }

    /** Loading this class adds the entries above to the shared registers; called from {@link Postal#register}. */
    public static void register() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        PostalFrogportBlockEntity.registerPostalCapabilities(event, FROGPORT_BE.get());
        PostalFrogportBlockEntity.registerPostalCapabilities(event, RELAY_FROGPORT_BE.get());
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> items = new ArrayList<>(List.of(BRONZE_FROGPORT_ITEM, STEEL_FROGPORT_ITEM, TITANIUM_FROGPORT_ITEM,
            STAINLESS_FROGPORT_ITEM, RELAY_FROGPORT_ITEM, FROG_POND_ITEM, FROGPORT_WHISTLE));
        items.addAll(DECOR_ITEMS);
        items.addAll(PAINTED_ITEMS.values());
        return items;
    }
}

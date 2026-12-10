package com.more_recipes.even_more_recipes.titanium.decor;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.decor.SteelCatwalkBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Titanium Casing (with encased shaft/cogwheels) and Titanium Industrial Decor (plating, grating, catwalk, bars,
 * door, lamp).
 */
public final class TitaniumDecor {

    public static final BlockSetType TITANIUM_SET = BlockSetType.register(new BlockSetType(
        CreateEvenMoreRecipes.MODID + ":titanium_decor", false, false, false,
        BlockSetType.PressurePlateSensitivity.EVERYTHING, SoundType.NETHERITE_BLOCK,
        SoundEvents.IRON_DOOR_CLOSE, SoundEvents.IRON_DOOR_OPEN,
        SoundEvents.IRON_TRAPDOOR_CLOSE, SoundEvents.IRON_TRAPDOOR_OPEN,
        SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF, SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON,
        SoundEvents.STONE_BUTTON_CLICK_OFF, SoundEvents.STONE_BUTTON_CLICK_ON));

    private static final List<DeferredItem<? extends Item>> TAB = new ArrayList<>();

    private static BlockBehaviour.Properties titanium() {
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_LIGHT_GRAY)
            .strength(6.0f, 8.0f)
            .sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops();
    }

    private static <B extends Block> DeferredBlock<B> block(String id,
            java.util.function.Function<BlockBehaviour.Properties, B> factory, BlockBehaviour.Properties props) {
        DeferredBlock<B> b = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, props);
        TAB.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(b));
        return b;
    }

    // Casing + encased shafts/cogwheels
    public static final DeferredBlock<CasingBlock> TITANIUM_CASING =
        block("titanium_casing", CasingBlock::new, titanium());
    public static final DeferredBlock<TitaniumEncasedShaftBlock> TITANIUM_ENCASED_SHAFT =
        block("titanium_encased_shaft", TitaniumEncasedShaftBlock::new, titanium().noOcclusion());
    public static final DeferredBlock<TitaniumEncasedCogwheelBlock> TITANIUM_ENCASED_COGWHEEL =
        block("titanium_encased_cogwheel", p -> new TitaniumEncasedCogwheelBlock(p, false), titanium().noOcclusion());
    public static final DeferredBlock<TitaniumEncasedCogwheelBlock> TITANIUM_ENCASED_LARGE_COGWHEEL =
        block("titanium_encased_large_cogwheel", p -> new TitaniumEncasedCogwheelBlock(p, true), titanium().noOcclusion());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> TITANIUM_ENCASED_SHAFT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("titanium_encased_shaft",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new KineticBlockEntity(TitaniumDecor.TITANIUM_ENCASED_SHAFT_BE.get(), pos, state),
                TITANIUM_ENCASED_SHAFT.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> TITANIUM_ENCASED_COGWHEEL_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("titanium_encased_cogwheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SimpleKineticBlockEntity(TitaniumDecor.TITANIUM_ENCASED_COGWHEEL_BE.get(), pos, state),
                TITANIUM_ENCASED_COGWHEEL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> TITANIUM_ENCASED_LARGE_COGWHEEL_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("titanium_encased_large_cogwheel",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new SimpleKineticBlockEntity(TitaniumDecor.TITANIUM_ENCASED_LARGE_COGWHEEL_BE.get(), pos, state),
                TITANIUM_ENCASED_LARGE_COGWHEEL.get()).build(null));

    // Industrial decor
    public static final DeferredBlock<Block> TITANIUM_PLATING = block("titanium_plating", Block::new, titanium());
    public static final DeferredBlock<SlabBlock> TITANIUM_PLATING_SLAB = block("titanium_plating_slab", SlabBlock::new, titanium());
    public static final DeferredBlock<StairBlock> TITANIUM_PLATING_STAIRS = block("titanium_plating_stairs",
        p -> new StairBlock(TITANIUM_PLATING.get().defaultBlockState(), p), titanium());
    public static final DeferredBlock<WallBlock> TITANIUM_PLATING_WALL = block("titanium_plating_wall",
        WallBlock::new, titanium().forceSolidOn());

    public static final DeferredBlock<TransparentBlock> TITANIUM_GRATING = block("titanium_grating",
        TransparentBlock::new, titanium().noOcclusion()
            .isSuffocating((s, l, p) -> false)
            .isViewBlocking((s, l, p) -> false)
            .isRedstoneConductor((s, l, p) -> false));

    public static final DeferredBlock<SteelCatwalkBlock> TITANIUM_CATWALK = block("titanium_catwalk",
        SteelCatwalkBlock::new, titanium().noOcclusion());
    public static final DeferredBlock<StairBlock> TITANIUM_CATWALK_STAIRS = block("titanium_catwalk_stairs",
        p -> new StairBlock(TITANIUM_CATWALK.get().defaultBlockState(), p), titanium().noOcclusion());

    public static final DeferredBlock<IronBarsBlock> TITANIUM_BARS = block("titanium_bars",
        IronBarsBlock::new, titanium().noOcclusion());

    public static final DeferredBlock<DoorBlock> TITANIUM_DOOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "titanium_door", p -> new DoorBlock(TITANIUM_SET, p),
        titanium().noOcclusion().pushReaction(PushReaction.DESTROY));
    public static final DeferredItem<DoubleHighBlockItem> TITANIUM_DOOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerItem("titanium_door",
            p -> new DoubleHighBlockItem(TITANIUM_DOOR.get(), p), new Item.Properties());

    public static final DeferredBlock<Block> TITANIUM_LAMP = block("titanium_lamp",
        Block::new, titanium().noOcclusion().lightLevel(s -> 15));

    static {
        TAB.add(TITANIUM_DOOR_ITEM);
    }

    private TitaniumDecor() {}

    public static void init() {}

    public static void commonSetup() {
        EncasingRegistry.addVariant(AllBlocks.SHAFT.get(), TITANIUM_ENCASED_SHAFT.get());
        EncasingRegistry.addVariant(AllBlocks.COGWHEEL.get(), TITANIUM_ENCASED_COGWHEEL.get());
        EncasingRegistry.addVariant(AllBlocks.LARGE_COGWHEEL.get(), TITANIUM_ENCASED_LARGE_COGWHEEL.get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<? extends Item> item : TAB)
            items.add(item.toStack());
        return items;
    }
}

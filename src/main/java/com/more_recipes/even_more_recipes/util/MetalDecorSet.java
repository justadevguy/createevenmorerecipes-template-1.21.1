package com.more_recipes.even_more_recipes.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.decor.SteelCatwalkBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The block set every metal of the Fortified / Titanium / Carbon Steel kind shares: a casing with encased shaft and
 * (large) cogwheel, and industrial decor (plating with slab, stairs and wall, grating, catwalk with stairs, bars, door,
 * lamp). A metal's {@code ...Decor} class creates one set (its id, map colour, hardness and its own encased block
 * classes) and exposes the fields under its own constant names. Registration order is fixed here: casing, shaft, cogwheel,
 * large cogwheel, their block entities, plating..., door, lamp.
 */
public final class MetalDecorSet<S extends EncasedShaftBlock, C extends EncasedCogwheelBlock> {

    public final BlockSetType set;
    public final DeferredBlock<CasingBlock> casing;
    public final DeferredBlock<S> shaft;
    public final DeferredBlock<C> cogwheel;
    public final DeferredBlock<C> largeCogwheel;
    public final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> shaftBe;
    public final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> cogwheelBe;
    public final DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> largeCogwheelBe;
    public final DeferredBlock<Block> plating;
    public final DeferredBlock<SlabBlock> platingSlab;
    public final DeferredBlock<StairBlock> platingStairs;
    public final DeferredBlock<WallBlock> platingWall;
    public final DeferredBlock<TransparentBlock> grating;
    public final DeferredBlock<SteelCatwalkBlock> catwalk;
    public final DeferredBlock<StairBlock> catwalkStairs;
    public final DeferredBlock<IronBarsBlock> bars;
    public final DeferredBlock<DoorBlock> door;
    public final DeferredItem<DoubleHighBlockItem> doorItem;
    public final DeferredBlock<Block> lamp;

    private final List<DeferredItem<? extends Item>> tab = new ArrayList<>();

    /**
     * @param id      registry prefix, e.g. {@code fortified_steel} (blocks are {@code <id>_casing}, {@code <id>_plating_slab}, ...)
     * @param shaftFactory  the metal's own encased shaft block class
     * @param cogwheelFactory the metal's own encased cogwheel class, called with {@code large}
     */
    public MetalDecorSet(String id, MapColor color, float hardness, float resistance,
                         Function<BlockBehaviour.Properties, S> shaftFactory,
                         BiFunction<BlockBehaviour.Properties, Boolean, C> cogwheelFactory) {
        set = BlockSetType.register(new BlockSetType(
            CreateEvenMoreRecipes.MODID + ":" + id + "_decor", false, false, false,
            BlockSetType.PressurePlateSensitivity.EVERYTHING, SoundType.NETHERITE_BLOCK,
            SoundEvents.IRON_DOOR_CLOSE, SoundEvents.IRON_DOOR_OPEN,
            SoundEvents.IRON_TRAPDOOR_CLOSE, SoundEvents.IRON_TRAPDOOR_OPEN,
            SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF, SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON,
            SoundEvents.STONE_BUTTON_CLICK_OFF, SoundEvents.STONE_BUTTON_CLICK_ON));
        Supplier<BlockBehaviour.Properties> props = () -> BlockBehaviour.Properties.of()
            .mapColor(color)
            .strength(hardness, resistance)
            .sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops();

        casing = block(id + "_casing", CasingBlock::new, props.get());
        shaft = block(id + "_encased_shaft", shaftFactory, props.get().noOcclusion());
        cogwheel = block(id + "_encased_cogwheel", p -> cogwheelFactory.apply(p, false), props.get().noOcclusion());
        largeCogwheel = block(id + "_encased_large_cogwheel", p -> cogwheelFactory.apply(p, true), props.get().noOcclusion());

        shaftBe = beType(id + "_encased_shaft", shaft, KineticBlockEntity::new);
        cogwheelBe = beType(id + "_encased_cogwheel", cogwheel, SimpleKineticBlockEntity::new);
        largeCogwheelBe = beType(id + "_encased_large_cogwheel", largeCogwheel, SimpleKineticBlockEntity::new);

        plating = block(id + "_plating", Block::new, props.get());
        platingSlab = block(id + "_plating_slab", SlabBlock::new, props.get());
        platingStairs = block(id + "_plating_stairs", p -> new StairBlock(plating.get().defaultBlockState(), p), props.get());
        platingWall = block(id + "_plating_wall", WallBlock::new, props.get().forceSolidOn());
        grating = block(id + "_grating", TransparentBlock::new, props.get().noOcclusion()
            .isSuffocating((s, l, p) -> false)
            .isViewBlocking((s, l, p) -> false)
            .isRedstoneConductor((s, l, p) -> false));
        catwalk = block(id + "_catwalk", SteelCatwalkBlock::new, props.get().noOcclusion());
        catwalkStairs = block(id + "_catwalk_stairs",
            p -> new StairBlock(catwalk.get().defaultBlockState(), p), props.get().noOcclusion());
        bars = block(id + "_bars", IronBarsBlock::new, props.get().noOcclusion());
        door = CreateEvenMoreRecipes.BLOCKS.registerBlock(id + "_door", p -> new DoorBlock(set, p),
            props.get().noOcclusion().pushReaction(PushReaction.DESTROY));
        doorItem = CreateEvenMoreRecipes.ITEMS.registerItem(id + "_door",
            p -> new DoubleHighBlockItem(door.get(), p), new Item.Properties());
        lamp = block(id + "_lamp", Block::new, props.get().noOcclusion().lightLevel(s -> 15));
        tab.add(doorItem);
    }

    /** A block entity type whose factory needs the type itself (resolved lazily through the holder). */
    static <T extends KineticBlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> beType(
            String name, Supplier<? extends Block> block, BeFactory<T> factory) {
        var ref = new AtomicReference<DeferredHolder<BlockEntityType<?>, BlockEntityType<T>>>();
        var holder = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.<BlockEntityType<T>>register(name,
            () -> BlockEntityType.Builder.of((pos, state) -> factory.create(ref.get().get(), pos, state), block.get()).build(null));
        ref.set(holder);
        return holder;
    }

    @FunctionalInterface
    interface BeFactory<T extends KineticBlockEntity> {
        T create(BlockEntityType<T> type, BlockPos pos, BlockState state);
    }

    private <B extends Block> DeferredBlock<B> block(String id,
            Function<BlockBehaviour.Properties, B> factory, BlockBehaviour.Properties props) {
        DeferredBlock<B> b = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, props);
        tab.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(b));
        return b;
    }

    /** Lets the encased shaft and cogwheels show up in Create's encasing tool. */
    public void commonSetup() {
        EncasingRegistry.addVariant(AllBlocks.SHAFT.get(), shaft.get());
        EncasingRegistry.addVariant(AllBlocks.COGWHEEL.get(), cogwheel.get());
        EncasingRegistry.addVariant(AllBlocks.LARGE_COGWHEEL.get(), largeCogwheel.get());
    }

    /** Creative-tab items in registration order (the door item last, as before). */
    public List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<? extends Item> item : tab)
            items.add(item.toStack());
        return items;
    }
}

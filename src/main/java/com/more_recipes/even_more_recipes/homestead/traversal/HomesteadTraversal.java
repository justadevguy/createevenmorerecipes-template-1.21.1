package com.more_recipes.even_more_recipes.homestead.traversal;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * H9 Frontier Traversal: Rope Bridge, Hand Zipline, Wheelbarrow, Iron Piton, Grappling Hook.
 */
public final class HomesteadTraversal {

    private HomesteadTraversal() {}

    public static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(Registries.ENTITY_TYPE, CreateEvenMoreRecipes.MODID);

    public static final DeferredBlock<RopeBridgeAnchorBlock> ROPE_BRIDGE_ANCHOR =
        CreateEvenMoreRecipes.BLOCKS.register("rope_bridge_anchor",
            () -> new RopeBridgeAnchorBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredItem<BlockItem> ROPE_BRIDGE_ANCHOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("rope_bridge_anchor",
            () -> new BlockItem(ROPE_BRIDGE_ANCHOR.get(), new Item.Properties()));

    public static final DeferredBlock<RopeBridgeBlock> ROPE_BRIDGE =
        CreateEvenMoreRecipes.BLOCKS.register("rope_bridge",
            () -> new RopeBridgeBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD).noOcclusion()));

    public static final DeferredBlock<IronPitonBlock> IRON_PITON =
        CreateEvenMoreRecipes.BLOCKS.register("iron_piton",
            () -> new IronPitonBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL).strength(1.5f).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredItem<BlockItem> IRON_PITON_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("iron_piton",
            () -> new BlockItem(IRON_PITON.get(), new Item.Properties()));

    public static final DeferredItem<ZiplinePulleyItem> ZIPLINE_PULLEY =
        CreateEvenMoreRecipes.ITEMS.register("zipline_pulley",
            () -> new ZiplinePulleyItem(new Item.Properties().durability(128)));

    public static final DeferredItem<GrapplingHookItem> GRAPPLING_HOOK =
        CreateEvenMoreRecipes.ITEMS.register("grappling_hook",
            () -> new GrapplingHookItem(new Item.Properties().durability(128)));

    public static final DeferredHolder<EntityType<?>, EntityType<WheelbarrowEntity>> WHEELBARROW_ENTITY =
        ENTITIES.register("wheelbarrow", () -> EntityType.Builder.<WheelbarrowEntity>of(WheelbarrowEntity::new, MobCategory.MISC)
            .sized(0.9f, 0.8f)
            .clientTrackingRange(8)
            .build("wheelbarrow"));

    public static final DeferredItem<WheelbarrowItem> WHEELBARROW =
        CreateEvenMoreRecipes.ITEMS.register("wheelbarrow",
            () -> new WheelbarrowItem(new Item.Properties().stacksTo(1)));

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(ROPE_BRIDGE_ANCHOR_ITEM.toStack());
        items.add(IRON_PITON_ITEM.toStack());
        items.add(ZIPLINE_PULLEY.toStack());
        items.add(GRAPPLING_HOOK.toStack());
        items.add(WHEELBARROW.toStack());
    }
}

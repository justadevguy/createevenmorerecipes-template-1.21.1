package com.more_recipes.even_more_recipes.homestead.mining;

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
 * H4 Early Blasting & Rail Transport: Blasting Keg, Fuse Cord, and Handcar (Pump Trolley).
 */
public final class HomesteadMining {

    private HomesteadMining() {}

    public static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(Registries.ENTITY_TYPE, CreateEvenMoreRecipes.MODID);

    public static final DeferredBlock<BlastingKegBlock> BLASTING_KEG =
        CreateEvenMoreRecipes.BLOCKS.register("blasting_keg",
            () -> new BlastingKegBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD)));
    public static final DeferredItem<BlockItem> BLASTING_KEG_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("blasting_keg",
            () -> new BlockItem(BLASTING_KEG.get(), new Item.Properties()));

    public static final DeferredBlock<FuseCordBlock> FUSE_CORD =
        CreateEvenMoreRecipes.BLOCKS.register("fuse_cord",
            () -> new FuseCordBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOL).strength(0.2f).sound(SoundType.WOOL).noCollission().noOcclusion()));
    public static final DeferredItem<BlockItem> FUSE_CORD_ITEM =
        CreateEvenMoreRecipes.ITEMS.register("fuse_cord",
            () -> new BlockItem(FUSE_CORD.get(), new Item.Properties()));

    public static final DeferredHolder<EntityType<?>, EntityType<HandcarEntity>> HANDCAR_ENTITY =
        ENTITIES.register("handcar", () -> EntityType.Builder.<HandcarEntity>of(HandcarEntity::new, MobCategory.MISC)
            .sized(0.98f, 0.7f)
            .clientTrackingRange(8)
            .build("handcar"));

    public static final DeferredItem<HandcarItem> HANDCAR =
        CreateEvenMoreRecipes.ITEMS.register("handcar",
            () -> new HandcarItem(new Item.Properties().stacksTo(1)));

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(BLASTING_KEG_ITEM.toStack());
        items.add(FUSE_CORD_ITEM.toStack());
        items.add(HANDCAR.toStack());
    }
}

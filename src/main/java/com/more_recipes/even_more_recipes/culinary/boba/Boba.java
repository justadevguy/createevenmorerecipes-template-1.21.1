package com.more_recipes.even_more_recipes.culinary.boba;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.util.device.KineticDeviceBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Boba and tea house (Dessert Expansion chat 8): the Milk Tea Bar (built by hand, like the Sundae Counter), the Milk Tea it serves
 * and the kinetic Cup Sealer. The ingredients are lines of foods_table.py. Hooked from {@code Culinary}.
 */
public final class Boba {

    public static final TagKey<Item> TEA_CUP_TAG = tag("tea_cups");
    public static final TagKey<Item> CUP_LID_TAG = tag("cup_lids");
    public static final TagKey<Item> TEAS = tag("milk_tea_teas");
    public static final TagKey<Item> MILKS = tag("milk_tea_milks");
    public static final TagKey<Item> PEARLS = tag("milk_tea_pearls");
    public static final TagKey<Item> SWEETENERS = tag("milk_tea_sweeteners");

    public static final DeferredItem<MilkTeaItem> MILK_TEA = drink("milk_tea", 1, false);
    public static final DeferredItem<MilkTeaItem> SEALED_MILK_TEA = drink("sealed_milk_tea", 16, true);

    public static final DeferredBlock<MilkTeaBarBlock> MILK_TEA_BAR = CreateEvenMoreRecipes.BLOCKS.registerBlock("milk_tea_bar",
        p -> new MilkTeaBarBlock(p, Block.box(0, 0, 0, 16, 12, 16)),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(1.5f).sound(SoundType.WOOD).noOcclusion());
    public static final DeferredItem<BlockItem> MILK_TEA_BAR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(MILK_TEA_BAR);

    public static final BlockKit<KineticDeviceBlock<CupSealerBlockEntity>, CupSealerBlockEntity> CUP_SEALER = BlockKit
        .block("cup_sealer", p -> new KineticDeviceBlock<>(p, CupSealerBlockEntity.class, () -> Boba.sealerType()),
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0f).sound(SoundType.METAL).noOcclusion())
        .entity(CupSealerBlockEntity::new)
        .stress(2)
        .device()
        .tab();

    private Boba() {}

    static BlockEntityType<CupSealerBlockEntity> sealerType() {
        return CUP_SEALER.type();
    }

    private static TagKey<Item> tag(String id) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, id));
    }

    /** A default food value so that a stack not made at the bar can still be drunk. */
    private static DeferredItem<MilkTeaItem> drink(String id, int stack, boolean sealed) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id, p -> new MilkTeaItem(p, sealed),
            new Item.Properties().stacksTo(stack).food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.5f)
                .alwaysEdible().build()));
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(MILK_TEA_BAR_ITEM.toStack(), MILK_TEA.toStack(), SEALED_MILK_TEA.toStack());
    }
}

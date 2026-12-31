package com.more_recipes.even_more_recipes.pyro.charring;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.FanProcessingKit;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Pyro chat 7 (Charring and Candles): Bulk Charring and Bulk Roasting (Encased Fan types over a lit Fire Pit / Fireplace), the Charred
 * Wood set (log, planks, stairs, slab, fence; fireproof because nothing registers them as flammable), the Taper, the Blowtorch, the
 * Soul Brazier and Roasted Seeds. Generator `tools/pyro/gen_pyro_chat7.py`.
 */
public final class PyroCharring {

    // ---- The numbers (quoted in lang, JEI and the guide; mirrored by tools/pyro/gen_pyro_chat7.py) ----
    public static final int CHARRING_FIRE_TICKS = 40;   // an entity caught in a charring current burns for 2 s

    // ---- Bulk Charring / Bulk Roasting: recipe types and fan types ----
    public static final class CharringRecipe extends StandardProcessingRecipe<SingleRecipeInput> {
        public CharringRecipe(ProcessingRecipeParams params) { super(PyroCharring.CHARRING_KIT.typeInfo, params); }
        @Override public boolean matches(SingleRecipeInput input, Level level) { return !input.isEmpty() && ingredients.get(0).test(input.getItem(0)); }
        @Override protected int getMaxInputCount() { return 1; }
        @Override protected int getMaxOutputCount() { return 4; }
    }

    public static final class BulkRoastingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {
        public BulkRoastingRecipe(ProcessingRecipeParams params) { super(PyroCharring.ROASTING_KIT.typeInfo, params); }
        @Override public boolean matches(SingleRecipeInput input, Level level) { return !input.isEmpty() && ingredients.get(0).test(input.getItem(0)); }
        @Override protected int getMaxInputCount() { return 1; }
        @Override protected int getMaxOutputCount() { return 4; }
    }

    public static final TagKey<Block> CHARRING_CATALYSTS = BlockTags.create(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fan_processing_catalysts/charring"));
    public static final TagKey<Block> ROASTING_CATALYSTS = BlockTags.create(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fan_processing_catalysts/bulk_roasting"));

    /** A lit Fire Pit under a fan: scorches wood, and sets what is caught in the current alight. */
    public static final class CharringType extends HeatFanType<CharringRecipe> {
        public CharringType() {
            super(() -> PyroCharring.CHARRING_KIT.recipeType.get(), CHARRING_CATALYSTS, 530, 0x2A2420, 0x7A6A5A, ParticleTypes.LARGE_SMOKE);
        }

        @Override
        public void affectEntity(Entity entity, Level level) {
            if (!level.isClientSide && !entity.fireImmune())
                entity.setRemainingFireTicks(CHARRING_FIRE_TICKS);
        }
    }

    /** A lit Fireplace under a fan: roasts seeds and the like. */
    public static final class RoastingType extends HeatFanType<BulkRoastingRecipe> {
        public RoastingType() {
            super(() -> PyroCharring.ROASTING_KIT.recipeType.get(), ROASTING_CATALYSTS, 540, 0xC88A4A, 0xF0C070, ParticleTypes.FLAME);
        }
    }

    public static final FanProcessingKit<CharringRecipe, CharringType> CHARRING_KIT =
        new FanProcessingKit<>("charring", CharringRecipe::new, CharringType::new);
    public static final FanProcessingKit<BulkRoastingRecipe, RoastingType> ROASTING_KIT =
        new FanProcessingKit<>("bulk_roasting", BulkRoastingRecipe::new, RoastingType::new);

    public static final IRecipeTypeInfo CHARRING = CHARRING_KIT.typeInfo;
    public static final IRecipeTypeInfo BULK_ROASTING = ROASTING_KIT.typeInfo;

    // ---- Charred Wood set ----
    private static BlockBehaviour.Properties wood(float hardness) {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(hardness, 3f).sound(SoundType.WOOD);
    }

    public static final DeferredBlock<RotatedPillarBlock> CHARRED_LOG = CreateEvenMoreRecipes.BLOCKS.registerBlock("charred_log",
        RotatedPillarBlock::new, wood(2f));
    public static final DeferredBlock<Block> CHARRED_PLANKS = CreateEvenMoreRecipes.BLOCKS.registerBlock("charred_planks", Block::new, wood(2f));
    public static final DeferredBlock<StairBlock> CHARRED_STAIRS = CreateEvenMoreRecipes.BLOCKS.registerBlock("charred_stairs",
        p -> new StairBlock(CHARRED_PLANKS.get().defaultBlockState(), p), wood(2f));
    public static final DeferredBlock<SlabBlock> CHARRED_SLAB = CreateEvenMoreRecipes.BLOCKS.registerBlock("charred_slab", SlabBlock::new, wood(2f));
    public static final DeferredBlock<FenceBlock> CHARRED_FENCE = CreateEvenMoreRecipes.BLOCKS.registerBlock("charred_fence", FenceBlock::new,
        wood(2f));

    public static final DeferredItem<BlockItem> CHARRED_LOG_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CHARRED_LOG);
    public static final DeferredItem<BlockItem> CHARRED_PLANKS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CHARRED_PLANKS);
    public static final DeferredItem<BlockItem> CHARRED_STAIRS_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CHARRED_STAIRS);
    public static final DeferredItem<BlockItem> CHARRED_SLAB_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CHARRED_SLAB);
    public static final DeferredItem<BlockItem> CHARRED_FENCE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CHARRED_FENCE);

    // ---- Taper, Soul Brazier, Blowtorch, Roasted Seeds ----
    public static final DeferredBlock<TaperBlock> TAPER = CreateEvenMoreRecipes.BLOCKS.registerBlock("taper", TaperBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).strength(0.1f).sound(SoundType.CANDLE).noOcclusion()
            .lightLevel(TaperBlock::light));
    public static final DeferredItem<BlockItem> TAPER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TAPER);

    public static final DeferredBlock<SoulBrazierBlock> SOUL_BRAZIER = CreateEvenMoreRecipes.BLOCKS.registerBlock("soul_brazier",
        SoulBrazierBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2f, 6f).sound(SoundType.METAL)
            .requiresCorrectToolForDrops().noOcclusion().lightLevel(s -> SoulBrazierBlock.LIGHT));
    public static final DeferredItem<BlockItem> SOUL_BRAZIER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SOUL_BRAZIER);

    public static final DeferredItem<BlowtorchItem> BLOWTORCH = CreateEvenMoreRecipes.ITEMS.registerItem("blowtorch", BlowtorchItem::new);

    public static final DeferredItem<Item> ROASTED_SEEDS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("roasted_seeds",
        new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4f).fast().build()));

    private PyroCharring() {}

    /** Called from {@code Pyro.register(modEventBus)}: the two fan types' recipe types and serializers. */
    public static void register(IEventBus modEventBus) {
        CHARRING_KIT.register(modEventBus);
        ROASTING_KIT.register(modEventBus);
    }

    /** Called from {@code Pyro.init()}: loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        event.registerItem(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.ITEM, (stack, ctx) -> new BlowtorchItem.Handler(stack), BLOWTORCH);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (DeferredItem<? extends Item> item : List.of(CHARRED_LOG_ITEM, CHARRED_PLANKS_ITEM, CHARRED_STAIRS_ITEM, CHARRED_SLAB_ITEM,
            CHARRED_FENCE_ITEM, TAPER_ITEM, SOUL_BRAZIER_ITEM, BLOWTORCH, ROASTED_SEEDS))
            items.add(item.toStack());
        return items;
    }
}

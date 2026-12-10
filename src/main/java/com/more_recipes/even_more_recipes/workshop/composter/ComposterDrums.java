package com.more_recipes.even_more_recipes.workshop.composter;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registration of the Composter Drum and the Compressed Composter Drum, the {@code drum_composting} recipe type, Rich
 * Compost and the soils made from it (Composted Soil, Peat, Dried Peat). See {@link ComposterDrumBlockEntity}.
 */
public final class ComposterDrums {

    public static final WorkshopRecipeType DRUM_COMPOSTING = WorkshopRecipeType.create("drum_composting", DrumCompostingRecipe::new);

    public static final Machine<ComposterDrumBlock, ComposterDrumBlockEntity> DRUM = WorkshopMachines.register("composter_drum",
        props -> new ComposterDrumBlock(props, false),
        (type, pos, state) -> new ComposterDrumBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));
    public static final Machine<ComposterDrumBlock, ComposterDrumBlockEntity> COMPRESSED_DRUM = WorkshopMachines.register(
        "compressed_composter_drum",
        props -> new ComposterDrumBlock(props, true),
        (type, pos, state) -> new ComposterDrumBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.TERRACOTTA_BROWN));

    /** A stronger Bone Meal that also turns dirt into podzol and podzol into mycelium. */
    public static final DeferredItem<RichCompostItem> RICH_COMPOST = CreateEvenMoreRecipes.ITEMS.registerItem(
        "rich_compost", RichCompostItem::new, new Item.Properties());

    /** Dirt that supports plants like dirt and speeds up Bulk Growing of the plants on it by one Fan Extension tier. */
    public static final DeferredBlock<Block> COMPOSTED_SOIL = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
        "composted_soil", BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.TERRACOTTA_BROWN));
    public static final DeferredItem<BlockItem> COMPOSTED_SOIL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COMPOSTED_SOIL);
    public static final DeferredBlock<Block> PEAT = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
        "peat", BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.COLOR_BLACK).sound(SoundType.MUD));
    public static final DeferredItem<BlockItem> PEAT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PEAT);
    /** A furnace fuel block: 4000 ticks (data map {@code neoforge:furnace_fuels}). */
    public static final DeferredBlock<Block> DRIED_PEAT = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(
        "dried_peat", BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.COLOR_BROWN).sound(SoundType.ROOTED_DIRT));
    public static final DeferredItem<BlockItem> DRIED_PEAT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(DRIED_PEAT);

    static {
        WorkshopMachines.armPoint("composter_drum", DRUM.block());
        WorkshopMachines.armPoint("compressed_composter_drum", COMPRESSED_DRUM.block());
    }

    private ComposterDrums() {}

    /** Called from {@code Workshop.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress, Biogas as burner fuel, the Rich Compost dispenser behaviour. */
    public static void commonSetup() {
        WorkshopMachines.stress(DRUM.block(), ComposterDrumBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_DRUM.block(), ComposterDrumBlockEntity.STRESS_IMPACT, true);
        // Biogas: 100 mB keep a Blaze Burner Kindled for 200 ticks (half as good as Plant Oil).
        BurnerFluidFuel.register(WorkshopFluids.BIOGAS.source(), 100, 200);
        DispenserBlock.registerBehavior(RICH_COMPOST.get(), new OptionalDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                Level level = source.level();
                BlockPos target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                setSuccess(RichCompostItem.applyAt(level, target, stack, null));
                return stack;
            }
        });
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, DRUM.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_DRUM.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(DRUM.stack(), COMPRESSED_DRUM.stack(), new ItemStack(RICH_COMPOST.get()), COMPOSTED_SOIL_ITEM.toStack(),
            PEAT_ITEM.toStack(), DRIED_PEAT_ITEM.toStack());
    }

    /** Tag of the growth soils (Composted Soil, and Nature's Loam). */
    public static final TagKey<Block> GROWTH_SOILS = TagKey.create(Registries.BLOCK,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "growth_soils"));

    /** True if the block under {@code pos} is a growth soil (Composted Soil, Loam): what Bulk Growing counts as one Fan Extension tier more. */
    public static boolean isOverCompostedSoil(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos.below()).is(GROWTH_SOILS);
    }
}

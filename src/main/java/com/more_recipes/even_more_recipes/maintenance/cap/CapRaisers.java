package com.more_recipes.even_more_recipes.maintenance.cap;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Maintenance B7: the speed cap raisers (Heat Sinks, Overclock Governor). One line per hook in {@code Maintenance}. */
public final class CapRaisers {

    /** Stress impact of the Overclock Governor (SU per RPM). */
    public static final double GOVERNOR_IMPACT = 32;
    /** Cryo Governor (Booster Fluids chat 4): network-wide, cap +1.5. */
    public static final double CRYO_GOVERNOR_IMPACT = 64;

    public static final DeferredBlock<HeatSinkBlock> BRONZE_HEAT_SINK = sink("bronze_heat_sink", 0.25f, MapColor.COLOR_ORANGE);
    public static final DeferredBlock<HeatSinkBlock> CAST_IRON_HEAT_SINK = sink("cast_iron_heat_sink", 0.5f, MapColor.COLOR_GRAY);
    public static final DeferredBlock<HeatSinkBlock> STEEL_HEAT_SINK = sink("steel_heat_sink", 1.0f, MapColor.METAL);
    /** Booster Fluids chat 4: the top two sinks, worth something past x6 only while a Hyper grade lifts the ceiling. */
    public static final DeferredBlock<HeatSinkBlock> TITANIUM_HEAT_SINK = sink("titanium_heat_sink", 1.25f, MapColor.COLOR_LIGHT_BLUE);
    public static final DeferredBlock<HeatSinkBlock> CRYOSTEEL_HEAT_SINK = sink("cryosteel_heat_sink", 1.5f, MapColor.ICE);
    public static final DeferredItem<BlockItem> TITANIUM_HEAT_SINK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TITANIUM_HEAT_SINK);
    public static final DeferredItem<BlockItem> CRYOSTEEL_HEAT_SINK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CRYOSTEEL_HEAT_SINK);
    public static final DeferredItem<BlockItem> BRONZE_HEAT_SINK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BRONZE_HEAT_SINK);
    public static final DeferredItem<BlockItem> CAST_IRON_HEAT_SINK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CAST_IRON_HEAT_SINK);
    public static final DeferredItem<BlockItem> STEEL_HEAT_SINK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(STEEL_HEAT_SINK);

    public static final DeferredBlock<OverclockGovernorBlock> OVERCLOCK_GOVERNOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "overclock_governor", OverclockGovernorBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).noOcclusion());
    public static final DeferredItem<BlockItem> OVERCLOCK_GOVERNOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(OVERCLOCK_GOVERNOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OverclockGovernorBlockEntity>> GOVERNOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("overclock_governor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new OverclockGovernorBlockEntity(CapRaisers.GOVERNOR_BE.get(), pos, state),
            OVERCLOCK_GOVERNOR.get()).build(null));

    public static final DeferredBlock<OverclockGovernorBlock> CRYO_GOVERNOR = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cryo_governor", props -> new OverclockGovernorBlock(props, () -> CapRaisers.CRYO_GOVERNOR_BE.get()),
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_LIGHT_BLUE).noOcclusion());
    public static final DeferredItem<BlockItem> CRYO_GOVERNOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CRYO_GOVERNOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OverclockGovernorBlockEntity>> CRYO_GOVERNOR_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("cryo_governor", () -> BlockEntityType.Builder.of(
            (pos, state) -> new OverclockGovernorBlockEntity(CapRaisers.CRYO_GOVERNOR_BE.get(), pos, state, true),
            CRYO_GOVERNOR.get()).build(null));

    private CapRaisers() {}

    private static DeferredBlock<HeatSinkBlock> sink(String name, float bonus, MapColor color) {
        return CreateEvenMoreRecipes.BLOCKS.registerBlock(name, props -> new HeatSinkBlock(props, bonus),
            BlockBehaviour.Properties.of().mapColor(color).sound(SoundType.METAL).strength(4.0f, 6.0f)
                .requiresCorrectToolForDrops().noOcclusion());
    }

    public static void init() {}

    /** Inside {@code enqueueWork}. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(OVERCLOCK_GOVERNOR.get(), () -> GOVERNOR_IMPACT);
        BlockStressValues.IMPACTS.register(CRYO_GOVERNOR.get(), () -> CRYO_GOVERNOR_IMPACT);
    }

    public static List<ItemStack> tabItems() {
        return List.of(BRONZE_HEAT_SINK_ITEM.toStack(), CAST_IRON_HEAT_SINK_ITEM.toStack(), STEEL_HEAT_SINK_ITEM.toStack(),
            TITANIUM_HEAT_SINK_ITEM.toStack(), CRYOSTEEL_HEAT_SINK_ITEM.toStack(), OVERCLOCK_GOVERNOR_ITEM.toStack(),
            CRYO_GOVERNOR_ITEM.toStack());
    }
}

package com.more_recipes.even_more_recipes.ruins;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;

/** The blocks of the Frozen Vaults, the iced-over wing of the trial chambers. Art, loot and text: tools/ruins/gen_ruins.py. */
public final class FrozenVaults {
    public static final DeferredBlock<ThinIceBlock> THIN_RIME_ICE = CreateEvenMoreRecipes.BLOCKS.registerBlock("thin_rime_ice",
        ThinIceBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.ICE).friction(0.98F).strength(0.3F)
            .sound(SoundType.GLASS).noOcclusion().noLootTable());
    /** Ice that no tool takes down in any useful time: a brazier melts it. */
    public static final DeferredBlock<HalfTransparentBlock> RIME_SEAL = CreateEvenMoreRecipes.BLOCKS.registerBlock("rime_seal",
        HalfTransparentBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.ICE).friction(0.98F).strength(50.0F, 1200.0F)
            .sound(SoundType.GLASS).noOcclusion().noLootTable());
    public static final DeferredBlock<RimeBrazierBlock> RIME_BRAZIER = CreateEvenMoreRecipes.BLOCKS.registerBlock("rime_brazier",
        RimeBrazierBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0F, 6.0F).sound(SoundType.TUFF_BRICKS)
            .lightLevel(state -> state.getValue(RimeBrazierBlock.LIT) ? 14 : 0).noOcclusion());

    /** The lamps of the Thaw Puzzle. */
    public static final DeferredBlock<ThawCrystalBlock> THAW_CRYSTAL = CreateEvenMoreRecipes.BLOCKS.registerBlock("thaw_crystal",
        ThawCrystalBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(50.0F, 1200.0F)
            .sound(SoundType.AMETHYST_CLUSTER).lightLevel(state -> state.getValue(ThawCrystalBlock.THAWED) ? 12 : 4)
            .noOcclusion().noLootTable());

    /** The levers of a Buried Engine. */
    public static final DeferredBlock<EngineLeverBlock> ENGINE_LEVER = CreateEvenMoreRecipes.BLOCKS.registerBlock("frost_engine_lever",
        EngineLeverBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(50.0F, 1200.0F)
            .sound(SoundType.METAL).noOcclusion().noLootTable());

    static {
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ENGINE_LEVER);
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(THAW_CRYSTAL);
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(THIN_RIME_ICE);
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(RIME_SEAL);
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(RIME_BRAZIER);
    }

    private FrozenVaults() {
    }

    static void init() {
    }

    public static List<Item> tabItems() {
        return List.of(THIN_RIME_ICE.asItem(), RIME_SEAL.asItem(), RIME_BRAZIER.asItem(), THAW_CRYSTAL.asItem(), ENGINE_LEVER.asItem());
    }
}

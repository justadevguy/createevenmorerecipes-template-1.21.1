package com.more_recipes.even_more_recipes.oilworks.pig;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Oil Works O1: the Pipeline Pig and the Pig Launcher. Spec: {@code guide/systems/oilworks.md}, "Pipeline Pig". */
public final class PipelinePigs {
    public static final DeferredItem<Item> PIG = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("pipeline_pig");
    public static final DeferredBlock<PigLauncherBlock> LAUNCHER =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("pig_launcher", PigLauncherBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f, 8f).sound(SoundType.NETHERITE_BLOCK)
                .requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> LAUNCHER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(LAUNCHER);

    private PipelinePigs() {}

    public static void init() {
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> PigScrub.clearAll());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(LAUNCHER_ITEM.toStack());
        items.add(PIG.toStack());
        return items;
    }
}

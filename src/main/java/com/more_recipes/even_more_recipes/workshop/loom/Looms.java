package com.more_recipes.even_more_recipes.workshop.loom;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registration of the Mechanical Loom, its recipe type ({@code weaving}) and the textiles it makes: Canvas, Waterproof
 * Canvas, Netting and Rope (a climbable block).
 */
public final class Looms {

    public static final WorkshopRecipeType WEAVING = WorkshopRecipeType.create("weaving", WeavingRecipe::new);

    public static final Machine<LoomBlock, LoomBlockEntity> LOOM = WorkshopMachines.register("mechanical_loom",
        LoomBlock::new,
        (type, pos, state) -> new LoomBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.WOOD));

    public static final DeferredItem<Item> CANVAS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("canvas");
    public static final DeferredItem<Item> WATERPROOF_CANVAS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("waterproof_canvas");
    public static final DeferredItem<Item> NETTING = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("netting");

    public static final DeferredBlock<RopeBlock> ROPE = CreateEvenMoreRecipes.BLOCKS.registerBlock("rope", RopeBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).noCollission().noOcclusion().strength(0.4f)
            .sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY));
    public static final DeferredItem<BlockItem> ROPE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ROPE);

    static {
        WorkshopMachines.armPoint("mechanical_loom", LOOM.block());
    }

    private Looms() {}

    /** Called from {@code Workshop.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        WorkshopMachines.stress(LOOM.block(), LoomBlockEntity.STRESS_IMPACT, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, LOOM.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(LOOM.stack(), CANVAS.toStack(), WATERPROOF_CANVAS.toStack(), NETTING.toStack(), ROPE_ITEM.toStack());
    }
}

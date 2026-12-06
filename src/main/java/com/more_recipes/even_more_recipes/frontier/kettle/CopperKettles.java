package com.more_recipes.even_more_recipes.frontier.kettle;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** FR6: registration of the Copper Kettle, a one-block steam generator. */
public final class CopperKettles {

    public static final DeferredBlock<CopperKettleBlock> COPPER_KETTLE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "copper_kettle", CopperKettleBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK).mapColor(MapColor.COLOR_ORANGE).noOcclusion()
            .lightLevel(state -> state.getValue(CopperKettleBlock.LIT) ? 10 : 0));
    public static final DeferredItem<BlockItem> COPPER_KETTLE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COPPER_KETTLE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopperKettleBlockEntity>> COPPER_KETTLE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("copper_kettle",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new CopperKettleBlockEntity(CopperKettles.COPPER_KETTLE_BE.get(), pos, state),
                COPPER_KETTLE.get()).build(null));

    private CopperKettles() {}

    /** Called from {@code Frontier.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 256 SU per RPM at 16 RPM (the tooltip's numbers; the real value is dynamic). */
    public static void commonSetup() {
        BlockStressValues.CAPACITIES.register(COPPER_KETTLE.get(), () -> CopperKettleBlockEntity.CAPACITY);
        BlockStressValues.RPM.register(COPPER_KETTLE.get(), new BlockStressValues.GeneratedRpm(CopperKettleBlockEntity.RPM, false));
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COPPER_KETTLE_BE.get(), (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COPPER_KETTLE_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(COPPER_KETTLE_ITEM.toStack());
    }
}

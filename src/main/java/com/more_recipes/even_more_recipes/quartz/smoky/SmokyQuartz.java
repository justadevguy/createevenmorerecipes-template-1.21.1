package com.more_recipes.even_more_recipes.quartz.smoky;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.foundry.bessemer.RefractoryLiningItem;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Quartz stage Q5 (Smoky): the Heat Sight Glass, the Thermocouple and the Quartz Refractory Lining. Guide:
 * {@code guide/systems/quartz.md} ("Q5 Smoky").
 */
public final class SmokyQuartz {

    /** Blows a Quartz Refractory Lining lasts (4x the 8 of a Refractory Lining). */
    public static final int QUARTZ_LINING_BLOWS = 32;

    public static final DeferredBlock<HeatSightGlassBlock> HEAT_SIGHT_GLASS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "heat_sight_glass", HeatSightGlassBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)
            .sound(SoundType.NETHERITE_BLOCK).strength(1.5f, 6.0f).noOcclusion()
            .lightLevel(state -> HeatSightGlassBlock.LIGHT[state.getValue(HeatSightGlassBlock.HEAT)]));
    public static final DeferredItem<BlockItem> HEAT_SIGHT_GLASS_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(HEAT_SIGHT_GLASS);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeatSightGlassBlockEntity>> HEAT_SIGHT_GLASS_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("heat_sight_glass",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new HeatSightGlassBlockEntity(SmokyQuartz.HEAT_SIGHT_GLASS_BE.get(), pos, state),
                HEAT_SIGHT_GLASS.get()).build(null));

    public static final Machine<ThermocoupleBlock, ThermocoupleBlockEntity> THERMOCOUPLE = WorkshopMachines.register(
        "thermocouple", ThermocoupleBlock::new, ThermocoupleBlockEntity::new,
        WorkshopMachines.properties(MapColor.COLOR_GRAY).sound(SoundType.NETHERITE_BLOCK).noOcclusion());

    public static final DeferredItem<RefractoryLiningItem> QUARTZ_REFRACTORY_LINING = CreateEvenMoreRecipes.ITEMS.registerItem(
        "quartz_refractory_lining", props -> new RefractoryLiningItem(props, QUARTZ_LINING_BLOWS),
        new Item.Properties().stacksTo(16));

    private SmokyQuartz() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: the Thermocouple's tooltip numbers (its capacity at 1700 C). */
    public static void commonSetup() {
        BlockStressValues.CAPACITIES.register(THERMOCOUPLE.block().get(), () -> (double) ThermocoupleBlockEntity.MAX_CAPACITY);
        BlockStressValues.RPM.register(THERMOCOUPLE.block().get(),
            new BlockStressValues.GeneratedRpm(ThermocoupleBlockEntity.RPM, true));
    }

    public static List<ItemStack> tabItems() {
        return List.of(HEAT_SIGHT_GLASS_ITEM.toStack(), THERMOCOUPLE.stack(), QUARTZ_REFRACTORY_LINING.toStack());
    }
}

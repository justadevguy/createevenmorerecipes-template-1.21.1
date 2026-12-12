package com.more_recipes.even_more_recipes.industry2.castiron.smelter;

import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Industry II B: the Cast Iron Smelter Pot (see {@link SmelterPotBlockEntity}). */
public final class SmelterPots {

    public static final DeferredBlock<SmelterPotBlock> SMELTER_POT = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cast_iron_smelter_pot", SmelterPotBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredItem<BlockItem> SMELTER_POT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SMELTER_POT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmelterPotBlockEntity>> SMELTER_POT_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("cast_iron_smelter_pot", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SmelterPotBlockEntity(SmelterPots.SMELTER_POT_BE.get(), pos, state), SMELTER_POT.get()).build(null));

    private static final DeferredRegister<ArmInteractionPointType> ARM_POINTS =
        DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, CreateEvenMoreRecipes.MODID);

    static {
        armPoint("cast_iron_smelter_pot", SMELTER_POT);
    }

    private SmelterPots() {}

    private static void armPoint(String id, Supplier<? extends Block> block) {
        ARM_POINTS.register(id, () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(block.get());
            }
        });
    }

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        ARM_POINTS.register(modEventBus);
    }

    public static void commonSetup() {
        com.simibubi.create.api.behaviour.display.DisplaySource.BY_BLOCK.add(SMELTER_POT.get(),
            com.more_recipes.even_more_recipes.industry.Industry.CRUCIBLE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SMELTER_POT_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SMELTER_POT_BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(SMELTER_POT_ITEM.toStack());
    }
}

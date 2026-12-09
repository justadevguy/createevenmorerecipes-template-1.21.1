package com.more_recipes.even_more_recipes.fluids.railtank;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Fluid Expansion stage F5c, S9: the Rail Tank (64,000 mB) and the Compressed Rail Tank (512,000 mB), Steel Drum siblings that
 * keep their fluid on the item and on contraptions and trains. See {@code guide/systems/fluid-expansion.md}.
 */
public final class RailTanks {

    public static final int CAPACITY = 64_000;
    public static final int COMPRESSED_CAPACITY = 512_000;

    private static final BlockBehaviour.Properties STEEL = BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
        .mapColor(MapColor.COLOR_GRAY).sound(SoundType.NETHERITE_BLOCK).strength(4.5f, 8.0f).requiresCorrectToolForDrops()
        .noOcclusion();

    public static final DeferredBlock<RailTankBlock> RAIL_TANK = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "rail_tank", p -> new RailTankBlock(p, CAPACITY), STEEL);
    public static final DeferredItem<RailTankItem> RAIL_TANK_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "rail_tank", p -> new RailTankItem(RAIL_TANK.get(), p));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RailTankBlockEntity>> RAIL_TANK_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("rail_tank", () -> BlockEntityType.Builder.of(
            (pos, state) -> new RailTankBlockEntity(RailTanks.RAIL_TANK_BE.get(), pos, state), RAIL_TANK.get()).build(null));

    public static final DeferredBlock<RailTankBlock> COMPRESSED_RAIL_TANK = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "compressed_rail_tank", p -> new RailTankBlock(p, COMPRESSED_CAPACITY), STEEL);
    public static final DeferredItem<RailTankItem> COMPRESSED_RAIL_TANK_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "compressed_rail_tank", p -> new RailTankItem(COMPRESSED_RAIL_TANK.get(), p));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RailTankBlockEntity>> COMPRESSED_RAIL_TANK_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("compressed_rail_tank", () -> BlockEntityType.Builder.of(
            (pos, state) -> new RailTankBlockEntity(RailTanks.COMPRESSED_RAIL_TANK_BE.get(), pos, state),
            COMPRESSED_RAIL_TANK.get()).build(null));

    /** Create 6 keeps mounted storage types in a registry of its own. */
    public static final DeferredRegister<MountedFluidStorageType<?>> MOUNTED_TYPES =
        DeferredRegister.create(CreateRegistries.MOUNTED_FLUID_STORAGE_TYPE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<MountedFluidStorageType<?>, RailTankMountedStorageType> MOUNTED =
        MOUNTED_TYPES.register("rail_tank", RailTankMountedStorageType::new);

    private RailTanks() {}

    /** Loading the class adds the blocks, items and block entity types to our registers. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        MOUNTED_TYPES.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        MountedFluidStorageType.REGISTRY.register(RAIL_TANK.get(), MOUNTED.get());
        MountedFluidStorageType.REGISTRY.register(COMPRESSED_RAIL_TANK.get(), MOUNTED.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, RAIL_TANK_BE.get(), (be, side) -> be.tank());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_RAIL_TANK_BE.get(), (be, side) -> be.tank());
    }

    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(RAIL_TANK_ITEM.get()));
        items.add(new ItemStack(COMPRESSED_RAIL_TANK_ITEM.get()));
    }
}

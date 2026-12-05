package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import com.simibubi.create.content.logistics.depot.DepotBehaviour;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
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

/**
 * Registration of the Trip Anvil (standalone, or built into a belt segment), the Trip Hammer, the {@code hammering}
 * recipe type and the forged parts (rods, nails, rivets, gears).
 */
public final class TripHammers {

    public static final WorkshopRecipeType HAMMERING = WorkshopRecipeType.create("hammering", HammeringRecipe::new);

    private static final DeferredRegister<ArmInteractionPointType> ARM_POINTS =
        DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, CreateEvenMoreRecipes.MODID);

    // ---- Trip Anvil: a Depot with an anvil top (Create's DepotBlockEntity under our own type) ----------------------

    public static final DeferredBlock<TripAnvilBlock> TRIP_ANVIL = CreateEvenMoreRecipes.BLOCKS.registerBlock("trip_anvil",
        TripAnvilBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5f, 1200f)
            .sound(SoundType.ANVIL).requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredItem<TripAnvilItem> TRIP_ANVIL_ITEM = CreateEvenMoreRecipes.ITEMS.register("trip_anvil",
        () -> new TripAnvilItem(TRIP_ANVIL.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DepotBlockEntity>> TRIP_ANVIL_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("trip_anvil", () -> BlockEntityType.Builder.of(
            (pos, state) -> new DepotBlockEntity(TripHammers.TRIP_ANVIL_BE.get(), pos, state), TRIP_ANVIL.get()).build(null));

    // ---- Trip Hammer ------------------------------------------------------------------------------------------------

    public static final DeferredBlock<TripHammerBlock> TRIP_HAMMER = CreateEvenMoreRecipes.BLOCKS.registerBlock("trip_hammer",
        TripHammerBlock::new, WorkshopMachines.properties(MapColor.COLOR_ORANGE));
    public static final DeferredItem<TripHammerBlockItem> TRIP_HAMMER_ITEM = CreateEvenMoreRecipes.ITEMS.register("trip_hammer",
        () -> new TripHammerBlockItem(TRIP_HAMMER.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TripHammerBlockEntity>> TRIP_HAMMER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("trip_hammer", () -> BlockEntityType.Builder.of(
            (pos, state) -> new TripHammerBlockEntity(TripHammers.TRIP_HAMMER_BE.get(), pos, state, false),
            TRIP_HAMMER.get()).build(null));

    // ---- Forged parts (later stages use these ids: sifter meshes take rods, Compressed machines gears) -------------

    public static final DeferredItem<Item> IRON_ROD = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("iron_rod");
    public static final DeferredItem<Item> BRONZE_ROD = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("bronze_rod");
    public static final DeferredItem<Item> STEEL_ROD = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("steel_rod");
    public static final DeferredItem<Item> IRON_NAILS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("iron_nails");
    public static final DeferredItem<Item> BRONZE_RIVETS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("bronze_rivets");
    public static final DeferredItem<Item> IRON_GEAR = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("iron_gear");
    public static final DeferredItem<Item> BRONZE_GEAR = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("bronze_gear");
    public static final DeferredItem<Item> STEEL_GEAR = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("steel_gear");

    /** Stress impact per RPM: the Mechanical Press's. */
    public static final double STRESS_IMPACT = 8;

    static {
        // The Trip Anvil is a Depot point; the Trip Hammer takes its supply from arms (deposit only).
        ARM_POINTS.register("trip_anvil", () -> new AllArmInteractionPointTypes.DepotType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(TRIP_ANVIL.get());
            }
        });
        ARM_POINTS.register("trip_hammer", () -> new ArmInteractionPointType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(TRIP_HAMMER.get());
            }

            @Override
            public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
                return new AllArmInteractionPointTypes.DepositOnlyArmInteractionPoint(this, level, pos, state);
            }
        });
    }

    private TripHammers() {}

    /** Called from {@code Workshop.init()}: loading the class registers everything above. */
    public static void init() {}

    /** Called from {@code Workshop.register}: the arm point register. */
    public static void register(IEventBus modEventBus) {
        ARM_POINTS.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        WorkshopMachines.stress(TRIP_HAMMER, STRESS_IMPACT, false);
        HammerHeads.init();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TRIP_ANVIL_BE.get(), (be, side) -> {
            DepotBehaviour depot = BlockEntityBehaviour.get(be, DepotBehaviour.TYPE);
            return depot == null ? null : depot.itemHandler;
        });
        TripHammerBlockEntity.registerCapabilities(event, TRIP_HAMMER_BE.get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(TRIP_ANVIL_ITEM.toStack(), TRIP_HAMMER_ITEM.toStack(), IRON_ROD.toStack(), BRONZE_ROD.toStack(),
            STEEL_ROD.toStack(), IRON_NAILS.toStack(), BRONZE_RIVETS.toStack(), IRON_GEAR.toStack(),
            BRONZE_GEAR.toStack(), STEEL_GEAR.toStack());
    }
}

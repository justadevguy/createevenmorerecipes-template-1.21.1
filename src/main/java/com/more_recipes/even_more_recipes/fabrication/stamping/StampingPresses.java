package com.more_recipes.even_more_recipes.fabrication.stamping;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registration of the Stamping Press (Iron tier of the Fabrication update), its four Dies, the {@code stamping}
 * recipe type and the Offcuts. See {@code guide/systems/fabrication.md}.
 */
public final class StampingPresses {

    /** Recipe JSON: {@code recipe/stamping/*.json}, written by {@code tools/fabrication/gen_fabrication_recipes.py}. */
    public static final WorkshopRecipeType STAMPING = WorkshopRecipeType.create("stamping", StampingRecipe.Serializer::new);

    private static final DeferredRegister<ArmInteractionPointType> ARM_POINTS =
        DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, CreateEvenMoreRecipes.MODID);

    /** Stress impact per RPM: the Mechanical Press's (and the Trip Hammer's). */
    public static final double STRESS_IMPACT = 8;
    /** Uses of a Stamping Die: one per finished run. */
    public static final int DIE_USES = 256;

    // ---- The press -----------------------------------------------------------------------------------------------

    public static final DeferredBlock<StampingPressBlock> STAMPING_PRESS = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "stamping_press", StampingPressBlock::new, WorkshopMachines.properties(MapColor.COLOR_GRAY));
    public static final DeferredItem<StampingPressBlockItem> STAMPING_PRESS_ITEM = CreateEvenMoreRecipes.ITEMS.register(
        "stamping_press", () -> new StampingPressBlockItem(STAMPING_PRESS.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StampingPressBlockEntity>> STAMPING_PRESS_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("stamping_press", () -> BlockEntityType.Builder.of(
            (pos, state) -> new StampingPressBlockEntity(StampingPresses.STAMPING_PRESS_BE.get(), pos, state),
            STAMPING_PRESS.get()).build(null));

    // ---- Dies (worn by the press, never used up by a recipe) -----------------------------------------------------

    public static final DeferredItem<Item> PLATE_DIE = die("plate_die");
    public static final DeferredItem<Item> FRAME_DIE = die("frame_die");
    public static final DeferredItem<Item> SHELL_DIE = die("shell_die");
    public static final DeferredItem<Item> RAIL_DIE = die("rail_die");

    // ---- Offcuts (worth 1 nugget; deliberately not in any c:nuggets tag) ------------------------------------------

    public static final DeferredItem<Item> IRON_OFFCUTS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("iron_offcuts");
    public static final DeferredItem<Item> COPPER_OFFCUTS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("copper_offcuts");
    public static final DeferredItem<Item> GOLD_OFFCUTS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("gold_offcuts");
    public static final DeferredItem<Item> BRASS_OFFCUTS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("brass_offcuts");

    static {
        // The press takes its supply from arms (deposit only), like the Trip Hammer.
        ARM_POINTS.register("stamping_press", () -> new ArmInteractionPointType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(STAMPING_PRESS.get());
            }

            @Override
            public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
                return new AllArmInteractionPointTypes.DepositOnlyArmInteractionPoint(this, level, pos, state);
            }
        });
    }

    private StampingPresses() {}

    private static DeferredItem<Item> die(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id, DieItem::new, new Item.Properties().durability(DIE_USES));
    }

    /** True for any of the four dies. */
    public static boolean isDie(ItemStack stack) {
        return stack.is(PLATE_DIE.get()) || stack.is(FRAME_DIE.get()) || stack.is(SHELL_DIE.get()) || stack.is(RAIL_DIE.get());
    }

    /** Called from {@code Fabrication.init()}: loading the class registers everything above. */
    public static void init() {
        StampingTiers.init();
    }

    /** Called from {@code Fabrication.register}: the arm point register. */
    public static void register(IEventBus modEventBus) {
        ARM_POINTS.register(modEventBus);
        StampingTiers.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        WorkshopMachines.stress(STAMPING_PRESS, STRESS_IMPACT, false);
        StampingTiers.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        StampingPressBlockEntity.registerCapabilities(event, STAMPING_PRESS_BE.get());
        StampingTiers.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(STAMPING_PRESS_ITEM.toStack());
        items.addAll(StampingTiers.tabItems());
        items.addAll(List.of(PLATE_DIE.toStack(), FRAME_DIE.toStack(), SHELL_DIE.toStack(), RAIL_DIE.toStack(),
            IRON_OFFCUTS.toStack(), COPPER_OFFCUTS.toStack(), GOLD_OFFCUTS.toStack(), BRASS_OFFCUTS.toStack()));
        return items;
    }
}

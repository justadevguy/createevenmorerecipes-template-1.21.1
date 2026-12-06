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
    /** Uses of a Cast Iron die (Foundry update). */
    public static final int CAST_IRON_DIE_USES = 768;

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

    public static final DeferredItem<Item> PLATE_DIE = die("plate_die", "plate", DIE_USES);
    public static final DeferredItem<Item> FRAME_DIE = die("frame_die", "frame", DIE_USES);
    public static final DeferredItem<Item> SHELL_DIE = die("shell_die", "shell", DIE_USES);
    public static final DeferredItem<Item> RAIL_DIE = die("rail_die", "rail", DIE_USES);

    // Cast Iron dies (Foundry F9c): the same families, 768 uses. A recipe naming plate_die also takes cast_iron_plate_die.
    public static final DeferredItem<Item> CAST_IRON_PLATE_DIE = die("cast_iron_plate_die", "plate", CAST_IRON_DIE_USES);
    public static final DeferredItem<Item> CAST_IRON_FRAME_DIE = die("cast_iron_frame_die", "frame", CAST_IRON_DIE_USES);
    public static final DeferredItem<Item> CAST_IRON_SHELL_DIE = die("cast_iron_shell_die", "shell", CAST_IRON_DIE_USES);
    public static final DeferredItem<Item> CAST_IRON_RAIL_DIE = die("cast_iron_rail_die", "rail", CAST_IRON_DIE_USES);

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

    private static DeferredItem<Item> die(String id, String family, int uses) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id, props -> new DieItem(props, family),
            new Item.Properties().durability(uses));
    }

    /** True for any die (Iron or Cast Iron). */
    public static boolean isDie(ItemStack stack) {
        return stack.getItem() instanceof DieItem;
    }

    /** Every die that does the recipes of {@code named} (a recipe's die): the dies of its family, Iron first. */
    public static List<ItemStack> diesOfFamily(Item named) {
        List<ItemStack> out = new ArrayList<>();
        for (DeferredItem<Item> die : allDies())
            if (DieItem.sameFamily(named, die.get()))
                out.add(die.toStack());
        return out;
    }

    /** The eight dies: Iron (plate, frame, shell, rail), then Cast Iron. */
    public static List<DeferredItem<Item>> allDies() {
        return List.of(PLATE_DIE, FRAME_DIE, SHELL_DIE, RAIL_DIE,
            CAST_IRON_PLATE_DIE, CAST_IRON_FRAME_DIE, CAST_IRON_SHELL_DIE, CAST_IRON_RAIL_DIE);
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
        for (DeferredItem<Item> die : allDies())
            items.add(die.toStack());
        items.addAll(List.of(IRON_OFFCUTS.toStack(), COPPER_OFFCUTS.toStack(), GOLD_OFFCUTS.toStack(), BRASS_OFFCUTS.toStack()));
        return items;
    }
}

package com.more_recipes.even_more_recipes.gametest;

import com.more_recipes.even_more_recipes.fitting.GeneratedFittings;
import com.more_recipes.even_more_recipes.fitting.Fittings;
import com.more_recipes.even_more_recipes.fitting.Fittable;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.gametest.SmokeGameTests.Problems;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlock;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlates;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.fluids.electrolyzer.ElectrolyzerBlockEntity;
import com.more_recipes.even_more_recipes.fabrication.hobber.GearHobberBlockEntity;
import com.more_recipes.even_more_recipes.fabrication.hobber.GearHobbers;
import com.more_recipes.even_more_recipes.workshop.sifter.SifterBlockEntity;
import com.more_recipes.even_more_recipes.workshop.sifter.SiftingRecipe;
import com.more_recipes.even_more_recipes.tacz.armory.ArmoryMachineBlockEntity;
import com.more_recipes.even_more_recipes.tacz.armory.ArmoryToolItem;
import com.more_recipes.even_more_recipes.millworks.mills.TumblerBlockEntity;
import com.more_recipes.even_more_recipes.oilworks.vacuum.VacuumPumpBlockEntity;
import com.more_recipes.even_more_recipes.oilworks.vacuum.Vacuums;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.more_recipes.even_more_recipes.hardware.upgrade.GeneratedUpgrades;
import net.minecraft.resources.ResourceLocation;

/**
 * Runs the recipes of every machine built on {@link WorkshopMachineBlockEntity} (all tiers) in a real world: puts the inputs in through
 * the machine's own item and fluid handlers, turns the shaft, and looks at what comes out. New machines are covered without a line here.
 * Runs with {@code python3 tools/check_boot.py}; notes in {@code guide/testing.md} ("Machine recipe tests").
 */
@GameTestHolder(CreateEvenMoreRecipes.MODID)
@PrefixGameTestTemplate(false)
public class MachineGameTests {
    private static final BlockPos REL = new BlockPos(4, 2, 4);
    private static final float RPM = 256;

    /** Machines that cannot be tested by putting a recipe's inputs into them, with the reason. */
    private static final Map<String, String> NOT_TESTED = Map.of(
        "enchantment_press", "works on the enchantments of the items, its recipe is only the JEI page",
        "enchantment_extractor", "works on the enchantments of the items, its recipe is only the JEI page",
        "bottling_machine", "fills whatever a Spout can fill, it has no recipe files");

    /**
     * Known bugs: recipes no player can make at the moment, with the reason. Remove the line with the fix; the test fails while a
     * line is here that no longer fails. Never add a line for a new recipe: fix the recipe.
     */
    private static final Map<String, String> KNOWN_BROKEN_RECIPES = Map.of();

    /** Known bugs of whole machines: some of their recipes cannot be chosen. Same rules. */
    private static final Map<String, String> KNOWN_BROKEN_MACHINES = Map.of();

    /** What an upgrade of tools/tables/upgrades_table.py is "only" for takes upgrades at all: a block of a Workshop machine. */
    @GameTest(template = "smoke", batch = "machine_upgrades")
    public static void everyUpgradeFitsItsMachines(GameTestHelper helper) {
        for (var upgrade : GeneratedUpgrades.ITEMS)
            for (String machine : upgrade.get().machines()) {
                Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, machine));
                helper.assertTrue(block instanceof EntityBlock entity
                    && entity.newBlockEntity(helper.absolutePos(REL), block.defaultBlockState()) instanceof WorkshopMachineBlockEntity<?>,
                    upgrade.getId() + " is only for " + machine + ", which takes no upgrades");
            }
        for (var fitting : GeneratedFittings.ITEMS)
            for (String machine : fitting.get().machines()) {
                Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, machine));
                helper.assertTrue(block instanceof EntityBlock entity
                    && entity.newBlockEntity(helper.absolutePos(REL), block.defaultBlockState()) instanceof Fittable takes
                    && takes.fittings() != null, fitting.getId() + " fits " + machine + ", which takes no fittings");
            }
        helper.succeed();
    }

    /** What stands around the machine: heat on every side, cold on every side, heat below and cold elsewhere, nothing. */
    private enum Around { HOT, COLD, MIXED, AIR }

    private static Around current;

    @GameTest(template = "smoke", batch = "machine_recipes", timeoutTicks = 1200)
    public static void everyMachineRunsItsRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(REL);
        Problems p = new Problems("machine_recipes");
        Set<String> stillBroken = new HashSet<>();
        long gameTime = level.getGameTime();
        int checked = 0;
        current = null;
        try {
            for (var entry : BuiltInRegistries.BLOCK.entrySet()) {
                Block block = entry.getValue();
                String id = entry.getKey().location().getPath();
                if (!entry.getKey().location().getNamespace().equals(CreateEvenMoreRecipes.MODID)
                    || !(block instanceof EntityBlock eb)
                    || !(eb.newBlockEntity(pos, block.defaultBlockState()) instanceof WorkshopMachineBlockEntity<?>)
                    || NOT_TESTED.containsKey(id)
                    || id.endsWith("_lane")) // a part of a Parallel or Routed machine: its host block turns it
                    continue;
                int recipes = 0;
                Around last = Around.HOT;
                for (RecipeHolder<?> holder : recipesOf(level, pos, block)) {
                    if (!(holder.value() instanceof ProcessingRecipe<?, ?> recipe)
                        || recipe.getIngredients().stream().anyMatch(MachineGameTests::unobtainable))
                        continue;
                    recipes++;
                    String recipeId = holder.id().getPath();
                    try {
                        String problem = run(level, pos, block, recipe, last);
                        for (Around around : Around.values()) {
                            if (problem == null)
                                break;
                            if (around != last && run(level, pos, block, recipe, around) == null) {
                                last = around;
                                problem = null;
                            }
                        }
                        if (problem == null)
                            continue;
                        if (KNOWN_BROKEN_RECIPES.containsKey(recipeId))
                            stillBroken.add(recipeId);
                        else if (KNOWN_BROKEN_MACHINES.containsKey(id))
                            stillBroken.add(id);
                        else
                            p.add(id, recipeId + ": " + problem);
                    } catch (Throwable t) {
                        p.add(id, recipeId + " threw " + t);
                    }
                }
                if (recipes == 0)
                    p.add(id, "has no recipe at all (a machine that works without recipe files goes into NOT_TESTED)");
                checked += recipes;
            }
        } finally {
            level.getServer().getWorldData().overworldData().setGameTime(gameTime);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            surround(level, pos, Around.AIR);
        }
        for (Map<String, String> known : List.of(KNOWN_BROKEN_RECIPES, KNOWN_BROKEN_MACHINES))
            for (String key : known.keySet())
                if (!stillBroken.contains(key))
                    p.add(key, "works now or is gone: remove its KNOWN_BROKEN line");
        p.finish(helper, checked);
    }

    private static List<RecipeHolder<?>> recipesOf(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), 3);
        List<RecipeHolder<?>> out = new ArrayList<>();
        if (level.getBlockEntity(pos) instanceof WorkshopMachineBlockEntity<?> be)
            for (RecipeHolder<?> holder : level.getRecipeManager().getRecipes())
                if (be.productionRecipeTypes().contains(holder.value().getType()))
                    out.add(holder);
        return out;
    }

    /** One run in a fresh machine. Null when the recipe's results came out, else what went wrong. */
    private static String run(ServerLevel level, BlockPos pos, Block block, ProcessingRecipe<?, ?> recipe, Around around) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        if (around != current) {
            surround(level, pos, around);
            current = around;
        }
        level.setBlock(pos, block.defaultBlockState(), 3);
        if (!(level.getBlockEntity(pos) instanceof WorkshopMachineBlockEntity<?> be))
            return "no block entity";
        prepare(be, recipe);
        Fittings.fitRequired(be.fittings());
        int tools = inputCount(be);
        for (Ingredient ingredient : recipe.getIngredients()) {
            ItemStack stack = ingredient.getItems()[0].copy();
            // Repairs (Mesh Loom) want a worn item.
            if (stack.isDamageableItem() && recipe.getRollableResults().stream().anyMatch(o -> o.getStack().is(stack.getItem())))
                stack.setDamageValue(stack.getMaxDamage() / 2);
            if (!ItemHandlerHelper.insertItemStacked(be.itemHandler(), stack, false).isEmpty())
                return "does not take " + stack + " next to the other inputs (too few slots?)";
        }
        for (SizedFluidIngredient fluid : recipe.getFluidIngredients()) {
            FluidStack stack = fluid.getFluids()[0].copy();
            IFluidHandler tanks = be.fluidHandler(null);
            if (tanks == null || tanks.fill(stack, IFluidHandler.FluidAction.EXECUTE) < stack.getAmount())
                return "does not take " + stack;
        }
        int time = recipe.getProcessingDuration() > 0 ? recipe.getProcessingDuration() : WorkshopMachineBlockEntity.DEFAULT_TIME;
        String missing = "";
        for (int tick = 0; tick < 60 + time; tick++) {
            // Machines look at their surroundings every few ticks of the game time.
            level.getServer().getWorldData().overworldData().setGameTime(level.getGameTime() + 1);
            be.setSpeed(RPM);
            be.tick();
            missing = missing(be, recipe, inputCount(be) <= tools);
            if (missing == null)
                return null;
            WorkshopMachineBlockEntity.State state = be.state();
            if (tick > 30 && (state == WorkshopMachineBlockEntity.State.IDLE || state == WorkshopMachineBlockEntity.State.NEEDS_HEAT))
                break;
        }
        return missing + " (" + be.state() + ")";
    }

    /** The tools, filters and other things a machine needs besides the recipe's inputs. */
    private static void prepare(WorkshopMachineBlockEntity<?> be, ProcessingRecipe<?, ?> recipe) {
        FilteringBehaviour filter = BlockEntityBehaviour.get(be, FilteringBehaviour.TYPE);
        if (filter != null && !recipe.getRollableResults().isEmpty())
            filter.setFilter(recipe.getRollableResults().get(0).getStack().copyWithCount(1));
        if (be instanceof TumblerBlockEntity && be.inputTank != null)
            be.inputTank.setFluid(new FluidStack(Fluids.WATER, be.inputTank.getCapacity()));
        if (be instanceof ElectrolyzerBlockEntity)
            be.inputInv.setStackInSlot(0, first(ElectrolyzerBlockEntity.ELECTRODES));
        if (be instanceof GearHobberBlockEntity)
            be.inputInv.setStackInSlot(GearHobberBlockEntity.HOB_SLOT, first(GearHobbers.HOBS));
        if (be instanceof SifterBlockEntity && recipe instanceof SiftingRecipe sifting)
            be.inputInv.setStackInSlot(SifterBlockEntity.MESH_SLOT, sifting.mesh().getItems()[0].copy());
        if (be instanceof ArmoryMachineBlockEntity armory && armory.kind().hasTool())
            for (Item item : BuiltInRegistries.ITEM)
                if (item instanceof ArmoryToolItem
                    && be.itemHandler().insertItem(armory.toolSlot(), new ItemStack(item), false).isEmpty())
                    break;
    }

    private static ItemStack first(TagKey<Item> tag) {
        return new ItemStack(BuiltInRegistries.ITEM.getTag(tag).orElseThrow().get(0));
    }

    /** Null when every certain result is there (a recipe with only chance results: when its inputs are used up), else what is missing. */
    private static String missing(WorkshopMachineBlockEntity<?> be, ProcessingRecipe<?, ?> recipe, boolean inputsUsed) {
        boolean certain = !recipe.getFluidResults().isEmpty();
        // Machines that run several recipe types (Edge Runner Mill) prefer one of them for the same input: any product will do.
        if (inputsUsed && be.productionRecipeTypes().size() > 1)
            return null;
        for (ProcessingOutput output : recipe.getRollableResults()) {
            if (output.getChance() < 1)
                continue;
            certain = true;
            int have = 0;
            for (int i = 0; i < be.outputInv.getSlots(); i++)
                if (be.outputInv.getStackInSlot(i).is(output.getStack().getItem()))
                    have += be.outputInv.getStackInSlot(i).getCount();
            if (have < output.getStack().getCount())
                return "wanted " + output.getStack() + ", got " + be.outputInv.getStackInSlot(0);
        }
        for (FluidStack fluid : recipe.getFluidResults()) {
            int have = 0;
            for (var tank : be.outputTanks)
                if (FluidStack.isSameFluid(tank.getFluid(), fluid))
                    have += tank.getFluidAmount();
            if (have < fluid.getAmount())
                return "wanted " + fluid + ", got " + have + " mB";
        }
        return certain || inputsUsed ? null : "the inputs were not used";
    }

    private static int inputCount(WorkshopMachineBlockEntity<?> be) {
        int count = 0;
        for (int i = 0; i < be.inputInv.getSlots(); i++)
            count += be.inputInv.getStackInSlot(i).getCount();
        return count;
    }

    /** An empty tag (a metal of a mod that is not installed): vanilla shows a barrier for it. */
    private static boolean unobtainable(Ingredient ingredient) {
        ItemStack[] items = ingredient.getItems();
        return items.length == 0 || items[0].is(Items.BARRIER);
    }

    private static void surround(ServerLevel level, BlockPos pos, Around around) {
        BlockState hot = CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER.get().defaultBlockState()
            .setValue(BlazeBurnerBlock.HEAT_LEVEL, BlazeBurnerBlock.HeatLevel.SEETHING).setValue(ExtremeBlazeBurnerBlock.ULTRA, true);
        BlockState cold = ColdPlates.COLD_PLATE.get().defaultBlockState().setValue(ColdPlateBlock.COLD, ColdLevel.ABSOLUTE);
        for (Direction side : Direction.values())
            level.setBlock(pos.relative(side), switch (around) {
                case HOT -> hot;
                case COLD -> cold;
                case MIXED -> side == Direction.DOWN ? hot : cold;
                case AIR -> Blocks.AIR.defaultBlockState();
            }, 2);
        // One side holds a running Vacuum Pump, for the machines that work in a vacuum.
        if (around != Around.AIR) {
            level.setBlock(pos.east(), Vacuums.PUMP.get().defaultBlockState(), 2);
            if (level.getBlockEntity(pos.east()) instanceof VacuumPumpBlockEntity pump)
                pump.setSpeed(RPM);
        }
    }
}

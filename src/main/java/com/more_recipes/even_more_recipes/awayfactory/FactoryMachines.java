package com.more_recipes.even_more_recipes.awayfactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.bulk_processing.BulkRecipeTypes;
import com.more_recipes.even_more_recipes.frontier.bench.BrassCraftingBenchBlockEntity;
import com.more_recipes.even_more_recipes.multiblocks.GrandMultiblockRecipe;
import com.more_recipes.even_more_recipes.multiblocks.GrandMultiblocks;
import com.more_recipes.even_more_recipes.multiblocks.MultiblockControllerBlockEntity;
import com.more_recipes.even_more_recipes.network.port.ProductionRecipes;
import com.more_recipes.even_more_recipes.parallel.assembly.AssemblyStationBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.fluids.drain.ItemDrainBlockEntity;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlockEntity;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.infrastructure.config.AllConfigs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import com.google.common.base.Suppliers;
import java.util.TreeMap;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * The machines standing in a factory's area: a signature (type, RPM, count) to notice changes, and which recipes they run how fast at
 * most. The speeds are upper bounds (whole-stack batches, no travel time): they only stop a factory from being measured faster than
 * its machines could ever run. A machine without a known time has no bound; its measured speed still counts.
 */
public final class FactoryMachines {

    /** Machines without a shaft whose recipes are found by {@link ProductionRecipes}. */
    public static final TagKey<Block> MACHINES = BlockTags.create(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "away_factory_machines"));

    /** Compressed, Parallel and Routed forms of Create's machines work on whole stacks or lanes: a generous bound for all of them. */
    private static final double TIER_FACTOR = 64;
    private static final Predicate<Recipe<?>> ANY = recipe -> true;

    /**
     * @param types recipe types it runs
     * @param filter which recipes of them
     * @param rate  runs of a recipe per tick, at most
     */
    public record Machine(List<RecipeType<?>> types, Predicate<Recipe<?>> filter, ToDoubleFunction<Recipe<?>> rate) {}

    public record Scan(Map<String, Integer> signature, Map<RecipeType<?>, List<Machine>> byType, int burners) {

        /** Runs of the recipe per tick that all machines here together could do; 0 if none can. */
        public double rate(RecipeType<?> type, Recipe<?> recipe) {
            double sum = 0;
            for (Machine machine : byType.getOrDefault(type, List.of()))
                if (machine.filter.test(recipe))
                    sum += machine.rate.applyAsDouble(recipe);
            return sum;
        }

        public boolean canRun(RecipeType<?> type, Recipe<?> recipe) {
            for (Machine machine : byType.getOrDefault(type, List.of()))
                if (machine.filter.test(recipe) && machine.rate.applyAsDouble(recipe) > 0)
                    return true;
            return false;
        }
    }

    /** Looks at the block entities of the area only, never at every block. Call it with every chunk of the area loaded. */
    public static Scan scan(ServerLevel level, BoundingBox area) {
        Map<String, Integer> signature = new TreeMap<>();
        Map<RecipeType<?>, List<Machine>> byType = new HashMap<>();
        int burners = 0;
        for (int x = area.minX() >> 4; x <= area.maxX() >> 4; x++)
            for (int z = area.minZ() >> 4; z <= area.maxZ() >> 4; z++)
                for (BlockEntity be : List.copyOf(level.getChunk(x, z).getBlockEntities().values())) {
                    if (be.isRemoved() || !area.isInside(be.getBlockPos()))
                        continue;
                    Machine machine = machine(level, be);
                    if (machine == null && !isPart(be))
                        continue;
                    String key = BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock()).toString();
                    if (be instanceof KineticBlockEntity kinetic)
                        key += "@" + Math.round(Math.abs(kinetic.getSpeed()));
                    signature.merge(key, 1, Integer::sum);
                    if (be instanceof BlazeBurnerBlockEntity burner && !burner.isCreative())
                        burners++;
                    if (machine != null)
                        for (RecipeType<?> type : machine.types)
                            byType.computeIfAbsent(type, t -> new ArrayList<>()).add(machine);
                }
        return new Scan(signature, byType, burners);
    }

    /** Not a recipe machine itself, but the factory works differently without it. */
    private static boolean isPart(BlockEntity be) {
        return be instanceof BasinBlockEntity || be instanceof BlazeBurnerBlockEntity
            || be instanceof KineticBlockEntity kinetic && kinetic.calculateStressApplied() > 0;
    }

    @Nullable
    private static Machine machine(ServerLevel level, BlockEntity be) {
        if (be instanceof WorkshopMachineBlockEntity<?> machine)
            return new Machine(machine.productionRecipeTypes(), ANY,
                recipe -> recipe instanceof ProcessingRecipe<?, ?> processing ? machine.maxRunsPerTick(processing) : 0);
        if (be instanceof MultiblockControllerBlockEntity controller) {
            String id = controller.def().id;
            return controller.isFormed() ? new Machine(List.of(GrandMultiblocks.RECIPE_TYPE.getType()),
                recipe -> recipe instanceof GrandMultiblockRecipe grand && grand.machine().equals(id), unknown()) : null;
        }
        float speed = be instanceof KineticBlockEntity kinetic ? Math.abs(kinetic.getSpeed()) : 0;
        double tier = BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock()).getNamespace().equals("create") ? 1 : TIER_FACTOR;
        if (be instanceof MillstoneBlockEntity)
            return kinetic(speed, List.of(AllRecipeTypes.MILLING.getType()), ANY,
                recipe -> tier * Mth.clamp(speed / 16, 1, 512) / duration(recipe, 100));
        if (be instanceof CrushingWheelControllerBlockEntity wheels)
            return new Machine(List.of(AllRecipeTypes.CRUSHING.getType(), AllRecipeTypes.MILLING.getType()), ANY,
                recipe -> wheels.crushingspeed == 0 ? 0 : tier * 64 * 20 / duration(recipe, 100));
        if (be instanceof SawBlockEntity)
            return kinetic(speed, List.of(AllRecipeTypes.CUTTING.getType(), RecipeType.STONECUTTING), ANY,
                recipe -> tier * 6 * Mth.clamp(speed / 24, 1, 128) / duration(recipe, 50));
        if (be instanceof MechanicalPressBlockEntity)
            return kinetic(speed, List.of(AllRecipeTypes.PRESSING.getType(), AllRecipeTypes.COMPACTING.getType(), RecipeType.CRAFTING),
                recipe -> !(recipe instanceof CraftingRecipe) || MechanicalPressBlockEntity.canCompress(recipe),
                recipe -> tier * (AllConfigs.server().recipes.bulkPressing.get() ? 64 : 1)
                    * Mth.lerp(Mth.clamp(speed / 512, 0, 1), 1, 60) / PressingBehaviour.CYCLE);
        if (be instanceof MechanicalMixerBlockEntity)
            return kinetic(speed, List.of(AllRecipeTypes.MIXING.getType(), RecipeType.CRAFTING),
                recipe -> !(recipe instanceof CraftingRecipe) || recipe instanceof ShapelessRecipe,
                recipe -> tier / 20);
        if (be instanceof DeployerBlockEntity)
            return kinetic(speed, List.of(AllRecipeTypes.DEPLOYING.getType(), AllRecipeTypes.ITEM_APPLICATION.getType(),
                AllRecipeTypes.SANDPAPER_POLISHING.getType()), ANY, recipe -> tier * Mth.clamp(speed * 2, 8, 512) / 1000);
        if (be instanceof MechanicalCrafterBlockEntity || be instanceof AssemblyStationBlockEntity
            || be instanceof BrassCraftingBenchBlockEntity)
            return kinetic(speed, List.of(AllRecipeTypes.MECHANICAL_CRAFTING.getType(), RecipeType.CRAFTING), ANY,
                recipe -> tier * Mth.clamp(speed, 4, 250) / 2000);
        if (be instanceof CrafterBlockEntity)
            return new Machine(List.of(RecipeType.CRAFTING), ANY, recipe -> 0.25);
        if (be instanceof SpoutBlockEntity)
            return new Machine(List.of(AllRecipeTypes.FILLING.getType()), ANY, recipe -> tier / SpoutBlockEntity.FILLING_TIME);
        if (be instanceof ItemDrainBlockEntity)
            return new Machine(List.of(AllRecipeTypes.EMPTYING.getType()), ANY, recipe -> tier / ItemDrainBlockEntity.FILLING_TIME);
        if (be instanceof EncasedFanBlockEntity)
            return kinetic(speed, FAN_TYPES.get(), ANY, unknown());
        if (be instanceof AbstractFurnaceBlockEntity) {
            RecipeType<?> type = be instanceof BlastFurnaceBlockEntity ? RecipeType.BLASTING
                : be instanceof SmokerBlockEntity ? RecipeType.SMOKING : RecipeType.SMELTING;
            return new Machine(List.of(type), ANY,
                recipe -> recipe instanceof AbstractCookingRecipe cooking ? 1.0 / Math.max(1, cooking.getCookingTime()) : 0);
        }
        // the rest: machines of ours and of other mods that say nothing about their time
        boolean shaft = be instanceof KineticBlockEntity kinetic && kinetic.calculateStressApplied() > 0;
        if (!shaft && !be.getBlockState().is(MACHINES))
            return null;
        List<RecipeType<?>> types = ProductionRecipes.typesFor(level, be.getBlockPos());
        if (types.isEmpty())
            return null;
        return shaft ? kinetic(speed, types, ANY, unknown()) : new Machine(types, ANY, unknown());
    }

    private static Machine kinetic(float speed, List<RecipeType<?>> types, Predicate<Recipe<?>> filter,
                                   ToDoubleFunction<Recipe<?>> rate) {
        return new Machine(types, filter, speed == 0 ? recipe -> 0 : rate);
    }

    private static ToDoubleFunction<Recipe<?>> unknown() {
        return recipe -> Double.POSITIVE_INFINITY;
    }

    private static int duration(Recipe<?> recipe, int fallback) {
        int time = recipe instanceof ProcessingRecipe<?, ?> processing ? processing.getProcessingDuration() : 0;
        return time > 0 ? time : fallback;
    }

    /** Create's fan types plus every bulk type of ours. */
    private static final Supplier<List<RecipeType<?>>> FAN_TYPES = Suppliers.memoize(() -> {
        List<RecipeType<?>> types = new ArrayList<>(List.of(AllRecipeTypes.SPLASHING.getType(), AllRecipeTypes.HAUNTING.getType(),
            RecipeType.SMELTING, RecipeType.BLASTING, RecipeType.SMOKING,
            BulkRecipeTypes.MELTING.getType(), BulkRecipeTypes.FLUXING.getType()));
        // a FanProcessingKit registers its fan type and its recipe type under one id
        for (ResourceLocation id : CreateBuiltInRegistries.FAN_PROCESSING_TYPE.keySet())
            BuiltInRegistries.RECIPE_TYPE.getOptional(id).ifPresent(type -> {
                if (!types.contains(type))
                    types.add(type);
            });
        return List.copyOf(types);
    });

    private FactoryMachines() {}
}

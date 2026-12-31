package com.more_recipes.even_more_recipes.network.port;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.bulk_processing.BulkRecipeTypes;
import com.more_recipes.even_more_recipes.industry3.frame.FrameControllerBlockEntity;
import com.more_recipes.even_more_recipes.industry3.frame.FrameRecipe;
import com.more_recipes.even_more_recipes.industry3.frame.Frames;
import com.more_recipes.even_more_recipes.multiblocks.GrandMultiblockRecipe;
import com.more_recipes.even_more_recipes.multiblocks.GrandMultiblocks;
import com.more_recipes.even_more_recipes.multiblocks.HatchRole;
import com.more_recipes.even_more_recipes.multiblocks.MultiblockControllerBlockEntity;
import com.more_recipes.even_more_recipes.multiblocks.MultiblockHatchBlockEntity;
import com.more_recipes.even_more_recipes.ore_processing.centrifuge.CentrifugeBlockEntity;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveBlockEntity;
import com.more_recipes.even_more_recipes.ore_processing.flotation.FlotationCellBlockEntity;
import com.more_recipes.even_more_recipes.parallel.ParallelPartBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Which recipes the machine behind a Production Port can run. Create's machines (and ours, which subclass them)
 * are recognised by class; a basin or depot by the press or mixer two blocks above it, as Create links them.
 * Any other block entity is offered its own mod's recipe types (a Mekanism machine gets Mekanism's types).
 * <p>
 * Only item ingredients are requested: packages carry items, so fluids must be piped in.
 */
public final class ProductionRecipes {

    /** {@code count} items matching {@code ingredient} per craft. */
    public record Need(Ingredient ingredient, int count) {}

    /** A recipe that makes the port's target, with its item needs per craft and every item it can output. */
    public record Candidate(ResourceLocation id, RecipeType<?> type, List<Need> needs, List<ItemStack> outputs,
                            List<SizedFluidIngredient> fluidNeeds) {

        public boolean isOutput(ItemStack stack) {
            for (ItemStack output : outputs)
                if (ItemStack.isSameItem(output, stack))
                    return true;
            return false;
        }
    }

    /** The recipe types the machine at {@code pos} runs, most specific first. Empty if it isn't a machine. */
    public static List<RecipeType<?>> typesFor(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null)
            return List.of();
        if (be instanceof MillstoneBlockEntity)
            return List.of(AllRecipeTypes.MILLING.getType());
        if (be instanceof CrushingWheelControllerBlockEntity)
            return List.of(AllRecipeTypes.CRUSHING.getType(), AllRecipeTypes.MILLING.getType());
        if (be instanceof SawBlockEntity)
            return List.of(AllRecipeTypes.CUTTING.getType());
        if (be instanceof BasinBlockEntity) {
            BlockEntity operator = operator(level, pos);
            if (operator instanceof MechanicalPressBlockEntity)
                return List.of(AllRecipeTypes.COMPACTING.getType());
            if (operator instanceof MechanicalMixerBlockEntity)
                return List.of(AllRecipeTypes.MIXING.getType());
            return List.of();
        }
        if (be instanceof DepotBlockEntity)
            return operator(level, pos) instanceof MechanicalPressBlockEntity
                ? List.of(AllRecipeTypes.PRESSING.getType()) : List.of();
        if (be instanceof CentrifugeBlockEntity)
            return List.of(BulkRecipeTypes.CENTRIFUGING.getType());
        if (be instanceof FlotationCellBlockEntity)
            return List.of(BulkRecipeTypes.FLOTATION.getType());
        if (be instanceof AutoclaveBlockEntity)
            return List.of(BulkRecipeTypes.AUTOCLAVING.getType());
        if (be instanceof com.more_recipes.even_more_recipes.utility_alloys.hearth.AlloyHearthBlockEntity)
            return List.of(com.more_recipes.even_more_recipes.utility_alloys.UtilityAlloys.ALLOYING.getType());
        if (be instanceof com.more_recipes.even_more_recipes.utility_alloys.quench.TemperingBathBlockEntity)
            return List.of(com.more_recipes.even_more_recipes.utility_alloys.UtilityAlloys.TEMPERING.getType());
        if (be instanceof com.more_recipes.even_more_recipes.industry.crucible.CrucibleBlockEntity)
            return List.of(com.more_recipes.even_more_recipes.industry.crucible.Crucibles.SMELTING.getType());
        if (be instanceof com.more_recipes.even_more_recipes.industry.distillation.DistillationColumnBlockEntity)
            return List.of(com.more_recipes.even_more_recipes.industry.distillation.Distillation.DISTILLING.getType());
        // Every Workshop machine names its own recipe type(s).
        if (be instanceof WorkshopMachineBlockEntity<?> machine)
            return machine.productionRecipeTypes();
        if (be instanceof com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvenBlockEntity)
            return List.of(com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvens.COKING.getType());
        if (be instanceof BlastFurnaceBlockEntity)
            return List.of(RecipeType.BLASTING);
        if (be instanceof SmokerBlockEntity)
            return List.of(RecipeType.SMOKING);
        if (be instanceof FurnaceBlockEntity)
            return List.of(RecipeType.SMELTING);

        ResourceLocation typeId = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType());
        if (typeId == null || typeId.getNamespace().equals("minecraft") || typeId.getNamespace().equals("create"))
            return List.of();
        String namespace = typeId.getNamespace();
        return BuiltInRegistries.RECIPE_TYPE.entrySet().stream()
            .filter(e -> e.getKey().location().getNamespace().equals(namespace))
            .sorted(Comparator.comparing(e -> e.getKey().location()))
            .<RecipeType<?>>map(Map.Entry::getValue)
            .toList();
    }

    /**
     * What a port can run at a block: the recipe types, a filter within them (Frame and Grand Multiblock recipes share
     * one type and name their machine) and whether the block takes ingredients (a Grand output hatch only gives items).
     */
    public record Resolved(List<RecipeType<?>> types, Predicate<Recipe<?>> filter, boolean takesInput) {
        public static final Resolved NONE = new Resolved(List.of(), r -> false, true);
    }

    /**
     * {@link #typesFor} and, when {@code extended} (a Line Feeder), the framework machines too: a Frame controller
     * (Industry III) runs its own {@code frame_processing} recipes, and a Grand Multiblock item hatch stands for its
     * controller's {@code grand_multiblock} recipes (an output hatch only gives items). Industry IV machines are
     * Workshop machines and need nothing extra.
     */
    public static Resolved resolve(Level level, BlockPos pos, boolean extended) {
        if (extended) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof FrameControllerBlockEntity frame) {
                String machine = frame.machine().id();
                return new Resolved(List.of(Frames.PROCESSING.getType()),
                    r -> r instanceof FrameRecipe recipe && recipe.machine().equals(machine), true);
            }
            if (be instanceof MultiblockHatchBlockEntity hatch && hatch.role.acceptsItems()) {
                MultiblockControllerBlockEntity controller = hatch.controller();
                if (controller == null || !controller.isFormed())
                    return Resolved.NONE;
                String machine = controller.def().id;
                return new Resolved(List.of(GrandMultiblocks.RECIPE_TYPE.getType()),
                    r -> r instanceof GrandMultiblockRecipe recipe && recipe.machine().equals(machine),
                    hatch.role == HatchRole.ITEM_INPUT);
            }
        }
        return new Resolved(typesFor(level, pos), r -> true, true);
    }

    /** The machine two blocks above a basin or depot (a Parallel machine's side lane resolves to its master). */
    @Nullable
    private static BlockEntity operator(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos.above(2));
        return be instanceof ParallelPartBlockEntity part ? part.master() : be;
    }

    /** Every recipe of {@code types} with {@code target} among its outputs, by type then id. */
    public static List<Candidate> candidates(Level level, List<RecipeType<?>> types, ItemStack target) {
        return candidates(level, types, r -> true, target);
    }

    /** As above, keeping only the recipes {@code filter} accepts. */
    public static List<Candidate> candidates(Level level, List<RecipeType<?>> types, Predicate<Recipe<?>> filter,
                                             ItemStack target) {
        List<Candidate> result = new ArrayList<>();
        if (target.isEmpty())
            return result;
        for (RecipeType<?> type : types) {
            List<Candidate> ofType = new ArrayList<>();
            for (RecipeHolder<?> holder : allOf(level, type)) {
                if (!filter.test(holder.value()))
                    continue;
                List<ItemStack> outputs = outputs(level, holder.value());
                if (outputs.stream().noneMatch(o -> ItemStack.isSameItem(o, target)))
                    continue;
                // No item ingredients (a Centrifuge recipe is fluid only) is fine: the port orders nothing and
                // only packs the outputs.
                List<SizedFluidIngredient> fluids = holder.value() instanceof ProcessingRecipe<?, ?> processing
                    ? List.copyOf(processing.getFluidIngredients()) : List.of();
                ofType.add(new Candidate(holder.id(), type, needs(holder.value()), outputs, fluids));
            }
            ofType.sort(Comparator.comparing(Candidate::id));
            result.addAll(ofType);
        }
        return result;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<RecipeHolder<?>> allOf(Level level, RecipeType<?> type) {
        return (List) level.getRecipeManager().getAllRecipesFor((RecipeType) type);
    }

    private static List<ItemStack> outputs(Level level, Recipe<? extends RecipeInput> recipe) {
        if (recipe instanceof ProcessingRecipe<?, ?> processing)
            return processing.getRollableResultsAsItemStacks().stream().filter(s -> !s.isEmpty()).toList();
        ItemStack result = recipe.getResultItem(level.registryAccess());
        return result.isEmpty() ? List.of() : List.of(result);
    }

    /** The recipe's item ingredients, identical ones merged into a count. */
    private static List<Need> needs(Recipe<? extends RecipeInput> recipe) {
        Map<String, Need> merged = new LinkedHashMap<>();
        for (Ingredient ingredient : recipe.getIngredients()) {
            if (ingredient.isEmpty())
                continue;
            String key = key(ingredient);
            Need existing = merged.get(key);
            merged.put(key, new Need(ingredient, existing == null ? 1 : existing.count() + 1));
        }
        return List.copyOf(merged.values());
    }

    private static String key(Ingredient ingredient) {
        return java.util.Arrays.stream(ingredient.getItems())
            .map(s -> BuiltInRegistries.ITEM.getKey(s.getItem()) + s.getComponentsPatch().toString())
            .sorted()
            .collect(Collectors.joining(","));
    }

    private ProductionRecipes() {}
}

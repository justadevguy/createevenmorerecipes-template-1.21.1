package com.more_recipes.even_more_recipes.workshop.machine.kit;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * The recipe of a {@link MachineKit} machine. Its limits follow from the machine's layout: up to 9 item entries (0 without input
 * slots), 1 fluid in per input tank, 2 item results, 1 fluid result per output tank. Heat ({@code heat_requirement} or
 * {@code "ultra": true}) and {@code "cold"} only when the layout asks for them.
 */
public final class KitRecipe extends ProcessingRecipe<SingleRecipeInput, KitParams> {

    public static final int MAX_ITEMS = 9;
    /** Item results; with the output tanks at most 6, the cells of the JEI page. */
    public static final int MAX_RESULTS = 4;

    private final MachineLayout layout;

    public KitRecipe(WorkshopRecipeType type, KitParams params, MachineLayout layout) {
        super(type, params);
        this.layout = layout;
    }

    static RecipeSerializer<KitRecipe> serializer(ProcessingRecipe.Factory<KitParams, KitRecipe> factory) {
        MapCodec<KitRecipe> codec = ProcessingRecipe.codec(factory, KitParams.CODEC);
        StreamCodec<RegistryFriendlyByteBuf, KitRecipe> streamCodec = ProcessingRecipe.streamCodec(factory, KitParams.STREAM_CODEC);
        return new RecipeSerializer<>() {
            @Override
            public MapCodec<KitRecipe> codec() {
                return codec;
            }

            @Override
            public StreamCodec<RegistryFriendlyByteBuf, KitRecipe> streamCodec() {
                return streamCodec;
            }
        };
    }

    /** Needs an Ultra-heated burner (Extreme Blaze Burner or Oxy-Hydrogen Burner). */
    public boolean ultra() {
        return params.ultra;
    }

    /** The Cold Plate level it needs on any side, NONE for none. */
    public ColdLevel cold() {
        return params.cold;
    }

    boolean heatSatisfied(AutoclaveHeat heat) {
        return ultra() ? heat.ultra() : heat.satisfies(requiredHeat);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !ingredients.isEmpty() && ingredients.get(0).test(input.item());
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty() && layout.inputTankCapacity() == 0)
            errors.add("Needs at least one item ingredient.");
        if (ultra() && !layout.heated())
            errors.add("\"ultra\" needs a machine with heat.");
        if (cold() != ColdLevel.NONE && !layout.cooled())
            errors.add("\"cold\" needs a machine with cold.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return layout.inputSlots() > 0 ? MAX_ITEMS : 0;
    }

    @Override
    protected int getMaxOutputCount() {
        return MAX_RESULTS;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return (layout.inputTankCapacity() > 0 ? 1 : 0) + (layout.secondTankCapacity() > 0 ? 1 : 0);
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return layout.outputTanks();
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    /** Heat comes from the block below ({@link MachineLayout#withHeat}). */
    @Override
    protected boolean canRequireHeat() {
        return layout.heated();
    }
}

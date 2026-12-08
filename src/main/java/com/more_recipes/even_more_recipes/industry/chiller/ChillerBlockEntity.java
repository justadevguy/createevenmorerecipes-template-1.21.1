package com.more_recipes.even_more_recipes.industry.chiller;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Cryo Chiller: freezes water into ice, ice into packed and blue ice, makes Coolant from Distilled Water and
 * Packed Ice, quenches Red-hot Steel Sheets in Coolant into Hardened Steel and cools lava into obsidian. Two input
 * slots, a 4000 mB input tank (only fluids a recipe uses), a 9 slot output buffer and one 4000 mB output tank. Several
 * recipes share a fluid (water makes ice, or feeds an ice recipe), so recipes with more ingredients are tried first.
 */
public class ChillerBlockEntity extends WorkshopMachineBlockEntity<ChillingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 9).withInputTank(4000).withOutputTanks(1, 4000);

    /** Recipes in the order the chiller tries them, for one recipe manager (static: the same for every chiller). */
    private record Sorted(RecipeManager manager, List<RecipeHolder<ChillingRecipe>> recipes) {}

    private static volatile @Nullable Sorted sorted;

    /** Compressed: 2 input slots, 18 outputs, 32000 mB tanks, 16 runs per cycle (2x speed and 8x stress from the flag). */
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    public ChillerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, false);
    }

    public ChillerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Chillers.CHILLING;
    }

    /** Most ingredients first (so a held Ice and water make Packed Ice, not another Ice), then by id. */
    @Override
    protected List<RecipeHolder<ChillingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Sorted cached = sorted;
        if (cached == null || cached.manager() != manager) {
            List<RecipeHolder<ChillingRecipe>> all = new ArrayList<>(super.recipes());
            all.sort(Comparator
                .comparingInt((RecipeHolder<ChillingRecipe> holder) -> -(holder.value().getIngredients().size()
                    + holder.value().getFluidIngredients().size()))
                .thenComparing(holder -> holder.id().toString()));
            cached = new Sorted(manager, List.copyOf(all));
            sorted = cached;
        }
        return cached.recipes();
    }

    /** Frost drifting off the vessel while it runs. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(3) != 0)
            return;
        double angle = random.nextDouble() * Math.PI * 2;
        double x = worldPosition.getX() + 0.5 + Math.cos(angle) * 0.38;
        double z = worldPosition.getZ() + 0.5 + Math.sin(angle) * 0.38;
        level.addParticle(ParticleTypes.SNOWFLAKE, x, worldPosition.getY() + 0.7 + random.nextDouble() * 0.2, z,
            Math.cos(angle) * 0.02, -0.01, Math.sin(angle) * 0.02);
    }
}

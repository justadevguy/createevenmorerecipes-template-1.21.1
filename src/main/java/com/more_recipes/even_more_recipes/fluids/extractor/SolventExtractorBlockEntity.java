package com.more_recipes.even_more_recipes.fluids.extractor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Solvent Extractor (and Compressed Solvent Extractor): kinetic (8 SU/RPM, Compressed 64), 2 input slots,
 * 4000 mB solvent tank, 9 output slots, 1 output tank (2000 mB). An optional Heated burner below grants x{@value #HEAT_BOOST}
 * extraction speed.
 */
public class SolventExtractorBlockEntity extends WorkshopMachineBlockEntity<SolventExtractingRecipe> implements HeatDemander {

    public static final double STRESS_IMPACT = 8;
    public static final float HEAT_BOOST = 1.5f;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 9).withInputTank(4000).withOutputTanks(1, 2000);
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    private record Sorted(RecipeManager manager, List<RecipeHolder<SolventExtractingRecipe>> recipes) {}
    private static volatile @Nullable Sorted sorted;

    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean heatScanRequested = true;

    public SolventExtractorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return SolventExtractors.SOLVENT_EXTRACTING;
    }

    @Override
    protected List<RecipeHolder<SolventExtractingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Sorted cached = sorted;
        if (cached == null || cached.manager() != manager) {
            List<RecipeHolder<SolventExtractingRecipe>> all = new ArrayList<>(super.recipes());
            all.sort(Comparator
                .comparingInt((RecipeHolder<SolventExtractingRecipe> holder) -> -(holder.value().getIngredients().size()
                    + holder.value().getFluidIngredients().size()))
                .thenComparing(holder -> holder.id().toString()));
            cached = new Sorted(manager, List.copyOf(all));
            sorted = cached;
        }
        return cached.recipes();
    }

    public void requestHeatScan() {
        heatScanRequested = true;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        heatScanRequested = true;
    }

    @Override
    public void tick() {
        if (level != null && !level.isClientSide && heatScanRequested) {
            heatScanRequested = false;
            heat = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
        }
        super.tick();
    }

    @Override
    protected float speedMultiplier() {
        float base = super.speedMultiplier();
        return heat.satisfies(HeatCondition.HEATED) ? base * HEAT_BOOST : base;
    }

    @Override
    public HeatCondition heatDemand() {
        return state() == State.RUNNING ? HeatCondition.HEATED : HeatCondition.NONE;
    }

    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(4) != 0)
            return;
        level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 0.9,
            worldPosition.getZ() + 0.5, 0, 0.02, 0);
    }
}

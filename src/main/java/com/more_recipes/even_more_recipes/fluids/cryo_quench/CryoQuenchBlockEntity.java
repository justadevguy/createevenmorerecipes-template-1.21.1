package com.more_recipes.even_more_recipes.fluids.cryo_quench;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.cold.ColdDemander;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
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
 * The Cryo-Quench Chamber (and Compressed Cryo-Quench Chamber): kinetic (8 SU/RPM, Compressed 64), 2 input slots,
 * 4000 mB cryo input tank, 9 output slots, 1 output tank (2000 mB). An adjacent Cold Plate at FROZEN or CRYOGENIC
 * grants x{@value #COLD_BOOST} processing speed.
 */
public class CryoQuenchBlockEntity extends WorkshopMachineBlockEntity<CryoQuenchingRecipe> implements ColdDemander {

    public static final double STRESS_IMPACT = 8;
    public static final float COLD_BOOST = 1.5f;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 9).withInputTank(4000).withOutputTanks(1, 2000);
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    private record Sorted(RecipeManager manager, List<RecipeHolder<CryoQuenchingRecipe>> recipes) {}
    private static volatile @Nullable Sorted sorted;

    private ColdLevel cold = ColdLevel.NONE;
    private boolean coldScanRequested = true;

    public CryoQuenchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return CryoQuenches.CRYO_QUENCHING;
    }

    @Override
    protected List<RecipeHolder<CryoQuenchingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Sorted cached = sorted;
        if (cached == null || cached.manager() != manager) {
            List<RecipeHolder<CryoQuenchingRecipe>> all = new ArrayList<>(super.recipes());
            all.sort(Comparator
                .comparingInt((RecipeHolder<CryoQuenchingRecipe> holder) -> -(holder.value().getIngredients().size()
                    + holder.value().getFluidIngredients().size()))
                .thenComparing(holder -> holder.id().toString()));
            cached = new Sorted(manager, List.copyOf(all));
            sorted = cached;
        }
        return cached.recipes();
    }

    public void requestColdScan() {
        coldScanRequested = true;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        coldScanRequested = true;
    }

    @Override
    public void tick() {
        if (level != null && !level.isClientSide && coldScanRequested) {
            coldScanRequested = false;
            cold = ColdLevel.around(level, worldPosition);
        }
        super.tick();
    }

    @Override
    protected float speedMultiplier() {
        float base = super.speedMultiplier();
        return cold.satisfies(ColdLevel.FROZEN) ? base * COLD_BOOST : base;
    }

    @Override
    public ColdLevel coldDemand() {
        return state() == State.RUNNING ? ColdLevel.FROZEN : ColdLevel.NONE;
    }

    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(3) != 0)
            return;
        double angle = random.nextDouble() * Math.PI * 2;
        level.addParticle(ParticleTypes.SNOWFLAKE, worldPosition.getX() + 0.5 + Math.cos(angle) * 0.35,
            worldPosition.getY() + 0.8, worldPosition.getZ() + 0.5 + Math.sin(angle) * 0.35, 0, 0.015, 0);
    }
}

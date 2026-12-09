package com.more_recipes.even_more_recipes.industry.chiller;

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
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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
public class ChillerBlockEntity extends WorkshopMachineBlockEntity<ChillingRecipe> implements ColdDemander {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 9).withInputTank(4000).withOutputTanks(1, 4000);

    /** Recipes in the order the chiller tries them, for one recipe manager (static: the same for every chiller). */
    private record Sorted(RecipeManager manager, List<RecipeHolder<ChillingRecipe>> recipes) {}

    private static volatile @Nullable Sorted sorted;

    /** Compressed: 2 input slots, 18 outputs, 32000 mB tanks, 16 runs per cycle (2x speed and 8x stress from the flag). */
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    /** The best Cold Plate on the 6 sides, cached (server). */
    private ColdLevel cold = ColdLevel.NONE;
    private boolean coldScanRequested = true;
    /** The cold the current recipe needs (synced, for the goggles and the Display Source). */
    private ColdLevel coldNeeded = ColdLevel.NONE;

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

    // ---- Cold ---------------------------------------------------------------------------------------------------

    /** The cold of the Cold Plates around the chiller, as last scanned (server). */
    public ColdLevel cold() {
        return cold;
    }

    /** The cold the current recipe needs (on the client: as of the last sync). */
    public ColdLevel coldNeeded() {
        return level != null && level.isClientSide ? coldNeeded : currentRecipe == null ? ColdLevel.NONE : currentRecipe.cold();
    }

    /** Asks for a new look at the plates around (a neighbour changed). Done on the next tick. */
    public void requestColdScan() {
        coldScanRequested = true;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        coldScanRequested = true;
    }

    @Override
    public ColdLevel coldDemand() {
        return currentRecipe == null || super.state() != State.RUNNING ? ColdLevel.NONE : currentRecipe.cold();
    }

    private boolean coldMet(ChillingRecipe recipe) {
        return cold.satisfies(recipe.cold());
    }

    /** The inputs match, and the cold is met, or no other recipe the inputs match could run instead. */
    @Override
    protected boolean matches(ChillingRecipe recipe) {
        if (!super.matches(recipe))
            return false;
        if (coldMet(recipe))
            return true;
        for (RecipeHolder<ChillingRecipe> holder : recipes()) {
            ChillingRecipe other = holder.value();
            if (other != recipe && coldMet(other) && super.matches(other))
                return false;
        }
        return true;
    }

    @Override
    public void tick() {
        if (level != null && !level.isClientSide) {
            if (coldScanRequested) {
                coldScanRequested = false;
                ColdLevel found = ColdLevel.around(level, worldPosition);
                if (found != cold) {
                    cold = found;
                    markDirty();
                }
            }
            // A finished cycle waiting for room must not complete while the cold is missing.
            if (currentRecipe != null && !coldMet(currentRecipe))
                progress = Math.min(progress, processingTime(currentRecipe) - 1);
        }
        super.tick();
    }

    /** No progress without the recipe's cold. */
    @Override
    protected float speedMultiplier() {
        return currentRecipe != null && !coldMet(currentRecipe) ? 0 : super.speedMultiplier();
    }

    @Override
    public State state() {
        State state = super.state();
        if (state == State.RUNNING && level != null && !level.isClientSide && currentRecipe != null && !coldMet(currentRecipe))
            return State.NEEDS_HEAT;
        return state;
    }

    @Override
    protected MutableComponent needsHeatText() {
        return Component.translatable("createevenmorerecipes.chiller.needs_cold",
            Component.translatable("createevenmorerecipes.cold." + coldNeeded().key()));
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (clientPacket)
            compound.putInt("ColdNeeded", coldNeeded().ordinal());
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (clientPacket)
            coldNeeded = ColdLevel.byOrdinal(compound.getInt("ColdNeeded"));
        coldScanRequested = true;
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (coldNeeded() != ColdLevel.NONE)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.chiller.recipe_cold",
                Component.translatable("createevenmorerecipes.cold." + coldNeeded().key())))
                .withStyle(net.minecraft.ChatFormatting.AQUA));
        return true;
    }
}

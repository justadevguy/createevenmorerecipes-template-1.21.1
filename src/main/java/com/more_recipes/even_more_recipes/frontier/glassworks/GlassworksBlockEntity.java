package com.more_recipes.even_more_recipes.frontier.glassworks;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The Glassworks (Frontier, Brass tier) and the Compressed Glassworks: a glass-blowing furnace on the Workshop machine
 * base ({@link WorkshopMachineBlockEntity}: speed |RPM| / 16, runs per cycle, stall rule, capabilities, output buffer,
 * goggles). Its shaft runs through two opposite sides ({@link HorizontalAxisKineticBlock}), so there is no shaft
 * below, where its heater sits.
 * <p>
 * <b>Heat</b>: each recipe names the heat it needs ({@code heat_requirement}: Heated for everything but fulgurite,
 * Superheated for that). Without that heat directly below (Blaze Burner, Lava Heater, Coke Firebox, ...) the
 * recipe makes no progress and consumes nothing ({@link State#NEEDS_HEAT}). It is a {@link HeatDemander}, so a Lava
 * Heater under it burns lava only while it has work.
 * <p>
 * <b>Which recipe</b>: one input can make several things (glass: panes, bottles, framed glass). The filter on top
 * picks the result; with no filter the recipe with the most different ingredients is tried first (so 8 glass and a dye
 * make stained glass, not panes), then by recipe id (glass makes panes first). Two input slots, nine output slots, a
 * 1000 mB input tank (nothing uses it yet, but a data pack's recipe may: one fluid ingredient). The Compressed version
 * has 2x speed, 32 runs per cycle, 18 output slots and an 8000 mB tank.
 */
public class GlassworksBlockEntity extends WorkshopMachineBlockEntity<GlassblowingRecipe> implements HeatDemander {

    /** Stress per RPM; the Compressed Glassworks has 8x. */
    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 9).withInputTank(1000).withMaxRuns(8);
    /** 8000 mB tank, 18 output slots, up to 32 runs per cycle (and, from the flag, 2x speed). */
    public static final MachineLayout COMPRESSED_LAYOUT = new MachineLayout(2, 18, 8000, 0, 0, 32, 0);

    /** Recipes in the order the Glassworks tries them, for one recipe manager (shared by every Glassworks). */
    private record Sorted(RecipeManager manager, List<RecipeHolder<GlassblowingRecipe>> recipes) {}

    private static volatile @Nullable Sorted sorted;

    // No initialiser: addBehaviours runs inside the super constructor.
    private FilteringBehaviour filtering;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean heatScanRequested = true;

    public GlassworksBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Glassworks.GLASSBLOWING;
    }

    // ---- Filter and recipes -------------------------------------------------------------------------------------

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP))
            .withCallback(filter -> filterChanged());
        behaviours.add(filtering);
        super.addBehaviours(behaviours);
    }

    /** A new filter: forget the current recipe and search again (re-storing a slot is what flags the inputs as changed). */
    private void filterChanged() {
        currentRecipe = null;
        progress = 0;
        if (inputInv != null && inputInv.getSlots() > 0)
            inputInv.setStackInSlot(0, inputInv.getStackInSlot(0));
    }

    public ItemStack filter() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }

    @Override
    protected boolean matches(GlassblowingRecipe recipe) {
        return makesFilter(recipe) && super.matches(recipe);
    }

    /** True if the filter is empty or it passes the recipe's first result. */
    private boolean makesFilter(GlassblowingRecipe recipe) {
        if (filtering == null || filtering.getFilter().isEmpty())
            return true;
        List<ProcessingOutput> results = recipe.getRollableResults();
        return !results.isEmpty() && filtering.test(results.get(0).getStack());
    }

    /** Most different ingredients first (the fluid counts, so Molten Glass panes beat plain ones), then by id, so "the first match" is the same everywhere. */
    @Override
    protected List<RecipeHolder<GlassblowingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Sorted cached = sorted;
        if (cached == null || cached.manager() != manager) {
            List<RecipeHolder<GlassblowingRecipe>> all = new ArrayList<>(super.recipes());
            all.sort(Comparator.<RecipeHolder<GlassblowingRecipe>>comparingInt(holder -> -holder.value().kinds() - holder.value().getFluidIngredients().size())
                .thenComparing(holder -> holder.id().toString()));
            cached = new Sorted(manager, List.copyOf(all));
            sorted = cached;
        }
        return cached.recipes();
    }

    /** Fluids from every side but the shaft's two and the bottom (where the heater is). */
    @Override
    public @Nullable IFluidHandler fluidHandler(@Nullable Direction side) {
        if (side != null && side.getAxis() == getBlockState().getValue(HorizontalAxisKineticBlock.HORIZONTAL_AXIS))
            return null;
        return super.fluidHandler(side);
    }

    // ---- Heat ---------------------------------------------------------------------------------------------------

    /** The heat under the Glassworks as last scanned (synced to the client). */
    public AutoclaveHeat heat() {
        return heat;
    }

    /** The heat the current recipe needs (NONE while there is no recipe). */
    private HeatCondition neededHeat() {
        return currentRecipe == null ? HeatCondition.NONE : currentRecipe.getRequiredHeat();
    }

    /** True if the heater below gives the heat the current recipe needs (always, while there is no recipe). */
    public boolean heatOk() {
        return heat.satisfies(neededHeat());
    }

    /** Asks for a new look at the heater below (a neighbour changed). Done on the next tick. */
    public void requestHeatScan() {
        heatScanRequested = true;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        heatScanRequested = true;
    }

    private void scanHeat() {
        AutoclaveHeat found = holdHeat(AutoclaveHeat.of(level.getBlockState(worldPosition.below())));
        if (found.equals(heat))
            return;
        heat = found;
        markDirty();
    }

    /** A Lava Heater under the Glassworks burns lava only while this says what the recipe needs: when there is work and it turns. */
    @Override
    public HeatCondition heatDemand() {
        if (currentRecipe == null || stalled || workingSpeed() == 0)
            return HeatCondition.NONE;
        return currentRecipe.getRequiredHeat();
    }

    // ---- Processing ---------------------------------------------------------------------------------------------

    @Override
    protected float speedMultiplier() {
        return heatOk() ? super.speedMultiplier() : 0;
    }

    @Override
    public void tick() {
        if (level != null && !level.isClientSide) {
            if (heatScanRequested) {
                heatScanRequested = false;
                scanHeat();
            }
            // A finished cycle that was waiting for room (or heat) must not complete while the heat is missing.
            if (currentRecipe != null && !heatOk())
                progress = Math.min(progress, processingTime(currentRecipe) - 1);
        }
        super.tick();
    }

    @Override
    public State state() {
        State state = super.state();
        if (state == State.RUNNING && level != null && !level.isClientSide && !heatOk())
            return State.NEEDS_HEAT;
        return state;
    }

    @Override
    protected MutableComponent needsHeatText() {
        return Component.translatable(neededHeat() == HeatCondition.SUPERHEATED
            ? "createevenmorerecipes.glassworks.needs_superheated" : "createevenmorerecipes.glassworks.needs_heated");
    }

    @Override
    protected void onRunsCompleted(GlassblowingRecipe recipe, int runs) {
        if (level == null)
            return;
        machineSound(SoundEvents.BLASTFURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.5f,
            0.9f + level.random.nextFloat() * 0.2f);
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    /** Sparks and smoke out of the two glory holes while it works. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(compressed ? 3 : 5) != 0)
            return;
        // The glory holes are on the two sides that are not on the shaft.
        Direction.Axis shaft = getBlockState().getValue(HorizontalAxisKineticBlock.HORIZONTAL_AXIS);
        Direction.Axis other = shaft == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
        Direction side = Direction.get(random.nextBoolean() ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE, other);
        double x = worldPosition.getX() + 0.5 + side.getStepX() * 0.55 + (shaft == Direction.Axis.X ? (random.nextDouble() - 0.5) * 0.4 : 0);
        double z = worldPosition.getZ() + 0.5 + side.getStepZ() * 0.55 + (shaft == Direction.Axis.Z ? (random.nextDouble() - 0.5) * 0.4 : 0);
        double y = worldPosition.getY() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
        level.addParticle(random.nextInt(3) == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.SMALL_FLAME, x, y, z,
            side.getStepX() * 0.02, 0.01, side.getStepZ() * 0.02);
    }

    // ---- Block entity plumbing ----------------------------------------------------------------------------------

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        HeatLevel[] levels = HeatLevel.values();
        heat = new AutoclaveHeat(levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        heatScanRequested = true;
        super.read(compound, registries, clientPacket);
    }

    /** Goggles: the base's name, state, tank and stress, then the heat under it and what it is set to make. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.crucible.heat",
            Component.translatable("createevenmorerecipes.crucible.heat." + heat.key())))
            .withStyle(heat.satisfies(HeatCondition.HEATED) ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        ItemStack filter = filter();
        tooltip.add(Component.literal("    ").append(filter.isEmpty()
            ? Component.translatable("createevenmorerecipes.glassworks.any").withStyle(ChatFormatting.GRAY)
            : Component.translatable("createevenmorerecipes.glassworks.making", filter.getHoverName()).withStyle(ChatFormatting.AQUA)));
        return true;
    }
}

package com.more_recipes.even_more_recipes.fabrication.caster;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Die Caster: a kinetic casting machine, turned by a shaft on top, that only works on <b>Ultra</b> heat (an Ultra
 * Extreme Blaze Burner directly below). A 4000 mB input tank takes the molten metal of a {@code die_casting} recipe, two
 * input slots take its items (an Andesite for the Shaft's alloy, a Barrel, a torch...), a 9 slot buffer holds the parts.
 * <p>
 * Many recipes share inputs (Andesite + molten iron is a Shaft, an Andesite Casing, a Funnel or a Tunnel), so the
 * <b>filter</b> slot (on any side face) picks the product; with an empty filter the first matching recipe runs, those
 * that need items before the fluid-only ones (so an Anvil never pre-empts a Shaft), then by recipe id.
 * <p>
 * It sits on the Workshop machine base and reads its heat like the Pressure Forge ({@link AutoclaveHeat}). Without
 * Ultra heat the state is {@link State#NEEDS_HEAT}: no progress, nothing consumed. Progress per tick is |RPM| / 64, so
 * {@code processing_time} (default {@value #DEFAULT_CAST_TIME}) is in ticks at 64 RPM.
 */
public class DieCasterBlockEntity extends WorkshopMachineBlockEntity<CastingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 16;
    public static final int TANK_CAPACITY = 4000;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 9).withInputTank(TANK_CAPACITY);
    /** {@code processing_time} is in ticks at this speed. */
    public static final float CAST_RPM = 64;
    public static final int DEFAULT_CAST_TIME = 100;
    /** The Shaft advancement: this many shafts in one cast. */
    private static final int TEN_SHAFTS = 10;

    /** Recipes in the order the caster tries them, for one recipe manager (static: the same for every caster). */
    private record Sorted(RecipeManager manager, List<RecipeHolder<CastingRecipe>> recipes) {}

    private static volatile @Nullable Sorted sorted;

    // No initialiser: addBehaviours runs inside the super constructor.
    private FilteringBehaviour filtering;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean heatScanRequested = true;

    public DieCasterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return DieCasters.DIE_CASTING;
    }

    // ---- Filter -------------------------------------------------------------------------------------------------

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        // The shaft is on top and the burner below, so the slot goes on the side faces.
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side.getAxis().isHorizontal()))
            .forRecipes()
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
    protected boolean matches(CastingRecipe recipe) {
        return makesFilter(recipe) && super.matches(recipe);
    }

    /** True if the filter is empty or the recipe's result passes it. */
    private boolean makesFilter(CastingRecipe recipe) {
        if (filtering == null || filtering.getFilter().isEmpty())
            return true;
        for (ProcessingOutput output : recipe.getRollableResults())
            if (filtering.test(output.getStack()))
                return true;
        return false;
    }

    /** The caster's recipes: those with item ingredients first, then by recipe id. */
    @Override
    protected List<RecipeHolder<CastingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Sorted cached = sorted;
        if (cached == null || cached.manager() != manager) {
            List<RecipeHolder<CastingRecipe>> all = new ArrayList<>(super.recipes());
            all.sort(Comparator
                .comparingInt((RecipeHolder<CastingRecipe> holder) -> holder.value().getIngredients().isEmpty() ? 1 : 0)
                .thenComparing(holder -> holder.id().toString()));
            cached = new Sorted(manager, List.copyOf(all));
            sorted = cached;
        }
        return cached.recipes();
    }

    // ---- Heat ---------------------------------------------------------------------------------------------------

    /** The heat under the caster as last scanned (synced to the client). */
    public AutoclaveHeat heat() {
        return heat;
    }

    /** Asks for a new look at the burner below (a neighbour changed). Done on the next tick. */
    public void requestHeatScan() {
        heatScanRequested = true;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        heatScanRequested = true;
    }

    private void scanHeat() {
        AutoclaveHeat found = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
        if (found.equals(heat))
            return;
        heat = found;
        markDirty();
    }

    // ---- Processing ---------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        if (level != null && !level.isClientSide) {
            if (heatScanRequested) {
                heatScanRequested = false;
                scanHeat();
            }
            // A finished cycle that was waiting for room (or heat) must not complete while the heat is missing.
            if (!heat.ultra() && currentRecipe != null)
                progress = Math.min(progress, processingTime(currentRecipe) - 1);
        }
        super.tick();
    }

    /** |RPM| / 64 on Ultra heat, nothing without it. */
    @Override
    protected float speedMultiplier() {
        return heat.ultra() ? REFERENCE_RPM / CAST_RPM : 0;
    }

    @Override
    protected int processingTime(CastingRecipe recipe) {
        int time = recipe.getProcessingDuration();
        return time > 0 ? time : DEFAULT_CAST_TIME;
    }

    @Override
    public State state() {
        State state = super.state();
        if (state == State.RUNNING && level != null && !level.isClientSide && !heat.ultra())
            return State.NEEDS_HEAT;
        return state;
    }

    @Override
    protected void onRunsCompleted(CastingRecipe recipe, int runs) {
        if (level == null)
            return;
        level.playSound(null, worldPosition, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.4f,
            0.8f + level.random.nextFloat() * 0.2f);
        if (!(level instanceof ServerLevel server))
            return;
        for (ProcessingOutput output : recipe.getRollableResults()) {
            ItemStack stack = output.getStack();
            if (stack.getCount() >= TEN_SHAFTS
                && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("create:shaft")) {
                FanAdvancements.awardNear(server, worldPosition.getCenter(), "fabrication/ten_shafts");
                break;
            }
        }
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    /** Embers and a little smoke off the die while it runs. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(3) != 0)
            return;
        double angle = random.nextDouble() * Math.PI * 2;
        double x = worldPosition.getX() + 0.5 + Math.cos(angle) * 0.3;
        double z = worldPosition.getZ() + 0.5 + Math.sin(angle) * 0.3;
        double y = worldPosition.getY() + 0.45;
        level.addParticle(ParticleTypes.FLAME, x, y, z, Math.cos(angle) * 0.02, 0.03, Math.sin(angle) * 0.02);
        if (random.nextInt(3) == 0)
            level.addParticle(ParticleTypes.LAVA, x, y, z, 0, 0, 0);
        if (random.nextInt(4) == 0)
            level.addParticle(ParticleTypes.SMOKE, x, y + 0.2, z, 0, 0.04, 0);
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

    /** Goggles: the base's name, state, tank and stress, then the heat under the caster and what it is set to make. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.crucible.heat",
            Component.translatable("createevenmorerecipes.crucible.heat." + heat.key())))
            .withStyle(heat.ultra() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY));
        ItemStack filter = filter();
        tooltip.add(Component.literal("    ").append(filter.isEmpty()
            ? Component.translatable("createevenmorerecipes.die_caster.any").withStyle(ChatFormatting.GRAY)
            : Component.translatable("createevenmorerecipes.die_caster.making", filter.getHoverName()).withStyle(ChatFormatting.AQUA)));
        return true;
    }
}

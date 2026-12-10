package com.more_recipes.even_more_recipes.fabrication.extruder;

import com.more_recipes.even_more_recipes.maintenance.CuttingMachine;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Extruder (Fabrication, Bronze tier): a heated press that squeezes parts out of metal at twice crafting's yield
 * (shafts 8 per Andesite Alloy instead of 4). Turned by a shaft on top; it needs <b>Heated</b> (or hotter) directly
 * below, or it makes no progress and consumes nothing ({@link State#NEEDS_HEAT}). Three input slots and a 4 slot output
 * buffer on the Workshop machine base; the recipes are {@code extruding} recipes. A recipe's {@code processing_time} is
 * in ticks at 16 RPM.
 * <p>
 * <b>Lubricant</b>: a 1000 mB fill-only tank that takes any fluid lubricant (Plant Oil, Gear Oil, Synthetic Lubricant).
 * A run drains 1 mB; a lubricated run gives 12.5% more items (the extras are rolled: a run of 8 shafts gives 1 more, a
 * run of 1 gives one with chance 1 in 8, so the expected yield is exactly 1.125x, whatever the fluid) and the machine
 * turns as fast as the fluid's {@link Lubricant#speed()} (1.25x, 1.5x, 2x). External lubrication (Drip Oiler, Oil Can,
 * grease, Central Lubricator) speeds it up too; the Extruder uses the better of the tank and that, never both. With
 * the 2x target of the recipes the yield is 2.25x, below the 2.5x cap of the Fabrication update (speed does not count).
 * <p>
 * <b>Filter</b> (a Create filter slot on the side): which recipe runs when several match the inputs, tested against
 * the first result; with an empty filter the matching recipe with the lowest id runs.
 * <p>
 * It is a {@link HeatDemander}, so a Lava Heater under it burns lava only while the Extruder has work.
 */
public class ExtruderBlockEntity extends WorkshopMachineBlockEntity<ExtrudingRecipe> implements HeatDemander, CuttingMachine {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 8;
    public static final MachineLayout LAYOUT = MachineLayout.items(3, 4);
    public static final int LUBRICANT_CAPACITY = 1000;
    /** mB of lubricant a run uses. */
    public static final int LUBRICANT_PER_RUN = 1;
    /** A lubricated run gives this many extra items per item of the recipe (expected). */
    public static final float LUBRICATED_BONUS = 0.125f;

    /** Recipes in the order the Extruder tries them (by id), for one recipe manager (shared by every Extruder). */
    private record Sorted(RecipeManager manager, List<RecipeHolder<ExtrudingRecipe>> recipes) {}

    private static volatile @Nullable Sorted sorted;

    // No initialisers: addBehaviours runs inside the super constructor, and the rest is built after it.
    private FilteringBehaviour filtering;
    private final FluidTank lubricant;
    private final IFluidHandler lubricantHandler;

    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean heatScanRequested = true;
    /** Set by {@link #consume} when the run it took inputs for was lubricated; read once by {@link #onRunsCompleted}. */
    private boolean ranLubricated;

    public ExtruderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
        lubricant = new FluidTank(LUBRICANT_CAPACITY, ExtruderBlockEntity::isLubricant) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
        lubricantHandler = new LubricantHandler();
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Extruders.EXTRUDING;
    }

    // ---- Lubricant ----------------------------------------------------------------------------------------------

    public static boolean isLubricant(FluidStack stack) {
        return Lubricant.isLubricant(stack);
    }

    public FluidTank lubricantTank() {
        return lubricant;
    }

    /** True while the tank holds enough lubricant for the next run. */
    public boolean isLubricated() {
        return lubricant.getFluidAmount() >= LUBRICANT_PER_RUN;
    }

    /** The tank's speed factor: its lubricant's {@link Lubricant#speed()} while it holds a run's worth, else 1. */
    private float tankSpeed() {
        if (!isLubricated())
            return 1;
        Lubricant grade = Lubricant.forFluid(lubricant.getFluid());
        return grade == null ? 1 : grade.speed();
    }

    /** The fluid capability: the lubricant tank, fill only (nothing from below, where the heater is). */
    @Override
    public @Nullable IFluidHandler fluidHandler(@Nullable Direction side) {
        return side == Direction.DOWN ? null : lubricantHandler;
    }

    /** Adds the lubricated run's extra items: {@value #LUBRICATED_BONUS} of each result, the remainder rolled. */
    @Override
    protected List<ItemStack> rollItemResults(ExtrudingRecipe recipe) {
        List<ItemStack> results = super.rollItemResults(recipe);
        if (!isLubricated())
            return results;
        List<ItemStack> boosted = new ArrayList<>(results.size());
        for (ItemStack stack : results) {
            int eighths = stack.getCount();   // count x 1/8 = whole extras + a remainder of 0..7 eighths
            int extra = eighths / 8;
            if (level.random.nextInt(8) < eighths % 8)
                extra++;
            boosted.add(extra > 0 ? stack.copyWithCount(stack.getCount() + extra) : stack);
        }
        return boosted;
    }

    /** Takes the lubricant of the run whose results {@link #rollItemResults} just rolled (the tank did not change in between). */
    @Override
    protected List<ItemStack> consume(ExtrudingRecipe recipe) {
        if (isLubricated()) {
            lubricant.drain(LUBRICANT_PER_RUN, IFluidHandler.FluidAction.EXECUTE);
            ranLubricated = true;
        }
        return super.consume(recipe);
    }

    /**
     * The final speed is the better of the tank's lubricant and the external lubrication, not their product: the base
     * multiplies by {@link Lubrications#speedFactor}, so this divides it back out (and is 0 without heat).
     */
    @Override
    protected float speedMultiplier() {
        if (!heated())
            return 0;
        float external = Lubrications.speedFactor(this);
        return Math.max(tankSpeed(), external) / external;
    }

    // ---- Filter and recipes -------------------------------------------------------------------------------------

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side.getAxis().isHorizontal()))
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
    protected boolean matches(ExtrudingRecipe recipe) {
        return makesFilter(recipe) && super.matches(recipe);
    }

    /** True if the filter is empty or it passes the recipe's first result. */
    private boolean makesFilter(ExtrudingRecipe recipe) {
        if (filtering == null || filtering.getFilter().isEmpty())
            return true;
        List<ProcessingOutput> results = recipe.getRollableResults();
        return !results.isEmpty() && filtering.test(results.get(0).getStack());
    }

    /** The Extruder's recipes by id, so "the first match" is the same everywhere. */
    @Override
    protected List<RecipeHolder<ExtrudingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Sorted cached = sorted;
        if (cached == null || cached.manager() != manager) {
            List<RecipeHolder<ExtrudingRecipe>> all = new ArrayList<>(super.recipes());
            all.sort(Comparator.comparing(holder -> holder.id().toString()));
            cached = new Sorted(manager, List.copyOf(all));
            sorted = cached;
        }
        return cached.recipes();
    }

    // ---- Heat ---------------------------------------------------------------------------------------------------

    /** The heat under the Extruder as last scanned (synced to the client). */
    public AutoclaveHeat heat() {
        return heat;
    }

    /** True if the block below is Heated or hotter. */
    public boolean heated() {
        return heat.satisfies(HeatCondition.HEATED);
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

    /** A Lava Heater under the Extruder burns lava only while this says Heated: when there is something to extrude and it turns. */
    @Override
    public HeatCondition heatDemand() {
        if (currentRecipe == null || stalled || workingSpeed() == 0)
            return HeatCondition.NONE;
        return HeatCondition.HEATED;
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
            if (!heated() && currentRecipe != null)
                progress = Math.min(progress, processingTime(currentRecipe) - 1);
        }
        super.tick();
    }

    @Override
    public State state() {
        State state = super.state();
        if (state == State.RUNNING && level != null && !level.isClientSide && !heated())
            return State.NEEDS_HEAT;
        return state;
    }

    @Override
    protected MutableComponent needsHeatText() {
        return Component.translatable("createevenmorerecipes.extruder.needs_heat");
    }

    @Override
    protected void onRunsCompleted(ExtrudingRecipe recipe, int runs) {
        if (level == null)
            return;
        boolean lubricatedRun = ranLubricated;
        ranLubricated = false;
        machineSound(SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.4f,
            0.8f + level.random.nextFloat() * 0.2f);
        if (lubricatedRun && level instanceof ServerLevel server)
            FanAdvancements.awardNear(server, Vec3.atCenterOf(worldPosition), "fabrication/well_lubricated");
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    /** Steam off the die while it runs, and a few embers when it is lubricated. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(4) != 0)
            return;
        double x = worldPosition.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
        double z = worldPosition.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
        double y = worldPosition.getY() + 0.35;
        level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 0, 0.03, 0);
        if (random.nextInt(4) == 0)
            level.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0, 0.02, 0);
    }

    // ---- Block entity plumbing ----------------------------------------------------------------------------------

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        compound.put("Lubricant", lubricant.writeToNBT(registries, new CompoundTag()));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        HeatLevel[] levels = HeatLevel.values();
        heat = new AutoclaveHeat(levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        heatScanRequested = true;
        lubricant.readFromNBT(registries, compound.getCompound("Lubricant"));
        super.read(compound, registries, clientPacket);
    }

    /** Goggles: the base's name, state and stress, then the heat under it, the lubricant and what it is set to make. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.crucible.heat",
            Component.translatable("createevenmorerecipes.crucible.heat." + heat.key())))
            .withStyle(heated() ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        tooltip.add(Component.literal("    ").append(isLubricated()
            ? Component.translatable("createevenmorerecipes.extruder.lubricated", lubricant.getFluidAmount(),
                lubricant.getFluid().getHoverName()).withStyle(ChatFormatting.YELLOW)
            : Component.translatable("createevenmorerecipes.extruder.dry").withStyle(ChatFormatting.DARK_GRAY)));
        ItemStack filter = filter();
        tooltip.add(Component.literal("    ").append(filter.isEmpty()
            ? Component.translatable("createevenmorerecipes.extruder.any").withStyle(ChatFormatting.GRAY)
            : Component.translatable("createevenmorerecipes.extruder.making", filter.getHoverName()).withStyle(ChatFormatting.AQUA)));
        return true;
    }

    /** The lubricant tank: fill only, any fluid lubricant. */
    private class LubricantHandler implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return lubricant.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return LUBRICANT_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return isLubricant(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return lubricant.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}

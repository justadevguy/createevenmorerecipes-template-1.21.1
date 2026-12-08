package com.more_recipes.even_more_recipes.workshop.composter;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Composter Drum. Two jobs on one shaft:
 * <ul>
 * <li><b>Explicit recipes</b> (the Workshop machine base, {@code drum_composting}): Bone Meal and friends tumbled into
 * Rich Compost, Composted Soil and some Biogas.</li>
 * <li><b>Generic composting</b>: when no explicit recipe matches the inputs, every item vanilla's Composter accepts
 * (the {@code neoforge:compostables} data map) is composted, whole stacks at a time. An item adds its vanilla chance x
 * {@value #RATE_PERCENT}% compost points; every 7 points make 1 Bone Meal and {@value #BIOGAS_PER_BONE_MEAL} mB of
 * Biogas (1.5x the vanilla Composter's yield). Points are kept in hundredths. A cycle ({@value #GENERIC_TIME} ticks at
 * 16 RPM) composts up to {@value #GENERIC_ITEMS} items per run the layout allows; like every Workshop machine it stalls
 * rather than waste: an item is only composted when a Bone Meal it completes (and the Biogas) fits.</li>
 * </ul>
 */
public class ComposterDrumBlockEntity extends WorkshopMachineBlockEntity<DrumCompostingRecipe> {

    /** Stress per RPM; the Compressed drum has 8x. */
    public static final double STRESS_IMPACT = 4;
    /** 6 input slots, 9 outputs, one 4000 mB Biogas tank. */
    public static final MachineLayout LAYOUT = MachineLayout.items(6, 9).withOutputTanks(1, 4000);
    /** 32000 mB tank, 18 output slots, up to 16 runs per cycle (and, from the flag, 2x speed). */
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    /** Vanilla's composter rate times this, in percent. */
    public static final int RATE_PERCENT = 150;
    /** Compost points (in hundredths) that make one Bone Meal: 7. */
    public static final int POINTS_PER_BONE_MEAL = 700;
    public static final int BIOGAS_PER_BONE_MEAL = 25;
    /** Ticks at 16 RPM of one generic composting cycle. */
    public static final int GENERIC_TIME = 40;
    /** Items one generic cycle composts, per run the layout allows (4, or 64 when Compressed). */
    public static final int GENERIC_ITEMS = 4;

    private float genericProgress;
    private boolean genericStalled;
    /** Compost points in hundredths, 0 to {@value #POINTS_PER_BONE_MEAL}. */
    private int points;
    private int clientGenericPercent;

    public ComposterDrumBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    /** Organic: the Verdant Tuning Crystal boosts its chanced outputs. */
    @Override
    protected boolean organic() {
        return true;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return ComposterDrums.DRUM_COMPOSTING;
    }

    /** The compost chance of an item (0 if the Composter wouldn't take it). */
    public static float chance(ItemStack stack) {
        return stack.isEmpty() ? 0 : Math.max(0, ComposterBlock.getValue(stack));
    }

    /** The points (hundredths) one item of this stack adds. */
    public static int pointsOf(ItemStack stack) {
        return Math.round(chance(stack) * RATE_PERCENT);
    }

    /** Recipe ingredients, and anything compostable. */
    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        return chance(stack) > 0 || super.canInsert(slot, stack);
    }

    // ---- Generic composting -------------------------------------------------------------------------------------

    private boolean hasCompostable() {
        for (int slot = 0; slot < inputInv.getSlots(); slot++)
            if (chance(inputInv.getStackInSlot(slot)) > 0)
                return true;
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (currentRecipe != null || !hasCompostable()) {
            if (genericProgress != 0 || genericStalled) {
                genericProgress = 0;
                genericStalled = false;
                markDirty();
            }
            return;
        }
        float speed = workingSpeed();
        if (speed == 0 || speed < layout.minRpm())
            return;
        if (genericProgress < GENERIC_TIME) {
            genericProgress = Math.min(GENERIC_TIME, genericProgress + speed / REFERENCE_RPM * speedMultiplier());
            if (level.getGameTime() % 10 == 0)
                markDirty();
        }
        if (genericProgress < GENERIC_TIME)
            return;
        if (compost(GENERIC_ITEMS * layout.maxRuns()) > 0) {
            genericProgress = 0;
            setGenericStalled(false);
        } else {
            setGenericStalled(true);
        }
    }

    private void setGenericStalled(boolean value) {
        if (genericStalled != value) {
            genericStalled = value;
            markDirty();
        }
    }

    /** Composts up to {@code budget} items, one at a time; returns how many went in (0 when the first one stalls). */
    private int compost(int budget) {
        FluidTank tank = outputTanks.get(0);
        int done = 0;
        for (int slot = 0; slot < inputInv.getSlots() && done < budget; slot++) {
            while (done < budget) {
                ItemStack stack = inputInv.getStackInSlot(slot);
                int add = pointsOf(stack);
                if (add <= 0)
                    break;
                int total = points + add;
                if (total >= POINTS_PER_BONE_MEAL) {
                    ItemStack boneMeal = new ItemStack(Items.BONE_MEAL);
                    FluidStack biogas = new FluidStack(WorkshopFluids.BIOGAS.source().get(), BIOGAS_PER_BONE_MEAL);
                    if (!ItemHandlerHelper.insertItemStacked(outputInv, boneMeal, true).isEmpty()
                        || tank.fill(biogas, FluidAction.SIMULATE) < BIOGAS_PER_BONE_MEAL)
                        return done;
                    ItemHandlerHelper.insertItemStacked(outputInv, boneMeal, false);
                    tank.fill(biogas, FluidAction.EXECUTE);
                    total -= POINTS_PER_BONE_MEAL;
                }
                points = total;
                inputInv.extractItem(slot, 1, false);
                done++;
            }
        }
        if (done > 0)
            markDirty();
        return done;
    }

    /** Compost points in hundredths towards the next Bone Meal. */
    public int points() {
        return points;
    }

    // ---- State ---------------------------------------------------------------------------------------------------

    @Override
    public State state() {
        State base = super.state();
        if (base != State.IDLE || (level != null && level.isClientSide) || !hasCompostable())
            return base;
        if (genericStalled)
            return State.STALLED;
        float speed = workingSpeed();
        if (speed == 0)
            return State.NO_POWER;
        return speed < layout.minRpm() ? State.TOO_SLOW : State.RUNNING;
    }

    @Override
    public int progressPercent() {
        if (level != null && level.isClientSide)
            return currentRecipe != null || clientGenericPercent == 0 ? super.progressPercent() : clientGenericPercent;
        if (currentRecipe == null && hasCompostable())
            return Math.min(100, (int) (genericProgress * 100 / GENERIC_TIME));
        return super.progressPercent();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("GenericProgress", genericProgress);
        compound.putBoolean("GenericStalled", genericStalled);
        compound.putInt("CompostPoints", points);
        if (clientPacket)
            compound.putInt("GenericPercent", currentRecipe == null && hasCompostable() ? progressPercent() : 0);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        genericProgress = compound.getFloat("GenericProgress");
        genericStalled = compound.getBoolean("GenericStalled");
        points = compound.getInt("CompostPoints");
        if (clientPacket)
            clientGenericPercent = compound.getInt("GenericPercent");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean result = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        // Under the status line: the compost points are the drum's only hidden state.
        if (points > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.workshop.composter.points",
                String.format("%.1f", points / 100f), POINTS_PER_BONE_MEAL / 100)).withStyle(ChatFormatting.DARK_GREEN));
        return result;
    }

    /** Compost crumbs puff out of the lid while it tumbles. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(compressed ? 3 : 6) != 0)
            return;
        level.addParticle(ParticleTypes.COMPOSTER, worldPosition.getX() + 0.25 + random.nextDouble() * 0.5,
            worldPosition.getY() + 0.9, worldPosition.getZ() + 0.25 + random.nextDouble() * 0.5, 0, 0.03, 0);
    }
}

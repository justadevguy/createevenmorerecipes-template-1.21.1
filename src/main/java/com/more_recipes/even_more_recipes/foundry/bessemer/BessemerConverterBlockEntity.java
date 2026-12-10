package com.more_recipes.even_more_recipes.foundry.bessemer;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.foundry.FoundryAdvancements;
import com.more_recipes.even_more_recipes.fluids.oxygen_injector.OxygenBoostTarget;
import com.more_recipes.even_more_recipes.foundry.heat.BlastGrade;
import com.more_recipes.even_more_recipes.foundry.heat.HotBlastTarget;
import com.more_recipes.even_more_recipes.foundry.heat.Temperature;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureBand;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureSource;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.workshop.bellows.BellowsTarget;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Bessemer Converter: the hard route to Steel. Four Bellows at full speed blow into its sides (their strengths are
 * summed, 4.0 needed), a Hot Blast Stove blows up into it from below, and Molten Cast Iron from a white-hot Blast
 * Furnace goes in the top. With flux in its slot it burns the iron into Molten Steel and Slag (recipe type
 * {@code converting}); every finished blow wears the lining down by one (8 blows), and a worn-out lining must be
 * replaced with a Refractory Lining.
 * <p>
 * <b>Air.</b> {@link #onBellows} adds to a sum kept per game tick. Bellows and converter tick in an undefined order, so
 * the converter always reads the last COMPLETE tick's sum ({@link #airNow}), which is deterministic.
 * <p>
 * <b>Temperature.</b> Every {@value Temperature#UPDATE_INTERVAL} ticks the target is 1600 with full air and a hot
 * blast, 900 with air only, ambient otherwise, and {@link Temperature#step} moves toward it.
 * <p>
 * <b>Progress.</b> +1 per tick while the air, the hot blast and the temperature meet the recipe, else -2 per tick down
 * to 0. At full progress the run completes if its outputs fit (otherwise it waits at full progress).
 */
public class BessemerConverterBlockEntity extends SmartBlockEntity
    implements BellowsTarget, HotBlastTarget, OxygenBoostTarget, TemperatureSource, IHaveGoggleInformation {

    public static final int INPUT_CAPACITY = 1800;
    public static final int OUTPUT_CAPACITY = 2160;
    public static final int MAX_LINING = 8;
    /** Summed Bellows strength a blow needs (the recipe's own {@code min_air} defaults to this). */
    public static final float FULL_AIR = 4.0f;
    /** Temperature target with full air and a hot blast / with air only. */
    public static final int BLOW_TARGET = 1600;
    public static final int AIR_ONLY_TARGET = 900;
    /** Progress lost per tick while the blast is not good enough. */
    public static final int DECAY = 2;
    /** The pour animation: tilt, hold, and tilt back, in ticks (client). */
    public static final int TILT_TICKS = 20;
    public static final int POUR_HOLD_TICKS = 20;
    public static final int POUR_TOTAL_TICKS = TILT_TICKS * 2 + POUR_HOLD_TICKS;

    public final ItemStackHandler fluxInv;
    public final ItemStackHandler outputInv;
    public final FluidTank input;
    public final FluidTank output;
    private final IFluidHandler topFluids = new ConverterFluids(true);
    private final IFluidHandler sideFluids = new ConverterFluids(false);
    private final IItemHandler itemHandler = new ConverterItems();

    // Bellows: the sum of the tick airTick, and the complete sum of the tick before it (0 if that tick had none).
    private long airTick = Long.MIN_VALUE / 2;
    private float airSum;
    private float prevAir;
    private long blastTick = Long.MIN_VALUE / 2;
    private long oxygenTick = Long.MIN_VALUE / 2;
    private int oxygenTempBoost;
    private float oxygenSpeedBonus;
    private float oxygenCarry;

    private int lining;
    /** Blows the current lining was fitted for ({@link #MAX_LINING} for a Refractory Lining, more for a Quartz one). */
    private int liningMax = MAX_LINING;
    private int temperature = Temperature.AMBIENT;
    private int target = Temperature.AMBIENT;
    private int progress;
    private int recipeTime;
    private boolean blowing;
    private boolean stalled;
    private boolean recheck = true;
    private boolean dirty;
    private long pourStart = Long.MIN_VALUE / 2;
    // Shown on goggles (refreshed every Temperature.UPDATE_INTERVAL ticks).
    private float airShown;
    private boolean blastShown;
    private @Nullable ConvertingRecipe lastRecipe;

    public BessemerConverterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        fluxInv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.is(BessemerConverters.FLUX);
            }

            @Override
            protected void onContentsChanged(int slot) {
                recheck = true;
                markDirty();
            }
        };
        outputInv = new ItemStackHandler(2) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
        input = new FluidTank(INPUT_CAPACITY, BessemerConverterBlockEntity::isMoltenCastIron) {
            @Override
            protected void onContentsChanged() {
                recheck = true;
                markDirty();
            }
        };
        output = new FluidTank(OUTPUT_CAPACITY) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
    }

    private static boolean isMoltenCastIron(FluidStack stack) {
        return BuiltInRegistries.FLUID.getKey(stack.getFluid()).equals(BessemerConverters.MOLTEN_CAST_IRON);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    // ---- Public API -------------------------------------------------------------------------------------------

    public int lining() {
        return lining;
    }

    /** Blows the current lining was fitted for (its full size). */
    public int liningMax() {
        return liningMax;
    }

    /** Restores the lining to {@value #MAX_LINING} blows. */
    public void reline() {
        reline(MAX_LINING);
    }

    /** Fits a lining that lasts {@code blows} blows. */
    public void reline(int blows) {
        lining = blows;
        liningMax = blows;
        markDirty();
    }

    @Override
    public int temperature() {
        return temperature;
    }

    @Override
    public int targetTemperature() {
        return target;
    }

    public boolean isBlowing() {
        return blowing;
    }

    public boolean isStalled() {
        return stalled;
    }

    public int progressPercent() {
        return recipeTime <= 0 ? 0 : Math.min(100, progress * 100 / recipeTime);
    }

    /** Game time at which the last blow finished (for the pour animation), far in the past if none. */
    public long pourStart() {
        return pourStart;
    }

    public IFluidHandler fluidHandler(@Nullable Direction side) {
        return side == Direction.UP ? topFluids : sideFluids;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    /** What the converter is doing, for goggles. */
    public enum State { IDLE, BLOWING, WAITING, STALLED, NEEDS_RELINING }

    public State state() {
        if (lining <= 0)
            return State.NEEDS_RELINING;
        if (stalled)
            return State.STALLED;
        if (blowing)
            return State.BLOWING;
        return progress > 0 ? State.WAITING : State.IDLE;
    }

    // ---- Air and hot blast ------------------------------------------------------------------------------------

    @Override
    public void onBellows(float strength) {
        if (level == null)
            return;
        long time = level.getGameTime();
        if (time != airTick) {
            prevAir = airTick == time - 1 ? airSum : 0;
            airSum = 0;
            airTick = time;
        }
        airSum += strength;
    }

    @Override
    public void onHotBlast(float strength, BlastGrade grade) {
        if (level == null || strength <= 0)
            return;
        blastTick = level.getGameTime();
    }

    @Override
    public void onOxygenBoost(int tempBoost, float speedBonus) {
        if (level == null)
            return;
        long time = level.getGameTime();
        if (time == oxygenTick) {
            oxygenTempBoost = Math.max(oxygenTempBoost, tempBoost);
            oxygenSpeedBonus = Math.max(oxygenSpeedBonus, speedBonus);
        } else {
            oxygenTempBoost = tempBoost;
            oxygenSpeedBonus = speedBonus;
        }
        oxygenTick = time;
    }

    private boolean oxygenNow(long time) {
        return time - oxygenTick <= Temperature.AIR_TIMEOUT;
    }

    @Override
    public boolean needsOxygen() {
        return lining > 0 && !input.isEmpty();
    }

    /** The summed air of the last complete tick (see the class comment). */
    private float airNow(long time) {
        if (airTick == time)
            return prevAir;
        return airTick == time - 1 ? airSum : 0;
    }

    private boolean blastNow(long time) {
        return time - blastTick <= Temperature.AIR_TIMEOUT;
    }

    // ---- Tick -------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            clientTick();
            return;
        }
        long time = level.getGameTime();
        if (time % Temperature.UPDATE_INTERVAL == 0)
            updateTemperature(time);

        process(time);

        if (dirty && time % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    private void updateTemperature(long time) {
        float air = airNow(time);
        boolean blast = blastNow(time);
        int oxTemp = oxygenNow(time) ? oxygenTempBoost : 0;
        int goal = air >= FULL_AIR - 0.001f && blast
            ? Math.min(Temperature.MAX, BLOW_TARGET + oxTemp)
            : air > 0 ? Math.min(Temperature.MAX, AIR_ONLY_TARGET + oxTemp) : Temperature.AMBIENT;
        int next = Temperature.step(temperature, goal);
        float shownAir = Math.round(air * 10) / 10f;
        if (next != temperature || goal != target || shownAir != airShown || blast != blastShown) {
            temperature = next;
            target = goal;
            airShown = shownAir;
            blastShown = blast;
            markDirty();
        }
    }

    private void process(long time) {
        ConvertingRecipe recipe = lining > 0 ? findRecipe() : null;
        if (recipe == null) {
            setBlowing(false);
            setStalled(false);
            if (progress > 0)
                setProgress(Math.max(0, progress - DECAY));
            return;
        }
        int total = recipe.time();
        if (progress >= total) {
            // Full progress: complete if the outputs fit, else wait.
            if (complete(recipe, time)) {
                setStalled(false);
            } else {
                setStalled(true);
            }
            setBlowing(false);
            return;
        }
        setStalled(false);
        boolean good = airNow(time) >= recipe.minAir() - 0.001f && blastNow(time) && temperature >= recipe.minTemperature();
        setBlowing(good);
        if (good) {
            float step = 1f + (oxygenNow(time) ? oxygenSpeedBonus : 0f) + oxygenCarry;
            int add = (int) step;
            oxygenCarry = step - add;
            setProgress(Math.min(total, progress + add));
        } else {
            oxygenCarry = 0f;
            setProgress(Math.max(0, progress - DECAY));
        }
    }

    private void setProgress(int value) {
        if (value == progress)
            return;
        int before = recipeTime > 0 ? progress * 100 / recipeTime : 0;
        progress = value;
        int after = recipeTime > 0 ? progress * 100 / recipeTime : 0;
        if (before != after || progress == 0)
            markDirty();
        else
            setChanged();
    }

    private void setBlowing(boolean value) {
        if (blowing == value)
            return;
        blowing = value;
        markDirty();
    }

    private void setStalled(boolean value) {
        if (stalled == value)
            return;
        stalled = value;
        markDirty();
    }

    /** Runs the recipe once if all its outputs fit. */
    private boolean complete(ConvertingRecipe recipe, long time) {
        List<ItemStack> items = recipe.rollResults(level.random);
        FluidStack fluid = recipe.fluidResult();
        if (output.fill(fluid, IFluidHandler.FluidAction.SIMULATE) < fluid.getAmount()
            || !ProcessingOutputs.itemsFit(outputInv, items))
            return false;
        recipe.consume(fluxInv);
        input.drain(recipe.input().amount(), IFluidHandler.FluidAction.EXECUTE);
        output.fill(fluid.copy(), IFluidHandler.FluidAction.EXECUTE);
        for (ItemStack stack : items)
            ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        lining = Math.max(0, lining - 1);
        progress = 0;
        pourStart = time;
        FoundryAdvancements.BESSEMER_BLOW.get().triggerNear(level, worldPosition);
        recheck = true;
        markDirty();
        return true;
    }

    // ---- Recipes ----------------------------------------------------------------------------------------------

    /** The recipe the tank and flux slot satisfy; searched again only after the tank or the slot changed. */
    private @Nullable ConvertingRecipe findRecipe() {
        if (!recheck)
            return lastRecipe;
        recheck = false;
        ConvertingRecipe found = null;
        for (RecipeHolder<ConvertingRecipe> holder : recipes()) {
            if (holder.value().matches(input.getFluid(), fluxInv)) {
                found = holder.value();
                break;
            }
        }
        if (found != lastRecipe) {
            lastRecipe = found;
            recipeTime = found == null ? 0 : found.time();
            markDirty();
        }
        return found;
    }

    private static @Nullable RecipeManager cachedManager;
    private static List<RecipeHolder<ConvertingRecipe>> cachedRecipes = List.of();

    private List<RecipeHolder<ConvertingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(BessemerConverters.CONVERTING.<SingleRecipeInput, ConvertingRecipe>getType());
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    // ---- Client -----------------------------------------------------------------------------------------------

    /** A few flames and sparks at the vessel's mouth while it blows. */
    private void clientTick() {
        if (!blowing)
            return;
        var random = level.random;
        double x = worldPosition.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.25;
        double z = worldPosition.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.25;
        double y = worldPosition.getY() + 1.0;
        level.addParticle(ParticleTypes.FLAME, x, y, z, 0, 0.06 + random.nextDouble() * 0.04, 0);
        if (random.nextInt(3) == 0)
            level.addParticle(ParticleTypes.LAVA, x, y, z, 0, 0, 0);
        if (random.nextInt(60) == 0)
            level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.6f, 0.7f + random.nextFloat() * 0.4f, false);
    }

    /** The vessel's tilt in degrees (0 upright, 90 pouring) at a game time with partial tick. */
    public float tiltDegrees(float partialTick) {
        if (level == null)
            return 0;
        double dt = level.getGameTime() + (double) partialTick - pourStart;
        if (dt < 0 || dt >= POUR_TOTAL_TICKS)
            return 0;
        double t;
        if (dt < TILT_TICKS)
            t = dt / TILT_TICKS;
        else if (dt < TILT_TICKS + POUR_HOLD_TICKS)
            t = 1;
        else
            t = 1 - (dt - TILT_TICKS - POUR_HOLD_TICKS) / TILT_TICKS;
        return (float) (90 * t * t * (3 - 2 * t));
    }

    // ---- Block entity plumbing --------------------------------------------------------------------------------

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, fluxInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Lining", lining);
        compound.putInt("LiningMax", liningMax);
        compound.putInt("Temperature", temperature);
        compound.putInt("Target", target);
        compound.putInt("Progress", progress);
        compound.putInt("RecipeTime", recipeTime);
        compound.putBoolean("Blowing", blowing);
        compound.putBoolean("Stalled", stalled);
        compound.putLong("PourStart", pourStart);
        compound.putFloat("Air", airShown);
        compound.putBoolean("Blast", blastShown);
        compound.put("Input", input.writeToNBT(registries, new CompoundTag()));
        compound.put("Output", output.writeToNBT(registries, new CompoundTag()));
        compound.put("Flux", fluxInv.serializeNBT(registries));
        compound.put("Items", outputInv.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        liningMax = compound.contains("LiningMax") ? Math.max(MAX_LINING, compound.getInt("LiningMax")) : MAX_LINING;
        lining = Math.max(0, Math.min(liningMax, compound.getInt("Lining")));
        temperature = compound.contains("Temperature") ? compound.getInt("Temperature") : Temperature.AMBIENT;
        target = compound.contains("Target") ? compound.getInt("Target") : Temperature.AMBIENT;
        progress = compound.getInt("Progress");
        recipeTime = compound.getInt("RecipeTime");
        blowing = compound.getBoolean("Blowing");
        stalled = compound.getBoolean("Stalled");
        pourStart = compound.contains("PourStart") ? compound.getLong("PourStart") : Long.MIN_VALUE / 2;
        airShown = compound.getFloat("Air");
        blastShown = compound.getBoolean("Blast");
        input.readFromNBT(registries, compound.getCompound("Input"));
        output.readFromNBT(registries, compound.getCompound("Output"));
        fluxInv.deserializeNBT(registries, compound.getCompound("Flux"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
        recheck = true;
        lastRecipe = null;
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(line(Component.translatable("createevenmorerecipes.bessemer.state",
            Component.translatable("createevenmorerecipes.bessemer.state." + state().name().toLowerCase())
                .withStyle(stateColour())), ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.bessemer.temperature", temperature,
            Component.translatable(TemperatureBand.of(temperature).langKey())), ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.bessemer.target", target), ChatFormatting.DARK_GRAY));
        boolean fullAir = airShown >= FULL_AIR - 0.05f;
        tooltip.add(line(Component.translatable("createevenmorerecipes.bessemer.air", String.format("%.1f", airShown),
            String.format("%.1f", FULL_AIR)), fullAir ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        tooltip.add(line(Component.translatable(blastShown ? "createevenmorerecipes.bessemer.blast.yes"
            : "createevenmorerecipes.bessemer.blast.no"), blastShown ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        tooltip.add(line(Component.translatable("createevenmorerecipes.bessemer.lining", lining, liningMax),
            lining > 2 ? ChatFormatting.GRAY : ChatFormatting.RED));
        if (lining <= 0)
            tooltip.add(line(Component.translatable("createevenmorerecipes.bessemer.needs_relining"), ChatFormatting.RED));
        if (recipeTime > 0 || progress > 0)
            tooltip.add(line(Component.translatable("createevenmorerecipes.bessemer.progress", progressPercent()), ChatFormatting.GRAY));
        if (stalled)
            tooltip.add(line(Component.translatable("createevenmorerecipes.bessemer.stalled"), ChatFormatting.RED));
        containedFluidTooltip(tooltip, isPlayerSneaking, sideFluids);
        return true;
    }

    private ChatFormatting stateColour() {
        return switch (state()) {
            case BLOWING -> ChatFormatting.GOLD;
            case STALLED, NEEDS_RELINING -> ChatFormatting.RED;
            case WAITING -> ChatFormatting.YELLOW;
            case IDLE -> ChatFormatting.GREEN;
        };
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------

    /** Two tanks: [0] input (fill-only, from the top face), [1] output (drain-only, every face). */
    private class ConverterFluids implements IFluidHandler {

        private final boolean canFill;

        ConverterFluids(boolean canFill) {
            this.canFill = canFill;
        }

        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? input.getFluid() : output.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? INPUT_CAPACITY : OUTPUT_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return canFill && tank == 0 && isMoltenCastIron(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return canFill && isMoltenCastIron(resource) ? input.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return output.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return output.drain(maxDrain, action);
        }
    }

    /** Slot 0 is the flux slot (insert only fluxes), slots 1 and 2 the outputs (extract only). */
    private class ConverterItems implements IItemHandler {

        @Override
        public int getSlots() {
            return 3;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == 0 ? fluxInv.getStackInSlot(0) : outputInv.getStackInSlot(slot - 1);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 ? fluxInv.insertItem(0, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 0 ? ItemStack.EMPTY : outputInv.extractItem(slot - 1, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == 0 ? fluxInv.getSlotLimit(0) : outputInv.getSlotLimit(slot - 1);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && fluxInv.isItemValid(0, stack);
        }
    }
}

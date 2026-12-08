package com.more_recipes.even_more_recipes.redstone.retort;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.foundry.heat.BlastGrade;
import com.more_recipes.even_more_recipes.foundry.heat.HotBlastTarget;
import com.more_recipes.even_more_recipes.foundry.heat.Temperature;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureBand;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureSource;
import com.more_recipes.even_more_recipes.redstone.recipe.RetortingRecipe;
import com.more_recipes.even_more_recipes.workshop.bellows.BellowsTarget;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Cinnabar Retort (R1 of the Redstone Synthesis update): a cast iron vessel that cooks Purified Cinnabar into
 * Quicksilver and Sulfur (recipe type {@code retorting}).
 * <p>
 * <b>Fuel.</b> The fuel slot takes Coke ({@code #c:coal_coke}); 1 Coke burns {@value #COKE_TICKS} ticks. It lights a new
 * Coke only while some recipe has its ingredients, the outputs are not stalled and no redstone signal is given.
 * <p>
 * <b>Temperature.</b> Every {@value Temperature#UPDATE_INTERVAL} ticks, while a Coke burns, the target is
 * {@value #BASE_TARGET} with no air, {@value #AIR_TARGET} with Bellows air (strength at least 0.5 within
 * {@link Temperature#AIR_TIMEOUT}) and {@value #BLAST_TARGET} with a hot blast too (a blast of strength at least 0.5
 * counts as air); otherwise ambient. {@link Temperature#step} moves toward it.
 * <p>
 * <b>Recipes.</b> Of the recipes the six input slots satisfy, the hottest one the temperature reaches runs (else the
 * coolest unreached one is shown); re-picked every {@value #PICK_INTERVAL} ticks and when the inputs change. Progress
 * only counts at or above the recipe's {@code min_temperature}; above {@value #FAST_ABOVE} it is x{@value #FAST_FACTOR}.
 * A finished cycle waits (stalled) until its outputs fit.
 * <p>
 * <b>Tiers.</b> {@code speed} (progress multiplier) and {@code batch} (cycles run at once) are constructor arguments.
 */
public class CinnabarRetortBlockEntity extends SmartBlockEntity
    implements BellowsTarget, HotBlastTarget, TemperatureSource, IHaveGoggleInformation {

    public static final int INPUT_SLOTS = 6;
    public static final int OUTPUT_SLOTS = 2;
    public static final int TANK_CAPACITY = 4000;
    public static final int COKE_TICKS = 1600;
    public static final int BASE_TARGET = 600;
    public static final int AIR_TARGET = 950;
    public static final int BLAST_TARGET = 1150;
    public static final float MIN_AIR = 0.5f;
    public static final int FAST_ABOVE = 1100;
    public static final float FAST_FACTOR = 1.5f;
    public static final int PICK_INTERVAL = 10;

    public static final TagKey<Item> COKE = TagKey.create(Registries.ITEM, ResourceLocation.parse("c:coal_coke"));

    public enum State { IDLE, TOO_COLD, RETORTING, STALLED, NO_FUEL }

    public final ItemStackHandler inputInv;
    public final ItemStackHandler fuelInv;
    public final ItemStackHandler outputInv;
    public final FluidTank tank;
    private final IFluidHandler fluidHandler = new DrainOnly();
    private final IItemHandler topHandler = new InHandler();
    private final IItemHandler bottomHandler = new OutHandler();

    private final float speed;
    private final int batch;

    private long airTick = Long.MIN_VALUE / 2;
    private float airSum;
    private long blastTick = Long.MIN_VALUE / 2;
    private float blastStrength;

    private int temperature = Temperature.AMBIENT;
    private int target = Temperature.AMBIENT;
    private int burnLeft;
    private float progress;
    private boolean stalled;
    private boolean reselect = true;
    private boolean dirty;
    private @Nullable RetortRecipes.Entry current;
    // Synced for the goggles.
    private int needs;
    private int recipeTime;
    private boolean airShown;
    private boolean blastShown;

    public CinnabarRetortBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, float speed, int batch) {
        super(type, pos, state);
        this.speed = speed;
        this.batch = batch;
        inputInv = new ItemStackHandler(INPUT_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                reselect = true;
                markDirty();
            }
        };
        fuelInv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.is(COKE);
            }

            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
        outputInv = new ItemStackHandler(OUTPUT_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
        tank = new FluidTank(TANK_CAPACITY) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    // ---- Public API -------------------------------------------------------------------------------------------

    @Override
    public int temperature() {
        return temperature;
    }

    @Override
    public int targetTemperature() {
        return target;
    }

    public boolean isBurning() {
        return burnLeft > 0;
    }

    public boolean isStalled() {
        return stalled;
    }

    public float speed() {
        return speed;
    }

    public int batch() {
        return batch;
    }

    public int progressPercent() {
        return recipeTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / recipeTime));
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    /** Below gives the output slots; every other side the input and fuel slots. */
    public IItemHandler itemHandler(@Nullable Direction side) {
        return side == Direction.DOWN ? bottomHandler : topHandler;
    }

    public State state() {
        if (stalled)
            return State.STALLED;
        if (recipeTime <= 0)
            return State.IDLE;
        if (burnLeft <= 0 && fuelInv.getStackInSlot(0).isEmpty())
            return State.NO_FUEL;
        return temperature < needs ? State.TOO_COLD : State.RETORTING;
    }

    // ---- Air and hot blast ------------------------------------------------------------------------------------

    @Override
    public void onBellows(float strength) {
        if (level == null)
            return;
        long time = level.getGameTime();
        if (time != airTick) {
            airTick = time;
            airSum = 0;
        }
        airSum += strength;
    }

    @Override
    public void onHotBlast(float strength, BlastGrade grade) {
        if (level == null || strength <= 0)
            return;
        blastTick = level.getGameTime();
        blastStrength = strength;
    }

    private boolean airNow(long time) {
        return time - airTick <= Temperature.AIR_TIMEOUT && airSum >= MIN_AIR - 0.001f;
    }

    private boolean blastNow(long time) {
        return time - blastTick <= Temperature.AIR_TIMEOUT && blastStrength >= MIN_AIR - 0.001f;
    }

    // ---- Tick -------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long time = level.getGameTime();
        if (reselect || time % PICK_INTERVAL == 0)
            pick();
        if (time % Temperature.UPDATE_INTERVAL == 0)
            updateTemperature(time);
        burn();
        retort();
        if (dirty && time % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    private void updateTemperature(long time) {
        boolean blast = blastNow(time);
        boolean air = blast || airNow(time);
        int goal = burnLeft <= 0 ? Temperature.AMBIENT : blast ? BLAST_TARGET : air ? AIR_TARGET : BASE_TARGET;
        int next = Temperature.step(temperature, goal);
        if (next != temperature || goal != target || air != airShown || blast != blastShown) {
            temperature = next;
            target = goal;
            airShown = air;
            blastShown = blast;
            markDirty();
        }
    }

    /** Burns the current Coke; lights a new one when there is work, no stall and no redstone signal. */
    private void burn() {
        if (burnLeft > 0) {
            burnLeft--;
            if (burnLeft == 0)
                updateLit();
            return;
        }
        if (current == null || stalled || level.hasNeighborSignal(worldPosition))
            return;
        ItemStack fuel = fuelInv.getStackInSlot(0);
        if (fuel.isEmpty())
            return;
        fuelInv.extractItem(0, 1, false);
        burnLeft = COKE_TICKS;
        updateLit();
        markDirty();
    }

    private void updateLit() {
        BlockState state = getBlockState();
        boolean lit = burnLeft > 0;
        if (state.getBlock() instanceof CinnabarRetortBlock && state.getValue(CinnabarRetortBlock.LIT) != lit)
            level.setBlock(worldPosition, state.setValue(CinnabarRetortBlock.LIT, lit), 3);
        markDirty();
    }

    private double rate() {
        return speed * (temperature > FAST_ABOVE ? FAST_FACTOR : 1f);
    }

    private void retort() {
        if (current == null) {
            if (progress > 0)
                progress = 0;
            setStalled(false);
            return;
        }
        RetortingRecipe recipe = current.recipe();
        int total = recipe.time();
        if (progress < total) {
            if (temperature < recipe.minTemperature())
                return;
            int before = progressPercent();
            progress = (float) Math.min(total, progress + rate());
            if (progressPercent() != before)
                markDirty();
        }
        // A finished cycle is delivered whatever the temperature, so a stall can always clear.
        if (progress >= total && (!stalled || level.getGameTime() % 5 == 0)) {
            if (complete(current) > 0) {
                progress = 0;
                setStalled(false);
                reselect = true;
                markDirty();
            } else
                setStalled(true);
        }
    }

    private void setStalled(boolean value) {
        if (stalled == value)
            return;
        stalled = value;
        markDirty();
    }

    // ---- Recipes ----------------------------------------------------------------------------------------------

    private List<ItemStack> inputs() {
        List<ItemStack> slots = new ArrayList<>(INPUT_SLOTS);
        for (int i = 0; i < INPUT_SLOTS; i++)
            slots.add(inputInv.getStackInSlot(i));
        return slots;
    }

    /** Chooses the recipe to run: the hottest satisfied one, else the coolest unsatisfied one. */
    private void pick() {
        reselect = false;
        List<ItemStack> slots = inputs();
        RetortRecipes.Entry best = null;
        boolean bestSatisfied = false;
        for (RetortRecipes.Entry entry : RetortRecipes.all(level)) {
            if (entry.maxRuns(slots, 1) < 1)
                continue;
            int min = entry.recipe().minTemperature();
            boolean satisfied = temperature >= min;
            boolean better;
            if (best == null)
                better = true;
            else if (satisfied != bestSatisfied)
                better = satisfied;
            else if (satisfied)
                better = min > best.recipe().minTemperature();
            else
                better = min < best.recipe().minTemperature();
            if (better) {
                best = entry;
                bestSatisfied = satisfied;
            }
        }
        boolean changed = best == null ? current != null : current == null || !best.holder().id().equals(current.holder().id());
        if (changed) {
            // The first pick after a load keeps the saved progress if it is the same recipe.
            boolean saved = current == null && best != null && best.recipe().minTemperature() == needs
                && best.recipe().time() == recipeTime;
            if (!saved) {
                progress = 0;
                stalled = false;
            }
            current = best;
            needs = best == null ? 0 : best.recipe().minTemperature();
            recipeTime = best == null ? 0 : best.recipe().time();
            markDirty();
        }
    }

    /** Runs as many cycles as the batch, the inputs and the room allow; returns how many (0: nothing fits). */
    private int complete(RetortRecipes.Entry entry) {
        RetortingRecipe recipe = entry.recipe();
        List<ItemStack> slots = inputs();
        for (int runs = entry.maxRuns(slots, batch); runs >= 1; runs--) {
            if (!fits(recipe, runs))
                continue;
            entry.take(slots, runs);
            for (int i = 0; i < INPUT_SLOTS; i++)
                inputInv.setStackInSlot(i, slots.get(i));
            for (int i = 0; i < runs; i++)
                for (ItemStack stack : recipe.rollResults(level.random))
                    ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
            FluidStack fluid = recipe.fluidResult();
            if (!fluid.isEmpty())
                tank.fill(fluid.copyWithAmount(fluid.getAmount() * runs), IFluidHandler.FluidAction.EXECUTE);
            return runs;
        }
        return 0;
    }

    private boolean fits(RetortingRecipe recipe, int runs) {
        FluidStack fluid = recipe.fluidResult();
        if (!fluid.isEmpty()) {
            if (!tank.isEmpty() && !FluidStack.isSameFluidSameComponents(tank.getFluid(), fluid))
                return false;
            if (tank.getFluidAmount() + (long) fluid.getAmount() * runs > tank.getCapacity())
                return false;
        }
        ItemStackHandler test = new ItemStackHandler(outputInv.getSlots());
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            test.setStackInSlot(slot, outputInv.getStackInSlot(slot).copy());
        for (ProcessingOutput output : recipe.getRollableResults()) {
            ItemStack stack = output.getStack();
            if (stack.isEmpty())
                continue;
            if (!ItemHandlerHelper.insertItemStacked(test, stack.copyWithCount(stack.getCount() * runs), false).isEmpty())
                return false;
        }
        return true;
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
        ItemHelper.dropContents(level, worldPosition, inputInv);
        ItemHelper.dropContents(level, worldPosition, fuelInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Temperature", temperature);
        compound.putInt("Target", target);
        compound.putInt("BurnLeft", burnLeft);
        compound.putFloat("Progress", progress);
        compound.putBoolean("Stalled", stalled);
        compound.putInt("Needs", needs);
        compound.putInt("RecipeTime", recipeTime);
        compound.putBoolean("Air", airShown);
        compound.putBoolean("Blast", blastShown);
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.put("Inputs", inputInv.serializeNBT(registries));
        compound.put("Fuel", fuelInv.serializeNBT(registries));
        compound.put("Items", outputInv.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        temperature = compound.contains("Temperature") ? compound.getInt("Temperature") : Temperature.AMBIENT;
        target = compound.contains("Target") ? compound.getInt("Target") : Temperature.AMBIENT;
        burnLeft = compound.getInt("BurnLeft");
        progress = compound.getFloat("Progress");
        stalled = compound.getBoolean("Stalled");
        needs = compound.getInt("Needs");
        recipeTime = compound.getInt("RecipeTime");
        airShown = compound.getBoolean("Air");
        blastShown = compound.getBoolean("Blast");
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        inputInv.deserializeNBT(registries, compound.getCompound("Inputs"));
        fuelInv.deserializeNBT(registries, compound.getCompound("Fuel"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
        // The inventories above change the inputs; the recipe is picked again on the next server tick.
        reselect = true;
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        State state = state();
        Component status = switch (state) {
            case TOO_COLD -> Component.translatable("createevenmorerecipes.retort.state.too_cold", needs);
            case RETORTING -> Component.translatable("createevenmorerecipes.retort.state.retorting", progressPercent());
            default -> Component.translatable("createevenmorerecipes.retort.state." + state.name().toLowerCase());
        };
        tooltip.add(line(Component.translatable("createevenmorerecipes.retort.status", status.copy().withStyle(stateColour(state))),
            ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.retort.temperature", temperature,
            Component.translatable(TemperatureBand.of(temperature).langKey())), ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.retort.target", target), ChatFormatting.DARK_GRAY));
        ItemStack fuel = fuelInv.getStackInSlot(0);
        tooltip.add(line(Component.translatable("createevenmorerecipes.retort.fuel", fuel.getCount(), burnLeft / 20),
            burnLeft > 0 || !fuel.isEmpty() ? ChatFormatting.GRAY : ChatFormatting.RED));
        tooltip.add(line(Component.translatable(airShown ? "createevenmorerecipes.retort.air.yes"
            : "createevenmorerecipes.retort.air.no"), airShown ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        tooltip.add(line(Component.translatable(blastShown ? "createevenmorerecipes.retort.blast.yes"
            : "createevenmorerecipes.retort.blast.no"), blastShown ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    private static ChatFormatting stateColour(State state) {
        return switch (state) {
            case RETORTING -> ChatFormatting.GOLD;
            case STALLED, NO_FUEL -> ChatFormatting.RED;
            case TOO_COLD -> ChatFormatting.YELLOW;
            case IDLE -> ChatFormatting.GREEN;
        };
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------

    /** The output tank, drain-only, every face. */
    private class DrainOnly implements IFluidHandler {

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return CinnabarRetortBlockEntity.this.tank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return TANK_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return tank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return tank.drain(maxDrain, action);
        }
    }

    /** Top and sides: slots 0-5 take recipe ingredients, slot 6 takes only Coke. Nothing comes out. */
    private class InHandler implements IItemHandler {

        @Override
        public int getSlots() {
            return INPUT_SLOTS + 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < INPUT_SLOTS ? inputInv.getStackInSlot(slot) : fuelInv.getStackInSlot(0);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot >= INPUT_SLOTS)
                return fuelInv.insertItem(0, stack, simulate);
            if (level == null || !RetortRecipes.isIngredient(level, stack))
                return stack;
            return inputInv.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot < INPUT_SLOTS ? inputInv.getSlotLimit(slot) : fuelInv.getSlotLimit(0);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot >= INPUT_SLOTS)
                return fuelInv.isItemValid(0, stack);
            return level != null && RetortRecipes.isIngredient(level, stack);
        }
    }

    /** Below: the two output slots, extract only. */
    private class OutHandler implements IItemHandler {

        @Override
        public int getSlots() {
            return OUTPUT_SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return outputInv.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return outputInv.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return outputInv.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }
}

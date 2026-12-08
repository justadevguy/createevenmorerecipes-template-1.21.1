package com.more_recipes.even_more_recipes.redstone.bath;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.more_recipes.even_more_recipes.redstone.recipe.StabilizingRecipe;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Stabilizing Bath (R5): a non-kinetic steel tub that dips one kind of part in two bath fluids (recipe type
 * {@code createevenmorerecipes:stabilizing}: one item and one or two fluids in, one item and at most one fluid out,
 * the fluid amounts PER ITEM). Today's recipe: a Supercharged Redstone Lattice, 100 mB Refined Quicksilver and 100 mB
 * Coolant make a Stabilized Redstone Lattice and 100 mB Spent Quicksilver.
 * <p>
 * <b>Tanks.</b> Two input tanks (each takes only fluids some recipe uses; a fluid goes into the tank already holding it,
 * else an empty one) and one output tank (drain only). <b>Cycle.</b> When idle the bath takes up to
 * {@link Params#batch()} items from the input slot if both fluids are there; after the recipe time (divided by
 * {@link Params#speed()}) the fluids are used and the results appear, but only if the output slot and the output tank
 * have room (otherwise it waits at full progress and uses nothing).
 * <p>
 * Tiering: capacities, batch and speed come from {@link Params}; a later tier passes its own to the protected constructor.
 */
public class StabilizingBathBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** Per-tier numbers. {@code speed} multiplies progress per tick, {@code batch} is how many parts are dipped at once. */
    public record Params(int tankCapacity, int batch, float speed) {}

    public static final Params STEEL = new Params(2000, 1, 1f);

    public static final int INPUT_SLOT = 0;
    /** Item handler layout: slot 0 input, slot 1 output. */
    public static final int OUTPUT_SLOT = 1;
    public static final int TANKS = 3;
    public static final int OUT_TANK = 2;

    /** What the bath is doing (goggles). Synced to the client. */
    public enum State { IDLE, STABILIZING, STALLED, MISSING_FLUID }

    private record Cached(RecipeManager manager, List<RecipeHolder<StabilizingRecipe>> recipes) {}

    private static volatile @Nullable Cached cached;

    protected final Params params;
    /** Two input tanks, then the output tank. */
    public final FluidTank[] tanks = new FluidTank[TANKS];
    public final ItemStackHandler inputInv;
    public final ItemStackHandler outputInv;
    private final IItemHandler allItems = new BathItems(true, true);
    private final IItemHandler inOnly = new BathItems(true, false);
    private final IItemHandler outOnly = new BathItems(false, true);
    private final IFluidHandler fluidHandler = new BathFluids();
    /** Client: smoothed fill of each tank. */
    public final LerpedFloat[] levels = {LerpedFloat.linear().startWithValue(0), LerpedFloat.linear().startWithValue(0),
        LerpedFloat.linear().startWithValue(0)};

    private boolean levelInit;
    protected ItemStack dipping = ItemStack.EMPTY;
    protected float progress;
    protected int time = StabilizingRecipe.DEFAULT_TIME;
    private State state = State.IDLE;
    private String missing = "";
    private boolean dirty;

    public StabilizingBathBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        this(type, pos, blockState, STEEL);
    }

    protected StabilizingBathBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, Params params) {
        super(type, pos, blockState);
        this.params = params;
        setLazyTickRate(20);
        for (int i = 0; i < TANKS; i++) {
            final boolean input = i < OUT_TANK;
            tanks[i] = new FluidTank(params.tankCapacity(), input ? this::isRecipeFluid : fs -> true) {
                @Override
                protected void onContentsChanged() {
                    markDirty();
                }
            };
        }
        inputInv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return canTakeInput(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
        outputInv = new ItemStackHandler(1) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new DirectBeltInputBehaviour(this));
    }

    // ---- Recipes ------------------------------------------------------------------------------------------------

    private List<RecipeHolder<StabilizingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Cached current = cached;
        if (current == null || current.manager() != manager) {
            current = new Cached(manager,
                manager.getAllRecipesFor(RedstoneSynthesis.STABILIZING.<SingleRecipeInput, StabilizingRecipe>getType()));
            cached = current;
        }
        return current.recipes();
    }

    /** Whether the input slot takes this stack (a part some recipe dips; the Routed tier also takes packages). */
    protected boolean canTakeInput(ItemStack stack) {
        return recipeFor(stack) != null;
    }

    protected @Nullable StabilizingRecipe recipeFor(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return null;
        for (RecipeHolder<StabilizingRecipe> holder : recipes())
            if (holder.value().getIngredients().get(0).test(stack))
                return holder.value();
        return null;
    }

    /** True if some recipe uses this fluid as a bath fluid. */
    private boolean isRecipeFluid(FluidStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<StabilizingRecipe> holder : recipes())
            for (SizedFluidIngredient ing : holder.value().getFluidIngredients())
                if (ing.ingredient().test(stack))
                    return true;
        return false;
    }

    /** The input tank that holds a fluid matching the ingredient with at least {@code amount} mB, or null. */
    protected @Nullable FluidTank tankFor(SizedFluidIngredient ing, int amount) {
        for (int i = 0; i < OUT_TANK; i++) {
            FluidStack fluid = tanks[i].getFluid();
            if (!fluid.isEmpty() && ing.ingredient().test(fluid) && fluid.getAmount() >= amount)
                return tanks[i];
        }
        return null;
    }

    /** The first fluid ingredient of the recipe the tanks cannot cover for {@code count} parts, or null if all are there. */
    protected @Nullable SizedFluidIngredient missingFluid(StabilizingRecipe recipe, int count) {
        for (SizedFluidIngredient ing : recipe.getFluidIngredients())
            if (tankFor(ing, ing.amount() * count) == null)
                return ing;
        return null;
    }

    protected static String fluidKey(SizedFluidIngredient ing) {
        FluidStack[] fluids = ing.getFluids();
        return fluids.length == 0 ? "" : BuiltInRegistries.FLUID.getKey(fluids[0].getFluid()).toString();
    }

    // ---- Public API ---------------------------------------------------------------------------------------------

    public IItemHandler itemHandler(@Nullable Direction side) {
        if (side == null)
            return allItems;
        return side == Direction.DOWN ? outOnly : inOnly;
    }

    public IFluidHandler fluidHandler() {
        bindTanks();
        return fluidHandler;
    }

    /** Whether this block entity holds its own tanks (and saves them); a lane of a row uses its master's. */
    protected boolean ownsTanks() {
        return true;
    }

    /** Lanes: point {@link #tanks} at the master's tanks. Called before every use of the tanks. */
    protected void bindTanks() {}

    /** The block entity whose tanks, fill levels and fluids this one shows (itself, or a lane's master). */
    public StabilizingBathBlockEntity tankHolder() {
        return this;
    }

    /** Hook of the Routed tier: runs the whole cycle for a package in the input slot. True if it did. */
    protected boolean tickPackage() {
        return false;
    }

    public State state() {
        return state;
    }

    public ItemStack dipping() {
        return dipping;
    }

    public float dipProgress() {
        return dipping.isEmpty() || time <= 0 ? 0 : Math.min(1, progress / time);
    }

    public int dipTime() {
        return time;
    }

    public int comparatorSignal() {
        return ItemHandlerHelper.calcRedstoneFromInventory(outputInv);
    }

    // ---- Processing ---------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        bindTanks();
        if (level.isClientSide) {
            clientTick();
            return;
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
        tickDipping();
    }

    private void tickDipping() {
        if (tickPackage())
            return;
        if (dipping.isEmpty()) {
            progress = 0;
            ItemStack input = inputInv.getStackInSlot(0);
            StabilizingRecipe recipe = recipeFor(input);
            if (recipe == null) {
                setState(State.IDLE, "");
                return;
            }
            int count = Math.min(input.getCount(), params.batch());
            SizedFluidIngredient lacking = missingFluid(recipe, count);
            if (lacking != null) {
                // Try a single part before giving up.
                if (count > 1 && missingFluid(recipe, 1) == null)
                    count = 1;
                else {
                    setState(State.MISSING_FLUID, fluidKey(lacking));
                    return;
                }
            }
            dipping = inputInv.extractItem(0, count, false);
            time = recipe.time();
            markDirty();
        }

        StabilizingRecipe recipe = recipeFor(dipping);
        if (recipe == null) {
            // The recipe is gone (a reload): hand the parts back.
            if (ProcessingOutputs.itemsFit(outputInv, List.of(dipping))) {
                ItemHandlerHelper.insertItemStacked(outputInv, dipping, false);
                dipping = ItemStack.EMPTY;
                progress = 0;
                markDirty();
                setState(State.IDLE, "");
            } else
                setState(State.STALLED, "");
            return;
        }
        time = recipe.time();
        if (progress < time) {
            progress += params.speed();
            setState(State.STABILIZING, "");
            if (level.getGameTime() % 10 == 0)
                dirty = true;
            if (progress < time)
                return;
        }

        int count = dipping.getCount();
        SizedFluidIngredient lacking = missingFluid(recipe, count);
        if (lacking != null) {
            setState(State.MISSING_FLUID, fluidKey(lacking));
            return;
        }
        ItemStack result = recipe.getRollableResults().get(0).getStack();
        List<ItemStack> items = new ArrayList<>();
        items.add(result.copyWithCount(result.getCount() * count));
        boolean fits = ProcessingOutputs.itemsFit(outputInv, items);
        for (FluidStack out : recipe.getFluidResults())
            if (tanks[OUT_TANK].fill(out.copyWithAmount(out.getAmount() * count), IFluidHandler.FluidAction.SIMULATE)
                < out.getAmount() * count)
                fits = false;
        if (!fits) {
            setState(State.STALLED, "");
            return;
        }
        for (SizedFluidIngredient ing : recipe.getFluidIngredients()) {
            FluidTank tank = tankFor(ing, ing.amount() * count);
            if (tank != null)
                tank.drain(ing.amount() * count, IFluidHandler.FluidAction.EXECUTE);
        }
        for (FluidStack out : recipe.getFluidResults())
            tanks[OUT_TANK].fill(out.copyWithAmount(out.getAmount() * count), IFluidHandler.FluidAction.EXECUTE);
        for (ItemStack stack : items)
            ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        dipping = ItemStack.EMPTY;
        progress = 0;
        level.playSound(null, worldPosition, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.4f,
            1.2f + level.random.nextFloat() * 0.2f);
        markDirty();
        setState(State.IDLE, "");
    }

    protected void setState(State value, String missingFluid) {
        if (state == value && missing.equals(missingFluid))
            return;
        state = value;
        missing = missingFluid;
        markDirty();
    }

    protected void markDirty() {
        dirty = true;
        setChanged();
    }

    private void clientTick() {
        for (int i = 0; i < TANKS; i++)
            levels[i].tickChaser();
        if (state == State.STABILIZING && progress < time)
            progress += params.speed();
    }

    // ---- Block entity plumbing ----------------------------------------------------------------------------------

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, inputInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
        if (!dipping.isEmpty())
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, dipping);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Progress", progress);
        compound.putInt("Time", time);
        compound.putInt("State", state.ordinal());
        compound.putString("Missing", missing);
        for (int i = 0; ownsTanks() && i < TANKS; i++)
            compound.put("Tank" + i, tanks[i].writeToNBT(registries, new CompoundTag()));
        compound.put("Input", inputInv.serializeNBT(registries));
        compound.put("Output", outputInv.serializeNBT(registries));
        compound.put("Dipping", dipping.saveOptional(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getFloat("Progress");
        time = Math.max(1, compound.getInt("Time"));
        State[] states = State.values();
        state = states[Math.floorMod(compound.getInt("State"), states.length)];
        missing = compound.getString("Missing");
        for (int i = 0; ownsTanks() && i < TANKS; i++)
            tanks[i].readFromNBT(registries, compound.getCompound("Tank" + i));
        inputInv.deserializeNBT(registries, compound.getCompound("Input"));
        outputInv.deserializeNBT(registries, compound.getCompound("Output"));
        dipping = ItemStack.parseOptional(registries, compound.getCompound("Dipping"));
        super.read(compound, registries, clientPacket);
        if (clientPacket) {
            for (int i = 0; i < TANKS; i++) {
                float target = tanks[i].getFluidAmount() / (float) tanks[i].getCapacity();
                if (levelInit)
                    levels[i].chase(target, 0.3, Chaser.EXP);
                else
                    levels[i].startWithValue(target);
            }
            levelInit = true;
        }
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        bindTanks();
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Component status = switch (state) {
            case IDLE -> Component.translatable("createevenmorerecipes.stabilizing_bath.state.idle");
            case STABILIZING -> Component.translatable("createevenmorerecipes.stabilizing_bath.state.stabilizing",
                Math.round(dipProgress() * 100));
            case STALLED -> Component.translatable("createevenmorerecipes.stabilizing_bath.state.stalled");
            case MISSING_FLUID -> Component.translatable("createevenmorerecipes.stabilizing_bath.state.missing",
                missingName());
        };
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.stabilizing_bath.state", status))
            .withStyle(switch (state) {
                case STABILIZING -> ChatFormatting.AQUA;
                case STALLED, MISSING_FLUID -> ChatFormatting.RED;
                case IDLE -> ChatFormatting.GREEN;
            }));
        if (!dipping.isEmpty())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.stabilizing_bath.dipping",
                dipping.getCount(), dipping.getHoverName())).withStyle(ChatFormatting.GRAY));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    private Component missingName() {
        ResourceLocation id = ResourceLocation.tryParse(missing);
        if (id == null || !BuiltInRegistries.FLUID.containsKey(id))
            return Component.literal("?");
        return BuiltInRegistries.FLUID.get(id).getFluidType().getDescription();
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /** Tanks 0 and 1 fill only (a fluid goes where it already is, else into an empty tank); tank 2 drains only. */
    private class BathFluids implements IFluidHandler {

        @Override
        public int getTanks() {
            return TANKS;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tanks[index].getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return tanks[index].getCapacity();
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return index < OUT_TANK && isRecipeFluid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (!isRecipeFluid(resource))
                return 0;
            for (int i = 0; i < OUT_TANK; i++)
                if (tanks[i].getFluid().is(resource.getFluid()))
                    return tanks[i].fill(resource, action);
            for (int i = 0; i < OUT_TANK; i++)
                if (tanks[i].isEmpty())
                    return tanks[i].fill(resource, action);
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return tanks[OUT_TANK].drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return tanks[OUT_TANK].drain(maxDrain, action);
        }
    }

    /** Slot 0 takes parts the recipes use, slot 1 is the output (extract only). */
    private class BathItems implements IItemHandler {

        private final boolean in;
        private final boolean out;

        BathItems(boolean in, boolean out) {
            this.in = in;
            this.out = out;
        }

        @Override
        public int getSlots() {
            return 2;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == INPUT_SLOT ? inputInv.getStackInSlot(0) : outputInv.getStackInSlot(0);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return in && slot == INPUT_SLOT ? inputInv.insertItem(0, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (!out || slot != OUTPUT_SLOT)
                return ItemStack.EMPTY;
            return outputInv.extractItem(0, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == INPUT_SLOT ? inputInv.getSlotLimit(0) : outputInv.getSlotLimit(0);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return in && slot == INPUT_SLOT && inputInv.isItemValid(0, stack);
        }
    }
}

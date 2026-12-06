package com.more_recipes.even_more_recipes.frontier.galvanizing;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.ore_processing.OreMetal;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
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
 * The Galvanizing Vat: a non-kinetic iron tub on a heater that dips parts into a bath of molten zinc (recipe type
 * {@code createevenmorerecipes:galvanizing}: one item and an amount of molten zinc PER ITEM make one result).
 * <p>
 * <b>Heat.</b> The block below is read on lazy ticks and neighbour changes ({@link AutoclaveHeat}). Melting and
 * dipping both need <b>Heated</b> (or hotter): without it the vat makes no progress, uses nothing and says
 * {@link State#NEEDS_HEAT}. It is a {@link HeatDemander}, so a Lava Heater or Coke Firebox only burns while there is
 * zinc to melt or parts to dip.
 * <p>
 * <b>The bath</b> is a {@value #TANK_CAPACITY} mB tank of molten zinc and is <b>fill-only</b>: pipes may fill it, nothing
 * can drain it (so the vat is no route to a heated, extractable Molten Zinc). The <b>melt slot</b> takes zinc ingots
 * (90 mB, 20 ticks), nuggets (10 mB, 2 ticks) and blocks (810 mB, 180 ticks) and melts one at a time while Heated and
 * while the item fits in the bath.
 * <p>
 * <b>Dipping.</b> The <b>work slot</b> queues parts of one kind. When idle and Heated the vat takes up to
 * {@value #MAX_BATCH} of them (as many as the bath has zinc for) into the bath, and after the recipe's
 * {@code processing_time} ticks they come out galvanized; the zinc is used when the cycle completes.
 * <b>Stall rule</b>: a finished cycle completes only if ALL its results fit in the 9-slot output buffer; otherwise it
 * waits at full progress and uses nothing.
 * <p>
 * Item handler (all sides, belts and funnels through {@link DirectBeltInputBehaviour}): slot 0 melt, slot 1 work
 * (insert only what fits), slots 2 to 10 the output (extract only). Fluid handler: fill only.
 */
public class GalvanizingVatBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, HeatDemander {

    public static final int TANK_CAPACITY = 2000;
    public static final int MAX_BATCH = 16;
    public static final int DEFAULT_TIME = 40;
    public static final int MELT_SLOT = 0;
    public static final int WORK_SLOT = 1;
    /** Item handler slots that take items; the output buffer follows. */
    public static final int INPUT_SLOTS = 2;
    public static final int OUTPUT_SLOTS = 9;
    /** Millibuckets of molten zinc per zinc item, and ticks per 90 mB melted. */
    public static final int INGOT_AMOUNT = 90;
    public static final int NUGGET_AMOUNT = 10;
    public static final int BLOCK_AMOUNT = 810;
    private static final int TICKS_PER_INGOT = 20;

    private static final TagKey<Item> ZINC_INGOTS = tag("ingots/zinc");
    private static final TagKey<Item> ZINC_NUGGETS = tag("nuggets/zinc");
    private static final TagKey<Item> ZINC_BLOCKS = tag("storage_blocks/zinc");

    /** What the vat is doing (goggles). Synced to the client. */
    public enum State { IDLE, DIPPING, STALLED, NEEDS_HEAT, NEEDS_ZINC }

    /** Recipes for one recipe manager (shared by every vat). */
    private record Cached(RecipeManager manager, List<RecipeHolder<GalvanizingRecipe>> recipes) {}

    private static volatile @Nullable Cached cached;

    // These are assigned after super(): nothing here may be needed by Create's constructor.
    public final FluidTank tank;
    public final ItemStackHandler meltInv;
    public final ItemStackHandler workInv;
    public final ItemStackHandler outputInv;
    private final IItemHandler itemHandler = new VatItems();
    private final IFluidHandler fluidHandler = new BathFluids();
    /** Client: the fill of the bath, smoothed. */
    public final LerpedFloat fluidLevel = LerpedFloat.linear().startWithValue(0);

    private boolean levelInit;
    private ItemStack dipping = ItemStack.EMPTY;
    private float progress;
    private int time = DEFAULT_TIME;
    private int meltProgress;
    private boolean melting;
    private State state = State.IDLE;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean heatScanRequested = true;
    private boolean dirty;

    public GalvanizingVatBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
        setLazyTickRate(10);
        tank = new FluidTank(TANK_CAPACITY, GalvanizingVatBlockEntity::isMoltenZinc) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
        meltInv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return meltAmount(stack) > 0;
            }

            @Override
            protected void onContentsChanged(int slot) {
                if (getStackInSlot(slot).isEmpty())
                    meltProgress = 0;
                markDirty();
            }
        };
        workInv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return isRecipeItem(stack);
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
    }

    private static TagKey<Item> tag(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        // Belts and chutes facing the vat insert through the item handler.
        behaviours.add(new DirectBeltInputBehaviour(this));
    }

    // ---- Zinc ---------------------------------------------------------------------------------------------------

    /** True for the molten zinc fluid (the only thing the bath holds). */
    public static boolean isMoltenZinc(FluidStack stack) {
        return !stack.isEmpty() && stack.getFluid() == OreProcessing.molten(OreMetal.ZINC).source().get();
    }

    /** Millibuckets of molten zinc a zinc item makes (0 for anything else). */
    public static int meltAmount(ItemStack stack) {
        if (stack.isEmpty())
            return 0;
        if (stack.is(ZINC_BLOCKS))
            return BLOCK_AMOUNT;
        if (stack.is(ZINC_INGOTS))
            return INGOT_AMOUNT;
        if (stack.is(ZINC_NUGGETS))
            return NUGGET_AMOUNT;
        return 0;
    }

    /** Ticks one item takes to melt: 20 per 90 mB, at least 2. */
    public static int meltTicks(int amount) {
        return Math.max(2, amount * TICKS_PER_INGOT / INGOT_AMOUNT);
    }

    // ---- Recipes ------------------------------------------------------------------------------------------------

    private List<RecipeHolder<GalvanizingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Cached current = cached;
        if (current == null || current.manager() != manager) {
            current = new Cached(manager,
                manager.getAllRecipesFor(GalvanizingVats.GALVANIZING.<SingleRecipeInput, GalvanizingRecipe>getType()));
            cached = current;
        }
        return current.recipes();
    }

    private @Nullable GalvanizingRecipe recipeFor(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return null;
        for (RecipeHolder<GalvanizingRecipe> holder : recipes())
            if (holder.value().ingredient().test(stack))
                return holder.value();
        return null;
    }

    private boolean isRecipeItem(ItemStack stack) {
        return recipeFor(stack) != null;
    }

    // ---- Public API ---------------------------------------------------------------------------------------------

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public State state() {
        return state;
    }

    public ItemStack dipping() {
        return dipping;
    }

    public boolean melting() {
        return melting;
    }

    /** Progress of the current dipping cycle, 0 to 1. */
    public float dipProgress() {
        return dipping.isEmpty() || time <= 0 ? 0 : Math.min(1, progress / time);
    }

    /** Length of the current dipping cycle in ticks. */
    public int dipTime() {
        return time;
    }

    public AutoclaveHeat heat() {
        return heat;
    }

    public boolean heated() {
        return heat.satisfies(HeatCondition.HEATED);
    }

    /** Asks for a new look at the heater below (a neighbour changed). Done on the next tick. */
    public void requestHeatScan() {
        heatScanRequested = true;
    }

    /** Heated while there is zinc to melt or parts to dip (nothing while stalled, or with neither zinc nor parts). */
    @Override
    public HeatCondition heatDemand() {
        if (state == State.STALLED)
            return HeatCondition.NONE;
        ItemStack melt = meltInv.getStackInSlot(MELT_SLOT);
        int amount = meltAmount(melt);
        if (amount > 0 && TANK_CAPACITY - tank.getFluidAmount() >= amount)
            return HeatCondition.HEATED;
        if (!dipping.isEmpty())
            return HeatCondition.HEATED;
        GalvanizingRecipe recipe = recipeFor(workInv.getStackInSlot(0));
        if (recipe != null && tank.getFluidAmount() >= recipe.bathPerItem())
            return HeatCondition.HEATED;
        return HeatCondition.NONE;
    }

    // ---- Processing ---------------------------------------------------------------------------------------------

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

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            clientTick();
            return;
        }
        if (heatScanRequested) {
            heatScanRequested = false;
            scanHeat();
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
        boolean heated = heated();
        tickMelting(heated);
        tickDipping(heated);
    }

    /** One zinc item at a time, while Heated and while it fits in the bath. */
    private void tickMelting(boolean heated) {
        int amount = meltAmount(meltInv.getStackInSlot(MELT_SLOT));
        boolean can = amount > 0 && heated && TANK_CAPACITY - tank.getFluidAmount() >= amount;
        if (amount == 0)
            meltProgress = 0;
        setMelting(can);
        if (!can)
            return;
        if (++meltProgress < meltTicks(amount))
            return;
        meltProgress = 0;
        meltInv.extractItem(MELT_SLOT, 1, false);
        tank.fill(new FluidStack(OreProcessing.molten(OreMetal.ZINC).source().get(), amount), IFluidHandler.FluidAction.EXECUTE);
    }

    private void tickDipping(boolean heated) {
        if (dipping.isEmpty()) {
            progress = 0;
            ItemStack work = workInv.getStackInSlot(0);
            GalvanizingRecipe recipe = recipeFor(work);
            if (recipe == null) {
                setState(State.IDLE);
                return;
            }
            if (!heated) {
                setState(State.NEEDS_HEAT);
                return;
            }
            int batch = Math.min(Math.min(work.getCount(), MAX_BATCH), tank.getFluidAmount() / recipe.bathPerItem());
            if (batch <= 0 || !recipe.bath().ingredient().test(tank.getFluid())) {
                setState(State.NEEDS_ZINC);
                return;
            }
            dipping = workInv.extractItem(0, batch, false);
            time = recipe.time();
            markDirty();
        }

        GalvanizingRecipe recipe = recipeFor(dipping);
        if (recipe == null) {
            // The recipe is gone (a data pack reload): hand the parts back to the output buffer, or wait.
            if (ProcessingOutputs.itemsFit(outputInv, List.of(dipping))) {
                ItemHandlerHelper.insertItemStacked(outputInv, dipping, false);
                dipping = ItemStack.EMPTY;
                progress = 0;
                markDirty();
                setState(State.IDLE);
            } else
                setState(State.STALLED);
            return;
        }
        if (!heated) {
            setState(State.NEEDS_HEAT);
            return;
        }
        time = recipe.time();
        if (progress < time) {
            progress++;
            setState(State.DIPPING);
            if (level.getGameTime() % 10 == 0)
                dirty = true;
            if (progress < time)
                return;
        }

        int need = recipe.bathPerItem() * dipping.getCount();
        if (tank.getFluidAmount() < need || !recipe.bath().ingredient().test(tank.getFluid())) {
            setState(State.NEEDS_ZINC);
            return;
        }
        ItemStack result = recipe.result();
        List<ItemStack> items = new ArrayList<>();
        items.add(result.copyWithCount(result.getCount() * dipping.getCount()));
        if (!ProcessingOutputs.itemsFit(outputInv, items)) {
            // Output is full: keep the progress and try again next tick.
            setState(State.STALLED);
            return;
        }
        tank.drain(need, IFluidHandler.FluidAction.EXECUTE);
        for (ItemStack stack : items)
            ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        dipping = ItemStack.EMPTY;
        progress = 0;
        level.playSound(null, worldPosition, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.4f,
            0.8f + level.random.nextFloat() * 0.2f);
        markDirty();
        setState(State.IDLE);
    }

    private void setState(State value) {
        if (state == value)
            return;
        state = value;
        markDirty();
    }

    private void setMelting(boolean value) {
        if (melting == value)
            return;
        melting = value;
        markDirty();
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    /** Embers over the bath while it melts or dips, and the odd crackle. */
    private void clientTick() {
        fluidLevel.tickChaser();
        boolean dipped = state == State.DIPPING;
        if (dipped && progress < time)
            progress++;
        if ((!dipped && !melting) || level.getGameTime() % 4 != 0)
            return;
        var random = level.random;
        double x = worldPosition.getX() + 0.25 + random.nextDouble() * 0.5;
        double z = worldPosition.getZ() + 0.25 + random.nextDouble() * 0.5;
        level.addParticle(random.nextInt(3) == 0 ? ParticleTypes.LAVA : ParticleTypes.SMOKE, x,
            worldPosition.getY() + 14 / 16.0, z, 0, 0.02, 0);
        if (random.nextInt(20) == 0)
            level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.3f, 0.8f + random.nextFloat() * 0.4f, false);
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
        ItemHelper.dropContents(level, worldPosition, meltInv);
        ItemHelper.dropContents(level, worldPosition, workInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
        if (!dipping.isEmpty())
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, dipping);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Progress", progress);
        compound.putInt("Time", time);
        compound.putInt("MeltProgress", meltProgress);
        compound.putBoolean("Melting", melting);
        compound.putInt("State", state.ordinal());
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        compound.put("Bath", tank.writeToNBT(registries, new CompoundTag()));
        compound.put("Melt", meltInv.serializeNBT(registries));
        compound.put("Work", workInv.serializeNBT(registries));
        compound.put("Items", outputInv.serializeNBT(registries));
        compound.put("Dipping", dipping.saveOptional(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getFloat("Progress");
        time = Math.max(1, compound.getInt("Time"));
        meltProgress = compound.getInt("MeltProgress");
        melting = compound.getBoolean("Melting");
        State[] states = State.values();
        state = states[Math.floorMod(compound.getInt("State"), states.length)];
        HeatLevel[] levels = HeatLevel.values();
        heat = new AutoclaveHeat(levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        tank.readFromNBT(registries, compound.getCompound("Bath"));
        meltInv.deserializeNBT(registries, compound.getCompound("Melt"));
        workInv.deserializeNBT(registries, compound.getCompound("Work"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
        dipping = ItemStack.parseOptional(registries, compound.getCompound("Dipping"));
        heatScanRequested = true;
        super.read(compound, registries, clientPacket);
        if (clientPacket) {
            float target = tank.getFluidAmount() / (float) tank.getCapacity();
            if (levelInit)
                fluidLevel.chase(target, 0.3, Chaser.EXP);
            else
                fluidLevel.startWithValue(target);
            levelInit = true;
        }
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(line(Component.translatable("createevenmorerecipes.galvanizing_vat.state",
            Component.translatable("createevenmorerecipes.galvanizing_vat.state." + state.name().toLowerCase())
                .withStyle(stateColour())), ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.crucible.heat",
            Component.translatable("createevenmorerecipes.crucible.heat." + heat.key())),
            heated() ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        if (!dipping.isEmpty())
            tooltip.add(line(Component.translatable("createevenmorerecipes.galvanizing_vat.dipping", dipping.getCount(),
                dipping.getHoverName(), Math.round(dipProgress() * 100)), ChatFormatting.AQUA));
        ItemStack melt = meltInv.getStackInSlot(MELT_SLOT);
        if (!melt.isEmpty()) {
            int amount = meltAmount(melt);
            tooltip.add(line(Component.translatable("createevenmorerecipes.galvanizing_vat.melting", melt.getCount(),
                melt.getHoverName(), melting && amount > 0 ? meltProgress * 100 / meltTicks(amount) : 0),
                melting ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        }
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    private ChatFormatting stateColour() {
        return switch (state) {
            case DIPPING -> ChatFormatting.GOLD;
            case STALLED, NEEDS_HEAT, NEEDS_ZINC -> ChatFormatting.RED;
            case IDLE -> ChatFormatting.GREEN;
        };
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /** Fill-only: pipes can top the bath up with molten zinc, nothing can take it out. */
    private class BathFluids implements IFluidHandler {

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return tank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return isMoltenZinc(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return isMoltenZinc(resource) ? tank.fill(resource, action) : 0;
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

    /**
     * Slot 0 melts zinc, slot 1 queues parts to dip (insert only what fits; a part no recipe takes any more, left over
     * after a reload, may be taken back out), slots 2 to 10 are the output buffer (extract only).
     */
    private class VatItems implements IItemHandler {

        @Override
        public int getSlots() {
            return INPUT_SLOTS + OUTPUT_SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return switch (slot) {
                case MELT_SLOT -> meltInv.getStackInSlot(0);
                case WORK_SLOT -> workInv.getStackInSlot(0);
                default -> outputInv.getStackInSlot(slot - INPUT_SLOTS);
            };
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return switch (slot) {
                case MELT_SLOT -> meltInv.insertItem(0, stack, simulate);
                case WORK_SLOT -> workInv.insertItem(0, stack, simulate);
                default -> stack;
            };
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot >= INPUT_SLOTS)
                return outputInv.extractItem(slot - INPUT_SLOTS, amount, simulate);
            if (slot == WORK_SLOT && !isRecipeItem(workInv.getStackInSlot(0)))
                return workInv.extractItem(0, amount, simulate);
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return switch (slot) {
                case MELT_SLOT -> meltInv.getSlotLimit(0);
                case WORK_SLOT -> workInv.getSlotLimit(0);
                default -> outputInv.getSlotLimit(slot - INPUT_SLOTS);
            };
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case MELT_SLOT -> meltInv.isItemValid(0, stack);
                case WORK_SLOT -> workInv.isItemValid(0, stack);
                default -> false;
            };
        }
    }
}

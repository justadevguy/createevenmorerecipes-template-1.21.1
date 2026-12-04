package com.more_recipes.even_more_recipes.parallel.assembly;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe.SequencedAssembly;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * Assembly Station: runs a whole Create Sequenced Assembly recipe on its own, on up to {@value #WORK_SLOTS} items at
 * once, instead of a belt line of deployers, spouts, presses and saws.
 * <ul>
 * <li>The filter slot on top picks the result; the recipe is the first {@code create:sequenced_assembly} (by id)
 * whose main result is that item.</li>
 * <li>Funnels, belts, pipes and arms supply it: the recipe's base item goes to a work slot, items a deploying step
 * uses go to the supplies, fluids a filling step uses go to the tanks. Only finished items can be taken out.</li>
 * <li>Each work item does its next step once it has the step's supplies; a step takes {@value #WORK_PER_STEP} / RPM
 * ticks. Deploying uses up (or damages) a supply item, filling drains the tanks, pressing and cutting need nothing.
 * Step types from other mods stall the item.</li>
 * <li>Steps advance with our own copy of Create's (private) sequenced-assembly logic rather than Create's
 * {@code enforceNextResult}, which is shared state and not safe with several items in flight.</li>
 * </ul>
 */
public class AssemblyStationBlockEntity extends KineticBlockEntity implements CompressedMachine {

    public static final int WORK_SLOTS = 4;
    public static final int SUPPLY_SLOTS = 9;
    public static final int OUTPUT_SLOTS = 9;
    public static final int TANK_CAPACITY = 4000;
    /** RPM × ticks per step: 10 ticks at 256 RPM, 160 at 16 RPM. */
    public static final int WORK_PER_STEP = 2560;
    /** Most of one supply item the station takes. */
    public static final int SUPPLY_LIMIT = 64;
    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 12;

    // The Compressed Assembly Station: 4x the work slots, 2x the outputs and speed, 10x the tanks (like compressed
    // fluid tanks), 4x the supply limit; 8x the stress (CompressedMachine).
    public static final int COMPRESSED_WORK_SLOTS = 16;
    public static final int COMPRESSED_OUTPUT_SLOTS = 18;
    public static final int COMPRESSED_TANK_CAPACITY = 40000;
    public static final int COMPRESSED_WORK_PER_STEP = WORK_PER_STEP / SPEED_MULTIPLIER;
    public static final int COMPRESSED_SUPPLY_LIMIT = 256;

    private final ParallelTier tier;
    /** This station's sizes: the constants above, or their COMPRESSED_ versions. */
    public final int workSlots, outputSlots, workPerStep, supplyLimit;

    public final ItemStackHandler workInv;
    public final ItemStackHandler supplyInv;
    public final ItemStackHandler outputInv;
    public final FluidTank[] tanks;
    public final IItemHandler itemCapability;
    public final IFluidHandler fluidCapability;

    private final float[] progress;
    /** A work slot holding a finished item that didn't fit in the output yet. */
    private final boolean[] done;
    private FilteringBehaviour filtering;
    private boolean syncPending;

    @Nullable
    private RecipeHolder<SequencedAssemblyRecipe> recipe;
    /** The filter {@link #recipe} was resolved for; null until the first lookup. */
    @Nullable
    private ItemStack recipeFilter;
    @Nullable
    private RecipeManager recipeFrom;

    /** Nothing here is used by Create's constructor (addBehaviours only sets {@link #filtering}), so it can wait. */
    public AssemblyStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state);
        this.tier = tier;
        workSlots = tier.compressed() ? COMPRESSED_WORK_SLOTS : WORK_SLOTS;
        outputSlots = tier.compressed() ? COMPRESSED_OUTPUT_SLOTS : OUTPUT_SLOTS;
        workPerStep = tier.compressed() ? COMPRESSED_WORK_PER_STEP : WORK_PER_STEP;
        supplyLimit = tier.compressed() ? COMPRESSED_SUPPLY_LIMIT : SUPPLY_LIMIT;
        int tankCapacity = tier.compressed() ? COMPRESSED_TANK_CAPACITY : TANK_CAPACITY;

        workInv = new ItemStackHandler(workSlots) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            protected void onContentsChanged(int slot) {
                inventoryChanged();
            }
        };
        supplyInv = new ItemStackHandler(SUPPLY_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                inventoryChanged();
            }
        };
        outputInv = new ItemStackHandler(outputSlots) {
            @Override
            protected void onContentsChanged(int slot) {
                inventoryChanged();
            }
        };
        tanks = new FluidTank[] {tank(tankCapacity), tank(tankCapacity)};
        itemCapability = new StationInventory();
        fluidCapability = new StationTanks();
        progress = new float[workSlots];
        done = new boolean[workSlots];
    }

    @Override
    public boolean isCompressed() {
        return tier.compressed();
    }

    public ParallelTier tier() {
        return tier;
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<AssemblyStationBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemCapability);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidCapability);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP));
        behaviours.add(filtering);
        behaviours.add(new DirectBeltInputBehaviour(this));
        super.addBehaviours(behaviours);
    }

    // --- recipe ---------------------------------------------------------------------------------------------------

    /**
     * The sequenced assembly recipe whose main result is the filter item, or null. Cached by filter stack rather than
     * by Create's filter callback, which only fires on the server: the client gets its filter through {@code read}.
     * The client never caches, because its recipe manager is the same object across {@code /reload}.
     */
    @Nullable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public RecipeHolder<SequencedAssemblyRecipe> recipe() {
        if (level == null)
            return null;
        RecipeManager manager = level.getRecipeManager();
        ItemStack filter = filtering == null ? ItemStack.EMPTY : filtering.getFilter();
        if (level.isClientSide || recipeFrom != manager || recipeFilter == null
            || !ItemStack.isSameItemSameComponents(recipeFilter, filter)) {
            recipeFrom = manager;
            recipeFilter = filter.copy();
            recipe = null;
            if (!filter.isEmpty()) {
                List<RecipeHolder<SequencedAssemblyRecipe>> all = manager.getAllRecipesFor(
                    (RecipeType<SequencedAssemblyRecipe>) (RecipeType) AllRecipeTypes.SEQUENCED_ASSEMBLY.getType());
                recipe = all.stream()
                    .filter(r -> !r.value().resultPool.isEmpty()
                        && ItemStack.isSameItem(r.value().resultPool.getFirst().getStack(), filter))
                    .min(Comparator.comparing(r -> r.id().toString()))
                    .orElse(null);
            }
        }
        return recipe;
    }

    /** Steps done on this item so far, or -1 if it isn't (a stage of) the current recipe. */
    private int stepOf(ItemStack stack, RecipeHolder<SequencedAssemblyRecipe> recipe) {
        SequencedAssembly progress = stack.get(AllDataComponents.SEQUENCED_ASSEMBLY);
        if (progress != null)
            return progress.id().equals(recipe.id()) && ItemStack.isSameItem(stack, recipe.value().getTransitionalItem())
                ? progress.step() : -1;
        return recipe.value().getIngredient().test(stack) ? 0 : -1;
    }

    private static ProcessingRecipe<?, ?> step(SequencedAssemblyRecipe recipe, int step) {
        List<SequencedRecipe<?>> sequence = recipe.getSequence();
        return sequence.get(step % sequence.size()).getRecipe();
    }

    private static int totalSteps(SequencedAssemblyRecipe recipe) {
        return recipe.getSequence().size() * Math.max(1, recipe.getLoops());
    }

    // --- work -----------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (syncPending) {
            syncPending = false;
            sendData();
        }

        flushDone();
        RecipeHolder<SequencedAssemblyRecipe> recipe = recipe();
        float speed = Math.abs(getSpeed());
        if (recipe == null || speed == 0)
            return;

        for (int slot = 0; slot < workSlots; slot++) {
            ItemStack item = workInv.getStackInSlot(slot);
            if (item.isEmpty() || done[slot])
                continue;
            int step = stepOf(item, recipe);
            if (step < 0 || missing(recipe.value(), step) != null || !outputRoom()) {
                progress[slot] = 0;
                continue;
            }
            progress[slot] += speed;
            if (progress[slot] >= workPerStep) {
                progress[slot] = 0;
                perform(slot, item, step, recipe);
            }
        }
    }

    /** What step {@code step} still needs (a supply item or fluid), or null if it can run now. */
    @Nullable
    private Component missing(SequencedAssemblyRecipe recipe, int step) {
        ProcessingRecipe<?, ?> r = step(recipe, step);
        if (r instanceof DeployerApplicationRecipe deploying)
            return supplySlot(deploying.getRequiredHeldItem()) < 0 ? name(deploying.getRequiredHeldItem()) : null;
        if (r instanceof FillingRecipe filling)
            return tankFor(filling.getRequiredFluid()) == null ? fluidName(filling.getRequiredFluid()) : null;
        if (r instanceof PressingRecipe || r instanceof CuttingRecipe)
            return null;
        return Component.translatable("createevenmorerecipes.assembly_station.unsupported_step");
    }

    private void perform(int slot, ItemStack item, int step, RecipeHolder<SequencedAssemblyRecipe> holder) {
        SequencedAssemblyRecipe recipe = holder.value();
        ProcessingRecipe<?, ?> r = step(recipe, step);
        RandomSource random = level.random;

        if (r instanceof DeployerApplicationRecipe deploying)
            useSupply(supplySlot(deploying.getRequiredHeldItem()), deploying.shouldKeepHeldItem());
        if (r instanceof FillingRecipe filling) {
            FluidTank tank = tankFor(filling.getRequiredFluid());
            if (tank != null)
                tank.drain(filling.getRequiredFluid().amount(), IFluidHandler.FluidAction.EXECUTE);
        }
        // Step byproducts (result 0 is the transitional item, replaced below).
        List<ProcessingOutput> outputs = r.getRollableResults();
        for (int i = 1; i < outputs.size(); i++)
            toOutput(outputs.get(i).rollOutput(random));

        int size = recipe.getSequence().size();
        ItemStack next;
        if ((step + 1f) / size >= Math.max(1, recipe.getLoops())) {
            next = rollResult(recipe, random);
            done[slot] = true;
        } else {
            next = recipe.getTransitionalItem().copyWithCount(1);
            next.set(AllDataComponents.SEQUENCED_ASSEMBLY,
                new SequencedAssembly(holder.id(), step + 1, (step + 1f) / totalSteps(recipe)));
        }
        workInv.setStackInSlot(slot, next);
        flushDone();
    }

    /** Create's private {@code SequencedAssemblyRecipe.rollResult}: one weighted pick from the result pool. */
    private static ItemStack rollResult(SequencedAssemblyRecipe recipe, RandomSource random) {
        float total = 0;
        for (ProcessingOutput entry : recipe.resultPool)
            total += entry.getChance();
        float roll = random.nextFloat() * total;
        for (ProcessingOutput entry : recipe.resultPool) {
            roll -= entry.getChance();
            if (roll < 0)
                return entry.getStack().copy();
        }
        return ItemStack.EMPTY;
    }

    private void useSupply(int slot, boolean keep) {
        if (slot < 0)
            return;
        ItemStack supply = supplyInv.getStackInSlot(slot);
        if (supply.isDamageableItem()) {
            ItemStack used = supply.copy();
            used.hurtAndBreak(1, (ServerLevel) level, null, item -> {});
            supplyInv.setStackInSlot(slot, used);
            return;
        }
        if (keep)
            return;
        ItemStack remainder = supply.getCraftingRemainingItem();
        supplyInv.extractItem(slot, 1, false);
        if (!remainder.isEmpty())
            toOutput(remainder);
    }

    private void toOutput(ItemStack stack) {
        if (stack.isEmpty())
            return;
        ItemStack left = ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        if (!left.isEmpty())
            Block.popResource(level, worldPosition.above(), left);
    }

    /** Finished items move from their work slot to the output as soon as there's room. */
    private void flushDone() {
        for (int slot = 0; slot < workSlots; slot++) {
            if (!done[slot])
                continue;
            ItemStack item = workInv.getStackInSlot(slot);
            if (item.isEmpty()) {
                done[slot] = false;
                continue;
            }
            if (ItemHandlerHelper.insertItemStacked(outputInv, item.copy(), true).isEmpty()) {
                ItemHandlerHelper.insertItemStacked(outputInv, item.copy(), false);
                workInv.setStackInSlot(slot, ItemStack.EMPTY);
                done[slot] = false;
            }
        }
    }

    /** Room for a step's byproducts: at least two free output slots. */
    private boolean outputRoom() {
        int free = 0;
        for (int i = 0; i < outputSlots; i++)
            if (outputInv.getStackInSlot(i).isEmpty())
                free++;
        return free >= 2;
    }

    void clearDone() {
        for (int slot = 0; slot < workSlots; slot++)
            if (workInv.getStackInSlot(slot).isEmpty())
                done[slot] = false;
    }

    private int supplySlot(Ingredient ingredient) {
        for (int slot = 0; slot < SUPPLY_SLOTS; slot++) {
            ItemStack stack = supplyInv.getStackInSlot(slot);
            if (!stack.isEmpty() && ingredient.test(stack))
                return slot;
        }
        return -1;
    }

    @Nullable
    private FluidTank tankFor(SizedFluidIngredient fluid) {
        for (FluidTank tank : tanks)
            if (fluid.test(tank.getFluid()))
                return tank;
        return null;
    }

    // --- what the station accepts ---------------------------------------------------------------------------------

    private boolean isSupply(ItemStack stack, SequencedAssemblyRecipe recipe) {
        for (SequencedRecipe<?> step : recipe.getSequence())
            if (step.getRecipe() instanceof DeployerApplicationRecipe deploying && deploying.getRequiredHeldItem().test(stack))
                return true;
        return false;
    }

    private boolean isStepFluid(FluidStack fluid, SequencedAssemblyRecipe recipe) {
        for (SequencedRecipe<?> step : recipe.getSequence())
            if (step.getRecipe() instanceof FillingRecipe filling && filling.getRequiredFluid().ingredient().test(fluid))
                return true;
        return false;
    }

    private int supplyRoom(ItemStack stack) {
        int held = 0;
        for (int slot = 0; slot < SUPPLY_SLOTS; slot++)
            if (ItemStack.isSameItemSameComponents(supplyInv.getStackInSlot(slot), stack))
                held += supplyInv.getStackInSlot(slot).getCount();
        return Math.max(0, supplyLimit - held);
    }

    private FluidTank tank(int capacity) {
        return new FluidTank(capacity) {
            @Override
            protected void onContentsChanged() {
                inventoryChanged();
            }
        };
    }

    private void inventoryChanged() {
        setChanged();
        syncPending = true;
    }

    // --- saving, dropping, goggles --------------------------------------------------------------------------------

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, workInv);
        ItemHelper.dropContents(level, worldPosition, supplyInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Work", workInv.serializeNBT(registries));
        compound.put("Supplies", supplyInv.serializeNBT(registries));
        compound.put("Output", outputInv.serializeNBT(registries));
        for (int i = 0; i < tanks.length; i++)
            compound.put("Tank" + i, tanks[i].writeToNBT(registries, new CompoundTag()));
        for (int i = 0; i < workSlots; i++) {
            compound.putFloat("Progress" + i, progress[i]);
            compound.putBoolean("Done" + i, done[i]);
        }
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        workInv.deserializeNBT(registries, compound.getCompound("Work"));
        supplyInv.deserializeNBT(registries, compound.getCompound("Supplies"));
        outputInv.deserializeNBT(registries, compound.getCompound("Output"));
        for (int i = 0; i < tanks.length; i++)
            tanks[i].readFromNBT(registries, compound.getCompound("Tank" + i));
        for (int i = 0; i < workSlots; i++) {
            progress[i] = compound.getFloat("Progress" + i);
            done[i] = compound.getBoolean("Done" + i);
        }
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable(getBlockState().getBlock().getDescriptionId())));
        ItemStack filter = filtering.getFilter();
        RecipeHolder<SequencedAssemblyRecipe> holder = recipe();
        if (filter.isEmpty()) {
            tooltip.add(line(Component.translatable("createevenmorerecipes.assembly_station.no_filter"), ChatFormatting.GRAY));
        } else if (holder == null) {
            tooltip.add(line(Component.translatable("createevenmorerecipes.assembly_station.no_recipe", filter.getHoverName()), ChatFormatting.RED));
        } else {
            SequencedAssemblyRecipe recipe = holder.value();
            tooltip.add(line(Component.translatable("createevenmorerecipes.assembly_station.making", filter.getHoverName()), ChatFormatting.GRAY));
            for (int slot = 0; slot < workSlots; slot++) {
                ItemStack item = workInv.getStackInSlot(slot);
                if (item.isEmpty() || done[slot])
                    continue;
                int step = stepOf(item, holder);
                if (step < 0)
                    continue;
                Component need = missing(recipe, step);
                Component status = Component.translatable("createevenmorerecipes.assembly_station.step", step + 1, totalSteps(recipe));
                if (need != null)
                    status = status.copy().append(" ").append(Component.translatable("createevenmorerecipes.assembly_station.needs", need));
                tooltip.add(line(status, need == null ? ChatFormatting.GREEN : ChatFormatting.GOLD));
            }
        }
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static Component name(Ingredient ingredient) {
        ItemStack[] options = ingredient.getItems();
        return options.length > 0 ? options[0].getHoverName() : Component.literal("?");
    }

    private static Component fluidName(SizedFluidIngredient fluid) {
        FluidStack[] options = fluid.getFluids();
        return options.length > 0
            ? Component.literal(fluid.amount() + " mB ").append(options[0].getHoverName())
            : Component.literal(fluid.amount() + " mB");
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    @Nullable
    public ResourceLocation recipeId() {
        RecipeHolder<SequencedAssemblyRecipe> holder = recipe();
        return holder == null ? null : holder.id();
    }

    // --- capabilities ---------------------------------------------------------------------------------------------

    /** Work slots (the recipe's base or in-progress item), then supplies, then outputs (the only extractable ones). */
    private class StationInventory extends CombinedInvWrapper {

        StationInventory() {
            super(workInv, supplyInv, outputInv);
        }

        private IItemHandler part(int slot) {
            return getHandlerFromIndex(getIndexForSlot(slot));
        }

        private boolean accepts(int slot, ItemStack stack) {
            RecipeHolder<SequencedAssemblyRecipe> holder = recipe();
            if (holder == null || stack.isEmpty())
                return false;
            IItemHandler part = part(slot);
            if (part == workInv)
                return stepOf(stack, holder) >= 0 && !done[getSlotFromIndex(slot, getIndexForSlot(slot))];
            if (part == supplyInv)
                return isSupply(stack, holder.value()) && stepOf(stack, holder) < 0;
            return false;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return accepts(slot, stack) && super.isItemValid(slot, stack);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!accepts(slot, stack))
                return stack;
            if (part(slot) == supplyInv) {
                int allowed = Math.min(stack.getCount(), supplyRoom(stack));
                if (allowed <= 0)
                    return stack;
                ItemStack leftover = super.insertItem(slot, stack.copyWithCount(allowed), simulate);
                return stack.copyWithCount(stack.getCount() - allowed + leftover.getCount());
            }
            return super.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (part(slot) != outputInv)
                return ItemStack.EMPTY;
            return super.extractItem(slot, amount, simulate);
        }
    }

    /** Two tanks that take only fluids a filling step of the recipe uses. */
    private class StationTanks implements IFluidHandler {

        @Override
        public int getTanks() {
            return tanks.length;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tanks[tank].getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tanks[tank].getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            RecipeHolder<SequencedAssemblyRecipe> holder = recipe();
            return holder != null && isStepFluid(stack, holder.value());
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty() || !isFluidValid(0, resource))
                return 0;
            // Top up a tank of the same fluid first, then use an empty one.
            for (FluidTank tank : tanks)
                if (FluidStack.isSameFluidSameComponents(tank.getFluid(), resource))
                    return tank.fill(resource, action);
            for (FluidTank tank : tanks)
                if (tank.isEmpty())
                    return tank.fill(resource, action);
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            for (FluidTank tank : tanks)
                if (FluidStack.isSameFluidSameComponents(tank.getFluid(), resource))
                    return tank.drain(resource, action);
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            for (FluidTank tank : tanks)
                if (!tank.isEmpty())
                    return tank.drain(maxDrain, action);
            return FluidStack.EMPTY;
        }
    }
}

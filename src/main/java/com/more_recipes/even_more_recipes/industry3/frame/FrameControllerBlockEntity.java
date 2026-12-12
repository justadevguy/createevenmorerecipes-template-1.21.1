package com.more_recipes.even_more_recipes.industry3.frame;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.infrastructure.smokestack.SmokestackDraft;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
 * The brain of an expandable multiblock (Industry III). Every second (and when a neighbour changes) it scans the
 * connected segments of its machine:
 * <ul>
 * <li>the shape decides where it looks: TOWER straight up, LINE straight behind the controller, HALL over the flat
 * layer in every horizontal direction;</li>
 * <li>at most {@link FrameMachine#STEEL_CAP} Steel and {@link FrameMachine#COMPRESSED_CAP} Compressed segments count
 * (the hard cap);</li>
 * <li>BODY segments add throughput weight (Steel 1, Compressed {@value FrameMachine#COMPRESSED_WEIGHT}); SPECIAL
 * segments are counted for recipes that need them; a Relief Hatch vents a stalled machine.</li>
 * </ul>
 * Weight sets how many runs happen per cycle (at most {@value FrameMachine#MAX_RUNS}) and the buffer sizes. Heat is
 * read from the block below, a Smokestack column above the structure adds draft, and a Control Console beside the
 * controller throttles or pauses it by redstone.
 */
public class FrameControllerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, HeatDemander {

    public static final int BASE_CAPACITY = 8000;
    public static final int CAPACITY_PER_WEIGHT = 2000;
    public static final int INPUT_SLOTS = 4;
    public static final int OUTPUT_SLOTS = 18;
    /** Ticks a stalled machine waits before a Relief Hatch vents its fluid outputs. */
    public static final int VENT_DELAY = 200;

    /** What a scan found. */
    public record Structure(int weight, int bodies, int specials, int segments, boolean relief, boolean compressed, BlockPos top) {}

    private final FrameMachine machine;
    public final ItemStackHandler inputInv;
    public final FluidTank input;
    public final FluidTank outputA;
    public final FluidTank outputB;
    public final ItemStackHandler outputInv;
    private final IFluidHandler fluidHandler = new FrameFluids();
    private final IItemHandler itemHandler = new FrameItems();

    private Structure structure;
    private boolean scanRequested = true;
    private int throttle;
    private float progress;
    private int recipeTime;
    private boolean active;
    private boolean stalled;
    private boolean running;
    private boolean needsHeat;
    private boolean needsStructure;
    private int stalledTicks;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private SmokestackDraft.Draft draft = SmokestackDraft.Draft.NONE;
    private int draftCooldown;
    private boolean dirty;
    private boolean recheck = true;
    private @Nullable FrameRecipe lastRecipe;

    public FrameControllerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, FrameMachine machine) {
        super(type, pos, state);
        this.machine = machine;
        structure = new Structure(0, 0, 0, 0, false, false, pos);
        setLazyTickRate(20);
        inputInv = new ItemStackHandler(INPUT_SLOTS) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return isRecipeItem(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                recheck = true;
                dirty = true;
                setChanged();
            }
        };
        input = tank(true);
        outputA = tank(false);
        outputB = tank(false);
        outputInv = new ItemStackHandler(OUTPUT_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
    }

    private FluidTank tank(boolean isInput) {
        return new FluidTank(BASE_CAPACITY) {
            @Override
            protected void onContentsChanged() {
                if (isInput)
                    recheck = true;
                dirty = true;
                setChanged();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public FrameMachine machine() {
        return machine;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public Structure structure() {
        return structure;
    }

    public AutoclaveHeat heat() {
        return heat;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isStalled() {
        return stalled;
    }

    public void requestScan() {
        scanRequested = true;
    }

    public enum State { IDLE, RUNNING, STALLED, NEEDS_HEAT, NEEDS_STRUCTURE, PAUSED }

    public State state() {
        if (throttle >= 15)
            return State.PAUSED;
        if (stalled)
            return State.STALLED;
        if (!active)
            return State.IDLE;
        if (needsStructure)
            return State.NEEDS_STRUCTURE;
        return needsHeat ? State.NEEDS_HEAT : State.RUNNING;
    }

    public int progressPercent() {
        return !active || recipeTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / recipeTime));
    }

    public int comparatorSignal() {
        return stalled ? 15 : progressPercent() * 15 / 100;
    }

    /** The speed the Control Console leaves: 0 (paused) to 1. */
    public float throttleFactor() {
        return throttle >= 15 ? 0f : (15 - throttle) / 15f;
    }

    @Override
    public HeatCondition heatDemand() {
        return lastRecipe == null || stalled ? HeatCondition.NONE : lastRecipe.heat();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide)
            scanRequested = true;
    }

    // ---- Structure --------------------------------------------------------------------------------------------

    private void scan() {
        BlockPos controller = worldPosition;
        Direction facing = getBlockState().hasProperty(FrameControllerBlock.FACING)
            ? getBlockState().getValue(FrameControllerBlock.FACING) : Direction.NORTH;
        Direction[] first = switch (machine.shape()) {
            case TOWER -> new Direction[] {Direction.UP};
            case LINE -> new Direction[] {facing.getOpposite()};
            case HALL -> Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new);
        };
        Set<BlockPos> seen = new HashSet<>();
        seen.add(controller);
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        for (Direction dir : first)
            queue.add(controller.relative(dir));
        int steel = 0, compressedCount = 0, weight = 0, bodies = 0, specials = 0, segments = 0;
        boolean relief = false;
        BlockPos top = controller;
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            if (!seen.add(pos))
                continue;
            if (!(level.getBlockState(pos).getBlock() instanceof FrameSegmentBlock segment))
                continue;
            if (segment.machine() != null && segment.machine() != machine)
                continue;
            if (segment.isCompressed() ? compressedCount >= FrameMachine.COMPRESSED_CAP : steel >= FrameMachine.STEEL_CAP)
                continue;
            if (segment.isCompressed())
                compressedCount++;
            else
                steel++;
            segments++;
            if (pos.getY() > top.getY())
                top = pos;
            switch (segment.role()) {
                case BODY -> {
                    bodies++;
                    weight += segment.isCompressed() ? FrameMachine.COMPRESSED_WEIGHT : 1;
                }
                case SPECIAL -> specials += segment.isCompressed() ? 2 : 1;
                case RELIEF -> relief = true;
            }
            Direction[] next = switch (machine.shape()) {
                case TOWER -> new Direction[] {Direction.UP};
                case LINE -> new Direction[] {facing.getOpposite()};
                case HALL -> Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new);
            };
            for (Direction dir : next)
                queue.add(pos.relative(dir));
        }
        Structure found = new Structure(weight, bodies, specials, segments, relief, compressedCount > 0, top);
        if (!found.equals(structure)) {
            structure = found;
            int capacity = BASE_CAPACITY + CAPACITY_PER_WEIGHT * weight;
            input.setCapacity(capacity);
            outputA.setCapacity(capacity);
            outputB.setCapacity(capacity);
            recheck = true;
            dirty = true;
            setChanged();
        }
        int signal = 0;
        for (Direction dir : Direction.values()) {
            BlockPos console = controller.relative(dir);
            if (level.getBlockState(console).getBlock() instanceof ControlConsoleBlock)
                signal = Math.max(signal, ControlConsoleBlock.signalAt(level, console));
        }
        if (signal != throttle) {
            throttle = signal;
            dirty = true;
            setChanged();
        }
        AutoclaveHeat foundHeat = AutoclaveHeat.of(level.getBlockState(controller.below()));
        if (!foundHeat.equals(heat)) {
            heat = foundHeat;
            recheck = true;
            dirty = true;
            setChanged();
        }
    }

    // ---- Processing -------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            if (running && level.getGameTime() % 6 == 0) {
                var random = level.random;
                BlockPos at = structure.top();
                level.addParticle(ParticleTypes.SMOKE, at.getX() + 0.3 + random.nextDouble() * 0.4,
                    at.getY() + 1.0, at.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0.04, 0);
            }
            return;
        }
        if (scanRequested) {
            scanRequested = false;
            scan();
        }
        if (draftCooldown-- <= 0) {
            draftCooldown = 19;
            BlockPos above = (machine.shape() == FrameShape.TOWER ? structure.top() : worldPosition).above();
            SmokestackDraft.Draft found = SmokestackDraft.of(level, above, structure.compressed());
            if (!found.equals(draft)) {
                draft = found;
                dirty = true;
            }
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }

        FrameRecipe recipe = findRecipe();
        if (recipe == null) {
            setFlags(false, false, false, false);
            return;
        }
        boolean structureOk = recipe.structureSatisfied(structure.weight(), structure.specials());
        boolean heatOk = recipe.heatSatisfied(heat);
        if (!structureOk || !heatOk) {
            setFlags(false, false, !heatOk && structureOk, !structureOk);
            return;
        }
        if (throttle >= 15) {
            setFlags(false, false, false, false);
            return;
        }
        int time = recipe.time();
        if (progress < time)
            progress = Math.min(time, progress + draft.heat() * throttleFactor());
        if (progress < time) {
            setFlags(true, false, false, false);
            return;
        }
        if (complete(recipe) > 0) {
            progress = 0;
            stalledTicks = 0;
            setFlags(true, false, false, false);
        } else {
            setFlags(false, true, false, false);
            if (structure.relief() && ++stalledTicks >= VENT_DELAY) {
                // Relief Hatch: vent the output fluids so the unit never jams for good.
                stalledTicks = 0;
                outputA.setFluid(FluidStack.EMPTY);
                outputB.setFluid(FluidStack.EMPTY);
            }
        }
    }

    private void setFlags(boolean run, boolean stall, boolean heatNeeded, boolean structureNeeded) {
        if (running != run || stalled != stall || needsHeat != heatNeeded || needsStructure != structureNeeded) {
            running = run;
            stalled = stall;
            needsHeat = heatNeeded;
            needsStructure = structureNeeded;
            dirty = true;
            setChanged();
        }
    }

    private boolean inputItemsEmpty() {
        for (int slot = 0; slot < inputInv.getSlots(); slot++)
            if (!inputInv.getStackInSlot(slot).isEmpty())
                return false;
        return true;
    }

    private void setRecipe(@Nullable FrameRecipe recipe) {
        if (recipe == lastRecipe)
            return;
        lastRecipe = recipe;
        progress = 0;
        recipeTime = recipe == null ? 0 : recipe.time();
        active = recipe != null;
        dirty = true;
        setChanged();
    }

    private @Nullable FrameRecipe findRecipe() {
        FluidStack fluid = input.getFluid();
        if (inputItemsEmpty() && fluid.isEmpty()) {
            setRecipe(null);
            return null;
        }
        if (lastRecipe != null && lastRecipe.matches(inputInv, fluid) && (!recheck || usable(lastRecipe)))
            return lastRecipe;
        if (lastRecipe == null && !recheck)
            return null;
        recheck = false;
        FrameRecipe found = null;
        for (RecipeHolder<FrameRecipe> holder : recipes()) {
            FrameRecipe candidate = holder.value();
            if (!candidate.matches(inputInv, fluid))
                continue;
            if (usable(candidate)) {
                found = candidate;
                break;
            }
            if (found == null)
                found = candidate;
        }
        setRecipe(found);
        return found;
    }

    private boolean usable(FrameRecipe recipe) {
        return recipe.heatSatisfied(heat) && recipe.structureSatisfied(structure.weight(), structure.specials());
    }

    private static @Nullable RecipeManager cachedManager;
    private static Map<String, List<RecipeHolder<FrameRecipe>>> cachedRecipes = new ConcurrentHashMap<>();

    private List<RecipeHolder<FrameRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = new ConcurrentHashMap<>();
            cachedManager = manager;
        }
        return cachedRecipes.computeIfAbsent(machine.id(), id -> manager
            .getAllRecipesFor(Frames.PROCESSING.<SingleRecipeInput, FrameRecipe>getType()).stream()
            .filter(holder -> holder.value().machine().equals(id)).toList());
    }

    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null)
            return false;
        for (RecipeHolder<FrameRecipe> holder : recipes())
            if (holder.value().hasFluidInput() && holder.value().fluidInput().ingredient().test(fluid))
                return true;
        return false;
    }

    private boolean isRecipeItem(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<FrameRecipe> holder : recipes())
            if (holder.value().usesItem(stack))
                return true;
        return false;
    }

    /** Runs the recipe as often as input and output room allow, up to the structure weight (at most 64) times. */
    private int complete(FrameRecipe recipe) {
        int runs = 0;
        int max = Math.max(1, Math.min(structure.weight(), FrameMachine.MAX_RUNS));
        while (runs < max && recipe.matches(inputInv, input.getFluid())) {
            List<ItemStack> items = recipe.rollResults(level.random);
            FluidStack[] fluids = ProcessingOutputs.routeFluids(outputA, outputB, recipe.getFluidResults());
            if (fluids == null || !ProcessingOutputs.itemsFit(outputInv, items))
                break;
            recipe.consume(inputInv);
            if (recipe.hasFluidInput())
                input.drain(recipe.fluidInput().amount(), IFluidHandler.FluidAction.EXECUTE);
            outputA.setFluid(fluids[0]);
            outputB.setFluid(fluids[1]);
            for (ItemStack stack : items)
                ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
            runs++;
        }
        if (runs > 0) {
            dirty = true;
            setChanged();
        }
        return runs;
    }

    // ---- Plumbing ---------------------------------------------------------------------------------------------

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
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Progress", progress);
        compound.putInt("RecipeTime", recipeTime);
        compound.putBoolean("Active", active);
        compound.putBoolean("Stalled", stalled);
        compound.putBoolean("Running", running);
        compound.putBoolean("NeedsHeat", needsHeat);
        compound.putBoolean("NeedsStructure", needsStructure);
        compound.putInt("Throttle", throttle);
        compound.putInt("Draft", draft.pack());
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        compound.putIntArray("Structure", new int[] {structure.weight(), structure.bodies(), structure.specials(),
            structure.segments(), structure.relief() ? 1 : 0, structure.compressed() ? 1 : 0,
            structure.top().getX(), structure.top().getY(), structure.top().getZ()});
        compound.put("Input", input.writeToNBT(registries, new CompoundTag()));
        compound.put("OutputA", outputA.writeToNBT(registries, new CompoundTag()));
        compound.put("OutputB", outputB.writeToNBT(registries, new CompoundTag()));
        compound.put("InputItems", inputInv.serializeNBT(registries));
        compound.put("Items", outputInv.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getFloat("Progress");
        recipeTime = compound.getInt("RecipeTime");
        active = compound.getBoolean("Active");
        stalled = compound.getBoolean("Stalled");
        running = compound.getBoolean("Running");
        needsHeat = compound.getBoolean("NeedsHeat");
        needsStructure = compound.getBoolean("NeedsStructure");
        throttle = compound.getInt("Throttle");
        draft = SmokestackDraft.Draft.unpack(compound.getInt("Draft"));
        HeatLevel[] levels = HeatLevel.values();
        heat = new AutoclaveHeat(levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        int[] s = compound.getIntArray("Structure");
        if (s.length == 9)
            structure = new Structure(s[0], s[1], s[2], s[3], s[4] != 0, s[5] != 0, new BlockPos(s[6], s[7], s[8]));
        int capacity = BASE_CAPACITY + CAPACITY_PER_WEIGHT * structure.weight();
        input.setCapacity(capacity);
        outputA.setCapacity(capacity);
        outputB.setCapacity(capacity);
        input.readFromNBT(registries, compound.getCompound("Input"));
        outputA.readFromNBT(registries, compound.getCompound("OutputA"));
        outputB.readFromNBT(registries, compound.getCompound("OutputB"));
        inputInv.deserializeNBT(registries, compound.getCompound("InputItems"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
        recheck = true;
        scanRequested = true;
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(line(Component.translatable("createevenmorerecipes.frame.state",
            Component.translatable("createevenmorerecipes.frame.state." + state().name().toLowerCase())
                .withStyle(stateColour())), ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.frame.structure", structure.bodies(),
            structure.specials(), structure.weight(), Math.min(structure.weight(), FrameMachine.MAX_RUNS)), ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.frame.heat",
            Component.translatable("createevenmorerecipes.crucible.heat." + heat.key())), ChatFormatting.GRAY));
        if (throttle > 0)
            tooltip.add(line(Component.translatable("createevenmorerecipes.frame.throttle", throttle), ChatFormatting.AQUA));
        if (structure.relief())
            tooltip.add(line(Component.translatable("createevenmorerecipes.frame.relief"), ChatFormatting.GREEN));
        draft.addGoggles(tooltip, true, false);
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        if (stalled)
            tooltip.add(line(Component.translatable("createevenmorerecipes.frame.stalled"), ChatFormatting.RED));
        return true;
    }

    private ChatFormatting stateColour() {
        return switch (state()) {
            case RUNNING -> ChatFormatting.GOLD;
            case STALLED, NEEDS_HEAT, NEEDS_STRUCTURE -> ChatFormatting.RED;
            case PAUSED -> ChatFormatting.AQUA;
            case IDLE -> ChatFormatting.GREEN;
        };
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------

    private class FrameFluids implements IFluidHandler {

        private boolean accepts(FluidStack stack) {
            if (stack.isEmpty())
                return false;
            if (!input.isEmpty())
                return FluidStack.isSameFluidSameComponents(input.getFluid(), stack);
            return isRecipeFluid(stack);
        }

        private boolean inputStuck() {
            return !input.isEmpty() && !isRecipeFluid(input.getFluid());
        }

        @Override
        public int getTanks() {
            return 3;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? input.getFluid() : tank == 1 ? outputA.getFluid() : outputB.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return input.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && accepts(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return accepts(resource) ? input.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty())
                return FluidStack.EMPTY;
            for (FluidTank tank : new FluidTank[] {outputA, outputB}) {
                FluidStack drained = tank.drain(resource, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return inputStuck() ? input.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            for (FluidTank tank : new FluidTank[] {outputA, outputB}) {
                FluidStack drained = tank.drain(maxDrain, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return inputStuck() ? input.drain(maxDrain, action) : FluidStack.EMPTY;
        }
    }

    private class FrameItems implements IItemHandler {

        private int inputs() {
            return inputInv.getSlots();
        }

        @Override
        public int getSlots() {
            return inputs() + outputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < inputs() ? inputInv.getStackInSlot(slot) : outputInv.getStackInSlot(slot - inputs());
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot < inputs() ? inputInv.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot >= inputs())
                return outputInv.extractItem(slot - inputs(), amount, simulate);
            return isRecipeItem(inputInv.getStackInSlot(slot)) ? ItemStack.EMPTY : inputInv.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot < inputs() ? inputInv.getSlotLimit(slot) : outputInv.getSlotLimit(slot - inputs());
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < inputs() && inputInv.isItemValid(slot, stack);
        }
    }
}

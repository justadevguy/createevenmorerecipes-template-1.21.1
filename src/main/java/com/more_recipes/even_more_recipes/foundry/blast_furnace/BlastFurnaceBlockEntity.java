package com.more_recipes.even_more_recipes.foundry.blast_furnace;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.foundry.FoundryAdvancements;
import com.more_recipes.even_more_recipes.infrastructure.smokestack.SmokestackDraft;
import com.more_recipes.even_more_recipes.foundry.heat.BlastGrade;
import com.more_recipes.even_more_recipes.foundry.heat.Temperature;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureBand;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureSource;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvens;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The brain of a Blast Furnace (and, with {@code compressed}, a Compressed Blast Furnace). While the multiblock around
 * it is complete ({@link BlastFurnaceStructure}) it burns Coke, heats up and runs {@code blast_smelting} recipes.
 * <p>
 * <b>Temperature</b> (degrees C), recomputed every {@link Temperature#UPDATE_INTERVAL} ticks and moved toward with
 * {@link Temperature#step}: no fuel burning = ambient; Coke burning = {@value #BASE_TARGET}; each Bellows blowing into
 * a Tuyere adds up to {@value #BELLOWS_BONUS} x (sum of strengths, at most 2) / 2; a Hot Blast Stove blowing into a
 * Tuyere adds {@value #BLAST_BONUS} x strength, and a HOT grade a further {@value #HOT_BONUS} x strength; never above
 * {@link Temperature#MAX}. <b>Fuel</b>: 1 Coke per {@value #COKE_TICKS} ticks while burning (a Block of Coke is 9),
 * longer with insulation (each {@code furnace_insulation} block touching the shell cuts fuel use 3%, at most 45%);
 * it burns while formed, has fuel, and is not powered by redstone (a Coke already lit burns out).
 * <p>
 * <b>Recipes</b>: of the recipes the inputs satisfy, the hottest one the temperature reaches runs; if none is
 * reached, the coolest waits ("Too cold"). Progress only moves while the temperature is at least the recipe's
 * minimum. The Compressed furnace runs at x2 speed and up to 4 runs per cycle. A cycle finishes only if its items
 * and fluid fit; otherwise the furnace waits at full progress, shrinking the batch to what fits.
 */
public class BlastFurnaceBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TemperatureSource {

    public static final int BASE_TARGET = 950;
    public static final int BELLOWS_BONUS = 350;
    public static final int BLAST_BONUS = 250;
    public static final int HOT_BONUS = 100;
    public static final int COKE_TICKS = 1600;
    public static final int MAX_INSULATION_CUT = 45;
    public static final int INSULATION_STEP = 3;
    public static final int TANK = 2000;
    public static final int COMPRESSED_TANK = 16000;
    public static final int COMPRESSED_RUNS = 4;
    public static final int CHECK_INTERVAL = 20;
    public static final int INPUT_SLOTS = 3;
    public static final int OUTPUT_SLOTS = 4;

    /** What the furnace is doing (goggles, Display Source). */
    public enum State { UNFORMED, IDLE, TOO_COLD, SMELTING, STALLED }

    // Assigned after super(): Create's constructor runs addBehaviours first.
    public final boolean compressed;
    public final ItemStackHandler fuelInv;
    public final ItemStackHandler inputInv;
    public final ItemStackHandler outputInv;
    public final FluidTank moltenTank;
    private final IItemHandler itemHandler;
    private final IFluidHandler tankView;

    private boolean formed;
    private boolean checkNow = true;
    private int checkCooldown;
    private boolean powered;
    private List<BlockPos> tuyeres = List.of();
    private int taps;
    private int insulationBlocks;
    private int insulationCut;
    /** I8 Smokestacks: the draft of the best column over the top layer (recounted every check, synced for goggles). */
    private SmokestackDraft.Draft draft = SmokestackDraft.Draft.NONE;

    private int temperature = Temperature.AMBIENT;
    private int target = Temperature.AMBIENT;
    private int burnLeft;
    private float air;
    private float blast;
    private float hotBlast;
    private int oxygenTemp;
    private float oxygenSpeed;

    private @Nullable RecipeHolder<BlastSmeltingRecipe> current;
    private boolean reselect = true;
    private float progress;
    private boolean stalled;
    private boolean dirty;
    private boolean outputsChanged;
    // Client copies.
    private State clientState = State.UNFORMED;
    private int clientTime;
    private int clientNeeds;

    public BlastFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        formed = state.getValue(BlastFurnaceControllerBlock.FORMED);
        fuelInv = new ItemStackHandler(1) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
        inputInv = new ItemStackHandler(INPUT_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                reselect = true;
                markDirty();
            }
        };
        outputInv = new ItemStackHandler(OUTPUT_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                outputsChanged = true;
                markDirty();
            }
        };
        moltenTank = new FluidTank(compressed ? COMPRESSED_TANK : TANK) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
        itemHandler = new FurnaceItems();
        tankView = new TankView();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        // Belts and chutes facing the furnace insert through the item handler.
        behaviours.add(new DirectBeltInputBehaviour(this));
    }

    // ---- Public API ---------------------------------------------------------------------------------------------

    public boolean isFormed() {
        return formed;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    /** The molten tank for Taps: drain only. */
    public IFluidHandler tankView() {
        return tankView;
    }

    public Direction front() {
        return getBlockState().getValue(BlastFurnaceControllerBlock.FACING);
    }

    /** Check the structure on the next tick. */
    public void requestCheck() {
        checkNow = true;
    }

    /** Re-reads the redstone signal (a neighbour changed). */
    public void updatePowered() {
        if (level != null)
            powered = level.hasNeighborSignal(worldPosition);
        requestCheck();
    }

    @Override
    public int temperature() {
        return temperature;
    }

    @Override
    public int targetTemperature() {
        return target;
    }

    public boolean isBurning() {
        return formed && burnLeft > 0;
    }

    /** Fuel use cut by insulation, in percent (0 to 45). */
    public int insulationCut() {
        return insulationCut;
    }

    public float airStrength() {
        return air;
    }

    public float blastStrength() {
        return blast;
    }

    public float hotBlastStrength() {
        return hotBlast;
    }

    public State state() {
        if (level != null && level.isClientSide)
            return clientState;
        if (!formed)
            return State.UNFORMED;
        if (stalled)
            return State.STALLED;
        if (current == null)
            return State.IDLE;
        return temperature < current.value().minTemperature() ? State.TOO_COLD : State.SMELTING;
    }

    public int progressPercent() {
        int time = level != null && level.isClientSide ? clientTime : current == null ? 0 : current.value().time();
        return time <= 0 ? 0 : Math.min(100, (int) (progress * 100 / time));
    }

    /** The minimum temperature of the recipe it is working on (0 if none). */
    public int neededTemperature() {
        if (level != null && level.isClientSide)
            return clientNeeds;
        return current == null ? 0 : current.value().minTemperature();
    }

    public int speed() {
        return compressed ? 2 : 1;
    }

    public int maxRuns() {
        return compressed ? COMPRESSED_RUNS : 1;
    }

    /** The number of Tuyeres and Taps of the formed furnace (as of the last check). */
    public int tuyereCount() {
        return tuyeres.size();
    }

    public int tapCount() {
        return taps;
    }

    private static final TagKey<Item> COAL_COKE = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "coal_coke"));

    public static boolean isFuel(ItemStack stack) {
        return stack.is(COAL_COKE) || stack.is(CokeOvens.COKE_BLOCK_ITEM.get());
    }

    private static int fuelUnits(ItemStack stack) {
        return stack.is(CokeOvens.COKE_BLOCK_ITEM.get()) ? 9 : 1;
    }

    // ---- Server tick --------------------------------------------------------------------------------------------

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
        if (dirty && time % 5 == 0) {
            dirty = false;
            sendData();
        }
        if (outputsChanged) {
            outputsChanged = false;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        if (checkNow || --checkCooldown <= 0) {
            checkNow = false;
            checkCooldown = CHECK_INTERVAL;
            revalidate();
        }
        if (time % Temperature.UPDATE_INTERVAL == 0) {
            updateTemperature(time);
            reselect = true;
        }
        if (!formed) {
            progress = 0;
            stalled = false;
            current = null;
            return;
        }
        burn();
        smelt(time);
    }

    private void revalidate() {
        if (level == null)
            return;
        powered = level.hasNeighborSignal(worldPosition);
        BlastFurnaceStructure.Report report = BlastFurnaceStructure.check(level, worldPosition, front(), compressed);
        if (report.unloaded())
            return;
        boolean now = report.formed();
        if (now != formed) {
            formed = now;
            reselect = true;
            markDirty();
            if (now)
                (compressed ? FoundryAdvancements.COMPRESSED_BLAST_FURNACE_FORMED : FoundryAdvancements.BLAST_FURNACE_FORMED)
                    .get().triggerNear(level, worldPosition);
        }
        tuyeres = now ? List.copyOf(report.tuyeres()) : List.of();
        int newTaps = now ? report.taps() : 0;
        if (newTaps != taps)
            reselect = true;
        taps = newTaps;
        insulationBlocks = now ? report.insulation() : 0;
        insulationCut = Math.min(MAX_INSULATION_CUT, insulationBlocks * INSULATION_STEP);
        // I8 Smokestacks: the best column starting directly above any block of the top layer.
        SmokestackDraft.Draft newDraft = now ? SmokestackDraft.best(level, SmokestackDraft.above(worldPosition, front(),
            BlastFurnaceStructure.size(compressed), BlastFurnaceStructure.topOffset(compressed)), compressed) : SmokestackDraft.Draft.NONE;
        if (!newDraft.equals(draft)) {
            draft = newDraft;
            markDirty();
        }
        BlockState state = getBlockState();
        if (state.getValue(BlastFurnaceControllerBlock.FORMED) != formed)
            level.setBlock(worldPosition, state.setValue(BlastFurnaceControllerBlock.FORMED, formed)
                .setValue(BlastFurnaceControllerBlock.LIT, false), 3);
    }

    /** Sums the air the formed Tuyeres got lately, then moves the temperature toward its target. */
    private void updateTemperature(long time) {
        float airSum = 0, blastSum = 0, hotSum = 0;
        int oxTemp = 0;
        float oxSpeed = 0;
        if (formed)
            for (BlockPos pos : tuyeres) {
                if (!level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof TuyereBlockEntity tuyere))
                    continue;
                airSum += tuyere.bellows(time);
                float strength = tuyere.blast(time);
                blastSum += strength;
                if (tuyere.blastGrade().atLeast(BlastGrade.HOT))
                    hotSum += strength;
                oxTemp = Math.max(oxTemp, tuyere.oxygenTempBoost(time));
                oxSpeed = Math.max(oxSpeed, tuyere.oxygenSpeedBonus(time));
            }
        air = airSum;
        blast = Math.min(1, blastSum);
        hotBlast = Math.min(1, hotSum);
        oxygenTemp = oxTemp;
        oxygenSpeed = oxSpeed;
        int goal = Temperature.AMBIENT;
        if (isBurning()) {
            goal = BASE_TARGET + Math.round(BELLOWS_BONUS * Math.min(air, 2f) / 2f)
                + Math.round(BLAST_BONUS * blast) + Math.round(HOT_BONUS * hotBlast) + oxygenTemp;
            goal = Math.min(goal, Temperature.MAX);
        }
        boolean changed = goal != target;
        target = goal;
        // I8 Smokestacks: the draft speeds up heating (not cooling).
        int next = SmokestackDraft.stepTemperature(temperature, goal, draft.heat());
        if (next != temperature) {
            if (next >= Temperature.BLASTING && temperature < Temperature.BLASTING)
                FoundryAdvancements.BLASTING.get().triggerNear(level, worldPosition);
            if (next >= Temperature.WHITE_HOT && temperature < Temperature.WHITE_HOT)
                FoundryAdvancements.WHITE_HOT.get().triggerNear(level, worldPosition);
            temperature = next;
            changed = true;
        }
        if (changed)
            markDirty();
        setLit(isBurning());
    }

    private void burn() {
        if (burnLeft > 0) {
            burnLeft--;
            return;
        }
        if (powered)
            return;
        ItemStack fuel = fuelInv.getStackInSlot(0);
        if (fuel.isEmpty())
            return;
        int units = fuelUnits(fuel);
        fuelInv.extractItem(0, 1, false);
        // I8 Smokestacks: the draft cuts fuel use, so a Coke lasts longer.
        burnLeft = Math.round(units * COKE_TICKS * 100f / (100 - insulationCut) / draft.fuel());
        reselect = true;
        markDirty();
    }

    private void smelt(long time) {
        if (reselect) {
            reselect = false;
            pick();
        }
        if (current == null) {
            progress = 0;
            setStalled(false);
            return;
        }
        BlastSmeltingRecipe recipe = current.value();
        if (temperature < recipe.minTemperature())
            return;
        int total = recipe.time();
        if (progress < total) {
            progress = Math.min(total, progress + speed() * (1f + oxygenSpeed));
            if (time % 10 == 0)
                dirty = true;
        }
        if (progress >= total && (!stalled || time % 5 == 0)) {
            if (complete(recipe) > 0) {
                progress = 0;
                setStalled(false);
                reselect = true;
            } else {
                setStalled(true);
            }
        }
    }

    /** Chooses the recipe to run: the hottest satisfied one, else the coolest unsatisfied one. */
    private void pick() {
        List<ItemStack> slots = new ArrayList<>(INPUT_SLOTS);
        for (int i = 0; i < INPUT_SLOTS; i++)
            slots.add(inputInv.getStackInSlot(i));
        RecipeHolder<BlastSmeltingRecipe> best = null;
        boolean bestSatisfied = false;
        for (RecipeHolder<BlastSmeltingRecipe> holder : BlastSmeltingRecipe.all(level)) {
            BlastSmeltingRecipe recipe = holder.value();
            if (recipe.maxRuns(slots, 1) < 1)
                continue;
            if (taps == 0 && !recipe.fluidResult().isEmpty())
                continue; // molten output needs a Tap, or a white-hot furnace could never make ingots
            boolean satisfied = temperature >= recipe.minTemperature();
            boolean better;
            if (best == null)
                better = true;
            else if (satisfied != bestSatisfied)
                better = satisfied;
            else if (satisfied)
                better = recipe.minTemperature() > best.value().minTemperature();
            else
                better = recipe.minTemperature() < best.value().minTemperature();
            if (better) {
                best = holder;
                bestSatisfied = satisfied;
            }
        }
        if (best == null ? current != null : current == null || !best.id().equals(current.id())) {
            progress = 0;
            stalled = false;
            markDirty();
        }
        current = best;
    }

    /** Runs as many cycles as the batch, the inputs and the output room allow; returns how many (0: nothing fits). */
    private int complete(BlastSmeltingRecipe recipe) {
        List<ItemStack> slots = new ArrayList<>(INPUT_SLOTS);
        for (int i = 0; i < INPUT_SLOTS; i++)
            slots.add(inputInv.getStackInSlot(i));
        for (int runs = recipe.maxRuns(slots, maxRuns()); runs >= 1; runs--) {
            if (!fits(recipe, runs))
                continue;
            recipe.take(slots, runs);
            for (int i = 0; i < INPUT_SLOTS; i++)
                inputInv.setStackInSlot(i, slots.get(i));
            for (int i = 0; i < runs; i++)
                for (ItemStack stack : recipe.rollResults(level.random))
                    ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
            FluidStack fluid = recipe.fluidResult();
            if (!fluid.isEmpty())
                moltenTank.fill(fluid.copyWithAmount(fluid.getAmount() * runs), IFluidHandler.FluidAction.EXECUTE);
            markDirty();
            return runs;
        }
        return 0;
    }

    /** True if {@code runs} runs' worth of the best-case results fit the output slots and the tank. */
    private boolean fits(BlastSmeltingRecipe recipe, int runs) {
        FluidStack fluid = recipe.fluidResult();
        if (!fluid.isEmpty()) {
            if (!moltenTank.isEmpty() && !FluidStack.isSameFluidSameComponents(moltenTank.getFluid(), fluid))
                return false;
            if (moltenTank.getFluidAmount() + (long) fluid.getAmount() * runs > moltenTank.getCapacity())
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

    private void setStalled(boolean value) {
        if (stalled == value)
            return;
        stalled = value;
        markDirty();
    }

    private void setLit(boolean lit) {
        BlockState state = getBlockState();
        if (!state.hasProperty(BlastFurnaceControllerBlock.LIT) || state.getValue(BlastFurnaceControllerBlock.LIT) == lit)
            return;
        level.setBlock(worldPosition, state.setValue(BlastFurnaceControllerBlock.LIT, lit), 3);
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    /** Smoke and sparks out of the door and the top of the furnace while it burns. */
    private void clientTick() {
        if (!getBlockState().getValue(BlastFurnaceControllerBlock.LIT))
            return;
        RandomSource random = level.random;
        Direction front = front();
        if (random.nextInt(5) == 0)
            level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + .5 + front.getStepX() * .6 + (random.nextDouble() - .5) * .5,
                worldPosition.getY() + .35, worldPosition.getZ() + .5 + front.getStepZ() * .6 + (random.nextDouble() - .5) * .5,
                0, .02, 0);
        if (temperature >= Temperature.BLASTING && random.nextInt(12) == 0)
            level.addParticle(ParticleTypes.LAVA, worldPosition.getX() + .5 + front.getStepX() * .55 + (random.nextDouble() - .5) * .4,
                worldPosition.getY() + .3, worldPosition.getZ() + .5 + front.getStepZ() * .55 + (random.nextDouble() - .5) * .4,
                0, 0, 0);
        if (random.nextInt(compressed ? 4 : 7) == 0) {
            int half = BlastFurnaceStructure.size(compressed) / 2;
            BlockPos top = worldPosition.relative(front.getOpposite(), half).above(BlastFurnaceStructure.topOffset(compressed) + 1);
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, top.getX() + .5 + (random.nextDouble() - .5) * .4, top.getY() + .1,
                top.getZ() + .5 + (random.nextDouble() - .5) * .4, 0, .07, 0);
        }
    }

    // ---- Persistence --------------------------------------------------------------------------------------------

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, fuelInv);
        ItemHelper.dropContents(level, worldPosition, inputInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putBoolean("Formed", formed);
        compound.putFloat("Progress", progress);
        compound.putBoolean("Stalled", stalled);
        compound.putInt("Temperature", temperature);
        compound.putInt("Target", target);
        compound.putInt("BurnLeft", burnLeft);
        compound.putInt("InsulationCut", insulationCut);
        compound.putInt("Insulation", insulationBlocks);
        compound.putInt("Taps", taps);
        compound.putInt("Draft", draft.pack());
        compound.put("Fuel", fuelInv.serializeNBT(registries));
        compound.put("Inputs", inputInv.serializeNBT(registries));
        compound.put("Outputs", outputInv.serializeNBT(registries));
        compound.put("MoltenTank", moltenTank.writeToNBT(registries, new CompoundTag()));
        if (clientPacket) {
            compound.putInt("State", state().ordinal());
            compound.putInt("Time", current == null ? 0 : current.value().time());
            compound.putInt("Needs", current == null ? 0 : current.value().minTemperature());
            compound.putFloat("Air", air);
            compound.putFloat("Blast", blast);
            compound.putFloat("HotBlast", hotBlast);
        }
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        formed = compound.getBoolean("Formed");
        progress = compound.getFloat("Progress");
        stalled = compound.getBoolean("Stalled");
        temperature = compound.contains("Temperature") ? compound.getInt("Temperature") : Temperature.AMBIENT;
        target = compound.contains("Target") ? compound.getInt("Target") : Temperature.AMBIENT;
        burnLeft = compound.getInt("BurnLeft");
        insulationCut = compound.getInt("InsulationCut");
        insulationBlocks = compound.getInt("Insulation");
        taps = compound.getInt("Taps");
        draft = SmokestackDraft.Draft.unpack(compound.getInt("Draft"));
        readInventory(fuelInv, compound.getCompound("Fuel"), registries);
        readInventory(inputInv, compound.getCompound("Inputs"), registries);
        readInventory(outputInv, compound.getCompound("Outputs"), registries);
        moltenTank.readFromNBT(registries, compound.getCompound("MoltenTank"));
        if (clientPacket) {
            State[] states = State.values();
            clientState = states[Math.floorMod(compound.getInt("State"), states.length)];
            clientTime = compound.getInt("Time");
            clientNeeds = compound.getInt("Needs");
            air = compound.getFloat("Air");
            blast = compound.getFloat("Blast");
            hotBlast = compound.getFloat("HotBlast");
        }
        reselect = true;
        checkNow = true;
        super.read(compound, registries, clientPacket);
    }

    private static void readInventory(ItemStackHandler inventory, CompoundTag tag, HolderLookup.Provider registries) {
        ItemStackHandler saved = new ItemStackHandler();
        saved.deserializeNBT(registries, tag);
        for (int slot = 0; slot < inventory.getSlots(); slot++)
            inventory.setStackInSlot(slot, slot < saved.getSlots() ? saved.getStackInSlot(slot) : ItemStack.EMPTY);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.foundry.blast_furnace.";
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        State state = state();
        if (state == State.UNFORMED) {
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "unformed",
                BlastFurnaceStructure.size(compressed), BlastFurnaceStructure.size(compressed), BlastFurnaceStructure.height(compressed)))
                .withStyle(ChatFormatting.RED));
            BlastFurnaceStructure.Report report = BlastFurnaceStructure.check(level, worldPosition, front(), compressed);
            if (report.unloaded()) {
                tooltip.add(Component.literal("    ").append(Component.translatable(key + "unloaded")).withStyle(ChatFormatting.GRAY));
            } else {
                if (report.wrongShell() > 0)
                    tooltip.add(Component.literal("    ").append(Component.translatable(key + "missing_shell", report.wrongShell()))
                        .withStyle(ChatFormatting.GOLD));
                if (report.blockedInterior() > 0)
                    tooltip.add(Component.literal("    ").append(Component.translatable(key + "blocked_inside", report.blockedInterior()))
                        .withStyle(ChatFormatting.GOLD));
                BlockPos bad = report.firstBad();
                if (bad != null)
                    tooltip.add(Component.literal("    ").append(Component.translatable(key + "first_bad", bad.getX(), bad.getY(), bad.getZ()))
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
            return true;
        }
        Component status = switch (state) {
            case IDLE -> Component.translatable(key + "idle").withStyle(ChatFormatting.GRAY);
            case TOO_COLD -> Component.translatable(key + "too_cold", neededTemperature()).withStyle(ChatFormatting.GOLD);
            case SMELTING -> Component.translatable(key + "smelting", progressPercent()).withStyle(ChatFormatting.GREEN);
            default -> Component.translatable(key + "stalled").withStyle(ChatFormatting.RED);
        };
        tooltip.add(Component.literal("    ").append(status));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "temperature", temperature,
            Component.translatable(band().langKey()))).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "target", target,
            Component.translatable(TemperatureBand.of(target).langKey()))).withStyle(ChatFormatting.DARK_GRAY));
        ItemStack fuel = fuelInv.getStackInSlot(0);
        if (isBurning())
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "burning", Math.max(1, burnLeft / 20)))
                .withStyle(ChatFormatting.GOLD));
        else
            tooltip.add(Component.literal("    ").append(Component.translatable(key + (fuel.isEmpty() ? "no_fuel" : "not_burning")))
                .withStyle(fuel.isEmpty() ? ChatFormatting.RED : ChatFormatting.GRAY));
        if (!fuel.isEmpty())
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "fuel", fuel.getHoverName(), fuel.getCount()))
                .withStyle(ChatFormatting.DARK_GRAY));
        if (taps == 0)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "no_tap"))
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "air", String.format("%.1f", air)))
            .withStyle(air > 0 ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        if (blast > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + (hotBlast > 0 ? "hot_blast" : "blast"),
                Math.round(blast * 100))).withStyle(ChatFormatting.GOLD));
        if (insulationCut > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "insulation", insulationCut))
                .withStyle(ChatFormatting.DARK_GRAY));
        draft.addGoggles(tooltip, true, true);
        if (compressed)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "compressed", speed(), maxRuns()))
                .withStyle(ChatFormatting.DARK_GRAY));
        containedFluidTooltip(tooltip, isPlayerSneaking, tankView);
        return true;
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /**
     * Slot 0 is the fuel (Coke, Block of Coke), slots 1 to 3 the inputs (items some recipe takes, one kind per slot),
     * slots 4 to 7 the outputs (extract only). Nothing goes in while the furnace is not formed.
     */
    private class FurnaceItems implements IItemHandler {

        @Override
        public int getSlots() {
            return 1 + INPUT_SLOTS + OUTPUT_SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            if (slot == 0)
                return fuelInv.getStackInSlot(0);
            return slot <= INPUT_SLOTS ? inputInv.getStackInSlot(slot - 1) : outputInv.getStackInSlot(slot - 1 - INPUT_SLOTS);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!formed || stack.isEmpty())
                return stack;
            if (slot == 0)
                return isFuel(stack) ? fuelInv.insertItem(0, stack, simulate) : stack;
            if (slot <= INPUT_SLOTS)
                return acceptsInput(slot - 1, stack) ? inputInv.insertItem(slot - 1, stack, simulate) : stack;
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot > INPUT_SLOTS ? outputInv.extractItem(slot - 1 - INPUT_SLOTS, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            if (slot == 0)
                return fuelInv.getSlotLimit(0);
            return slot <= INPUT_SLOTS ? inputInv.getSlotLimit(slot - 1) : outputInv.getSlotLimit(slot - 1 - INPUT_SLOTS);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (!formed)
                return false;
            if (slot == 0)
                return isFuel(stack);
            return slot <= INPUT_SLOTS && acceptsInput(slot - 1, stack);
        }
    }

    /** An input slot takes an item some recipe uses, if it holds the same item or is empty and no other slot holds it. */
    private boolean acceptsInput(int index, ItemStack stack) {
        if (level == null || !BlastSmeltingRecipe.isIngredient(level, stack))
            return false;
        ItemStack held = inputInv.getStackInSlot(index);
        if (!held.isEmpty())
            return ItemStack.isSameItemSameComponents(held, stack);
        for (int i = 0; i < INPUT_SLOTS; i++)
            if (i != index && ItemStack.isSameItemSameComponents(inputInv.getStackInSlot(i), stack))
                return false;
        return true;
    }

    /** Puts a stack into the furnace the way a hand does (fuel slot first, then the inputs); returns what is left. */
    public ItemStack insertByHand(ItemStack stack, boolean simulate) {
        return ItemHandlerHelper.insertItemStacked(itemHandler, stack, simulate);
    }

    /** Read-only view of the molten tank: Taps drain it, nothing fills it. */
    private class TankView implements IFluidHandler {

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return moltenTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return moltenTank.getCapacity();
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
            return moltenTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return moltenTank.drain(maxDrain, action);
        }
    }
}

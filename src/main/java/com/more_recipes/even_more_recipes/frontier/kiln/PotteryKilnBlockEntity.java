package com.more_recipes.even_more_recipes.frontier.kiln;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.maintenance.BuffHeater;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;
import com.more_recipes.even_more_recipes.workshop.bellows.BellowsTarget;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The brain of a Pottery Kiln (and, with {@code compressed}, a Compressed Pottery Kiln). It is furnace-like, not
 * kinetic: fuel (a furnace fuel in the fuel slot, else a liquid fuel of {@link BurnerFluidFuel} from the fuel tank)
 * burns for its burn time and lights the block ({@code lit}); while it burns and the inputs hold a run of a
 * {@link KilnFiringRecipe}, progress grows by the speed per tick (x1, x2 Compressed, x(1 + 2 strength) with a Bellows
 * blowing into it). A finished cycle fires up to {@link #maxRuns()} runs of the same recipe at once. Fuel is only
 * lit while there is something to fire, and a burning fuel runs out whether or not it is used (as in a furnace).
 * <p>
 * Stall rule (as the Workshop machines): a run completes only if all its results fit (items in the output buffer, the
 * fluid in the output tank); otherwise the cycle waits at full progress without consuming anything.
 * <p>
 * Capabilities: items from every side (slot 0 material, 1 glaze, 2 fuel, then the output buffer, extract only; an
 * input or fuel no recipe or fuel table can use any more may be taken back); fluids from every side (fill the fuel
 * tank, drain the output tank).
 */
public class PotteryKilnBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, BellowsTarget, BuffHeater {

    public static final int RUNS = 8;
    public static final int COMPRESSED_RUNS = 32;
    public static final int FUEL_TANK = 2000;
    public static final int OUTPUT_TANK = 1000;
    public static final int OUTPUT_SLOTS = 9;
    /** Compressed: 8x tanks, 2x output slots, 32 runs, 2x speed. */
    public static final int COMPRESSED_TANK_MULTIPLIER = 8;
    public static final float COMPRESSED_SPEED = 2;
    public static final int DEFAULT_TIME = 100;

    public static final int SLOT_MATERIAL = 0;
    public static final int SLOT_GLAZE = 1;
    public static final int SLOT_FUEL = 2;
    private static final int FIRST_OUTPUT = 3;
    /** How long the cached recipe list lives (ticks), so hoppers and arms asking "may this go in" stay cheap. */
    private static final int RECIPE_CACHE_TICKS = 40;

    /** What the kiln is doing (goggles). Synced to the client. */
    public enum State { IDLE, FIRING, STALLED, NO_FUEL }

    private final FrontierTier tier;
    private final CompressionTier compressionTier;
    public final ItemStackHandler inputInv;
    public final ItemStackHandler fuelInv;
    public final ItemStackHandler outputInv;
    public final FluidTank fuelTank;
    public final FluidTank outputTank;
    private final IItemHandler itemHandler;
    private final IFluidHandler fluidHandler;

    private float progress;
    private boolean stalled;
    private int burnTime;
    private @Nullable KilnFiringRecipe current;
    private boolean inputsChanged = true;
    private boolean dirty;
    private long bellowsTime = Long.MIN_VALUE / 2;
    private float bellowsStrength;
    private List<RecipeHolder<KilnFiringRecipe>> cachedRecipes = List.of();
    private long cacheTime = Long.MIN_VALUE / 2;
    // Client copies, from the last sync.
    private State clientState = State.IDLE;
    private int clientTime;
    private int clientBurn;
    private int clientSpeedTenths = 10;

    public PotteryKilnBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, FrontierTier tier) {
        super(type, pos, state);
        this.tier = tier;
        this.compressionTier = WorkshopMachines.tierOf(tier.isCompressed(), state);
        int tanks = (tier.isCompressed() ? COMPRESSED_TANK_MULTIPLIER : (tier.isCalloy() ? 2 : 1))
            * (compressionTier == CompressionTier.SUPER ? CompressionTier.SUPER_TANK_FACTOR : 1);
        inputInv = new ItemStackHandler(2) {
            @Override
            protected void onContentsChanged(int slot) {
                inputsChanged = true;
                markDirty();
            }
        };
        fuelInv = new ItemStackHandler(1) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
        outputInv = new ItemStackHandler((tier.isCompressed() ? OUTPUT_SLOTS * 2 : (tier.isCalloy() ? 12 : OUTPUT_SLOTS))
            * (compressionTier == CompressionTier.SUPER ? CompressionTier.SUPER_SLOT_FACTOR : 1)) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
        fuelTank = new FluidTank(FUEL_TANK * tanks, stack -> BurnerFluidFuel.fuelFor(stack) != null) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
        outputTank = new FluidTank(OUTPUT_TANK * tanks) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
        itemHandler = new KilnItems();
        fluidHandler = new KilnFluids();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        // Belts and chutes facing the kiln insert through the item handler.
        behaviours.add(new DirectBeltInputBehaviour(this));
    }

    // ---- Public API ---------------------------------------------------------------------------------------------

    public boolean isCompressed() {
        return tier.isCompressed();
    }

    public CompressionTier compressionTier() {
        return compressionTier;
    }

    public int maxRuns() {
        return switch (tier) {
            case BASE -> RUNS;
            case CALLOY -> 4;
            case COMPRESSED -> COMPRESSED_RUNS * (compressionTier == CompressionTier.SUPER ? CompressionTier.SUPER_BATCH_FACTOR : 1);
        };
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public Direction front() {
        return getBlockState().getValue(PotteryKilnBlock.FACING);
    }

    /** Registers the item and fluid handlers (every side) of a kiln type. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<PotteryKilnBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
    }

    public State state() {
        if (level != null && level.isClientSide)
            return clientState;
        if (stalled)
            return State.STALLED;
        if (current == null)
            return State.IDLE;
        return burnTime > 0 ? State.FIRING : State.NO_FUEL;
    }

    /** Progress of the current cycle, 0 to 100 (on the client, as of the last sync). */
    public int progressPercent() {
        int time = level != null && level.isClientSide ? clientTime : current == null ? 0 : processingTime(current);
        return time <= 0 ? 0 : Math.min(100, (int) (progress * 100 / time));
    }

    /** Ticks of burn left on the lit fuel (on the client, as of the last sync). */
    public int burnTicks() {
        return level != null && level.isClientSide ? clientBurn : burnTime;
    }

    /** Speed now: 1, x2 Compressed, times (1 + 2 x strength) with a Bellows blowing. On the client, as of the last sync. */
    public float speed() {
        if (level != null && level.isClientSide)
            return clientSpeedTenths / 10f;
        return computeSpeed();
    }

    private float computeSpeed() {
        float speed = switch (tier) {
            case BASE -> 1f;
            case CALLOY -> 1.5f;
            case COMPRESSED -> COMPRESSED_SPEED * (float) (compressionTier == CompressionTier.SUPER ? CompressionTier.SUPER_SPEED_FACTOR : 1);
        };
        if (level != null && level.getGameTime() - bellowsTime <= 2)
            speed *= 1 + 2 * bellowsStrength;
        return speed;
    }

    @Override
    public void onBellows(float strength) {
        if (level == null)
            return;
        bellowsTime = level.getGameTime();
        bellowsStrength = Math.max(0, Math.min(1, strength));
    }

    private int processingTime(KilnFiringRecipe recipe) {
        int time = recipe.getProcessingDuration();
        return time > 0 ? time : DEFAULT_TIME;
    }

    // ---- Recipes ------------------------------------------------------------------------------------------------

    private List<RecipeHolder<KilnFiringRecipe>> recipes() {
        long now = level.getGameTime();
        if (now - cacheTime > RECIPE_CACHE_TICKS || now < cacheTime) {
            RecipeType<KilnFiringRecipe> type = PotteryKilns.KILN_FIRING.<SingleRecipeInput, KilnFiringRecipe>getType();
            cachedRecipes = level.getRecipeManager().getAllRecipesFor(type);
            cacheTime = now;
        }
        return cachedRecipes;
    }

    /** True if one run of the recipe is in the input slots. */
    private boolean matches(KilnFiringRecipe recipe) {
        ItemStack material = inputInv.getStackInSlot(SLOT_MATERIAL);
        if (material.getCount() < recipe.materialCount() || !recipe.material().test(material))
            return false;
        Ingredient glaze = recipe.glaze();
        if (glaze == null)
            return true;
        ItemStack glazeStack = inputInv.getStackInSlot(SLOT_GLAZE);
        return !glazeStack.isEmpty() && glaze.test(glazeStack);
    }

    private void consume(KilnFiringRecipe recipe) {
        inputInv.extractItem(SLOT_MATERIAL, recipe.materialCount(), false);
        if (recipe.glaze() != null)
            inputInv.extractItem(SLOT_GLAZE, 1, false);
    }

    /** May this stack go into the material slot (the first ingredient of some recipe)? */
    private boolean canInsertMaterial(ItemStack stack) {
        if (stack.isEmpty() || level == null)
            return false;
        for (RecipeHolder<KilnFiringRecipe> holder : recipes())
            if (holder.value().material().test(stack))
                return true;
        return false;
    }

    /** May this stack go into the glaze slot (the glaze of some recipe)? */
    private boolean canInsertGlaze(ItemStack stack) {
        if (stack.isEmpty() || level == null)
            return false;
        for (RecipeHolder<KilnFiringRecipe> holder : recipes()) {
            Ingredient glaze = holder.value().glaze();
            if (glaze != null && glaze.test(stack))
                return true;
        }
        return false;
    }

    private static int burnTimeOf(ItemStack stack) {
        return stack.isEmpty() ? 0 : stack.getBurnTime(RecipeType.SMELTING);
    }

    /** Looks for the recipe the inputs hold one run of; a recipe with a glaze beats one without. */
    private void findRecipe() {
        KilnFiringRecipe found = null;
        for (RecipeHolder<KilnFiringRecipe> holder : recipes()) {
            KilnFiringRecipe recipe = holder.value();
            if (!matches(recipe))
                continue;
            if (found == null || (found.glaze() == null && recipe.glaze() != null))
                found = recipe;
        }
        if (found != current) {
            progress = 0;
            markDirty();
        }
        current = found;
        if (found == null)
            setStalled(false);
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
        if (burnTime > 0 && MachineBuffs.burnStep(this)) // Maintenance Fuel Economy
            burnTime--;
        if (inputsChanged) {
            inputsChanged = false;
            findRecipe();
        }
        KilnFiringRecipe recipe = current;
        if (recipe != null) {
            int total = processingTime(recipe);
            if (progress < total) {
                if (burnTime <= 0)
                    tryLight();
                if (burnTime > 0) {
                    progress = Math.min(total, progress + computeSpeed());
                    if (time % 10 == 0)
                        dirty = true;
                }
            }
            if (progress >= total) {
                if (complete(recipe) > 0) {
                    progress = 0;
                    setStalled(false);
                    // Whatever is left may match another recipe (or none).
                    inputsChanged = true;
                } else {
                    setStalled(true);
                }
            }
        }
        updateLit();
    }

    /** Takes the next fuel (the fuel slot first, then the fuel tank) when the burn has run out. */
    private void tryLight() {
        ItemStack fuel = fuelInv.getStackInSlot(0);
        int ticks = burnTimeOf(fuel);
        if (ticks > 0) {
            ItemStack remainder = fuel.getCraftingRemainingItem();
            boolean ok = true;
            if (!remainder.isEmpty() && fuel.getCount() > 1) {
                // A bucket (or the like) of a stack of fuel goes to the output buffer; no room, no light.
                ok = itemsFit(List.of(remainder));
                if (ok)
                    ItemHandlerHelper.insertItemStacked(outputInv, remainder, false);
            }
            if (ok) {
                if (!remainder.isEmpty() && fuel.getCount() == 1)
                    fuelInv.setStackInSlot(0, remainder);
                else
                    fuelInv.extractItem(0, 1, false);
                burnTime = ticks;
                markDirty();
                return;
            }
        }
        BurnerFluidFuel.Fuel liquid = BurnerFluidFuel.fuelFor(fuelTank.getFluid());
        if (liquid != null) {
            int amount = Math.min(liquid.amount(), fuelTank.getFluidAmount());
            ticks = (int) ((long) amount * liquid.burnTicks() / liquid.amount());
            if (amount > 0 && ticks > 0) {
                fuelTank.drain(amount, IFluidHandler.FluidAction.EXECUTE);
                burnTime = ticks;
                markDirty();
            }
        }
    }

    /** The block's {@code lit} property follows the burn. */
    private void updateLit() {
        BlockState state = getBlockState();
        boolean lit = burnTime > 0;
        if (state.hasProperty(PotteryKilnBlock.LIT) && state.getValue(PotteryKilnBlock.LIT) != lit) {
            level.setBlock(worldPosition, state.setValue(PotteryKilnBlock.LIT, lit), 3);
            markDirty();
        }
    }

    /** Completes as many runs as the inputs, the output room and the kiln's limit allow. */
    private int complete(KilnFiringRecipe recipe) {
        int runs = 0;
        int max = maxRuns();
        while (runs < max && matches(recipe)) {
            List<ItemStack> items = new ArrayList<>(recipe.rollResults(level.random));
            FluidStack fluid = recipe.fluidResult();
            if (!fluid.isEmpty() && outputTank.fill(fluid, IFluidHandler.FluidAction.SIMULATE) < fluid.getAmount())
                break;
            if (!itemsFit(items))
                break;
            consume(recipe);
            if (!fluid.isEmpty())
                outputTank.fill(fluid.copy(), IFluidHandler.FluidAction.EXECUTE);
            for (ItemStack stack : items)
                ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
            runs++;
        }
        if (runs > 0)
            markDirty();
        return runs;
    }

    /** True if every stack fits into the output buffer together (nothing is inserted). */
    private boolean itemsFit(List<ItemStack> items) {
        if (items.isEmpty())
            return true;
        ItemStackHandler test = new ItemStackHandler(outputInv.getSlots());
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            test.setStackInSlot(slot, outputInv.getStackInSlot(slot).copy());
        for (ItemStack stack : items)
            if (!ItemHandlerHelper.insertItemStacked(test, stack.copy(), false).isEmpty())
                return false;
        return true;
    }

    private void setStalled(boolean value) {
        if (stalled == value)
            return;
        stalled = value;
        markDirty();
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    /** Smoke out of the chimney and a few sparks at the door while the kiln is lit. */
    private void clientTick() {
        BlockState state = getBlockState();
        if (!state.hasProperty(PotteryKilnBlock.LIT) || !state.getValue(PotteryKilnBlock.LIT))
            return;
        RandomSource random = level.random;
        Direction front = front();
        if (random.nextInt(tier.isCompressed() ? 4 : 7) == 0)
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, worldPosition.getX() + .5 + (random.nextDouble() - .5) * .15,
                worldPosition.getY() + 1.05, worldPosition.getZ() + .5 + (random.nextDouble() - .5) * .15, 0, .05, 0);
        if (random.nextInt(14) == 0)
            level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + .5 + front.getStepX() * .55 + (random.nextDouble() - .5) * .3,
                worldPosition.getY() + .35, worldPosition.getZ() + .5 + front.getStepZ() * .55 + (random.nextDouble() - .5) * .3,
                0, .02, 0);
        if (random.nextInt(24) == 0)
            level.addParticle(ParticleTypes.FLAME, worldPosition.getX() + .5 + front.getStepX() * .52 + (random.nextDouble() - .5) * .3,
                worldPosition.getY() + .3, worldPosition.getZ() + .5 + front.getStepZ() * .52 + (random.nextDouble() - .5) * .3,
                0, .01, 0);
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
        ItemHelper.dropContents(level, worldPosition, inputInv);
        ItemHelper.dropContents(level, worldPosition, fuelInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Progress", progress);
        compound.putBoolean("Stalled", stalled);
        compound.putInt("BurnTime", burnTime);
        compound.put("Inputs", inputInv.serializeNBT(registries));
        compound.put("Fuel", fuelInv.serializeNBT(registries));
        compound.put("Outputs", outputInv.serializeNBT(registries));
        compound.put("FuelTank", fuelTank.writeToNBT(registries, new CompoundTag()));
        compound.put("OutputTank", outputTank.writeToNBT(registries, new CompoundTag()));
        if (clientPacket) {
            compound.putInt("State", state().ordinal());
            compound.putInt("Time", current == null ? 0 : processingTime(current));
            compound.putInt("SpeedTenths", Math.round(computeSpeed() * 10));
        }
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getFloat("Progress");
        stalled = compound.getBoolean("Stalled");
        burnTime = compound.getInt("BurnTime");
        readInventory(inputInv, compound.getCompound("Inputs"), registries);
        readInventory(fuelInv, compound.getCompound("Fuel"), registries);
        readInventory(outputInv, compound.getCompound("Outputs"), registries);
        fuelTank.readFromNBT(registries, compound.getCompound("FuelTank"));
        outputTank.readFromNBT(registries, compound.getCompound("OutputTank"));
        if (clientPacket) {
            State[] states = State.values();
            clientState = states[Math.floorMod(compound.getInt("State"), states.length)];
            clientTime = compound.getInt("Time");
            clientBurn = burnTime;
            clientSpeedTenths = compound.contains("SpeedTenths") ? compound.getInt("SpeedTenths") : 10;
        }
        inputsChanged = true;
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
        String key = "createevenmorerecipes.frontier.kiln.";
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        compressionTier.addGoggleLine(tooltip);
        State state = state();
        Component status = switch (state) {
            case IDLE -> Component.translatable(key + "idle").withStyle(ChatFormatting.GRAY);
            case FIRING -> Component.translatable(key + "firing", progressPercent()).withStyle(ChatFormatting.GREEN);
            case STALLED -> Component.translatable(key + "stalled").withStyle(ChatFormatting.RED);
            case NO_FUEL -> Component.translatable(key + "no_fuel").withStyle(ChatFormatting.GOLD);
        };
        tooltip.add(Component.literal("    ").append(status));
        int burn = burnTicks();
        if (burn > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "burning", Math.max(1, burn / 20)))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "batch", maxRuns())).withStyle(ChatFormatting.DARK_GRAY));
        float speed = speed();
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "speed", String.format("%.1f", speed)))
            .withStyle(speed > 1 ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /** Slot 0 material, 1 glaze, 2 fuel (insert), then the output buffer (extract only). */
    private class KilnItems implements IItemHandler {

        @Override
        public int getSlots() {
            return FIRST_OUTPUT + outputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return switch (slot) {
                case SLOT_MATERIAL, SLOT_GLAZE -> inputInv.getStackInSlot(slot);
                case SLOT_FUEL -> fuelInv.getStackInSlot(0);
                default -> outputInv.getStackInSlot(slot - FIRST_OUTPUT);
            };
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return switch (slot) {
                case SLOT_MATERIAL -> canInsertMaterial(stack) ? inputInv.insertItem(SLOT_MATERIAL, stack, simulate) : stack;
                case SLOT_GLAZE -> canInsertGlaze(stack) ? inputInv.insertItem(SLOT_GLAZE, stack, simulate) : stack;
                case SLOT_FUEL -> burnTimeOf(stack) > 0 ? fuelInv.insertItem(0, stack, simulate) : stack;
                default -> stack;
            };
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot >= FIRST_OUTPUT)
                return outputInv.extractItem(slot - FIRST_OUTPUT, amount, simulate);
            // An input or fuel nothing can use any more (a data pack reload, a bucket left by a fuel) may be taken back.
            ItemStack inSlot = getStackInSlot(slot);
            if (inSlot.isEmpty())
                return ItemStack.EMPTY;
            boolean usable = switch (slot) {
                case SLOT_MATERIAL -> canInsertMaterial(inSlot);
                case SLOT_GLAZE -> canInsertGlaze(inSlot);
                default -> burnTimeOf(inSlot) > 0;
            };
            if (usable)
                return ItemStack.EMPTY;
            return slot == SLOT_FUEL ? fuelInv.extractItem(0, amount, simulate) : inputInv.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return switch (slot) {
                case SLOT_MATERIAL, SLOT_GLAZE -> inputInv.getSlotLimit(slot);
                case SLOT_FUEL -> fuelInv.getSlotLimit(0);
                default -> outputInv.getSlotLimit(slot - FIRST_OUTPUT);
            };
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case SLOT_MATERIAL -> canInsertMaterial(stack);
                case SLOT_GLAZE -> canInsertGlaze(stack);
                case SLOT_FUEL -> burnTimeOf(stack) > 0;
                default -> false;
            };
        }
    }

    /** Tanks: [fuel tank (fill only), output tank (drain only)]. */
    private class KilnFluids implements IFluidHandler {

        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? fuelTank.getFluid() : outputTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? fuelTank.getCapacity() : outputTank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && BurnerFluidFuel.fuelFor(stack) != null;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return BurnerFluidFuel.fuelFor(resource) != null ? fuelTank.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return outputTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return outputTank.drain(maxDrain, action);
        }
    }
}

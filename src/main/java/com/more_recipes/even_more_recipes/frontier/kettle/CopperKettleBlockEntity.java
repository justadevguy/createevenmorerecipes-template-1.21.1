package com.more_recipes.even_more_recipes.frontier.kettle;

import com.more_recipes.even_more_recipes.maintenance.BuffHeater;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.util.InsertOnlyItemHandler;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import java.util.List;

import com.more_recipes.even_more_recipes.frontier.FrontierAdvancements;
import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;
import com.more_recipes.even_more_recipes.workshop.bellows.BellowsTarget;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Copper Kettle: a one-block steam generator. The shaft comes out of the back.
 * <p>
 * It holds {@value #WATER_CAPACITY} mB of water (plain, or Distilled Water for +25% stress capacity), one item slot of
 * furnace fuel and a {@value #FUEL_CAPACITY} mB tank of liquid fuel ({@link BurnerFluidFuel}: the fuel's amount burns
 * for the fuel's ticks). While a fuel unit is burning and it has at least {@value #WATER_USE} mB of water it uses
 * {@value #WATER_USE} mB a tick and turns the shaft at {@value #RPM} RPM with {@value #CAPACITY} SU per RPM. Fuel only
 * burns while it makes steam. A Bellows blowing into the kettle (see {@link #onBellows}) raises the stress capacity and
 * the fuel use together by x(1 + 0.5 x strength). Running out of water stops it and sounds a whistle once.
 * <p>
 * Fields are assigned after {@code super()}: Create's constructor runs before this class's fields exist.
 */
public class CopperKettleBlockEntity extends GeneratingKineticBlockEntity implements BellowsTarget, BuffHeater {

    public static final int RPM = 16;
    /** Stress capacity per RPM (4096 SU at 16 RPM). */
    public static final double CAPACITY = 128;
    /** Stress capacity multiplier on Distilled Water (320 SU per RPM). */
    public static final float DISTILLED_BOOST = 1.25f;
    public static final int WATER_CAPACITY = 2000;
    public static final int FUEL_CAPACITY = 1000;
    /** mB of water a running kettle uses per tick (and the least it needs to run). */
    public static final int WATER_USE = 5;
    public static final int SLOT_LIMIT = 64;
    /** The Bellows's effect on stress capacity and fuel use: x(1 + this x strength). */
    public static final float BELLOWS_BOOST = 0.5f;

    private final FrontierTier tier;
    private final CompressionTier compressionTier;
    /** The Supercompressed Copper Kettle's speed (Compressed 32). */
    public static final int SUPER_RPM = 48;
    private final ItemStackHandler fuelSlot;
    private final FluidTank water;
    private final FluidTank fuelTank;
    private final IItemHandler itemHandler;
    private final IFluidHandler fluidHandler;

    /** Burn ticks left in the current fuel unit. */
    private float burnTime;
    private boolean running;
    /** True while running on Distilled Water. */
    private boolean distilled;
    /** The Bellows multiplier now applied (1 to 1.5, in steps of 0.125). */
    private float boost = 1f;
    private float bellowsStrength;
    private long lastBellows = Long.MIN_VALUE / 2;
    private boolean dirty;

    public CopperKettleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, FrontierTier tier) {
        super(type, pos, state);
        this.tier = tier;
        this.compressionTier = WorkshopMachines.tierOf(tier.isCompressed(), state);
        int tankMult = switch (tier) {
            case BASE -> 1;
            case CALLOY -> 2;
            case COMPRESSED -> compressionTier.tanks(8);
        };
        fuelSlot = new ItemStackHandler(1) {
            @Override
            public int getSlotLimit(int slot) {
                return SLOT_LIMIT;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return isFuel(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        water = new FluidTank(WATER_CAPACITY * tankMult, CopperKettleBlockEntity::isWater) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        fuelTank = new FluidTank(FUEL_CAPACITY * tankMult, CopperKettleBlockEntity::isFluidFuel) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        itemHandler = new InsertOnlyItemHandler(fuelSlot);
        fluidHandler = new FillOnlyTanks();
    }

    // ---- Fuels ------------------------------------------------------------------------------------------------

    public static boolean isFuel(ItemStack stack) {
        return !stack.isEmpty() && stack.getBurnTime(RecipeType.SMELTING) > 0;
    }

    public static boolean isFluidFuel(FluidStack stack) {
        return BurnerFluidFuel.fuelFor(stack) != null;
    }

    public static boolean isDistilledWater(FluidStack stack) {
        return stack.is(IndustryFluids.DISTILLED_WATER.source().get());
    }

    public static boolean isWater(FluidStack stack) {
        return stack.is(Fluids.WATER) || isDistilledWater(stack);
    }

    // ---- State ------------------------------------------------------------------------------------------------

    public ItemStackHandler fuelSlot() {
        return fuelSlot;
    }

    public FluidTank water() {
        return water;
    }

    public FluidTank fuelTank() {
        return fuelTank;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public boolean isRunning() {
        return running;
    }

    /** The Bellows multiplier now applied to capacity and fuel use (1 = no Bellows). */
    public float boost() {
        return boost;
    }

    @Override
    public void onBellows(float strength) {
        if (level == null)
            return;
        bellowsStrength = strength;
        lastBellows = level.getGameTime();
    }

    @Override
    public float getGeneratedSpeed() {
        if (!(getBlockState().getBlock() instanceof CopperKettleBlock))
            return 0;
        int rpm = switch (tier) {
            case BASE -> RPM;
            case CALLOY -> 24;
            case COMPRESSED -> compressionTier == CompressionTier.SUPER ? SUPER_RPM : 32;
        };
        return running ? convertToDirection(rpm, getBlockState().getValue(CopperKettleBlock.FACING)) : 0;
    }

    @Override
    public float calculateAddedStressCapacity() {
        float capacity = super.calculateAddedStressCapacity() * (distilled ? DISTILLED_BOOST : 1f) * boost;
        lastCapacityProvided = capacity;
        return capacity;
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!hasSource() || getGeneratedSpeed() > getTheoreticalSpeed())
            updateGeneratedRotation();
    }

    /** Remaining burn time in seconds (at the base rate) of the current unit plus everything queued in the slot and tank. */
    public float remainingSeconds() {
        float ticks = Math.max(burnTime, 0);
        ItemStack stack = fuelSlot.getStackInSlot(0);
        if (!stack.isEmpty())
            ticks += (float) stack.getCount() * stack.getBurnTime(RecipeType.SMELTING);
        BurnerFluidFuel.Fuel fuel = BurnerFluidFuel.fuelFor(fuelTank.getFluid());
        if (fuel != null)
            ticks += (float) (fuelTank.getFluidAmount() / fuel.amount()) * fuel.burnTicks();
        return ticks / 20f;
    }

    // ---- Burning ----------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        boolean changed = false;
        float nowBoost = level.getGameTime() - lastBellows <= 1
            ? 1f + BELLOWS_BOOST * (Math.round(bellowsStrength * 8f) / 8f) : 1f;
        if (nowBoost != boost) {
            boost = nowBoost;
            changed = true;
        }

        boolean hasWater = water.getFluidAmount() >= WATER_USE;
        boolean nowRunning = false;
        boolean nowDistilled = false;
        if (hasWater) {
            if (burnTime <= 0)
                startUnit();
            if (burnTime > 0) {
                nowRunning = true;
                nowDistilled = isDistilledWater(water.getFluid());
                water.drain(com.more_recipes.even_more_recipes.fluids.coil.CondensingCoils.kettleWaterUse(level, worldPosition, WATER_USE),
                    IFluidHandler.FluidAction.EXECUTE);
                burnTime = Math.max(0, burnTime - boost / MachineBuffs.burnFactor(this)); // Maintenance Fuel Economy
            }
        }
        if (nowDistilled != distilled) {
            distilled = nowDistilled;
            changed = true;
        }

        if (nowRunning != running) {
            // Stopped with no water to go on: the whistle, once.
            if (running && !hasWater)
                whistle();
            running = nowRunning;
            changed = true;
            dirty = true;
            if (running)
                FrontierAdvancements.COPPER_KETTLE_TRIGGER.get().triggerNear(level, worldPosition);
        }

        BlockState state = getBlockState();
        if (state.getBlock() instanceof CopperKettleBlock && state.getValue(CopperKettleBlock.LIT) != running)
            level.setBlock(worldPosition, state.setValue(CopperKettleBlock.LIT, running), Block.UPDATE_ALL);

        if (changed)
            updateGeneratedRotation();
        if (dirty && level.getGameTime() % 10 == 0) {
            dirty = false;
            sendData();
        }
    }

    private void whistle() {
        level.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.BLOCKS, 1f, 1.9f);
    }

    /** Starts the next fuel unit (the slot first, then the tank). */
    private void startUnit() {
        ItemStack stack = fuelSlot.getStackInSlot(0);
        if (!stack.isEmpty()) {
            int ticks = stack.getBurnTime(RecipeType.SMELTING);
            if (ticks > 0) {
                ItemStack remainder = stack.getCraftingRemainingItem();
                stack = stack.copy();
                stack.shrink(1);
                fuelSlot.setStackInSlot(0, stack);
                if (!remainder.isEmpty())
                    giveBackRemainder(remainder);
                burnTime = ticks;
                dirty = true;
                setChanged();
                return;
            }
            // Something that isn't fuel (a remainder left by an earlier unit) would jam the slot.
            Block.popResource(level, worldPosition, stack);
            fuelSlot.setStackInSlot(0, ItemStack.EMPTY);
        }
        BurnerFluidFuel.Fuel fuel = BurnerFluidFuel.fuelFor(fuelTank.getFluid());
        if (fuel != null && fuelTank.getFluidAmount() >= fuel.amount()) {
            fuelTank.drain(fuel.amount(), IFluidHandler.FluidAction.EXECUTE);
            burnTime = fuel.burnTicks();
            dirty = true;
            setChanged();
        }
    }

    /** An empty bucket and the like: back into the slot if it fits, otherwise dropped. */
    private void giveBackRemainder(ItemStack remainder) {
        ItemStack inSlot = fuelSlot.getStackInSlot(0);
        if (inSlot.isEmpty()) {
            fuelSlot.setStackInSlot(0, remainder);
        } else if (ItemStack.isSameItemSameComponents(inSlot, remainder)
            && inSlot.getCount() + remainder.getCount() <= Math.min(fuelSlot.getSlotLimit(0), inSlot.getMaxStackSize())) {
            inSlot.grow(remainder.getCount());
            fuelSlot.setStackInSlot(0, inSlot);
        } else {
            Block.popResource(level, worldPosition, remainder);
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, fuelSlot);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Fuel", fuelSlot.serializeNBT(registries));
        compound.put("Water", water.writeToNBT(registries, new CompoundTag()));
        compound.put("FuelTank", fuelTank.writeToNBT(registries, new CompoundTag()));
        compound.putFloat("BurnTime", burnTime);
        compound.putBoolean("Running", running);
        compound.putBoolean("Distilled", distilled);
        compound.putFloat("Boost", boost);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        fuelSlot.deserializeNBT(registries, compound.getCompound("Fuel"));
        water.readFromNBT(registries, compound.getCompound("Water"));
        fuelTank.readFromNBT(registries, compound.getCompound("FuelTank"));
        burnTime = compound.getFloat("BurnTime");
        running = compound.getBoolean("Running");
        distilled = compound.getBoolean("Distilled");
        boost = compound.contains("Boost") ? compound.getFloat("Boost") : 1f;
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        compressionTier.addGoggleLine(tooltip);
        String status = running ? "running" : water.getFluidAmount() < WATER_USE ? "no_water" : "no_fuel";
        ChatFormatting colour = running ? ChatFormatting.GREEN : ChatFormatting.RED;
        tooltip.add(line(Component.translatable("createevenmorerecipes.kettle.status",
            Component.translatable("createevenmorerecipes.kettle.status." + status).withStyle(colour)), ChatFormatting.GRAY));
        if (running && distilled)
            tooltip.add(line(Component.translatable("createevenmorerecipes.kettle.distilled"), ChatFormatting.AQUA));
        if (boost > 1f)
            tooltip.add(line(Component.translatable("createevenmorerecipes.kettle.bellows",
                Component.literal("x" + trim(boost)).withStyle(ChatFormatting.GOLD)), ChatFormatting.GRAY));
        com.more_recipes.even_more_recipes.fluids.coil.CondensingCoils.addGoggleLine(tooltip, level, worldPosition, "kettle");
        float waterSeconds = water.getFluidAmount() / (float) WATER_USE / 20f;
        tooltip.add(line(Component.translatable("createevenmorerecipes.kettle.water",
            Component.literal(water.getFluidAmount() + " / " + water.getCapacity() + " mB").withStyle(ChatFormatting.AQUA),
            Component.literal(Math.round(waterSeconds) + "s").withStyle(ChatFormatting.AQUA)), ChatFormatting.GRAY));
        ItemStack stack = fuelSlot.getStackInSlot(0);
        tooltip.add(line(Component.translatable("createevenmorerecipes.kettle.slot",
            stack.isEmpty() ? Component.translatable("createevenmorerecipes.kettle.empty").withStyle(ChatFormatting.DARK_GRAY)
                : Component.literal(stack.getCount() + "x ").append(stack.getHoverName()).withStyle(ChatFormatting.AQUA)),
            ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.kettle.tank",
            fuelTank.isEmpty() ? Component.translatable("createevenmorerecipes.kettle.empty").withStyle(ChatFormatting.DARK_GRAY)
                : Component.literal(fuelTank.getFluidAmount() + " mB ").append(fuelTank.getFluid().getHoverName())
                    .withStyle(ChatFormatting.AQUA)),
            ChatFormatting.GRAY));
        float seconds = remainingSeconds();
        if (seconds > 0)
            tooltip.add(line(Component.translatable("createevenmorerecipes.kettle.burn_time",
                Component.literal(Math.round(seconds) + "s").withStyle(ChatFormatting.AQUA)), ChatFormatting.GRAY));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static String trim(float value) {
        return value == Math.rint(value) ? Integer.toString((int) value) : Float.toString(Math.round(value * 1000) / 1000f);
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------


    /** Two fill-only tanks: [0] water, [1] liquid fuel; each takes only its own kind. */
    private class FillOnlyTanks implements IFluidHandler {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return t == 0 ? water.getFluid() : fuelTank.getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return t == 0 ? water.getCapacity() : fuelTank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return t == 0 ? water.isFluidValid(stack) : fuelTank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (water.isFluidValid(resource))
                return water.fill(resource, action);
            if (fuelTank.isFluidValid(resource))
                return fuelTank.fill(resource, action);
            return 0;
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

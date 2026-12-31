package com.more_recipes.even_more_recipes.kinetic.combustion;

import com.more_recipes.even_more_recipes.fluids.power.EngineSumpBlockEntity;
import com.more_recipes.even_more_recipes.pyro.upgrades.PyroUpgrades;
import net.minecraft.core.Direction;
import com.more_recipes.even_more_recipes.maintenance.BuffHeater;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import java.util.List;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.industry.distillation.Distillation;
import com.more_recipes.even_more_recipes.industry.fuels.IndustryFuels;
import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.more_recipes.even_more_recipes.oilworks.fuel.JerrycanItem;
import com.more_recipes.even_more_recipes.util.InsertOnlyItemHandler;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Combustion Engine and the Compressed Combustion Engine: a generator that burns fuel and needs no boiler.
 * <p>
 * Fuel is one item slot (anything with a furnace burn time, or a Jerrycan holding a fluid fuel, which drains one unit
 * at a time like the tank) and one tank (any {@link CombustionFluidFuel}: lava,
 * Molten Blaze, Ethanol, Naphtha). Items go first. Every fuel unit burns for a quarter of its furnace time: a unit is
 * one item, or {@value #FLUID_UNIT} mB of fluid (burn ticks per mB from the fuel table: lava 20, Molten Blaze 24,
 * Ethanol 16, Naphtha 30). Normal fuel spins the shaft at {@value #NORMAL_RPM} RPM, blaze fuel (items in
 * {@code #createevenmorerecipes:blaze_fuels}, Molten Blaze) at {@value #BLAZE_RPM} RPM. The RPM is only chosen when a
 * new unit starts, so it doesn't flap; a redstone signal switches the engine off and pauses the timer.
 * <p>
 * <b>Coolant.</b> A separate Coolant tank ({@value #COOLANT_CAPACITY} mB; Compressed {@value #COMPRESSED_COOLANT_CAPACITY})
 * filled by pipe (the fluid handler routes Coolant there and fuels to the fuel tank). While the engine runs and has
 * Coolant it uses {@value #COOLANT_USE} mB per {@value #COOLANT_INTERVAL} ticks (Compressed 6x) and its stress
 * capacity is x{@value #COOLANT_BOOST}.
 * <p>
 * The Compressed one is the same class with the {@code compressed} flag (assigned after {@code super()}): 8x the
 * stress capacity per RPM (set in {@link KineticTier}), 6x as fast a burn, a 32000 mB tank and a 64-item slot.
 */
public class CombustionEngineBlockEntity extends GeneratingKineticBlockEntity implements CompressedMachine, BuffHeater {

    public static final int NORMAL_RPM = 32;
    public static final int BLAZE_RPM = 64;
    /** Stress capacity per RPM (128 SU/RPM: 4096 SU at 32 RPM, 8192 SU at 64). The Compressed one has 8x. */
    public static final double CAPACITY = 128;
    public static final int TANK_CAPACITY = 4000;
    public static final int COMPRESSED_TANK_CAPACITY = 32000;
    public static final int SLOT_LIMIT = 16;
    public static final int COMPRESSED_SLOT_LIMIT = 64;
    /** The Compressed engine's burn speed. */
    public static final int COMPRESSED_BURN_RATE = 6;
    /** mB of fluid a unit burns. */
    public static final int FLUID_UNIT = 50;
    /** Burn ticks (furnace time) per mB of fluid, before the 1/4. A lava bucket is 20000. */
    public static final int LAVA_BURN_PER_MB = 20;
    public static final int BLAZE_BURN_PER_MB = 24;
    /** Blaze Powder has no furnace time of its own: it counts as half a Blaze Rod. */
    public static final int BLAZE_POWDER_BURN = 1200;
    /** Items burn for their furnace time divided by this. */
    public static final int DIVISOR = 4;
    public static final int COOLANT_CAPACITY = 1000;
    public static final int COMPRESSED_COOLANT_CAPACITY = 8000;
    /** mB of Coolant used every {@link #COOLANT_INTERVAL} ticks while running (the Compressed one uses 6x). */
    public static final int COOLANT_USE = 1;
    public static final int COOLANT_INTERVAL = 20;
    /** Stress capacity multiplier while cooled. */
    public static final float COOLANT_BOOST = 1.5f;

    // Assigned after super(): Create's constructor runs before this class's fields exist.
    private final boolean compressed;
    private final ItemStackHandler fuelSlot;
    private final FluidTank tank;
    private final FluidTank coolant;
    private final IItemHandler itemHandler;
    private final IFluidHandler fluidHandler;
    private static final int SUMP_INTERVAL = 20;
    public static final float TURBO_BOOST = 1.5f;
    private boolean oiled;
    private boolean turbo;

    /** Burn ticks left in the current unit (in engine ticks: the Compressed engine uses up 6 per tick). */
    private int burnTime;
    /** The RPM of the current unit (0 while nothing is burning). */
    private int unitRpm;
    private boolean powered;
    private boolean dirty;
    /** True while running on Coolant (x1.5 capacity; synced for goggles). */
    private boolean cooled;
    /** Ticks since Coolant was last used. */
    private int coolantTimer;

    public CombustionEngineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        fuelSlot = new ItemStackHandler(1) {
            @Override
            public int getSlotLimit(int slot) {
                return CombustionEngineBlockEntity.this.compressed ? COMPRESSED_SLOT_LIMIT : SLOT_LIMIT;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return isSlotItem(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        tank = new FluidTank(compressed ? COMPRESSED_TANK_CAPACITY : TANK_CAPACITY, CombustionEngineBlockEntity::isFluidFuel) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        coolant = new FluidTank(compressed ? COMPRESSED_COOLANT_CAPACITY : COOLANT_CAPACITY,
            stack -> IndustryFuels.isCoolant(stack.getFluid())) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        itemHandler = new InsertOnlyItemHandler(fuelSlot);
        fluidHandler = new FillOnlyTank();
    }

    // ---- Fuels ------------------------------------------------------------------------------------------------

    /** Furnace burn ticks of an item, before the 1/4 (0 if it is no fuel). Lava buckets are not item fuel. */
    public static int itemBurn(ItemStack stack) {
        if (stack.isEmpty() || stack.is(Items.LAVA_BUCKET))
            return 0;
        int burn = stack.getBurnTime(RecipeType.SMELTING);
        if (burn <= 0 && stack.is(KineticTier.BLAZE_FUELS))
            burn = BLAZE_POWDER_BURN;
        return burn;
    }

    public static boolean isFuel(ItemStack stack) {
        return itemBurn(stack) / DIVISOR > 0;
    }

    /** What the item slot takes: a burnable item, or (Oil Works) a Jerrycan holding a fluid fuel (it drains as fuel). */
    public static boolean isSlotItem(ItemStack stack) {
        return isFuel(stack) || isJerrycanFuel(stack);
    }

    /** True for a Jerrycan holding a fluid the engine burns. */
    public static boolean isJerrycanFuel(ItemStack stack) {
        return stack.getItem() instanceof JerrycanItem && isFluidFuel(JerrycanItem.contents(stack));
    }

    public static boolean isBlaze(ItemStack stack) {
        return stack.is(KineticTier.BLAZE_FUELS);
    }

    public static boolean isFluidFuel(FluidStack stack) {
        return CombustionFluidFuel.fuelFor(stack) != null;
    }

    private static boolean isBlazeFluid(FluidStack stack) {
        CombustionFluidFuel.Fuel fuel = CombustionFluidFuel.fuelFor(stack);
        return fuel != null && fuel.blaze();
    }

    private static int fluidBurnPerMb(FluidStack stack) {
        CombustionFluidFuel.Fuel fuel = CombustionFluidFuel.fuelFor(stack);
        return fuel == null ? 0 : fuel.burnPerMb();
    }

    // ---- State ------------------------------------------------------------------------------------------------

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    public ItemStackHandler fuelSlot() {
        return fuelSlot;
    }

    public FluidTank tank() {
        return tank;
    }

    public FluidTank coolant() {
        return coolant;
    }

    /** True while the engine runs on Coolant (its stress capacity is x{@value #COOLANT_BOOST}). */
    public boolean isCooled() {
        return cooled;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public boolean isBurning() {
        return burnTime > 0;
    }

    public boolean isPowered() {
        return powered;
    }

    /** 0 = nothing burning, 1 = normal fuel, 2 = blaze fuel (what the current unit burns). */
    public int fuelKind() {
        return burnTime <= 0 ? 0 : unitRpm >= BLAZE_RPM ? 2 : 1;
    }

    /** The RPM the engine currently drives its shaft at: 0 when out of fuel or switched off. */
    public int currentRpm() {
        return burnTime > 0 && !powered ? unitRpm : 0;
    }

    @Override
    public float getGeneratedSpeed() {
        if (!(getBlockState().getBlock() instanceof CombustionEngineBlock))
            return 0;
        return convertToDirection(currentRpm(), getBlockState().getValue(CombustionEngineBlock.FACING));
    }

    /** Remaining burn time in seconds of the current unit plus everything queued in the slot and the tank. */
    public float remainingSeconds() {
        long ticks = Math.max(burnTime, 0);
        ItemStack stack = fuelSlot.getStackInSlot(0);
        if (!stack.isEmpty())
            ticks += (long) stack.getCount() * (itemBurn(stack) / DIVISOR);
        if (isJerrycanFuel(stack)) {
            FluidStack held = JerrycanItem.contents(stack);
            ticks += (long) held.getAmount() * fluidBurnPerMb(held) / DIVISOR;
        }
        if (!tank.isEmpty())
            ticks += (long) tank.getFluidAmount() * fluidBurnPerMb(tank.getFluid()) / DIVISOR;
        return ticks / (float) (compressed ? COMPRESSED_BURN_RATE : 1) / 20f;
    }

    @Override
    public float calculateAddedStressCapacity() {
        float capacity = super.calculateAddedStressCapacity();
        if (cooled) {
            capacity *= COOLANT_BOOST;
            lastCapacityProvided = capacity;
        }
        if (turbo) {
            capacity *= TURBO_BOOST;
            lastCapacityProvided = capacity;
        }
        return capacity;
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!hasSource() || getGeneratedSpeed() > getTheoreticalSpeed())
            updateGeneratedRotation();
    }

    // ---- Burning ----------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        boolean nowPowered = level.hasNeighborSignal(worldPosition);
        boolean changed = nowPowered != powered;
        powered = nowPowered;

        if (!powered) {
            if (burnTime > 0) {
                // Engine Sump: Motor Oil saves a quarter of the fuel; a Turbocharger then burns it twice as fast
                long time = level.getGameTime();
                if (!oiled || time % 4 != 0)
                    burnTime -= MachineBuffs.burnScale(this, compressed ? COMPRESSED_BURN_RATE : 1); // Maintenance Fuel Economy
                if (turbo)
                    burnTime -= MachineBuffs.burnScale(this, compressed ? COMPRESSED_BURN_RATE : 1);
                if (burnTime <= 0) {
                    burnTime = 0;
                    unitRpm = 0;
                    changed = true;
                }
            }
            if (burnTime <= 0 && startUnit())
                changed = true;
        }

        boolean running = burnTime > 0 && !powered;
        changed |= tickSump(running);
        if (running && !coolant.isEmpty() && ++coolantTimer >= COOLANT_INTERVAL) {
            coolantTimer = 0;
            coolant.drain(COOLANT_USE * (compressed ? COMPRESSED_BURN_RATE : 1), IFluidHandler.FluidAction.EXECUTE);
        }
        boolean nowCooled = running && !coolant.isEmpty();
        if (nowCooled != cooled) {
            cooled = nowCooled;
            dirty = true;
            changed = true;
            if (cooled)
                Distillation.COOL_RUNNING_TRIGGER.get().triggerNear(level, worldPosition);
        }

        BlockState state = getBlockState();
        boolean lit = burnTime > 0 && !powered;
        if (state.getBlock() instanceof CombustionEngineBlock && state.getValue(CombustionEngineBlock.LIT) != lit)
            level.setBlock(worldPosition, state.setValue(CombustionEngineBlock.LIT, lit), Block.UPDATE_ALL);

        if (changed)
            updateGeneratedRotation();
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    /** Looks for an Engine Sump and a Turbocharger next to the engine and uses oil while it runs. */
    private boolean tickSump(boolean running) {
        if (level.getGameTime() % SUMP_INTERVAL != 0)
            return false;
        EngineSumpBlockEntity sump = null;
        boolean turbocharger = false;
        for (Direction side : Direction.values()) {
            BlockPos next = worldPosition.relative(side);
            if (sump == null && level.getBlockEntity(next) instanceof EngineSumpBlockEntity found && found.ready())
                sump = found;
            turbocharger |= level.getBlockState(next).is(PyroUpgrades.TURBOCHARGER.get());
        }
        boolean nowOiled = running && sump != null;
        boolean nowTurbo = nowOiled && turbocharger;
        if (nowOiled)
            sump.use((nowTurbo ? 2 : 1) * (compressed ? COMPRESSED_BURN_RATE : 1));
        if (nowOiled == oiled && nowTurbo == turbo)
            return false;
        oiled = nowOiled;
        turbo = nowTurbo;
        dirty = true;
        return true;
    }

    /** Starts the next fuel unit (items first, then fluid). Returns whether one started. */
    private boolean startUnit() {
        ItemStack stack = fuelSlot.getStackInSlot(0);
        if (!stack.isEmpty()) {
            if (isJerrycanFuel(stack)) {
                // A Jerrycan in the slot drains like the tank; the empty can is dropped.
                FluidStack held = JerrycanItem.contents(stack);
                int mb = Math.min(FLUID_UNIT, held.getAmount());
                int ticks = Math.max(1, mb * fluidBurnPerMb(held) / DIVISOR);
                int rpm = isBlazeFluid(held) ? BLAZE_RPM : NORMAL_RPM;
                ItemStack can = stack.copy();
                JerrycanItem.drain(can, mb);
                if (JerrycanItem.contents(can).isEmpty()) {
                    Block.popResource(level, worldPosition, can);
                    fuelSlot.setStackInSlot(0, ItemStack.EMPTY);
                } else {
                    fuelSlot.setStackInSlot(0, can);
                }
                begin(ticks, rpm);
                return true;
            }
            if (isFuel(stack)) {
                int rpm = isBlaze(stack) ? BLAZE_RPM : NORMAL_RPM;
                int ticks = itemBurn(stack) / DIVISOR;
                ItemStack remainder = stack.getCraftingRemainingItem();
                stack = stack.copy();
                stack.shrink(1);
                fuelSlot.setStackInSlot(0, stack);
                if (!remainder.isEmpty())
                    giveBackRemainder(remainder);
                begin(ticks, rpm);
                return true;
            }
            // Something that isn't fuel (a remainder left by an earlier unit) would jam the slot.
            Block.popResource(level, worldPosition, stack);
            fuelSlot.setStackInSlot(0, ItemStack.EMPTY);
        }
        if (!tank.isEmpty() && isFluidFuel(tank.getFluid())) {
            FluidStack fluid = tank.getFluid();
            int mb = Math.min(FLUID_UNIT, fluid.getAmount());
            int ticks = Math.max(1, mb * fluidBurnPerMb(fluid) / DIVISOR);
            int rpm = isBlazeFluid(fluid) ? BLAZE_RPM : NORMAL_RPM;
            tank.drain(mb, IFluidHandler.FluidAction.EXECUTE);
            begin(ticks, rpm);
            return true;
        }
        return false;
    }

    private void begin(int ticks, int rpm) {
        burnTime = ticks;
        unitRpm = rpm;
        dirty = true;
        setChanged();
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
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.put("Coolant", coolant.writeToNBT(registries, new CompoundTag()));
        compound.putBoolean("Cooled", cooled);
        compound.putInt("CoolantTimer", coolantTimer);
        compound.putInt("BurnTime", burnTime);
        compound.putInt("UnitRpm", unitRpm);
        compound.putBoolean("Powered", powered);
        compound.putBoolean("Oiled", oiled);
        compound.putBoolean("Turbo", turbo);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        fuelSlot.deserializeNBT(registries, compound.getCompound("Fuel"));
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        coolant.readFromNBT(registries, compound.getCompound("Coolant"));
        cooled = compound.getBoolean("Cooled");
        coolantTimer = compound.getInt("CoolantTimer");
        burnTime = compound.getInt("BurnTime");
        unitRpm = compound.getInt("UnitRpm");
        powered = compound.getBoolean("Powered");
        oiled = compound.getBoolean("Oiled");
        turbo = compound.getBoolean("Turbo");
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        String kind = switch (fuelKind()) {
            case 2 -> "blaze";
            case 1 -> "normal";
            default -> "none";
        };
        ChatFormatting colour = fuelKind() == 2 ? ChatFormatting.GOLD : fuelKind() == 1 ? ChatFormatting.YELLOW : ChatFormatting.GRAY;
        tooltip.add(line(Component.translatable("createevenmorerecipes.combustion.fuel",
            Component.translatable("createevenmorerecipes.combustion.fuel." + kind).withStyle(colour)), ChatFormatting.GRAY));
        if (powered)
            tooltip.add(line(Component.translatable("createevenmorerecipes.combustion.switched_off"), ChatFormatting.RED));
        float seconds = remainingSeconds();
        if (seconds > 0)
            tooltip.add(line(Component.translatable("createevenmorerecipes.combustion.burn_time",
                Component.literal(Math.round(seconds) + "s").withStyle(ChatFormatting.AQUA)), ChatFormatting.GRAY));
        ItemStack stack = fuelSlot.getStackInSlot(0);
        tooltip.add(line(Component.translatable("createevenmorerecipes.combustion.slot",
            stack.isEmpty() ? Component.translatable("createevenmorerecipes.combustion.empty").withStyle(ChatFormatting.DARK_GRAY)
                : Component.literal(stack.getCount() + "x ").append(stack.getHoverName()).withStyle(ChatFormatting.AQUA)),
            ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.combustion.coolant",
            coolant.isEmpty() ? Component.translatable("createevenmorerecipes.combustion.empty").withStyle(ChatFormatting.DARK_GRAY)
                : Component.literal(coolant.getFluidAmount() + " / " + coolant.getCapacity() + " mB").withStyle(ChatFormatting.AQUA)),
            ChatFormatting.GRAY));
        if (cooled)
            tooltip.add(line(Component.translatable("createevenmorerecipes.combustion.coolant_boost"), ChatFormatting.AQUA));
        if (oiled)
            tooltip.add(line(Component.translatable("createevenmorerecipes.combustion.oiled"), ChatFormatting.GOLD));
        if (turbo)
            tooltip.add(line(Component.translatable("createevenmorerecipes.combustion.turbo"), ChatFormatting.GOLD));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------


    /** Two fill-only tanks: [0] fuel (any fluid fuel), [1] Coolant. Fill routes Coolant to [1], fuels to [0]. */
    private class FillOnlyTank implements IFluidHandler {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return t == 1 ? coolant.getFluid() : tank.getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return t == 1 ? coolant.getCapacity() : tank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return t == 1 ? coolant.isFluidValid(stack) : tank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (coolant.isFluidValid(resource))
                return coolant.fill(resource, action);
            return tank.fill(resource, action);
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

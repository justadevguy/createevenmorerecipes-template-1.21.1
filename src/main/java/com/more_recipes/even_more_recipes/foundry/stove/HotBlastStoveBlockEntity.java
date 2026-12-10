package com.more_recipes.even_more_recipes.foundry.stove;

import com.more_recipes.even_more_recipes.maintenance.BuffHeater;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import java.util.List;
import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.oxygen_injector.OxygenBoostTarget;
import com.more_recipes.even_more_recipes.foundry.heat.BlastGrade;
import com.more_recipes.even_more_recipes.foundry.heat.HotBlastTarget;
import com.more_recipes.even_more_recipes.foundry.heat.Temperature;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureSource;
import com.more_recipes.even_more_recipes.infrastructure.smokestack.SmokestackDraft;
import com.more_recipes.even_more_recipes.workshop.bellows.BellowsTarget;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvens;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Hot Blast Stove: Bellows air in, a hot blast out of its front into a {@link HotBlastTarget} (Blast Furnace
 * Tuyere, Bessemer Converter, Coke Firebox). It burns Coke (WARM blast) or Coke Oven Gas (WARM) / Fuel Gas (HOT),
 * gas first, and only while it would blow (Bellows air within {@link Temperature#AIR_TIMEOUT} ticks and a target in
 * front) or while it heats up towards {@link Temperature#HOT} with air present. It blows once it is HOT.
 */
public class HotBlastStoveBlockEntity extends SmartBlockEntity
    implements BellowsTarget, OxygenBoostTarget, TemperatureSource, IHaveGoggleInformation, BuffHeater {

    /** What the burning stove heads for, in degrees C. */
    public static final int BURN_TEMPERATURE = Temperature.HOT + 400;
    public static final int TANK_CAPACITY = 2000;
    /** Ticks one Coke burns while blowing. */
    public static final int COKE_TICKS = 800;
    /** A Block of Coke counts as this many Coke. */
    public static final int COKE_BLOCK_UNITS = 9;
    /** Gas: this many mB burn for {@link #GAS_TICKS} ticks while blowing. */
    public static final int GAS_MB = 10;
    public static final int GAS_TICKS = 20;
    /** The target in front is looked up again at most this often (and on neighbour changes). */
    public static final int TARGET_REFRESH = 20;

    public static final TagKey<Item> COKE_TAG = TagKey.create(Registries.ITEM, ResourceLocation.parse("c:coal_coke"));
    private static final ResourceLocation COKE_OVEN_GAS = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "coke_oven_gas");
    private static final ResourceLocation FUEL_GAS = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fuel_gas");

    // Set from addBehaviours, which runs inside the super constructor: no field initialiser.
    private SmartFluidTankBehaviour tank;

    private final ItemStackHandler inv = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isCoke(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide)
                sendData();
        }
    };
    private final IItemHandler insertOnly = new InsertOnly();

    // Air (server only): the sum of the Bellows strengths of the tick stamped airStamp, and of the tick before it.
    private long airStamp = Long.MIN_VALUE / 2;
    private float airAccum;
    private float airPrev;

    // Fuel burn state (saved).
    private int gasLeft;
    private int cokeLeft;
    /** Coke units from a Block of Coke that are still to burn. */
    private int reserve;
    private BlastGrade grade = BlastGrade.WARM;

    // Temperature (saved, synced).
    private int temperature = Temperature.AMBIENT;
    private boolean burning;
    /** The air strength (0 to 1) of the last update, for goggles. */
    private float airShown;
    private long lastBurn = Long.MIN_VALUE / 2;
    private int updateTimer;
    private long oxygenTick = Long.MIN_VALUE / 2;
    private int oxygenTempBoost;
    /** I8 Smokestacks: the column above (recounted every {@link #TARGET_REFRESH} ticks, synced for goggles). */
    private SmokestackDraft.Draft draft = SmokestackDraft.Draft.NONE;
    private long nextDraftCheck;

    // The cached block entity in front (server only).
    private @Nullable BlockEntity targetBE;
    private boolean targetDirty = true;
    private long nextTargetRefresh;

    public HotBlastStoveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        tank = SmartFluidTankBehaviour.single(this, TANK_CAPACITY).forbidExtraction();
        tank.getPrimaryHandler().setValidator(stack -> gradeOf(stack) != null);
        behaviours.add(tank);
    }

    // ---- Fuel ----------------------------------------------------------------------------------------------------

    public static boolean isCoke(ItemStack stack) {
        return stack.is(COKE_TAG) || stack.is(CokeOvens.COKE_BLOCK_ITEM.get());
    }

    /** The grade of blast a gas gives, or null for a fluid that is no fuel. */
    public static @Nullable BlastGrade gradeOf(FluidStack stack) {
        if (stack.isEmpty())
            return null;
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(stack.getFluid());
        if (id.equals(COKE_OVEN_GAS))
            return BlastGrade.WARM;
        if (id.equals(FUEL_GAS))
            return BlastGrade.HOT;
        return null;
    }

    public SmartFluidTank gas() {
        return tank.getPrimaryHandler();
    }

    public @Nullable IFluidHandler fluidHandler(@Nullable Direction side) {
        return side == facing() ? null : tank.getCapability();
    }

    public @Nullable IItemHandler itemHandler(@Nullable Direction side) {
        return side == facing() ? null : insertOnly;
    }

    /** Puts Coke into the slot; returns what did not fit. */
    public ItemStack insertCoke(ItemStack stack) {
        return inv.insertItem(0, stack, false);
    }

    /** Takes the unburnt Coke out of the slot. */
    public ItemStack takeCoke() {
        ItemStack stack = inv.getStackInSlot(0);
        if (stack.isEmpty())
            return ItemStack.EMPTY;
        inv.setStackInSlot(0, ItemStack.EMPTY);
        return stack;
    }

    /** Coke still to burn: the slot (a Block of Coke counts 9) plus what is left of a block already taken. */
    public int cokeCount() {
        ItemStack stack = inv.getStackInSlot(0);
        int perItem = stack.is(CokeOvens.COKE_BLOCK_ITEM.get()) ? COKE_BLOCK_UNITS : 1;
        return stack.getCount() * perItem + reserve;
    }

    public boolean hasFuel() {
        return gasLeft > 0 || cokeLeft > 0 || cokeCount() > 0
            || (gradeOf(gas().getFluid()) != null && gas().getFluidAmount() > 0);
    }

    /** Burns one tick of fuel, gas before Coke. Returns whether it burned. */
    private boolean burn() {
        if (gasLeft <= 0) {
            FluidStack fluid = gas().getFluid();
            BlastGrade gasGrade = gradeOf(fluid);
            if (gasGrade != null) {
                int drained = gas().drain(GAS_MB, IFluidHandler.FluidAction.EXECUTE).getAmount();
                if (drained > 0) {
                    // I8 Smokestacks: the draft cuts fuel use, so the same gas burns longer.
                    gasLeft = Math.max(1, Math.round((float) GAS_TICKS * drained / GAS_MB / draft.fuel()));
                    grade = gasGrade;
                }
            }
        }
        boolean step = MachineBuffs.burnStep(this); // Maintenance Fuel Economy
        if (gasLeft > 0) {
            if (step)
                gasLeft--;
            return true;
        }
        if (cokeLeft <= 0 && !startCoke())
            return false;
        if (step)
            cokeLeft--;
        grade = BlastGrade.WARM;
        return true;
    }

    private boolean startCoke() {
        if (reserve > 0) {
            reserve--;
            cokeLeft = Math.round(COKE_TICKS / draft.fuel()); // I8 Smokestacks
            setChanged();
            return true;
        }
        ItemStack stack = inv.getStackInSlot(0);
        if (stack.isEmpty())
            return false;
        boolean block = stack.is(CokeOvens.COKE_BLOCK_ITEM.get());
        inv.extractItem(0, 1, false);
        reserve = block ? COKE_BLOCK_UNITS - 1 : 0;
        cokeLeft = Math.round(COKE_TICKS / draft.fuel()); // I8 Smokestacks
        return true;
    }

    // ---- Bellows air ---------------------------------------------------------------------------------------------

    /** Called by every Bellows that blows into this block, once per tick. */
    @Override
    public void onBellows(float strength) {
        if (level == null)
            return;
        long now = level.getGameTime();
        if (now != airStamp) {
            airPrev = airAccum;
            airAccum = 0;
            airStamp = now;
        }
        airAccum += strength;
    }

    /** The summed Bellows strength of the latest tick it arrived, 0 once it is older than the timeout. */
    private float airStrength(long now) {
        if (now - airStamp > Temperature.AIR_TIMEOUT)
            return 0;
        // Bellows tick in any order: during the tick the air arrives in, the previous total may still be the larger.
        return airStamp == now ? Math.max(airAccum, airPrev) : airAccum;
    }

    public Direction facing() {
        return getBlockState().getValue(HotBlastStoveBlock.FACING);
    }

    public void onNeighbourChanged() {
        targetDirty = true;
    }

    private void refreshTarget(long now) {
        targetDirty = false;
        nextTargetRefresh = now + TARGET_REFRESH;
        BlockEntity be = level.getBlockEntity(worldPosition.relative(facing()));
        targetBE = be instanceof HotBlastTarget ? be : null;
    }

    // ---- Tick ----------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long now = level.getGameTime();
        if (targetDirty || now >= nextTargetRefresh || targetBE != null && targetBE.isRemoved())
            refreshTarget(now);
        HotBlastTarget target = targetBE instanceof HotBlastTarget t ? t : null;

        if (now >= nextDraftCheck)
            refreshDraft(now);
        float air = airStrength(now);
        boolean burned = false;
        if (air > 0 && (target != null || temperature < Temperature.HOT))
            burned = burn();
        if (burned)
            lastBurn = now;
        if (burned && target != null && temperature >= Temperature.HOT) {
            BlastGrade outGrade = now - oxygenTick <= Temperature.AIR_TIMEOUT ? BlastGrade.HOT : grade;
            target.onHotBlast(Math.min(air, 1f), outGrade);
        }

        if (--updateTimer <= 0) {
            updateTimer = Temperature.UPDATE_INTERVAL;
            update(now, air);
        }
    }

    /** I8 Smokestacks: counts the column straight above the stove. */
    private void refreshDraft(long now) {
        nextDraftCheck = now + TARGET_REFRESH;
        SmokestackDraft.Draft found = SmokestackDraft.of(level, worldPosition.above(), false);
        if (!found.equals(draft)) {
            draft = found;
            sendData();
        }
    }

    /** Every {@link Temperature#UPDATE_INTERVAL} ticks: moves the temperature and syncs what changed. */
    private void update(long now, float air) {
        boolean wasBurning = burning;
        burning = now - lastBurn < Temperature.UPDATE_INTERVAL;
        // I8 Smokestacks: the draft speeds up heating (not cooling).
        int newTemperature = SmokestackDraft.stepTemperature(temperature, targetTemperature(), draft.heat());
        float shown = Math.round(Math.min(air, 1f) * 100) / 100f;
        boolean changed = newTemperature != temperature || wasBurning != burning || shown != airShown;
        temperature = newTemperature;
        airShown = shown;
        BlockState state = getBlockState();
        if (state.getBlock() instanceof HotBlastStoveBlock && state.getValue(HotBlastStoveBlock.LIT) != burning)
            level.setBlock(worldPosition, state.setValue(HotBlastStoveBlock.LIT, burning), 3);
        if (changed)
            sendData();
        if (changed || burning)
            setChanged();
    }

    @Override
    public int temperature() {
        return temperature;
    }

    @Override
    public int targetTemperature() {
        if (!burning)
            return Temperature.AMBIENT;
        int ox = level != null && level.getGameTime() - oxygenTick <= Temperature.AIR_TIMEOUT ? oxygenTempBoost : 0;
        return Math.min(Temperature.MAX, BURN_TEMPERATURE + ox);
    }

    @Override
    public void onOxygenBoost(int tempBoost, float speedBonus) {
        if (level == null)
            return;
        long time = level.getGameTime();
        oxygenTempBoost = time == oxygenTick ? Math.max(oxygenTempBoost, tempBoost) : tempBoost;
        oxygenTick = time;
    }

    @Override
    public boolean needsOxygen() {
        return burning;
    }

    // ---- Saving --------------------------------------------------------------------------------------------------

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, inv);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Items", inv.serializeNBT(registries));
        compound.putInt("GasLeft", gasLeft);
        compound.putInt("CokeLeft", cokeLeft);
        compound.putInt("Reserve", reserve);
        compound.putInt("Grade", grade.ordinal());
        compound.putInt("Temperature", temperature);
        compound.putBoolean("Burning", burning);
        compound.putFloat("Air", airShown);
        compound.putInt("Draft", draft.pack());
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        inv.deserializeNBT(registries, compound.getCompound("Items"));
        gasLeft = compound.getInt("GasLeft");
        cokeLeft = compound.getInt("CokeLeft");
        reserve = compound.getInt("Reserve");
        grade = BlastGrade.values()[Math.min(compound.getInt("Grade"), BlastGrade.values().length - 1)];
        temperature = compound.contains("Temperature") ? compound.getInt("Temperature") : Temperature.AMBIENT;
        burning = compound.getBoolean("Burning");
        airShown = compound.getFloat("Air");
        draft = SmokestackDraft.Draft.unpack(compound.getInt("Draft"));
        targetDirty = true;
    }

    // ---- Goggles -------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.hot_blast_stove.";
        line(tooltip, getBlockState().getBlock().getName());
        line(tooltip, Component.translatable(key + "temperature", temperature, Component.translatable(band().langKey()))
            .withStyle(ChatFormatting.GOLD));
        line(tooltip, Component.translatable(key + "target_temperature", targetTemperature()).withStyle(ChatFormatting.GRAY));

        line(tooltip, Component.translatable(key + "coke", cokeCount()).withStyle(ChatFormatting.GRAY));
        FluidStack fluid = gas().getFluid();
        line(tooltip, fluid.isEmpty()
            ? Component.translatable(key + "gas_none").withStyle(ChatFormatting.GRAY)
            : Component.translatable(key + "gas", fluid.getAmount(), TANK_CAPACITY, fluid.getHoverName()).withStyle(ChatFormatting.GRAY));

        BlastGrade shownGrade = burning ? grade : nextGrade();
        line(tooltip, Component.translatable(key + "grade", Component.translatable(
            key + "grade." + (shownGrade == null ? "none" : shownGrade.name().toLowerCase(Locale.ROOT))))
            .withStyle(ChatFormatting.GRAY));
        line(tooltip, Component.translatable(key + "air", Math.round(airShown * 100)).withStyle(ChatFormatting.GRAY));

        BlockPos frontPos = worldPosition.relative(facing());
        boolean hasTarget = level != null && level.getBlockEntity(frontPos) instanceof HotBlastTarget;
        Component status;
        if (!hasFuel())
            status = Component.translatable(key + "no_fuel").withStyle(ChatFormatting.RED);
        else if (airShown <= 0)
            status = Component.translatable(key + "needs_air").withStyle(ChatFormatting.GOLD);
        else if (temperature < Temperature.HOT)
            status = Component.translatable(key + "heating").withStyle(ChatFormatting.YELLOW);
        else if (!hasTarget)
            status = Component.translatable(key + "nothing").withStyle(ChatFormatting.DARK_GRAY);
        else
            status = Component.translatable(key + "blowing_into", level.getBlockState(frontPos).getBlock().getName())
                .withStyle(ChatFormatting.GREEN);
        line(tooltip, status);
        draft.addGoggles(tooltip, true, true);
        return true;
    }

    /** The grade the stove would blow with its current fuel (gas first), or null with none. */
    private @Nullable BlastGrade nextGrade() {
        BlastGrade gasGrade = gradeOf(gas().getFluid());
        if (gasGrade != null && gas().getFluidAmount() > 0)
            return gasGrade;
        if (gasLeft > 0)
            return grade;
        return cokeLeft > 0 || cokeCount() > 0 ? BlastGrade.WARM : null;
    }

    private static void line(List<Component> tooltip, Component text) {
        tooltip.add(Component.literal("    ").append(text));
    }

    /** The Coke slot: hoppers, funnels and arms put Coke in, nothing takes it out. */
    private final class InsertOnly implements IItemHandler {
        @Override
        public int getSlots() {
            return inv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inv.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return inv.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return inv.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return inv.isItemValid(slot, stack);
        }
    }
}

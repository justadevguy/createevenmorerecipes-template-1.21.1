package com.more_recipes.even_more_recipes.industry.exchanger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.thermal.HeatDemand;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.more_recipes.even_more_recipes.tiered_fluids.TieredBoiler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Heat Exchanger's fuel tank and burn logic (see {@link HeatExchangerBlock}). What each fuel gives is in the
 * {@link HeatExchangerFuel} table: the block is KINDLED (Heated) or SEETHING (Superheated) by the fuel in the tank. Fuel
 * is only burnt while there is work: the Basin or machine above waits for the heat it gives ({@link HeatDemand},
 * {@link HeatDemander}) or more, or the tank above is a boiler running steam engines. Each fuel burns its own mB per 60
 * ticks of work and may leave a byproduct per so many mB (lava: 1 obsidian per 1000 mB; Molten Blaze: 1 Cinder Dust
 * per 1000 mB). The byproducts go into a 9-slot extract-only buffer; when it is full they are lost (the fuel still
 * burns).
 */
public class HeatExchangerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final int DRAIN_INTERVAL = 60;
    public static final int BUFFER_SLOTS = 9;
    /** How often the work is looked up (a basin probe is not free). */
    public static final int CHECK_INTERVAL = 20;

    /** What the exchanger is doing, for the goggle text. */
    public enum Work { IDLE, MACHINE, BOILER, BLOCKED }

    // Set from addBehaviours, which runs inside the super constructor: no field initialiser.
    private SmartFluidTankBehaviour tank;

    public final ItemStackHandler outputInv = new ItemStackHandler(BUFFER_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide)
                sendData();
        }
    };
    private final IItemHandler extractOnly = new ExtractOnly();

    private int workTicks;
    private int checkCooldown;
    /** mB burnt towards the next byproduct, per fuel id (see {@link HeatExchangerFuel#id()}). */
    private final Map<String, Integer> burned = new HashMap<>();
    private Work work = Work.IDLE;

    public HeatExchangerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        tank = SmartFluidTankBehaviour.single(this, capacity()).forbidExtraction();
        tank.getPrimaryHandler().setValidator(HeatExchangerBlockEntity::isFuel);
        behaviours.add(tank);
    }

    /** Tank size; called from the super constructor, so it must not read fields. A compressed exchanger overrides it. */
    protected int capacity() {
        return CAPACITY;
    }

    /** Fraction of the table's fuel a burn interval uses (a compressed exchanger burns less). */
    protected float fuelUse() {
        return 1f;
    }

    /** Only the fluids in the {@link HeatExchangerFuel} table are fuels. */
    public static boolean isFuel(FluidStack fluid) {
        return HeatExchangerFuel.isFuel(fluid);
    }

    public SmartFluidTank fuel() {
        return tank.getPrimaryHandler();
    }

    public IFluidHandler fluidHandler() {
        return tank.getCapability();
    }

    public IItemHandler itemHandler() {
        return extractOnly;
    }

    public Work work() {
        return work;
    }

    /** The heat the current fuel gives. */
    private HeatLevel heatFor(FluidStack fluid) {
        return HeatExchangerFuel.heatOf(fluid);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        FluidStack fluid = fuel().getFluid();
        setHeat(heatFor(fluid));
        HeatExchangerFuel fuel = HeatExchangerFuel.find(fluid);
        if (fuel == null) {
            workTicks = 0;
            checkCooldown = 0;
            setWork(Work.IDLE);
            return;
        }

        if (checkCooldown-- <= 0) {
            checkCooldown = CHECK_INTERVAL - 1;
            setWork(findWork(fuel));
        }
        if (work != Work.MACHINE && work != Work.BOILER) {
            workTicks = 0;
            return;
        }
        if (++workTicks >= DRAIN_INTERVAL) {
            workTicks = 0;
            burn(fuel);
        }
    }

    /** Burns one interval's worth of fuel and leaves the byproduct when a full {@code perByproduct} mB has been burnt. */
    private void burn(HeatExchangerFuel fuel) {
        FluidStack drained = fuel().drain(Math.max(1, Math.round(fuel.drain() * fuelUse())), IFluidHandler.FluidAction.EXECUTE);
        if (fuel.byproduct() != null) {
            int total = burned.merge(fuel.id(), drained.getAmount(), Integer::sum);
            while (total >= fuel.perByproduct()) {
                total -= fuel.perByproduct();
                leave(new ItemStack(fuel.byproduct().get()));
            }
            burned.put(fuel.id(), total);
        }
        setChanged();
    }

    /** Puts a byproduct into the buffer; if the buffer is full it is lost. */
    private void leave(ItemStack stack) {
        ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
    }

    private Work findWork(HeatExchangerFuel fuel) {
        // A boiler above with engines to run.
        if (level.getBlockEntity(worldPosition.above()) instanceof FluidTankBlockEntity tankAbove) {
            FluidTankBlockEntity controller = tankAbove.getControllerBE();
            if (controller != null && controller.boiler != null && controller.boiler.attachedEngines > 0) {
                // Boilers of the compressed and Blazesteel tiers ignore every heat but Ultra: don't burn fuel for them.
                FluidTier tier = ((TieredBoiler) controller.boiler).createevenmorerecipes$getTier();
                return tier != null && tier.needsUltraHeat() ? Work.BLOCKED : Work.BOILER;
            }
            return Work.IDLE;
        }
        HeatCondition demand;
        // Heat Pipes / Manifolds carry the heat on: the machine at the end of the chain is the one served.
        BlockPos end = worldPosition;
        for (int i = 0; i < com.more_recipes.even_more_recipes.industry2.heat.HeatPipeBlock.MAX_CHAIN; i++) {
            BlockPos next = com.more_recipes.even_more_recipes.industry2.heat.HeatPipeBlock.next(level, end);
            if (next == null)
                break;
            end = next;
        }
        BlockEntity above = level.getBlockEntity(end.above());
        if (above instanceof HeatDemander machine)
            demand = machine.heatDemand();
        else
            demand = HeatDemand.required(level, end);
        if (demand == HeatCondition.NONE)
            return Work.IDLE;
        // A Heated fuel serves Heated; a Superheated fuel serves Heated and Superheated; nothing serves Ultra.
        return fuel.serves(demand) ? Work.MACHINE : Work.BLOCKED;
    }

    private void setWork(Work newWork) {
        if (work == newWork)
            return;
        work = newWork;
        notifyUpdate();
    }

    private void setHeat(HeatLevel heat) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof HeatExchangerBlock) || HeatExchangerBlock.heatOf(state) == heat)
            return;
        level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat), 3);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("WorkTicks", workTicks);
        CompoundTag burnedTag = new CompoundTag();
        burned.forEach(burnedTag::putInt);
        compound.put("Burned", burnedTag);
        compound.put("Items", outputInv.serializeNBT(registries));
        if (clientPacket)
            compound.putInt("Work", work.ordinal());
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        workTicks = compound.getInt("WorkTicks");
        burned.clear();
        CompoundTag burnedTag = compound.getCompound("Burned");
        for (String key : burnedTag.getAllKeys())
            burned.put(key, burnedTag.getInt(key));
        // Worlds saved before the fuel table kept two counters.
        if (compound.contains("BurnedLava"))
            burned.put("lava", compound.getInt("BurnedLava"));
        if (compound.contains("BurnedBlaze"))
            burned.put("molten_blaze", compound.getInt("BurnedBlaze"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
        if (clientPacket)
            work = Work.values()[Math.min(compound.getInt("Work"), Work.values().length - 1)];
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.heat_exchanger")));
        FluidStack fluid = fuel().getFluid();
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.heat_exchanger.fuel").withStyle(ChatFormatting.GRAY))
            .space()
            .add(fluid.isEmpty() ? Component.translatable("createevenmorerecipes.heat_exchanger.none").withStyle(ChatFormatting.RED)
                : fluid.getHoverName().copy().withStyle(ChatFormatting.GOLD))
            .forGoggles(tooltip, 1);
        CreateLang.builder()
            .add(CreateLang.number(fluid.getAmount()).add(CreateLang.translate("generic.unit.millibuckets")).style(ChatFormatting.GOLD))
            .text(ChatFormatting.GRAY, " / ")
            .add(CreateLang.number(CAPACITY).add(CreateLang.translate("generic.unit.millibuckets")).style(ChatFormatting.DARK_GRAY))
            .forGoggles(tooltip, 1);

        HeatLevel heat = heatFor(fluid);
        String heatKey = heat == HeatLevel.SEETHING ? "superheated" : heat == HeatLevel.KINDLED ? "heated" : "none";
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.heat_exchanger.heat",
                Component.translatable("createevenmorerecipes.crucible.heat." + heatKey)).withStyle(ChatFormatting.GRAY))
            .forGoggles(tooltip, 1);

        String status;
        ChatFormatting color;
        if (fluid.isEmpty()) {
            status = "empty";
            color = ChatFormatting.RED;
        } else if (work == Work.MACHINE || work == Work.BOILER) {
            status = "burning";
            color = ChatFormatting.GOLD;
        } else {
            status = "ready";
            color = ChatFormatting.GREEN;
        }
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.heat_exchanger.status").withStyle(ChatFormatting.GRAY))
            .space()
            .add(Component.translatable("createevenmorerecipes.heat_exchanger.status." + status).withStyle(color))
            .forGoggles(tooltip, 1);
        if (!fluid.isEmpty() && work != Work.IDLE)
            tooltip.add(Component.literal("     ").append(
                Component.translatable("createevenmorerecipes.heat_exchanger.work." + work.name().toLowerCase())
                    .withStyle(work == Work.BLOCKED ? ChatFormatting.YELLOW : ChatFormatting.DARK_GRAY)));

        int stored = 0;
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            stored += outputInv.getStackInSlot(slot).getCount();
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.heat_exchanger.buffer", stored).withStyle(
                stored >= BUFFER_SLOTS * 64 ? ChatFormatting.RED : ChatFormatting.GRAY))
            .forGoggles(tooltip, 1);
        return true;
    }

    /** The byproduct buffer: take only. */
    private class ExtractOnly implements IItemHandler {
        @Override
        public int getSlots() {
            return outputInv.getSlots();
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

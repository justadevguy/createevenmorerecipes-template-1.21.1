package com.more_recipes.even_more_recipes.maintenance.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.lubrication.GreaseItem;
import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.LubricationFluids;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffGrade;
import com.more_recipes.even_more_recipes.maintenance.BuffGrades;
import com.more_recipes.even_more_recipes.maintenance.BuffReturns;
import com.more_recipes.even_more_recipes.maintenance.BuffItem;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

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
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Service Bay: three fluid tanks (lubricant, coolant, cutting fluid), a Spent Oil tank, a coolant return tank (B12) and
 * buff item slots on a shaft.
 * Every {@value #PASS_TICKS} ticks (staggered) while turning it walks its kinetic network and services up to
 * {@link #maxMachines()} machines within {@link #range()} blocks: each fluid channel by the attachments' top-up rule
 * ({@link Lubrications#topUpCost}, {@link MachineBuffs#topUpCost}: {@link MachineBuffs#GRANT_TICKS} more when under
 * {@link MachineBuffs#TOP_UP_BELOW}), each item channel with the best item it accepts once the channel is about to run
 * out ({@link MachineBuffs#wantsItem}). Oil and cutting fluid give half back as Spent Oil; a full Spent Oil tank stops
 * those two. Coolant gives back what {@link BuffReturns} says (Spent Coolant, Brine, Nitrogen) into the return tank,
 * which stops it the same way. The Compressed one has {@value #COMPRESSED_FACTOR}x tanks, 27 slots, twice the range and machines.
 * The Supercompressed one has 4x the Compressed tanks, 54 slots, twice the machines again and a pass every
 * {@value #SUPER_PASS_TICKS} ticks (1.5x as often); the range stays.
 * Tanks are saved under {@code Lube}, {@code Cool}, {@code Cut}, {@code Spent}, {@code SpentCarry}, {@code Return},
 * {@code ReturnCarry}, which the mounted
 * behaviour ({@link ServiceBayMovementBehaviour}) reads too.
 */
public class ServiceBayBlockEntity extends KineticBlockEntity {

    public static final int TANK_CAPACITY = 8_000;
    public static final int SPENT_CAPACITY = 16_000;
    public static final int COMPRESSED_FACTOR = 4;
    public static final int SLOTS = 9;
    public static final int COMPRESSED_SLOTS = 27;
    public static final int PASS_TICKS = 40;
    /** Ticks between passes of a Supercompressed bay ({@link #PASS_TICKS} / 1.5, rounded). */
    public static final int SUPER_PASS_TICKS = 27;
    public static final int RANGE = 16;
    public static final int MAX_MACHINES = 64;

    // Assigned after super(): Create's constructor runs before this class's fields exist.
    private final boolean compressed;
    private final CompressionTier tier;
    private final FluidTank lubeTank;
    private final FluidTank coolTank;
    private final FluidTank cutTank;
    private final FluidTank spentTank;
    /** B12: what coolant gives back (Spent Coolant, Brine, Nitrogen; one fluid at a time). */
    private final FluidTank returnTank;
    private final ItemStackHandler items;
    private final IFluidHandler fluidHandler;
    private float spentCarry;
    private float returnCarry;
    private int serviced;
    private boolean dirty;

    public ServiceBayBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        this.tier = WorkshopMachines.tierOf(compressed, state);
        int tank = tankCapacity(tier);
        lubeTank = tank(tank, Lubricant::isLubricant);
        coolTank = tank(tank, stack -> channelOf(stack) == BuffChannel.COOLING);
        cutTank = tank(tank, stack -> channelOf(stack) == BuffChannel.CUTTING);
        spentTank = tank(spentCapacity(tier), stack -> stack.getFluid() == LubricationFluids.SPENT_OIL.source().get());
        returnTank = tank(spentCapacity(tier), stack -> BuffReturns.isReturnFluid(stack.getFluid()));
        items = new ItemStackHandler(compressed ? tier.slots(COMPRESSED_SLOTS) : SLOTS) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return isServiceItem(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        fluidHandler = new Tanks();
    }

    public static int tankCapacity(CompressionTier tier) {
        return TANK_CAPACITY * (tier.isCompressed() ? tier.tanks(COMPRESSED_FACTOR) : 1);
    }

    public static int spentCapacity(CompressionTier tier) {
        return SPENT_CAPACITY * (tier.isCompressed() ? tier.tanks(COMPRESSED_FACTOR) : 1);
    }

    private FluidTank tank(int capacity, java.util.function.Predicate<FluidStack> valid) {
        return new FluidTank(capacity, valid) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
    }

    static BuffChannel channelOf(FluidStack stack) {
        BuffGrade grade = BuffGrades.forFluid(stack.getFluid());
        return grade == null ? null : grade.channel();
    }

    /** Buff items (not Overdrive Charges: those are for bursts on purpose) and greases. */
    public static boolean isServiceItem(ItemStack stack) {
        if (stack.getItem() instanceof GreaseItem)
            return true;
        return stack.getItem() instanceof BuffItem item && item.grade().channel() != BuffChannel.OVERDRIVE;
    }

    public boolean isCompressed() {
        return compressed;
    }

    public CompressionTier tier() {
        return tier;
    }

    public int range() {
        return compressed ? RANGE * 2 : RANGE;
    }

    public int maxMachines() {
        return compressed ? tier.batch(MAX_MACHINES * 2) : MAX_MACHINES;
    }

    public FluidTank lubeTank() {
        return lubeTank;
    }

    public FluidTank coolTank() {
        return coolTank;
    }

    public FluidTank cutTank() {
        return cutTank;
    }

    public FluidTank spentTank() {
        return spentTank;
    }

    public FluidTank returnTank() {
        return returnTank;
    }

    public ItemStackHandler items() {
        return items;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public int serviced() {
        return serviced;
    }

    // ---- Ticking ------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long now = level.getGameTime();
        if (Math.floorMod(now + worldPosition.hashCode(), tier == CompressionTier.SUPER ? SUPER_PASS_TICKS : PASS_TICKS) == 0)
            servicePass();
        if (dirty && now % 10 == 0) {
            dirty = false;
            sendData();
        }
    }

    /** One pass over the network: returns how many machines got something. */
    public int servicePass() {
        int count = walkNetwork(this, range(), maxMachines(), this::service);
        setServiced(count);
        return count;
    }

    /**
     * Walks {@code bay}'s kinetic network and calls {@code service} once per distinct machine (proxies resolved) within
     * {@code range} blocks, at most {@code maxMachines} of them; returns how many it reported as serviced. 0 when the bay
     * stands still, is overstressed or has no network. Shared with the Booster Bay.
     */
    public static int walkNetwork(KineticBlockEntity bay, int range, int maxMachines,
                                  java.util.function.Predicate<BlockEntity> service) {
        if (bay.getSpeed() == 0 || bay.isOverStressed() || !bay.hasNetwork())
            return 0;
        KineticNetwork network = bay.getOrCreateNetwork();
        Set<BlockEntity> seen = new HashSet<>();
        long limit = (long) range * range;
        int count = 0;
        for (KineticBlockEntity member : network.members.keySet()) {
            if (seen.size() >= maxMachines)
                break;
            if (member == null || member == bay || member.isRemoved() || member.getBlockPos().distSqr(bay.getBlockPos()) > limit)
                continue;
            BlockEntity machine = Lubrications.resolve(member);
            if (machine == null || !seen.add(machine))
                continue;
            if (service.test(machine))
                count++;
        }
        return count;
    }

    private boolean service(BlockEntity machine) {
        boolean any = false;
        Lubricant lubricant = Lubricant.forFluid(lubeTank.getFluid());
        if (lubricant != null && Lubrications.isMachine(machine)) {
            int cost = Lubrications.topUpCost(machine, lubricant);
            if (cost > 0 && lubeTank.getFluidAmount() >= cost && spentRoom(cost)
                && Lubrications.apply(machine, lubricant, Lubrications.GRANT_TICKS)) {
                lubeTank.drain(cost, IFluidHandler.FluidAction.EXECUTE);
                addSpent(cost);
                any = true;
            }
        }
        any |= fluidGrant(machine, coolTank, true);
        any |= fluidGrant(machine, cutTank, false);
        for (BuffChannel channel : BuffChannel.VALUES) {
            if (channel == BuffChannel.OVERDRIVE || channel == BuffChannel.COOLDOWN || channel == BuffChannel.GOVERNOR
                || !MachineBuffs.accepts(machine, channel))
                continue;
            any |= itemGrant(machine, channel);
        }
        if (Lubrications.isMachine(machine) && Lubrications.remainingTicks(machine) < Lubrications.TOP_UP_BELOW)
            any |= greaseGrant(machine);
        return any;
    }

    /** Coolant gives back into {@link #returnTank}, cutting fluid into the Spent Oil tank ({@link BuffReturns}). */
    private boolean fluidGrant(BlockEntity machine, FluidTank tank, boolean cooling) {
        if (tank.isEmpty())
            return false;
        BuffGrade grade = BuffGrades.forFluid(tank.getFluid().getFluid());
        if (grade == null)
            return false;
        int cost = MachineBuffs.topUpCost(machine, grade);
        FluidTank out = cooling ? returnTank : spentTank;
        float carry = cooling ? returnCarry : spentCarry;
        if (cost <= 0 || tank.getFluidAmount() < cost || !BuffReturns.room(out, carry, grade, cost))
            return false;
        if (!MachineBuffs.apply(machine, grade, MachineBuffs.GRANT_TICKS))
            return false;
        tank.drain(cost, IFluidHandler.FluidAction.EXECUTE);
        carry = BuffReturns.give(out, carry, grade, cost);
        if (cooling)
            returnCarry = carry;
        else
            spentCarry = carry;
        return true;
    }

    private boolean itemGrant(BlockEntity machine, BuffChannel channel) {
        int best = -1;
        BuffGrade bestGrade = null;
        for (int i = 0; i < items.getSlots(); i++) {
            if (!(items.getStackInSlot(i).getItem() instanceof BuffItem item) || item.grade().channel() != channel
                || !MachineBuffs.wantsItem(machine, item.grade()))
                continue;
            BuffGrade grade = item.grade();
            if (bestGrade == null || grade.rank() > bestGrade.rank() + 1e-4f
                || Math.abs(grade.rank() - bestGrade.rank()) <= 1e-4f && grade.ticks() > bestGrade.ticks()) {
                best = i;
                bestGrade = grade;
            }
        }
        if (best < 0 || !MachineBuffs.apply(machine, bestGrade, bestGrade.ticks()))
            return false;
        items.extractItem(best, 1, false);
        return true;
    }

    private boolean greaseGrant(BlockEntity machine) {
        for (int i = 0; i < items.getSlots(); i++) {
            if (items.getStackInSlot(i).getItem() instanceof GreaseItem grease
                && Lubrications.canApply(machine, grease.lubricant())
                && Lubrications.apply(machine, grease.lubricant(), grease.lubricant().greaseTicks())) {
                items.extractItem(i, 1, false);
                return true;
            }
        }
        return false;
    }

    private boolean spentRoom(int cost) {
        return spentTank.getSpace() >= Math.ceil(spentCarry + cost * Lubrications.SPENT_OIL_FRACTION);
    }

    private void addSpent(int cost) {
        spentCarry += cost * Lubrications.SPENT_OIL_FRACTION;
        int whole = (int) spentCarry;
        if (whole > 0) {
            spentCarry -= whole;
            spentTank.fill(new FluidStack(LubricationFluids.SPENT_OIL.source().get(), whole), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    private void setServiced(int count) {
        if (serviced == count)
            return;
        serviced = count;
        dirty = true;
        setChanged();
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    // ---- Saving ---------------------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Lube", lubeTank.writeToNBT(registries, new CompoundTag()));
        compound.put("Cool", coolTank.writeToNBT(registries, new CompoundTag()));
        compound.put("Cut", cutTank.writeToNBT(registries, new CompoundTag()));
        compound.put("Spent", spentTank.writeToNBT(registries, new CompoundTag()));
        compound.putFloat("SpentCarry", spentCarry);
        compound.put("Return", returnTank.writeToNBT(registries, new CompoundTag()));
        compound.putFloat("ReturnCarry", returnCarry);
        compound.put("Items", items.serializeNBT(registries));
        compound.putInt("Serviced", serviced);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        lubeTank.readFromNBT(registries, compound.getCompound("Lube"));
        coolTank.readFromNBT(registries, compound.getCompound("Cool"));
        cutTank.readFromNBT(registries, compound.getCompound("Cut"));
        spentTank.readFromNBT(registries, compound.getCompound("Spent"));
        spentCarry = compound.getFloat("SpentCarry");
        returnTank.readFromNBT(registries, compound.getCompound("Return"));
        returnCarry = compound.getFloat("ReturnCarry");
        if (compound.contains("Items")) {
            ItemStackHandler loaded = new ItemStackHandler();
            loaded.deserializeNBT(registries, compound.getCompound("Items"));
            for (int i = 0; i < items.getSlots(); i++)
                items.setStackInSlot(i, i < loaded.getSlots() ? loaded.getStackInSlot(i) : ItemStack.EMPTY);
        }
        serviced = compound.getInt("Serviced");
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles --------------------------------------------------------------------------------------------------

    private static final String KEY = "createevenmorerecipes.maintenance.service_bay.";

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tier.addGoggleLine(tooltip);
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "serviced", serviced, range()))
            .withStyle(serviced > 0 ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        int count = 0;
        for (int i = 0; i < items.getSlots(); i++)
            count += items.getStackInSlot(i).getCount();
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "items", count))
            .withStyle(ChatFormatting.GRAY));
        if (spentTank.getSpace() == 0)
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "spent_full"))
                .withStyle(ChatFormatting.RED));
        if (returnTank.getSpace() == 0)
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "return_full"))
                .withStyle(ChatFormatting.RED));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    /**
     * Tanks 0-2 take lubricant, coolant and cutting fluid (fill only, routed by fluid); tank 3 gives Spent Oil and tank
     * 4 what coolant gave back (drain only; an unspecified drain empties Spent Oil first).
     */
    private class Tanks implements IFluidHandler {
        private FluidTank tank(int t) {
            return switch (t) {
                case 0 -> lubeTank;
                case 1 -> coolTank;
                case 2 -> cutTank;
                case 3 -> spentTank;
                default -> returnTank;
            };
        }

        @Override
        public int getTanks() {
            return 5;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return tank(t).getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return tank(t).getCapacity();
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return t < 3 && tank(t).isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            for (int t = 0; t < 3; t++)
                if (tank(t).isFluidValid(resource))
                    return tank(t).fill(resource, action);
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            FluidStack drained = spentTank.drain(resource, action);
            return drained.isEmpty() ? returnTank.drain(resource, action) : drained;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return spentTank.isEmpty() ? returnTank.drain(maxDrain, action) : spentTank.drain(maxDrain, action);
        }
    }
}

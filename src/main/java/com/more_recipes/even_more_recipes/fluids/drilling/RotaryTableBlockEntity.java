package com.more_recipes.even_more_recipes.fluids.drilling;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.crude.MudPumpBlockEntity;
import com.more_recipes.even_more_recipes.fluids.crude.OilDeposit;
import com.more_recipes.even_more_recipes.fluids.crude.OilDeposits;
import com.more_recipes.even_more_recipes.fluids.crude.WellheadBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.more_recipes.even_more_recipes.util.InsertOnlyItemHandler;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Drills the Wellhead below: every {@value #INTERVAL} ticks it advances |RPM| / 64 metres per second (from
 * {@value #MIN_RPM} RPM). Each metre wears the bit by 1 and turns {@value #MUD_PER_METRE} mB of Drilling Mud into Spent
 * Mud; each Drill Pipe lasts {@value #METRES_PER_PIPE} m. It stops at the chunk's target depth (deep reservoir, else the
 * shallow deposit) or at the bit's reach. The depth is stored in the chunk ({@link DeepReservoirs}).
 * <p>
 * Chat 2: a finished hole is then cased and cemented, one Well Casing and {@value #CEMENT_PER_CASING} mB of Cement Slurry
 * per {@value #METRES_PER_CASING} m. Reaching a deep reservoir with no Blowout Preventer starts a {@link Gusher}.
 */
public class RotaryTableBlockEntity extends KineticBlockEntity {

    public static final String KEY = "createevenmorerecipes.fluids.rotary_table.";
    public static final int INTERVAL = 10;
    public static final float MIN_RPM = 32f;
    public static final double STRESS = 32;
    public static final int MUD_CAPACITY = 4000;
    public static final int MUD_PER_METRE = 25;
    public static final int METRES_PER_PIPE = 5;
    public static final int MAST_HEIGHT = 3;
    public static final int METRES_PER_CASING = 10;
    public static final int CEMENT_PER_CASING = 100;

    private static final int BIT = 0;
    private static final int PIPE = 1;
    private static final int CASING = 2;
    private static final int SLOTS = 3;

    public enum Status { IDLE, DRILLING, SLOW, NO_DERRICK, NO_OIL, DONE, NO_BIT, TOO_SHORT, NO_PIPE, NO_MUD, SPENT_FULL,
        GUSHING, CASING, NO_CASING, NO_CEMENT }

    private final ItemStackHandler items = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == BIT ? stack.getItem() instanceof DrillBitItem
                : stack.is(slot == PIPE ? DrillingWorks.DRILL_PIPE.get() : DrillingWorks.WELL_CASING.get());
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == BIT ? 1 : 64;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    /** Automation may only put items in. */
    private final IItemHandler insertOnly = new InsertOnlyItemHandler(items);
    private final FluidTank mud = new FluidTank(MUD_CAPACITY, stack -> stack.getFluid() == ExpansionFluids.DRILLING_MUD.source().get()) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final FluidTank spent = new FluidTank(MUD_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final FluidTank cement = new FluidTank(MUD_CAPACITY, stack -> stack.getFluid() == Fluids2.CEMENT_SLURRY.source().get()) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final IFluidHandler fluids = new Fluids();

    private double progress;
    /** Metres the pipe string can still go down before the next Drill Pipe. */
    private int pipeLeft;
    /** Metres the last Well Casing and its cement still cover. */
    private int casingLeft;
    private int repCased;
    private boolean repNoPreventer;
    private Status status = Status.IDLE;
    private int repDrilled;
    private int repTarget;

    public RotaryTableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IFluidHandler fluidHandler() {
        return fluids;
    }

    public IItemHandler itemHandler() {
        return insertOnly;
    }

    public FluidTank mudTank() {
        return mud;
    }

    public FluidTank spentTank() {
        return spent;
    }

    public Status status() {
        return status;
    }

    public void insert(ItemStack held) {
        int slot = held.getItem() instanceof DrillBitItem ? BIT : held.is(DrillingWorks.WELL_CASING.get()) ? CASING : PIPE;
        ItemStack rest = items.insertItem(slot, held.copy(), false);
        held.setCount(rest.getCount());
        sendData();
    }

    public void takeOut(Player player) {
        for (int slot = 0; slot < items.getSlots(); slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            items.setStackInSlot(slot, ItemStack.EMPTY);
            player.getInventory().placeItemBackInInventory(stack);
        }
        sendData();
    }

    private boolean hasDerrick() {
        for (int up = 1; up <= MAST_HEIGHT; up++) {
            if (!level.getBlockState(worldPosition.above(up)).is(DrillingWorks.DERRICK_MAST.get()))
                return false;
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || (server.getGameTime() + worldPosition.asLong()) % INTERVAL != 0)
            return;
        Status before = status;
        int drilledBefore = repDrilled;
        int casedBefore = repCased;
        boolean warned = repNoPreventer;
        status = drill(server);
        if (status != before || drilledBefore != repDrilled || casedBefore != repCased || warned != repNoPreventer) {
            setChanged();
            sendData();
        }
    }

    private Status drill(ServerLevel server) {
        if (!(server.getBlockEntity(worldPosition.below()) instanceof WellheadBlockEntity well) || !well.canPump())
            return Status.IDLE;
        ChunkPos pos = well.depositChunk();
        LevelChunk chunk = server.getChunk(pos.x, pos.z);
        DeepReservoir deep = DeepReservoirs.get(server, chunk);
        OilDeposit shallow = OilDeposits.get(server, chunk);
        repDrilled = deep.drilled();
        repCased = deep.cased();
        repTarget = deep.exists() ? deep.depth() : shallow.exists() ? DeepReservoirs.shallowDepth(server.getSeed(), pos) : 0;
        repNoPreventer = deep.exists() && deep.drilled() < deep.depth() && !BlowoutPreventerBlock.beside(server, well.getBlockPos());
        if (deep.gushing())
            return Status.GUSHING;
        if (repTarget == 0)
            return Status.NO_OIL;
        boolean drilling = deep.drilled() < repTarget;
        if (!drilling && !wantsCasing(deep))
            return Status.DONE;
        float rpm = Math.abs(getSpeed());
        if (rpm < MIN_RPM)
            return rpm == 0 ? Status.IDLE : Status.SLOW;
        if (!hasDerrick())
            return Status.NO_DERRICK;
        if (!drilling)
            return casing(chunk, deep, rpm);

        progress += rpm / 64.0 * INTERVAL / 20.0;
        int drilled = deep.drilled();
        Status result = Status.DRILLING;
        while (progress >= 1 && drilled < repTarget) {
            result = metre(well, drilled);
            if (result != Status.DRILLING) {
                progress = 0;
                break;
            }
            progress -= 1;
            drilled++;
        }
        if (drilled != deep.drilled()) {
            DeepReservoirs.set(chunk, deep.withDrilled(drilled));
            repDrilled = drilled;
            // The bit breaks into the reservoir: without a Blowout Preventer the well gets away.
            if (deep.exists() && drilled >= deep.depth() && !BlowoutPreventerBlock.beside(server, well.getBlockPos())) {
                Gusher.start(server, chunk, well);
                return Status.GUSHING;
            }
        }
        if (result == Status.DRILLING) {
            // Report a missing bit, pipe or mud straight away, not only once a whole metre is due.
            return drilled >= repTarget ? Status.DONE : ready(well, drilled);
        }
        return result;
    }

    /** True while there is an uncased stretch of hole and something to case it with. */
    private boolean wantsCasing(DeepReservoir deep) {
        return deep.cased() < deep.drilled()
            && (casingLeft > 0 || !items.getStackInSlot(CASING).isEmpty() || !cement.isEmpty());
    }

    /** Runs casing down the finished hole and cements it, at the drilling speed. */
    private Status casing(LevelChunk chunk, DeepReservoir deep, float rpm) {
        progress += rpm / 64.0 * INTERVAL / 20.0;
        int cased = deep.cased();
        Status result = Status.CASING;
        while (progress >= 1 && cased < deep.drilled()) {
            if (casingLeft <= 0) {
                if (items.getStackInSlot(CASING).isEmpty())
                    result = Status.NO_CASING;
                else if (cement.getFluidAmount() < CEMENT_PER_CASING)
                    result = Status.NO_CEMENT;
                if (result != Status.CASING) {
                    progress = 0;
                    break;
                }
                items.extractItem(CASING, 1, false);
                cement.drain(CEMENT_PER_CASING, IFluidHandler.FluidAction.EXECUTE);
                casingLeft = METRES_PER_CASING;
            }
            casingLeft--;
            progress -= 1;
            cased++;
        }
        if (cased != deep.cased()) {
            // The shoe: metres left over from the last casing are wasted when the bottom is reached.
            if (cased >= deep.drilled())
                casingLeft = 0;
            DeepReservoirs.set(chunk, deep.withCased(cased));
            repCased = cased;
        }
        return cased >= deep.drilled() ? Status.DONE : result;
    }

    /** DRILLING if the next metre below {@code drilled} has its bit, pipe, mud and room. */
    private Status ready(WellheadBlockEntity well, int drilled) {
        ItemStack bit = items.getStackInSlot(BIT);
        if (!(bit.getItem() instanceof DrillBitItem item))
            return Status.NO_BIT;
        if (drilled >= item.reach())
            return Status.TOO_SHORT;
        if (pipeLeft <= 0 && items.getStackInSlot(PIPE).isEmpty())
            return Status.NO_PIPE;
        MudPumpBlockEntity pump = well.runningMudPump();
        if (pump == null && mud.getFluidAmount() < MUD_PER_METRE)
            return Status.NO_MUD;
        if (spent.getSpace() < MUD_PER_METRE)
            return Status.SPENT_FULL;
        return Status.DRILLING;
    }

    private Status metre(WellheadBlockEntity well, int drilled) {
        Status check = ready(well, drilled);
        if (check != Status.DRILLING)
            return check;
        // Mud: a running Mud Pump beside the Wellhead first, then our own tank.
        MudPumpBlockEntity pump = well.runningMudPump();
        int got = pump != null ? pump.takeMud(MUD_PER_METRE) : 0;
        if (got < MUD_PER_METRE)
            got += mud.drain(MUD_PER_METRE - got, IFluidHandler.FluidAction.EXECUTE).getAmount();
        if (got < MUD_PER_METRE)
            return Status.NO_MUD;
        spent.fill(new FluidStack(DrillingWorks.SPENT_MUD.source().get(), MUD_PER_METRE), IFluidHandler.FluidAction.EXECUTE);
        if (pipeLeft <= 0) {
            items.extractItem(PIPE, 1, false);
            pipeLeft = METRES_PER_PIPE;
        }
        pipeLeft--;
        ItemStack bit = items.getStackInSlot(BIT).copy();
        bit.setDamageValue(bit.getDamageValue() + 1);
        items.setStackInSlot(BIT, bit.getDamageValue() >= bit.getMaxDamage() ? ItemStack.EMPTY : bit);
        return Status.DRILLING;
    }

    @Override
    public void destroy() {
        super.destroy();
        for (int slot = 0; slot < items.getSlots(); slot++)
            Block.popResource(level, worldPosition, items.getStackInSlot(slot));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        boolean good = status == Status.DRILLING || status == Status.DONE || status == Status.CASING;
        line(tooltip, Component.translatable(KEY + "status." + status.name().toLowerCase(java.util.Locale.ROOT)),
            good ? ChatFormatting.GREEN : ChatFormatting.RED);
        if (repTarget > 0)
            line(tooltip, Component.translatable(KEY + "depth", repDrilled, repTarget), ChatFormatting.AQUA);
        ItemStack bit = items.getStackInSlot(BIT);
        if (!bit.isEmpty())
            line(tooltip, Component.translatable(KEY + "bit", bit.getHoverName(), bit.getMaxDamage() - bit.getDamageValue()),
                ChatFormatting.GRAY);
        line(tooltip, Component.translatable(KEY + "pipes", items.getStackInSlot(PIPE).getCount()), ChatFormatting.GRAY);
        line(tooltip, Component.translatable(KEY + "mud", mud.getFluidAmount(), spent.getFluidAmount(), MUD_CAPACITY),
            ChatFormatting.GOLD);
        if (repDrilled > 0)
            line(tooltip, Component.translatable(KEY + "cased", repCased, repDrilled, items.getStackInSlot(CASING).getCount(),
                cement.getFluidAmount()), ChatFormatting.GRAY);
        if (repNoPreventer)
            line(tooltip, Component.translatable(KEY + "no_preventer"), ChatFormatting.RED);
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static void line(List<Component> tooltip, net.minecraft.network.chat.MutableComponent text, ChatFormatting colour) {
        tooltip.add(Component.literal("    ").append(text.withStyle(colour)));
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Items", items.serializeNBT(registries));
        compound.put("Mud", mud.writeToNBT(registries, new CompoundTag()));
        compound.put("Spent", spent.writeToNBT(registries, new CompoundTag()));
        compound.putDouble("Progress", progress);
        compound.putInt("PipeLeft", pipeLeft);
        compound.putInt("Status", status.ordinal());
        compound.putInt("Drilled", repDrilled);
        compound.putInt("Target", repTarget);
        compound.put("Cement", cement.writeToNBT(registries, new CompoundTag()));
        compound.putInt("CasingLeft", casingLeft);
        compound.putInt("Cased", repCased);
        compound.putBoolean("NoPreventer", repNoPreventer);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        items.deserializeNBT(registries, compound.getCompound("Items"));
        if (items.getSlots() < SLOTS) {
            // Saved before the casing slot existed: keep the bit and pipe.
            ItemStack bit = items.getStackInSlot(BIT);
            ItemStack pipe = items.getStackInSlot(PIPE);
            items.setSize(SLOTS);
            items.setStackInSlot(BIT, bit);
            items.setStackInSlot(PIPE, pipe);
        }
        cement.readFromNBT(registries, compound.getCompound("Cement"));
        casingLeft = compound.getInt("CasingLeft");
        repCased = compound.getInt("Cased");
        repNoPreventer = compound.getBoolean("NoPreventer");
        mud.readFromNBT(registries, compound.getCompound("Mud"));
        spent.readFromNBT(registries, compound.getCompound("Spent"));
        progress = compound.getDouble("Progress");
        pipeLeft = compound.getInt("PipeLeft");
        status = Status.values()[Math.min(compound.getInt("Status"), Status.values().length - 1)];
        repDrilled = compound.getInt("Drilled");
        repTarget = compound.getInt("Target");
        super.read(compound, registries, clientPacket);
    }

    /** Tank 0: Spent Mud, drain only. Tank 1: Drilling Mud, tank 2: Cement Slurry, both fill only. */
    private final class Fluids implements IFluidHandler {
        @Override
        public int getTanks() {
            return 3;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? spent.getFluid() : tank == 1 ? mud.getFluid() : cement.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return MUD_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 1 ? mud.isFluidValid(stack) : tank == 2 && cement.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return cement.isFluidValid(resource) ? cement.fill(resource, action) : mud.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return spent.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return spent.drain(maxDrain, action);
        }
    }
}

package com.more_recipes.even_more_recipes.quartz.verdant;

import java.util.List;

import com.more_recipes.even_more_recipes.frontier.sprinkler.IrrigationSprinklerBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.item.ItemHelper;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Greenhouse Controller (Quartz Q10, end). Turned from behind (16 SU per RPM, needs {@value #MIN_RPM} RPM), it
 * looks at the room in front of it ({@link GreenhouseRoom}: at most 9 x 9 x 6, walled, glass roof), re-checked every
 * {@value #VALIDATE_INTERVAL} ticks with the result and the list of plant positions cached. Every
 * {@value #PASS_INTERVAL} ticks, with a valid room, enough speed and {@value #WATER_COST} mB of water, it gives
 * {@value #RANDOM_TICKS} random ticks to random cached plants and harvests up to {@value #HARVEST_LIMIT} crops at
 * maximum age: their loot ({@link Block#getDrops}) goes into the 27-slot output inventory and the crop goes back to
 * age 0 (no seed is spent). Harvesting stops while the drops do not fit. Trees only grow faster.
 * The inventory is extract-only from every side; the 1000 mB tank takes water from every side but the shaft.
 */
public class GreenhouseControllerBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 16;
    public static final float MIN_RPM = 64;
    public static final int CAPACITY = 1000;
    public static final int SLOTS = 27;
    public static final int VALIDATE_INTERVAL = 100;
    public static final int PASS_INTERVAL = 20;
    public static final int RANDOM_TICKS = 16;
    public static final int WATER_COST = 10;
    public static final int HARVEST_LIMIT = 32;

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.getFluid().isSame(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            syncPending = true;
        }
    };
    private final ItemStackHandler inventory = new ItemStackHandler(SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            syncPending = true;
        }
    };
    private final IItemHandler outputOnly = new OutputOnly();
    private final IFluidHandler fillOnly = new FillOnly();

    private int validateCooldown;
    private int passCooldown;
    private boolean syncPending;
    /** Server cache of the last scan; the client only gets the status, plant count and fill level. */
    private GreenhouseRoom.Status status = GreenhouseRoom.Status.OPEN;
    private LongArrayList plants = new LongArrayList();
    private int plantCount;
    private int cells;
    private boolean outputFull;
    private int usedSlots;

    public GreenhouseControllerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        validateCooldown = 1 + Math.floorMod(pos.hashCode(), 20);
        passCooldown = 1 + Math.floorMod(pos.hashCode() * 31, PASS_INTERVAL);
    }

    public IItemHandler outputHandler() {
        return outputOnly;
    }

    public IFluidHandler fillHandler() {
        return fillOnly;
    }

    public GreenhouseRoom.Status status() {
        return status;
    }

    public int plantCount() {
        return plantCount;
    }

    public boolean isPowered() {
        return Math.abs(getSpeed()) >= MIN_RPM;
    }

    // ---- Ticking ------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || !(level instanceof ServerLevel server))
            return;
        if (syncPending && level.getGameTime() % 10 == 0) {
            syncPending = false;
            sendData();
        }
        if (--validateCooldown <= 0) {
            validateCooldown = VALIDATE_INTERVAL;
            validate();
        }
        if (--passCooldown > 0)
            return;
        passCooldown = PASS_INTERVAL;
        if (status == GreenhouseRoom.Status.VALID && isPowered() && !plants.isEmpty())
            pass(server);
    }

    /** Re-runs the room scan and caches the result. */
    public void validate() {
        if (level == null)
            return;
        GreenhouseRoom.Result result = GreenhouseRoom.scan(level, worldPosition,
            getBlockState().getValue(GreenhouseControllerBlock.FACING));
        boolean changed = result.status() != status || result.plants().size() != plantCount;
        status = result.status();
        plants = result.plants();
        plantCount = plants.size();
        cells = result.cells();
        if (changed)
            syncPending = true;
    }

    private void pass(ServerLevel server) {
        if (tank.getFluidAmount() < WATER_COST)
            return;
        RandomSource random = server.random;
        boolean ticked = false;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < RANDOM_TICKS; i++) {
            pos.set(plants.getLong(random.nextInt(plants.size())));
            if (!server.isLoaded(pos))
                continue;
            BlockState state = server.getBlockState(pos);
            if (!IrrigationSprinklerBlockEntity.isGrowable(state))
                continue;
            state.randomTick(server, pos, random);
            ticked = true;
        }
        if (ticked)
            tank.drain(WATER_COST, IFluidHandler.FluidAction.EXECUTE);
        harvest(server, pos);
    }

    /** Harvests up to {@value #HARVEST_LIMIT} mature crops of the cached list into the inventory. */
    private void harvest(ServerLevel server, BlockPos.MutableBlockPos pos) {
        int harvested = 0;
        boolean full = false;
        for (int i = 0; i < plants.size() && harvested < HARVEST_LIMIT; i++) {
            pos.set(plants.getLong(i));
            if (!server.isLoaded(pos))
                continue;
            BlockState state = server.getBlockState(pos);
            if (!(state.getBlock() instanceof CropBlock crop) || !crop.isMaxAge(state))
                continue;
            List<ItemStack> drops = Block.getDrops(state, server, pos, null);
            if (!fits(drops)) {
                full = true;
                break;
            }
            for (ItemStack drop : drops)
                ItemHandlerHelper.insertItem(inventory, drop, false);
            server.setBlock(pos, crop.getStateForAge(0), 2);
            harvested++;
        }
        if (full != outputFull) {
            outputFull = full;
            syncPending = true;
        }
    }

    /** Whether all drops fit together (tried on a copy, so competing stacks are counted right). */
    private boolean fits(List<ItemStack> drops) {
        ItemStackHandler copy = new ItemStackHandler(SLOTS);
        for (int i = 0; i < SLOTS; i++)
            copy.setStackInSlot(i, inventory.getStackInSlot(i).copy());
        for (ItemStack drop : drops)
            if (!ItemHandlerHelper.insertItem(copy, drop.copy(), false).isEmpty())
                return false;
        return true;
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, inventory);
    }

    // ---- Saving -------------------------------------------------------------------------------------------------

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.putInt("Status", status.ordinal());
        compound.putInt("Plants", plantCount);
        compound.putInt("Cells", cells);
        compound.putBoolean("Full", outputFull);
        if (clientPacket) {
            int used = 0;
            for (int i = 0; i < SLOTS; i++)
                if (!inventory.getStackInSlot(i).isEmpty())
                    used++;
            compound.putInt("Used", used);
        } else {
            compound.put("Inventory", inventory.serializeNBT(registries));
        }
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        GreenhouseRoom.Status[] all = GreenhouseRoom.Status.values();
        status = all[Math.min(compound.getInt("Status"), all.length - 1)];
        plantCount = compound.getInt("Plants");
        cells = compound.getInt("Cells");
        outputFull = compound.getBoolean("Full");
        if (clientPacket)
            usedSlots = compound.getInt("Used");
        else if (compound.contains("Inventory"))
            inventory.deserializeNBT(registries, compound.getCompound("Inventory"));
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        String base = "createevenmorerecipes.quartz.verdant.greenhouse.";
        if (!isPowered())
            tooltip.add(line(Component.translatable(base + "too_slow", (int) MIN_RPM), ChatFormatting.GOLD));
        if (status == GreenhouseRoom.Status.VALID) {
            tooltip.add(line(Component.translatable(base + "status.valid", cells), ChatFormatting.GREEN));
            tooltip.add(line(Component.translatable(base + "plants", plantCount), ChatFormatting.GRAY));
        } else {
            tooltip.add(line(Component.translatable(base + "status." + status.key), ChatFormatting.RED));
        }
        if (tank.getFluidAmount() < WATER_COST)
            tooltip.add(line(Component.translatable(base + "no_water"), ChatFormatting.RED));
        tooltip.add(line(Component.translatable(base + "tank", tank.getFluidAmount(), CAPACITY), ChatFormatting.AQUA));
        int used = level != null && level.isClientSide ? usedSlots : countUsed();
        tooltip.add(line(Component.translatable(base + (outputFull ? "output_full" : "output"), used, SLOTS),
            outputFull ? ChatFormatting.RED : ChatFormatting.GRAY));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private int countUsed() {
        int used = 0;
        for (int i = 0; i < SLOTS; i++)
            if (!inventory.getStackInSlot(i).isEmpty())
                used++;
        return used;
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    /** The inventory as seen from outside: take only. */
    private class OutputOnly implements IItemHandler {
        @Override
        public int getSlots() {
            return SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return inventory.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return inventory.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }

    /** The tank as seen from outside: water in, nothing out. */
    private class FillOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return stack.getFluid().isSame(Fluids.WATER);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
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

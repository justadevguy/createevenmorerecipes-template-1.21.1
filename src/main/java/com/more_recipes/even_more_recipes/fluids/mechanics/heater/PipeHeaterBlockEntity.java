package com.more_recipes.even_more_recipes.fluids.mechanics.heater;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.mechanics.HeatedPipe;
import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.pipes.StraightPipeBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Pipe Heater's fuel and fire. It is a straight pipe block entity (Create's {@link StraightPipeBlockEntity}: the
 * pipe's fluid transport comes from there) that is {@link HeatedPipe}: while lit, the viscosity hook counts it for
 * {@value HeatedPipe#HEATED_LENGTH} blocks of pipe path.
 * <p>
 * <b>Fuel.</b> One item slot takes any item with a furnace burn time, one unit lasting burn time / 4 ticks (a Coal
 * lasts 400 ticks); a {@value #CAPACITY} mB tank takes any {@link BurnerFluidFuel}, {@code amount} mB lasting
 * {@code burnTicks / 4} ticks. The item is used first. It burns whether or not heavy fluid is flowing, and goes out
 * when both run dry (the unit being burnt always finishes). A container fills the tank by a click, and a pipe or hose
 * on a side off the pipe axis fills it through the fluid capability (the axis sides carry the network's own fluid).
 * Hoppers and funnels fill the slot through the item capability.
 */
public class PipeHeaterBlockEntity extends StraightPipeBlockEntity implements HeatedPipe, IHaveGoggleInformation {

    public static final int CAPACITY = 1000;
    /** A fuel unit lasts its normal burn time divided by this. */
    public static final int BURN_DIVISOR = 4;

    private final ItemStackHandler fuelSlot = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return burnTimeOf(stack) > 0;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final FluidTank tank = new FluidTank(CAPACITY, stack -> BurnerFluidFuel.fuelFor(stack) != null) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final IFluidHandler fillOnly = new FillOnly();
    private final IItemHandler insertOnly = new InsertOnly();
    /** Ticks the burning unit still lasts. */
    private int burnLeft;

    public PipeHeaterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The furnace burn time of an item, in ticks (0 if it is no fuel). */
    public static int burnTimeOf(ItemStack stack) {
        return stack.isEmpty() ? 0 : Math.max(0, stack.getBurnTime(RecipeType.SMELTING));
    }

    /** The fuel slot: insert only, so a hopper below never empties it. */
    public IItemHandler itemHandler() {
        return insertOnly;
    }

    public IFluidHandler fluidHandler() {
        return fillOnly;
    }

    @Override
    public boolean isHeatingPipes() {
        if (level != null && level.isClientSide)
            return getBlockState().getValue(PipeHeaterBlock.LIT);
        return burnLeft > 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (burnLeft > 0)
            burnLeft--;
        if (burnLeft <= 0)
            ignite();
        setLit(burnLeft > 0);
    }

    /** Takes the next fuel unit: the slot first, then the tank. */
    private void ignite() {
        ItemStack stack = fuelSlot.getStackInSlot(0);
        int burn = burnTimeOf(stack);
        if (burn > 0) {
            ItemStack remainder = stack.getCraftingRemainingItem();
            stack.shrink(1);
            if (stack.isEmpty())
                fuelSlot.setStackInSlot(0, ItemStack.EMPTY);
            if (!remainder.isEmpty())
                Block.popResource(level, worldPosition, remainder);
            burnLeft = Math.max(1, burn / BURN_DIVISOR);
            setChanged();
            return;
        }
        BurnerFluidFuel.Fuel fuel = BurnerFluidFuel.fuelFor(tank.getFluid());
        if (fuel != null && tank.getFluidAmount() >= fuel.amount()) {
            tank.drain(fuel.amount(), IFluidHandler.FluidAction.EXECUTE);
            burnLeft = Math.max(1, fuel.burnTicks() / BURN_DIVISOR);
            setChanged();
        }
    }

    private void setLit(boolean lit) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof PipeHeaterBlock) || state.getValue(PipeHeaterBlock.LIT) == lit)
            return;
        level.setBlock(worldPosition, state.setValue(PipeHeaterBlock.LIT, lit), Block.UPDATE_ALL);
    }

    /** Drops the fuel item (the block was broken). */
    void dropContents() {
        Level world = level;
        if (world == null)
            return;
        ItemStack stack = fuelSlot.getStackInSlot(0);
        if (!stack.isEmpty())
            Block.popResource(world, worldPosition, stack.copy());
        fuelSlot.setStackInSlot(0, ItemStack.EMPTY);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Fuel", fuelSlot.serializeNBT(registries));
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.putInt("BurnLeft", burnLeft);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        fuelSlot.deserializeNBT(registries, compound.getCompound("Fuel"));
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        burnLeft = compound.getInt("BurnLeft");
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.pipe_heater")));
        boolean lit = isHeatingPipes();
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.pipe_heater." + (lit ? "lit" : "unlit"))
                .withStyle(lit ? ChatFormatting.GOLD : ChatFormatting.GRAY))
            .forGoggles(tooltip, 1);
        ItemStack stack = fuelSlot.getStackInSlot(0);
        Component item = stack.isEmpty()
            ? Component.translatable("createevenmorerecipes.pipe_heater.empty").withStyle(ChatFormatting.DARK_GRAY)
            : Component.literal(stack.getCount() + "x ").append(stack.getHoverName()).withStyle(ChatFormatting.GOLD);
        CreateLang.builder().add(Component.translatable("createevenmorerecipes.pipe_heater.item", item)
            .withStyle(ChatFormatting.GRAY)).forGoggles(tooltip, 1);
        FluidStack fluid = tank.getFluid();
        Component liquid = fluid.isEmpty()
            ? Component.translatable("createevenmorerecipes.pipe_heater.empty").withStyle(ChatFormatting.DARK_GRAY)
            : Component.empty().append(fluid.getHoverName()).append(" " + fluid.getAmount() + " / " + CAPACITY + " mB")
                .withStyle(ChatFormatting.GOLD);
        CreateLang.builder().add(Component.translatable("createevenmorerecipes.pipe_heater.fluid", liquid)
            .withStyle(ChatFormatting.GRAY)).forGoggles(tooltip, 1);
        CreateLang.builder().add(Component.translatable("createevenmorerecipes.pipe_heater.heats", HEATED_LENGTH)
            .withStyle(ChatFormatting.AQUA)).forGoggles(tooltip, 1);
        return true;
    }

    /** The fuel tank takes fuel fluids and gives nothing back. */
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
            return BurnerFluidFuel.fuelFor(stack) != null;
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

    private class InsertOnly implements IItemHandler {

        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return fuelSlot.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return fuelSlot.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return fuelSlot.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return fuelSlot.isItemValid(slot, stack);
        }
    }
}

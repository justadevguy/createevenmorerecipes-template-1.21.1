package com.more_recipes.even_more_recipes.revolution.cast_iron;

import java.util.List;

import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.revolution.RevolutionFluids;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

import com.more_recipes.even_more_recipes.revolution.ManualMachine;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Producer Gasifier BE: converts 1 Coal/Charcoal + 100 mB Water into 250 mB Producer Gas when Heated below.
 */
public class ProducerGasifierBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, ManualMachine {

    public static final int TANK_CAPACITY = 4000;

    private final ItemStackHandler fuelInput = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(Items.COAL) || stack.is(Items.CHARCOAL);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };
    private final SmartFluidTank waterTank = new SmartFluidTank(TANK_CAPACITY, f -> {
        setChanged();
        sendData();
    }) {
        @Override
        public boolean isFluidValid(FluidStack stack) {
            return stack.getFluid().isSame(Fluids.WATER);
        }
    };
    private final SmartFluidTank gasTank = new SmartFluidTank(TANK_CAPACITY, f -> {
        setChanged();
        sendData();
    });
    private final IFluidHandler fluidHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? waterTank.getFluid() : gasTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return TANK_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && waterTank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return waterTank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return gasTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return gasTank.drain(maxDrain, action);
        }
    };

    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean scanRequested = true;
    private int scanTimer;
    private int progress;

    public ProducerGasifierBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public void requestScan() {
        scanRequested = true;
    }

    public IItemHandler getItemHandler(Direction side) {
        return fuelInput;
    }

    public IFluidHandler getFluidHandler(Direction side) {
        return fluidHandler;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        if (scanRequested || ++scanTimer >= 20) {
            scanTimer = 0;
            scanRequested = false;
            heat = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
        }
        if (!heat.satisfies(HeatCondition.HEATED) || fuelInput.getStackInSlot(0).isEmpty()
            || waterTank.getFluidAmount() < 100 || gasTank.getSpace() < 250) {
            progress = 0;
            return;
        }
        progress++;
        if (progress >= 60) {
            progress = 0;
            fuelInput.extractItem(0, 1, false);
            waterTank.drain(100, IFluidHandler.FluidAction.EXECUTE);
            gasTank.fill(new FluidStack(RevolutionFluids.PRODUCER_GAS.source().get(), 250),
                IFluidHandler.FluidAction.EXECUTE);
        }
    }

    public void insertFromPlayer(Player player, InteractionHand hand, ItemStack stack) {
        ItemStack rem = fuelInput.insertItem(0, stack.copy(), false);
        if (!player.isCreative()) {
            player.setItemInHand(hand, rem);
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Fuel", fuelInput.serializeNBT(registries));
        tag.put("Water", waterTank.writeToNBT(registries, new CompoundTag()));
        tag.put("Gas", gasTank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Progress", progress);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Fuel")) {
            fuelInput.deserializeNBT(registries, tag.getCompound("Fuel"));
        }
        if (tag.contains("Water")) {
            waterTank.readFromNBT(registries, tag.getCompound("Water"));
        }
        if (tag.contains("Gas")) {
            gasTank.readFromNBT(registries, tag.getCompound("Gas"));
        }
        progress = tag.getInt("Progress");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("  Producer Gas: " + gasTank.getFluidAmount() + " / " + TANK_CAPACITY + " mB")
            .withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("  Water: " + waterTank.getFluidAmount() + " mB")
            .withStyle(ChatFormatting.AQUA));
        return true;
    }
}

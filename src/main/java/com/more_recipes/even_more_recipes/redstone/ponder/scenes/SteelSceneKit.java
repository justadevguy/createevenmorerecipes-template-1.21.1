package com.more_recipes.even_more_recipes.redstone.ponder.scenes;

import com.more_recipes.even_more_recipes.redstone.bath.StabilizingBathBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Helpers shared by the Steel group of Redstone scenes. Keep scene text out of here: {@code tools/gen_ponder_lang.py}
 * numbers each scene's {@code .text(...)} calls in source order, so every text call has to sit in the scene method.
 * Ponder runs no server logic, so contents and states are set by hand (client data goes through the sync packet).
 */
final class SteelSceneKit {

    /** The Stabilizing Bath's {@code State} ordinals (IDLE, STABILIZING, STALLED, MISSING_FLUID). */
    static final int BATH_IDLE = 0, BATH_STABILIZING = 1, BATH_MISSING = 3;

    @SuppressWarnings("unchecked")
    private static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    private SteelSceneKit() {}

    static void machineState(CreateSceneBuilder scene, BlockPos pos, State state) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            tag.putInt("State", state.ordinal());
            be.readClient(tag, registries);
        });
    }

    static void input(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.inputInv.setStackInSlot(slot, stack.copy()));
    }

    static void output(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.outputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Sets a Workshop machine's input tank (the Amalgamator's). */
    static void machineTank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.inputTank.setFluid(fluid.copy()));
    }

    /** Sets a Create Fluid Tank to exactly this fluid. */
    static void setTank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class, be -> {
            be.getTankInventory().setFluid(FluidStack.EMPTY);
            if (!fluid.isEmpty())
                be.getTankInventory().fill(fluid.copy(), FluidAction.EXECUTE);
        });
    }

    /**
     * What the Stabilizing Bath holds and shows: state ordinal, dipping progress / cycle length in ticks, the name of
     * the missing fluid, its three tanks (two inputs, the output), the part in the input slot, the one dipping and the
     * output slot.
     */
    static void bath(CreateSceneBuilder scene, BlockPos pos, int state, float progress, int time, String missing,
                     FluidStack tank0, FluidStack tank1, FluidStack spent, ItemStack input, ItemStack dipping,
                     ItemStack output) {
        scene.world().modifyBlockEntity(pos, StabilizingBathBlockEntity.class, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            tag.putInt("State", state);
            tag.putFloat("Progress", progress);
            tag.putInt("Time", time);
            tag.putString("Missing", missing);
            FluidStack[] fluids = {tank0, tank1, spent};
            for (int i = 0; i < fluids.length; i++) {
                FluidTank holder = new FluidTank(2000);
                holder.setFluid(fluids[i].copy());
                tag.put("Tank" + i, holder.writeToNBT(registries, new CompoundTag()));
            }
            tag.put("Input", single(registries, input));
            tag.put("Output", single(registries, output));
            tag.put("Dipping", dipping.saveOptional(registries));
            be.readClient(tag, registries);
        });
    }

    private static CompoundTag single(net.minecraft.core.HolderLookup.Provider registries, ItemStack stack) {
        ItemStackHandler handler = new ItemStackHandler(1);
        handler.setStackInSlot(0, stack.copy());
        return handler.serializeNBT(registries);
    }
}

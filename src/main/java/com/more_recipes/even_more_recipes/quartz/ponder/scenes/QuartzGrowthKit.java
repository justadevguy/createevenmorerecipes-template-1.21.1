package com.more_recipes.even_more_recipes.quartz.ponder.scenes;

import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Helpers shared by the Quartz growth scenes. Keep scene text out of here: {@code tools/gen_ponder_lang.py} numbers
 * each scene's {@code .text(...)} calls in source order, so every text call has to sit in the scene method itself.
 * <p>
 * Ponder runs no server logic (the scene world is client-side), so a scene sets what a machine would hold and show by
 * hand: contents through {@code modifyBlockEntity}, client-only keys through {@link #clientData} (the block entity's
 * own sync packet, edited and read back), looks through blockstates.
 */
final class QuartzGrowthKit {

    @SuppressWarnings("unchecked")
    static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    private QuartzGrowthKit() {}

    /** Edits a block entity's sync packet and reads it back as the client would. */
    static <T extends SyncedBlockEntity> void clientData(CreateSceneBuilder scene, BlockPos pos, Class<T> type,
                                                         Consumer<CompoundTag> edit) {
        scene.world().modifyBlockEntity(pos, type, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            edit.accept(tag);
            be.readClient(tag, registries);
        });
    }

    /** What the machine shows in goggles and drives its particles from. */
    static void machineState(CreateSceneBuilder scene, BlockPos pos, State state) {
        clientData(scene, pos, MACHINE, tag -> tag.putInt("State", state.ordinal()));
    }

    /** A Growth Chamber waiting for heat; {@code ultra} picks the "Needs Ultra heat" line. */
    static void needsHeat(CreateSceneBuilder scene, BlockPos pos, boolean ultra) {
        clientData(scene, pos, MACHINE, tag -> {
            tag.putInt("State", State.NEEDS_HEAT.ordinal());
            tag.putBoolean("NeedsUltra", ultra);
        });
    }

    /** Puts a stack in an input slot (replacing what was there). */
    static void input(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.inputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Puts a stack in an output slot (replacing what was there). */
    static void output(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.outputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Sets the machine's input tank to exactly this fluid (EMPTY empties it). */
    static void setInputFluid(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> {
            if (be.inputTank != null)
                be.inputTank.setFluid(fluid.copy());
        });
    }

    /** Sets a Create Fluid Tank to exactly this fluid. */
    static void setTank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class, be -> {
            be.getTankInventory().setFluid(FluidStack.EMPTY);
            if (!fluid.isEmpty())
                be.getTankInventory().fill(fluid.copy(), FluidAction.EXECUTE);
        });
    }

    /** Puts an item on a depot as if it had been carried there (the way Create's own fan scene swaps its item). */
    static void depotItem(CreateSceneBuilder scene, Selection depot, ItemStack stack) {
        scene.world().modifyBlockEntityNBT(depot, DepotBlockEntity.class,
            nbt -> nbt.put("HeldItem", new TransportedItemStack(stack).serializeNBT(scene.world().getHolderLookupProvider())));
    }
}

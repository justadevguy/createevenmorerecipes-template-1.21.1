package com.more_recipes.even_more_recipes.fabrication.ponder.scenes;

import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPressBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Helpers shared by the Stamping Press and Extruder scenes. Keep scene text out of here: {@code tools/gen_ponder_lang.py}
 * numbers each scene's {@code .text(...)} calls in source order, so every text call has to sit in the scene method.
 * <p>
 * The Ponder world is client-side and runs no server logic, so nothing here ever processes by itself: a scene starts the
 * press's stroke by hand and swaps the item on the belt or Depot for the result (see {@code guide/systems/workshop.md},
 * "Ponder runs no server logic"). This is a copy of the few {@code WorkshopSceneKit} helpers the scenes need, because that
 * class is package-private to the Workshop.
 */
final class PressSceneKit {

    @SuppressWarnings("unchecked")
    static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    private PressSceneKit() {}

    /** Edits a block entity's sync packet and reads it back as the client would: the way to set client-only keys. */
    static <T extends SyncedBlockEntity> void clientData(CreateSceneBuilder scene, BlockPos pos, Class<T> type,
                                                         Consumer<CompoundTag> edit) {
        scene.world().modifyBlockEntity(pos, type, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            edit.accept(tag);
            be.readClient(tag, registries);
        });
    }

    /** What a Workshop-base machine shows (the Extruder's ram only moves while RUNNING). */
    static void machineState(CreateSceneBuilder scene, BlockPos pos, State state) {
        clientData(scene, pos, MACHINE, tag -> tag.putInt("State", state.ordinal()));
    }

    static void input(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.inputInv.setStackInSlot(slot, stack.copy()));
    }

    static void output(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.outputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Fills a Create Fluid Tank (the fluid shows in the window) with exactly this fluid. */
    static void tank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class, be -> {
            be.getTankInventory().setFluid(FluidStack.EMPTY);
            be.getTankInventory().fill(fluid.copy(), FluidAction.EXECUTE);
        });
    }

    // ---- Stamping Press --------------------------------------------------------------------------------------------

    /** Starts one stroke: the head drops, lands after 15 ticks at 64 RPM and is back up after 30. */
    static void stroke(CreateSceneBuilder scene, BlockPos press) {
        scene.world().modifyBlockEntity(press, StampingPressBlockEntity.class, be -> {
            be.running = true;
            be.runningTicks = 0;
            be.prevRunningTicks = 0;
        });
    }

    /** Fits a die (an empty stack takes it out). */
    static void die(CreateSceneBuilder scene, BlockPos press, ItemStack die) {
        scene.world().modifyBlockEntity(press, StampingPressBlockEntity.class, be -> be.setDie(die.copy()));
    }

    /** Sets the press's supply slot. */
    static void supply(CreateSceneBuilder scene, BlockPos press, ItemStack stack) {
        scene.world().modifyBlockEntity(press, StampingPressBlockEntity.class,
            be -> be.supplyInventory().setStackInSlot(0, stack.copy()));
    }

    /** Replaces what lies on a Depot; an empty stack just clears it. */
    static void put(CreateSceneBuilder scene, BlockPos depot, ItemStack stack) {
        scene.world().removeItemsFromBelt(depot);
        if (!stack.isEmpty())
            scene.world().createItemOnBeltLike(depot, Direction.UP, stack);
    }

    /** A damaged copy of a die. */
    static ItemStack worn(Item die, int damage) {
        ItemStack stack = new ItemStack(die);
        stack.setDamageValue(damage);
        return stack;
    }
}

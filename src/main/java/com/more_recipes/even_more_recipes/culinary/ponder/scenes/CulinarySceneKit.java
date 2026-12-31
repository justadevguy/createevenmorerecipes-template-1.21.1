package com.more_recipes.even_more_recipes.culinary.ponder.scenes;

import com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Helpers of the Culinary scenes ({@link CulinaryScenes}, {@link CulinaryBarScenes}) on top of {@link Fluids3SceneKit}. Keep
 * scene text out of here: {@code tools/gen_ponder_lang.py} numbers each scene's {@code .text(...)} calls in source order, so
 * every text call has to sit in the scene method itself. Ponder runs no server logic, so a scene sets what a kitchen machine
 * would hold and show by hand (inventories and tanks through {@code modifyBlockEntity}, its status through the sync packet).
 */
final class CulinarySceneKit {

    /** {@code WorkshopMachineBlockEntity.class} with its type argument, for {@code modifyBlockEntity} (every kitchen machine). */
    @SuppressWarnings("unchecked")
    static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    private CulinarySceneKit() {}

    /** Sets the heat of a Create Blaze Burner. */
    static void burnerHeat(CreateSceneBuilder scene, BlockPos pos, HeatLevel heat) {
        scene.world().modifyBlock(pos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat), false);
    }

    /** What a machine shows and drives its particles from (the sync packet's state; Ponder never computes it). */
    static void machineState(CreateSceneBuilder scene, BlockPos pos, State state) {
        Fluids3SceneKit.clientData(scene, pos, MACHINE, (tag, registries) -> tag.putInt("State", state.ordinal()));
    }

    /** A running machine: the state plus the recipe time and how far along it is, as the goggles read them. */
    static void running(CreateSceneBuilder scene, BlockPos pos, int time, float progress) {
        Fluids3SceneKit.clientData(scene, pos, MACHINE, (tag, registries) -> {
            tag.putInt("State", State.RUNNING.ordinal());
            tag.putInt("Time", time);
            tag.putFloat("Progress", progress);
        });
    }

    /** Shows a machine's motor and shaft and spins them at 16 RPM, with the speed indicator on the machine. */
    static void spin(CreateSceneBuilder scene, Selection kinetics, BlockPos machine) {
        scene.world().showSection(kinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.effects().rotationSpeedIndicator(machine);
    }

    /** Puts a stack in an input slot of a machine. */
    static void input(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.inputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Puts a stack in an output slot of a machine. */
    static void output(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.outputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Empties every input and output slot of a machine. */
    static void clearItems(CreateSceneBuilder scene, BlockPos pos) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> {
            for (int i = 0; i < be.inputInv.getSlots(); i++)
                be.inputInv.setStackInSlot(i, ItemStack.EMPTY);
            for (int i = 0; i < be.outputInv.getSlots(); i++)
                be.outputInv.setStackInSlot(i, ItemStack.EMPTY);
        });
    }

    /** Sets the fluid of a machine's input tank (a machine without one is left alone). */
    static void inputFluid(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> {
            if (be.inputTank != null)
                be.inputTank.setFluid(fluid.copy());
        });
    }

    /** Sets the fluid of a machine's first output tank. */
    static void outputFluid(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> {
            if (!be.outputTanks.isEmpty())
                be.outputTanks.get(0).setFluid(fluid.copy());
        });
    }
}

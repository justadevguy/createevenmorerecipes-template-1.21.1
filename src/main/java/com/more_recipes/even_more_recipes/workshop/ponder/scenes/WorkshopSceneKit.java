package com.more_recipes.even_more_recipes.workshop.ponder.scenes;

import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

/**
 * Helpers shared by the Workshop scenes. Keep scene text out of here: {@code tools/gen_ponder_lang.py} numbers each
 * scene's {@code .text(...)} calls in source order, so every text call has to sit in the scene method itself.
 * <p>
 * How Ponder runs our block entities: the scene world is client-side ({@code level.isClientSide} is true), so block
 * entity tickers run their CLIENT branch (particles, animations) and no server logic ever runs. Machines therefore
 * never process anything by themselves: a scene puts items, fluids and states in by hand.
 * <ul>
 * <li>{@code scene.world().modifyBlockEntityNBT(...)} loads the tag as a SAVE ({@code clientPacket = false}), so it
 * cannot set keys that are only read from a sync packet, such as a Workshop machine's {@code State}. Use
 * {@link #clientData} for those: it round-trips the block entity's own sync packet.</li>
 * <li>{@code scene.world().modifyBlockEntity(pos, Type.class, be -> ...)} calls code directly (fill a tank, set a
 * slot): the simplest way to change contents.</li>
 * <li>Blockstate-driven looks (a Coke Oven's {@code formed}/{@code lit}, a hive's {@code honey_level}) are set with
 * {@code scene.world().modifyBlock(pos, state -> ..., false)}.</li>
 * </ul>
 */
final class WorkshopSceneKit {

    /** {@code WorkshopMachineBlockEntity.class} with its type argument, for {@code modifyBlockEntity}. */
    @SuppressWarnings("unchecked")
    static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    private WorkshopSceneKit() {}

    /**
     * Edits a block entity's sync packet and reads it back as the client would ({@code write(tag, true)} then
     * {@code read(tag, true)}): the way to set client-only keys.
     */
    static <T extends SyncedBlockEntity> void clientData(CreateSceneBuilder scene, BlockPos pos, Class<T> type,
                                                         Consumer<CompoundTag> edit) {
        scene.world().modifyBlockEntity(pos, type, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            edit.accept(tag);
            be.readClient(tag, registries);
        });
    }

    /** What a Workshop machine-base block entity shows in goggles and drives its particles from. */
    static void machineState(CreateSceneBuilder scene, BlockPos pos, State state) {
        clientData(scene, pos, MACHINE, tag -> tag.putInt("State", state.ordinal()));
    }

    /** Puts a stack in a Workshop machine's input slot (replacing what was there). */
    static void input(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE,
            be -> be.inputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Puts a stack in a Workshop machine's output buffer (replacing what was there). */
    static void output(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE,
            be -> be.outputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Fills a Workshop machine's output tank {@code index}. */
    static void outputFluid(CreateSceneBuilder scene, BlockPos pos, int index, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, MACHINE,
            be -> be.outputTanks.get(index).fill(fluid.copy(), FluidAction.EXECUTE));
    }

    /** Fills a Workshop machine's input tank (machines without one ignore it). */
    static void inputFluid(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> {
            var tank = be.inputTank;
            if (tank != null)
                tank.fill(fluid.copy(), FluidAction.EXECUTE);
        });
    }

    /** Sets a Workshop machine's input tank to exactly this fluid (machines without one ignore it). */
    static void setInputFluid(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> {
            if (be.inputTank != null)
                be.inputTank.setFluid(fluid.copy());
        });
    }

    /** Fills a Create Fluid Tank (the fluid shows in the window). */
    static void tank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().fill(fluid.copy(), FluidAction.EXECUTE));
    }

    /** Empties a Create Fluid Tank. */
    static void drainTank(CreateSceneBuilder scene, BlockPos pos) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().setFluid(FluidStack.EMPTY));
    }

    /** Sets one property of a block by its name, as in a blockstate file. */
    static void set(CreateSceneBuilder scene, BlockPos pos, String property, String value) {
        scene.world().modifyBlock(pos, state -> with(state, state.getBlock().getStateDefinition().getProperty(property), value), false);
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, @Nullable Property<T> property, String value) {
        return property == null ? state : property.getValue(value).map(v -> state.setValue(property, v)).orElse(state);
    }
}

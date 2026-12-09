package com.more_recipes.even_more_recipes.fluids.ponder.scenes;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Helpers shared by the Fluid Expansion chemistry scenes ({@code ChemScenes}, {@code ChemGasScenes}). Keep scene text
 * out of here: {@code tools/gen_ponder_lang.py} numbers each scene's {@code .text(...)} calls in source order, so every
 * text call has to sit in the scene method itself.
 * <p>
 * Ponder runs no server logic (the scene world is client-side), so a scene sets what a machine would hold and show by
 * hand: contents through {@code modifyBlockEntity}, client-only keys through {@link #clientData} (the block entity's own
 * sync packet, edited and read back), looks that come from the blockstate through {@code modifyBlock}.
 */
final class ChemSceneKit {

    /** {@code WorkshopMachineBlockEntity.class} with its type argument, for {@code modifyBlockEntity}. */
    @SuppressWarnings("unchecked")
    static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    private ChemSceneKit() {}

    // ---- Registry lookups (so a typo fails the scene loudly instead of showing an empty stack) -------------------------

    private static ResourceLocation rl(String id) {
        return id.contains(":") ? ResourceLocation.parse(id) : KineticPonder.id(id);
    }

    /** A fluid by id: {@code "ethylene"} is this mod's, {@code "minecraft:water"} keeps its namespace. */
    static FluidStack fluid(String id, int amount) {
        if (amount <= 0)
            return FluidStack.EMPTY;
        Fluid fluid = BuiltInRegistries.FLUID.getOptional(rl(id)).orElseThrow(() -> new IllegalStateException("no fluid " + id));
        return new FluidStack(fluid, amount);
    }

    static ItemStack item(String id, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.getOptional(rl(id)).orElseThrow(() -> new IllegalStateException("no item " + id)), count);
    }

    static Block block(String id) {
        return BuiltInRegistries.BLOCK.getOptional(rl(id)).orElseThrow(() -> new IllegalStateException("no block " + id));
    }

    // ---- Block entity data -------------------------------------------------------------------------------------------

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

    /** Like {@link #clientData(CreateSceneBuilder, BlockPos, Class, Consumer)} but the edit also gets the registries. */
    static <T extends SyncedBlockEntity> void clientData(CreateSceneBuilder scene, BlockPos pos, Class<T> type,
                                                         BiConsumer<CompoundTag, HolderLookup.Provider> edit) {
        scene.world().modifyBlockEntity(pos, type, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            edit.accept(tag, registries);
            be.readClient(tag, registries);
        });
    }

    /** Writes a tank's content under {@code key} in a sync tag. */
    static void putTank(CompoundTag tag, HolderLookup.Provider registries, String key, int capacity, FluidStack fluid) {
        FluidTank holder = new FluidTank(capacity);
        holder.setFluid(fluid.copy());
        tag.put(key, holder.writeToNBT(registries, new CompoundTag()));
    }

    /** Writes an item handler of {@code slots} slots under {@code key} in a sync tag. */
    static void putItems(CompoundTag tag, HolderLookup.Provider registries, String key, int slots, ItemStack... stacks) {
        ItemStackHandler holder = new ItemStackHandler(slots);
        for (int i = 0; i < stacks.length; i++)
            holder.setStackInSlot(i, stacks[i].copy());
        tag.put(key, holder.serializeNBT(registries));
    }

    /** Fills a Create Fluid Tank (the fluid shows in the window). */
    static void tank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().setFluid(fluid.copy()));
    }

    /** Sets the heat of a Create Blaze Burner. */
    static void burnerHeat(CreateSceneBuilder scene, BlockPos pos, HeatLevel heat) {
        scene.world().modifyBlock(pos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat), false);
    }

    // ---- Workshop machine base (Concrete Mixer, Electrolyzer, Gas Compressor) ----------------------------------------

    /** What a Workshop machine-base block entity shows in goggles and drives its particles from. */
    static void machineState(CreateSceneBuilder scene, BlockPos pos, State state) {
        clientData(scene, pos, MACHINE, tag -> tag.putInt("State", state.ordinal()));
    }

    static void input(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.inputInv.setStackInSlot(slot, stack.copy()));
    }

    static void output(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.outputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Sets a Workshop machine's input tank to exactly this fluid. */
    static void inputFluid(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> {
            if (be.inputTank != null)
                be.inputTank.setFluid(fluid.copy());
        });
    }

    /** Sets a Workshop machine's output tank {@code index} to exactly this fluid. */
    static void outputFluid(CreateSceneBuilder scene, BlockPos pos, int index, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.outputTanks.get(index).setFluid(fluid.copy()));
    }

    /** Adds to a tank the way a pipe would (EXECUTE fill). */
    static void fillTank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().fill(fluid.copy(), FluidAction.EXECUTE));
    }
}

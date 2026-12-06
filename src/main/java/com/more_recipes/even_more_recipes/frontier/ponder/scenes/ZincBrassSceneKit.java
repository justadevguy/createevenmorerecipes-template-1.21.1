package com.more_recipes.even_more_recipes.frontier.ponder.scenes;

import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.frontier.galvanizing.GalvanizingVatBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.more_recipes.even_more_recipes.ore_processing.OreMetal;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Helpers shared by the Zinc and Brass Frontier scenes. Keep scene text out of here: {@code tools/gen_ponder_lang.py}
 * numbers each scene's {@code .text(...)} calls in source order, so every text call has to sit in the scene method.
 * <p>
 * Ponder runs no server logic (the scene world is client-side), so a scene sets what a machine would hold and show by
 * hand: contents through {@code modifyBlockEntity}, client-only keys (state, progress, heat) by editing the block
 * entity's own sync packet and reading it back ({@link #clientData}).
 */
final class ZincBrassSceneKit {

    /** The Galvanizing Vat's {@code State} ordinals (IDLE, DIPPING, STALLED, NEEDS_HEAT, NEEDS_ZINC). */
    static final int VAT_IDLE = 0, VAT_DIPPING = 1, VAT_NEEDS_HEAT = 3, VAT_NEEDS_ZINC = 4;

    @SuppressWarnings("unchecked")
    private static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    private ZincBrassSceneKit() {}

    /** An item by registry id, looked up when the scene runs (never in a static initialiser). */
    static ItemStack stack(String id, int count) {
        ResourceLocation key = id.contains(":") ? ResourceLocation.parse(id) : KineticPonder.id(id);
        return new ItemStack(BuiltInRegistries.ITEM.get(key), count);
    }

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

    // ---- Workshop machine base (Glassworks, Brass Lathe) ----------------------------------------------------------

    static void machineState(CreateSceneBuilder scene, BlockPos pos, State state) {
        clientData(scene, pos, MACHINE, tag -> tag.putInt("State", state.ordinal()));
    }

    static void input(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.inputInv.setStackInSlot(slot, stack.copy()));
    }

    static void output(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.outputInv.setStackInSlot(slot, stack.copy()));
    }

    // ---- Fluid tanks ------------------------------------------------------------------------------------------------

    /** Fills a Create Fluid Tank (also a tiered one: the fluid shows in the window). */
    static void tank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().fill(fluid.copy(), FluidAction.EXECUTE));
    }

    /** Sets a Create Fluid Tank to exactly this fluid. */
    static void setTank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().setFluid(fluid.copy()));
    }

    // ---- Galvanizing Vat --------------------------------------------------------------------------------------------

    static FluidStack zinc(int amount) {
        return amount <= 0 ? FluidStack.EMPTY : new FluidStack(OreProcessing.molten(OreMetal.ZINC).source().get(), amount);
    }

    /**
     * Sets what the vat holds (through {@code contents}: the bath, the melt, work and output slots) and what it shows:
     * state ordinal, dipping progress and cycle length in ticks, whether it is melting, the heater's level and the parts
     * in the bath. The vat's own client tick moves {@code progress} on while the state is DIPPING.
     */
    static void vat(CreateSceneBuilder scene, BlockPos pos, Consumer<GalvanizingVatBlockEntity> contents, int state,
                    float progress, int time, boolean melting, HeatLevel heat, ItemStack dipping) {
        scene.world().modifyBlockEntity(pos, GalvanizingVatBlockEntity.class, be -> {
            contents.accept(be);
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            tag.putInt("State", state);
            tag.putFloat("Progress", progress);
            tag.putInt("Time", time);
            tag.putBoolean("Melting", melting);
            tag.putInt("HeatLevel", heat.ordinal());
            tag.put("Dipping", dipping.saveOptional(registries));
            be.readClient(tag, registries);
        });
    }
}

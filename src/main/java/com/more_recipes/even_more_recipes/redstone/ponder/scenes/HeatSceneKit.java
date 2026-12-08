package com.more_recipes.even_more_recipes.redstone.ponder.scenes;

import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.foundry.stove.HotBlastStoveBlock;
import com.more_recipes.even_more_recipes.foundry.stove.HotBlastStoveBlockEntity;
import com.more_recipes.even_more_recipes.redstone.retort.CinnabarRetortBlockEntity;
import com.more_recipes.even_more_recipes.redstone.still.MercuryStillBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Helpers shared by the Redstone Synthesis heat scenes. Keep scene text out of here: {@code tools/gen_ponder_lang.py}
 * numbers each scene's {@code .text(...)} calls in source order, so every text call has to sit in the scene method.
 * <p>
 * Ponder runs no server logic, so a scene scripts what a machine would hold and show: contents through
 * {@code modifyBlockEntity}, client-only keys through {@link #clientData} (the block entity's own sync packet, edited
 * and read back).
 */
final class HeatSceneKit {

    private HeatSceneKit() {}

    static <T extends SyncedBlockEntity> void clientData(CreateSceneBuilder scene, BlockPos pos, Class<T> type,
                                                         Consumer<CompoundTag> edit) {
        scene.world().modifyBlockEntity(pos, type, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            edit.accept(tag);
            be.readClient(tag, registries);
        });
    }

    // ---- Cinnabar Retort ----------------------------------------------------------------------------------------

    /** The six input slots hold this (slot 0), the fuel slot this, the two output slots these. */
    static void retortSlots(CreateSceneBuilder scene, BlockPos pos, ItemStack input, ItemStack fuel, ItemStack out0,
                            ItemStack out1) {
        scene.world().modifyBlockEntity(pos, CinnabarRetortBlockEntity.class, be -> {
            be.inputInv.setStackInSlot(0, input.copy());
            be.fuelInv.setStackInSlot(0, fuel.copy());
            be.outputInv.setStackInSlot(0, out0.copy());
            be.outputInv.setStackInSlot(1, out1.copy());
        });
    }

    static void retortTank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, CinnabarRetortBlockEntity.class, be -> be.tank.setFluid(fluid.copy()));
    }

    /** What the Retort shows: temperature and target, burn time left, recipe progress / time in ticks, needed degrees, air and blast. */
    static void retortData(CreateSceneBuilder scene, BlockPos pos, int temperature, int target, int burnLeft,
                           float progress, int time, int needs, boolean air, boolean blast) {
        clientData(scene, pos, CinnabarRetortBlockEntity.class, tag -> {
            tag.putInt("Temperature", temperature);
            tag.putInt("Target", target);
            tag.putInt("BurnLeft", burnLeft);
            tag.putFloat("Progress", progress);
            tag.putInt("RecipeTime", time);
            tag.putInt("Needs", needs);
            tag.putBoolean("Stalled", false);
            tag.putBoolean("Air", air);
            tag.putBoolean("Blast", blast);
        });
    }

    /** A Hot Blast Stove burning Coke with a Bellows behind it (warm blast, grade 0). */
    static void stove(CreateSceneBuilder scene, BlockPos pos, boolean burning) {
        scene.world().modifyBlock(pos, state -> state.setValue(HotBlastStoveBlock.LIT, burning), false);
        clientData(scene, pos, HotBlastStoveBlockEntity.class, tag -> {
            tag.putBoolean("Burning", burning);
            tag.putInt("Temperature", 1200);
            tag.putInt("Grade", 0);
            tag.putFloat("Air", 1);
        });
    }

    // ---- Mercury Still ------------------------------------------------------------------------------------------

    static void stillTanks(CreateSceneBuilder scene, BlockPos pos, FluidStack input, FluidStack output) {
        scene.world().modifyBlockEntity(pos, MercuryStillBlockEntity.class, be -> {
            be.input.setFluid(input.copy());
            be.output.setFluid(output.copy());
        });
    }

    /** What the Still shows: a recipe running, the heat it sees, and the progress in ticks of {@code time}. */
    static void stillState(CreateSceneBuilder scene, BlockPos pos, boolean running, HeatLevel heat, float progress, int time) {
        clientData(scene, pos, MercuryStillBlockEntity.class, tag -> {
            tag.putBoolean("Active", running);
            tag.putBoolean("Running", running);
            tag.putBoolean("NeedsHeat", false);
            tag.putBoolean("Stalled", false);
            tag.putInt("HeatLevel", heat.ordinal());
            tag.putFloat("Progress", progress);
            tag.putInt("RecipeTime", time);
        });
    }

    // ---- Create Fluid Tanks -------------------------------------------------------------------------------------

    static void setTank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class, be -> be.getTankInventory().setFluid(fluid.copy()));
    }
}

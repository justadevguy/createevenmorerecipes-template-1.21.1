package com.more_recipes.even_more_recipes.fluids2.ponder.scenes;

import java.util.function.BiConsumer;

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
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Helpers of the Brewery and Finishes scenes ({@link BreweryScenes}). Keep scene text out of here:
 * {@code tools/gen_ponder_lang.py} numbers each scene's {@code .text(...)} calls in source order, so every text call has
 * to sit in the scene method itself. Ponder runs no server logic, so a scene sets what a machine would hold and show by
 * hand (contents through {@code modifyBlockEntity}, client-only keys through {@link #clientData}).
 */
final class BrewerySceneKit {

    /** {@code WorkshopMachineBlockEntity.class} with its type argument, for {@code modifyBlockEntity} (the Juice Press). */
    @SuppressWarnings("unchecked")
    static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    private BrewerySceneKit() {}

    private static ResourceLocation rl(String id) {
        return id.contains(":") ? ResourceLocation.parse(id) : KineticPonder.id(id);
    }

    /** A fluid by id: {@code "wort"} is this mod's, {@code "minecraft:water"} keeps its namespace. A typo throws. */
    static FluidStack fluid(String id, int amount) {
        if (amount <= 0)
            return FluidStack.EMPTY;
        Fluid fluid = BuiltInRegistries.FLUID.getOptional(rl(id)).orElseThrow(() -> new IllegalStateException("no fluid " + id));
        return new FluidStack(fluid, amount);
    }

    static ItemStack item(String id, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.getOptional(rl(id)).orElseThrow(() -> new IllegalStateException("no item " + id)), count);
    }

    /** Edits a block entity's sync packet and reads it back as the client would. */
    static <T extends SyncedBlockEntity> void clientData(CreateSceneBuilder scene, BlockPos pos, Class<T> type,
                                                         java.util.function.Consumer<CompoundTag> edit) {
        scene.world().modifyBlockEntity(pos, type, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            edit.accept(tag);
            be.readClient(tag, registries);
        });
    }

    /** Like {@link #clientData(CreateSceneBuilder, BlockPos, Class, java.util.function.Consumer)}; the edit also gets the registries. */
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

    /** Fills a Create Fluid Tank (the fluid shows in the window). */
    static void tank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().setFluid(fluid.copy()));
    }

    /** Sets the heat of a Create Blaze Burner. */
    static void burnerHeat(CreateSceneBuilder scene, BlockPos pos, HeatLevel heat) {
        scene.world().modifyBlock(pos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat), false);
    }

    /** What a Workshop machine-base block entity shows and drives its particles from. */
    static void machineState(CreateSceneBuilder scene, BlockPos pos, State state) {
        clientData(scene, pos, MACHINE, tag -> tag.putInt("State", state.ordinal()));
    }
}

package com.more_recipes.even_more_recipes.industry4.ponder.scenes;

import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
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
 * Helpers for the Industry IV scenes (the Armory kit's, which are package-private there). Keep scene text out of here:
 * {@code tools/gen_ponder_lang.py} numbers each scene's {@code .text(...)} calls in source order. Ponder runs no server
 * logic, so a scene sets machine contents and the machine's {@code State} by hand.
 */
final class Industry4SceneKit {

    @SuppressWarnings("unchecked")
    private static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    private Industry4SceneKit() {}

    private static <T extends SyncedBlockEntity> void clientData(CreateSceneBuilder scene, BlockPos pos, Class<T> type,
                                                                 Consumer<CompoundTag> edit) {
        scene.world().modifyBlockEntity(pos, type, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            edit.accept(tag);
            be.readClient(tag, registries);
        });
    }

    static void machineState(CreateSceneBuilder scene, BlockPos pos, State state) {
        clientData(scene, pos, MACHINE, tag -> tag.putInt("State", state.ordinal()));
    }

    static void input(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.inputInv.setStackInSlot(slot, stack.copy()));
    }

    static void output(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.outputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Sets the machine's input tank to exactly this fluid. */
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

    /** A stack of one of this mod's items by path. */
    static ItemStack ours(String path, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.get(id(path)), count);
    }

    /** A fluid stack of one of this mod's fluids by path. */
    static FluidStack fluid(String path, int amount) {
        return new FluidStack(BuiltInRegistries.FLUID.get(id(path)), amount);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }
}

package com.more_recipes.even_more_recipes.frontier.ponder.scenes;

import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.frontier.kettle.CopperKettleBlockEntity;
import com.more_recipes.even_more_recipes.frontier.sprinkler.IrrigationSprinklerBlockEntity;
import com.more_recipes.even_more_recipes.frontier.storm.StormCollectorBlock;
import com.more_recipes.even_more_recipes.frontier.storm.StormCollectorBlockEntity;
import com.more_recipes.even_more_recipes.frontier.still.PotStillBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Helpers shared by the Copper tier scenes. Keep scene text out of here: {@code tools/gen_ponder_lang.py} numbers each
 * scene's {@code .text(...)} calls in source order, so every text call has to sit in the scene method itself.
 * <p>
 * Ponder runs no server logic (the scene world is client-side), so a scene sets what a machine would hold and show by
 * hand: contents through {@code modifyBlockEntity}, client-only keys through {@link #clientData} (the block entity's own
 * sync packet, edited and read back).
 */
final class CopperSceneKit {

    private CopperSceneKit() {}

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

    /** Fills a Create Fluid Tank (the fluid shows in the window). */
    static void tank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().fill(fluid.copy(), FluidAction.EXECUTE));
    }

    /** Sets a Create Fluid Tank to exactly this fluid (EMPTY empties it). */
    static void setTank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().setFluid(fluid.copy()));
    }

    /** Puts an item on a depot (the Bulk Weathering current works on it). */
    static void depotItem(CreateSceneBuilder scene, Selection depot, ItemStack stack) {
        scene.world().modifyBlockEntityNBT(depot, DepotBlockEntity.class,
            nbt -> nbt.put("HeldItem", new TransportedItemStack(stack).serializeNBT(scene.world().getHolderLookupProvider())));
    }

    /** Takes whatever a depot holds (a depot reads a missing {@code HeldItem} as empty). */
    static void clearDepot(CreateSceneBuilder scene, Selection depot) {
        scene.world().modifyBlockEntityNBT(depot, DepotBlockEntity.class, nbt -> nbt.remove("HeldItem"));
    }

    // ---- Copper Kettle ------------------------------------------------------------------------------------------

    /** What the Kettle shows: running (the steam and the shaft), Distilled Water on board, and the Bellows multiplier. */
    static void kettleData(CreateSceneBuilder scene, BlockPos pos, boolean running, boolean distilled, float boost) {
        clientData(scene, pos, CopperKettleBlockEntity.class, tag -> {
            tag.putBoolean("Running", running);
            tag.putBoolean("Distilled", distilled);
            tag.putFloat("Boost", boost);
        });
    }

    // ---- Pot Still ----------------------------------------------------------------------------------------------

    /** The Still's input tank and its two output tanks (EMPTY leaves one empty). */
    static void stillTanks(CreateSceneBuilder scene, BlockPos pos, FluidStack input, FluidStack outputA, FluidStack outputB) {
        scene.world().modifyBlockEntity(pos, PotStillBlockEntity.class, be -> {
            be.input.setFluid(input.copy());
            be.outputA.setFluid(outputA.copy());
            be.outputB.setFluid(outputB.copy());
        });
    }

    /** The Still's output buffer: one stack in slot 0. */
    static void stillOutput(CreateSceneBuilder scene, BlockPos pos, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, PotStillBlockEntity.class,
            be -> be.outputInv.setStackInSlot(0, stack.copy()));
    }

    /** What the Still shows: a recipe running, waiting for heat, the heat it sees, and the progress in ticks of {@code time}. */
    static void stillState(CreateSceneBuilder scene, BlockPos pos, boolean active, boolean running, boolean needsHeat,
                           HeatLevel heat, float progress, int time) {
        clientData(scene, pos, PotStillBlockEntity.class, tag -> {
            tag.putBoolean("Active", active);
            tag.putBoolean("Running", running);
            tag.putBoolean("NeedsHeat", needsHeat);
            tag.putBoolean("Stalled", false);
            tag.putInt("HeatLevel", heat.ordinal());
            tag.putFloat("Progress", progress);
            tag.putInt("RecipeTime", time);
        });
    }

    // ---- Irrigation Sprinkler -----------------------------------------------------------------------------------

    /** Sets the Sprinkler's tank to exactly this fluid (its radius particles and mode follow the synced tank). */
    static void sprinklerFluid(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, IrrigationSprinklerBlockEntity.class, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            FluidTank holder = new FluidTank(IrrigationSprinklerBlockEntity.CAPACITY);
            holder.setFluid(fluid.copy());
            tag.put("Tank", holder.writeToNBT(registries, new CompoundTag()));
            be.readClient(tag, registries);
        });
    }

    // ---- Storm Collector ----------------------------------------------------------------------------------------

    /**
     * What the Storm Collector holds: its charge (the block's {@code charge_level} bars follow it, as the real block
     * does: any charge shows one bar), its input stack and its output stack (EMPTY leaves a slot empty). The scene
     * world runs no block entity tick, so nothing here changes by itself.
     */
    static void collectorState(CreateSceneBuilder scene, BlockPos pos, int charge, ItemStack input, ItemStack output) {
        scene.world().modifyBlockEntity(pos, StormCollectorBlockEntity.class, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            ItemStackHandler items = new ItemStackHandler(2);
            items.setStackInSlot(StormCollectorBlockEntity.INPUT, input.copy());
            items.setStackInSlot(StormCollectorBlockEntity.OUTPUT, output.copy());
            tag.putInt("Charge", charge);
            tag.put("Items", items.serializeNBT(registries));
            be.readClient(tag, registries);
        });
        int bars = (charge * 4 + StormCollectorBlockEntity.MAX_CHARGE - 1) / StormCollectorBlockEntity.MAX_CHARGE;
        scene.world().modifyBlock(pos, state -> state.setValue(StormCollectorBlock.CHARGE_LEVEL, bars), false);
    }
}

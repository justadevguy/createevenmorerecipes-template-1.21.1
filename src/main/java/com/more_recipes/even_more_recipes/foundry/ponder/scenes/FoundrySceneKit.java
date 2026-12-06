package com.more_recipes.even_more_recipes.foundry.ponder.scenes;

import java.util.function.Consumer;

import com.more_recipes.even_more_recipes.foundry.bessemer.BessemerConverterBlockEntity;
import com.more_recipes.even_more_recipes.foundry.blast_furnace.BlastFurnaceBlockEntity;
import com.more_recipes.even_more_recipes.foundry.blast_furnace.BlastFurnaceControllerBlock;
import com.more_recipes.even_more_recipes.foundry.pyrometer.PyrometerBlock;
import com.more_recipes.even_more_recipes.foundry.stove.HotBlastStoveBlock;
import com.more_recipes.even_more_recipes.foundry.stove.HotBlastStoveBlockEntity;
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

/**
 * Helpers shared by the Foundry scenes. Keep scene text out of here: {@code tools/gen_ponder_lang.py} numbers each
 * scene's {@code .text(...)} calls in source order, so every text call has to sit in the scene method itself.
 * <p>
 * Ponder runs no server logic (the scene world is client-side), so a scene sets what a machine would hold and show by
 * hand: contents through {@code modifyBlockEntity}, client-only keys (temperature, air, blast, state) through
 * {@link #clientData} (the block entity's own sync packet, edited and read back), looks through blockstates.
 */
final class FoundrySceneKit {

    @SuppressWarnings("unchecked")
    private static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    private FoundrySceneKit() {}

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

    // ---- Workshop machine base (the Sand Caster) ----------------------------------------------------------------

    static void machineState(CreateSceneBuilder scene, BlockPos pos, State state) {
        clientData(scene, pos, MACHINE, tag -> tag.putInt("State", state.ordinal()));
    }

    static void input(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.inputInv.setStackInSlot(slot, stack.copy()));
    }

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

    /** Fills a Create Fluid Tank (the fluid shows in the window). */
    static void tank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().fill(fluid.copy(), FluidAction.EXECUTE));
    }

    /** Sets a Create Fluid Tank to exactly this fluid. */
    static void setTank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().setFluid(fluid.copy()));
    }

    // ---- Blast Furnace ------------------------------------------------------------------------------------------

    /** Makes the Controller read as a formed furnace (door lit when {@code lit}); the shell is built by the scene. */
    static void furnaceBlock(CreateSceneBuilder scene, BlockPos controller, boolean formed, boolean lit) {
        scene.world().modifyBlock(controller, state -> state
            .setValue(BlastFurnaceControllerBlock.FORMED, formed)
            .setValue(BlastFurnaceControllerBlock.LIT, lit), false);
    }

    /**
     * What the furnace shows: formed flag, temperature and target in degrees, burn time left (above 0 = burning), the
     * Bellows air sum, the blast strengths and the insulation cut in percent.
     */
    static void furnaceData(CreateSceneBuilder scene, BlockPos controller, boolean formed, int temperature, int target,
                            int burnLeft, float air, float blast, float hotBlast, int insulationCut) {
        clientData(scene, controller, BlastFurnaceBlockEntity.class, tag -> {
            tag.putBoolean("Formed", formed);
            tag.putInt("Temperature", temperature);
            tag.putInt("Target", target);
            tag.putInt("BurnLeft", burnLeft);
            tag.putFloat("Air", air);
            tag.putFloat("Blast", blast);
            tag.putFloat("HotBlast", hotBlast);
            tag.putInt("InsulationCut", insulationCut);
        });
    }

    /** The recipe the furnace works on: state ordinal (1 idle, 2 too cold, 3 smelting), progress and time in ticks, needed degrees. */
    static void furnaceWork(CreateSceneBuilder scene, BlockPos controller, int state, float progress, int time, int needs) {
        clientData(scene, controller, BlastFurnaceBlockEntity.class, tag -> {
            tag.putInt("State", state);
            tag.putFloat("Progress", progress);
            tag.putInt("Time", time);
            tag.putInt("Needs", needs);
            tag.putBoolean("Stalled", false);
        });
    }

    /** The furnace's own slots: fuel (slot 0 of the fuel handler), the three inputs and the four outputs. */
    static void furnaceSlots(CreateSceneBuilder scene, BlockPos controller, ItemStack fuel, ItemStack in0,
                             ItemStack in1, ItemStack in2, ItemStack out0, ItemStack out1) {
        scene.world().modifyBlockEntity(controller, BlastFurnaceBlockEntity.class, be -> {
            be.fuelInv.setStackInSlot(0, fuel.copy());
            be.inputInv.setStackInSlot(0, in0.copy());
            be.inputInv.setStackInSlot(1, in1.copy());
            be.inputInv.setStackInSlot(2, in2.copy());
            be.outputInv.setStackInSlot(0, out0.copy());
            be.outputInv.setStackInSlot(1, out1.copy());
        });
    }

    static void furnaceTank(CreateSceneBuilder scene, BlockPos controller, FluidStack fluid) {
        scene.world().modifyBlockEntity(controller, BlastFurnaceBlockEntity.class, be -> be.moltenTank.setFluid(fluid.copy()));
    }

    // ---- Hot Blast Stove ----------------------------------------------------------------------------------------

    /** The Stove's lit blockstate and what it shows (temperature, burning, blast grade: 0 warm, 1 hot, air 0..1). */
    static void stove(CreateSceneBuilder scene, BlockPos pos, boolean burning, int temperature, int grade, float air) {
        scene.world().modifyBlock(pos, state -> state.setValue(HotBlastStoveBlock.LIT, burning), false);
        clientData(scene, pos, HotBlastStoveBlockEntity.class, tag -> {
            tag.putBoolean("Burning", burning);
            tag.putInt("Temperature", temperature);
            tag.putInt("Grade", grade);
            tag.putFloat("Air", air);
        });
    }

    // ---- Bessemer Converter -------------------------------------------------------------------------------------

    /**
     * What the converter shows: lining (0 to 8), temperature and target, recipe progress in ticks of 600, whether it is
     * blowing, the Bellows air sum (4.0 is full) and whether a hot blast arrives.
     */
    static void converter(CreateSceneBuilder scene, BlockPos pos, int lining, int temperature, int target, int progress,
                          boolean blowing, float air, boolean blast) {
        clientData(scene, pos, BessemerConverterBlockEntity.class, tag -> {
            tag.putInt("Lining", lining);
            tag.putInt("Temperature", temperature);
            tag.putInt("Target", target);
            tag.putInt("Progress", progress);
            tag.putInt("RecipeTime", 600);
            tag.putBoolean("Blowing", blowing);
            tag.putBoolean("Stalled", false);
            tag.putFloat("Air", air);
            tag.putBoolean("Blast", blast);
        });
    }

    /** Starts the 60 tick pour animation now (the vessel tips from the synced game time of the pour). */
    static void startPour(CreateSceneBuilder scene, BlockPos pos) {
        scene.world().modifyBlockEntity(pos, BessemerConverterBlockEntity.class, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            tag.putLong("PourStart", be.getLevel().getGameTime());
            be.readClient(tag, registries);
        });
    }

    // ---- Pyrometer ----------------------------------------------------------------------------------------------

    /** Turns the needle to a band (0 cold, 1 warm, 2 hot, 3 blasting, 4 white-hot). */
    static void pyrometerBand(CreateSceneBuilder scene, BlockPos pos, int band) {
        scene.world().modifyBlock(pos, state -> state.setValue(PyrometerBlock.BAND, band), false);
    }
}

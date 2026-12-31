package com.more_recipes.even_more_recipes.supercompressed;

import java.util.List;

import com.more_recipes.even_more_recipes.foundry.blast_furnace.BlastFurnaceBlockEntity;
import com.more_recipes.even_more_recipes.foundry.blast_furnace.BlastFurnaceControllerBlock;
import com.more_recipes.even_more_recipes.foundry.blast_furnace.BlastFurnaces;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvenBlockEntity;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvenControllerBlock;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvens;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Chat 4 of the Supercompressed plan: the multiblock controllers. A Supercompressed controller is built into the same shell as
 * the Compressed one (Compressed Coke Oven Bricks and Valves, the Compressed Blast Furnace shell tag, the same Tuyeres and
 * Taps), so only the brain is upgraded: Coke Oven batch 64, tanks 4x, 36 output slots, 1.5x speed; Blast Furnace speed 3,
 * 8 runs per cycle, 64,000 mB. The block entity classes are the Compressed ones and read the tier from the block
 * ({@code WorkshopMachines.registerSuper}). The Item Vacuum is {@code ItemVacuums.SUPER}.
 */
public final class SupercompressedMachines4 {

    private SupercompressedMachines4() {}

    public static final Machine<CokeOvenControllerBlock, CokeOvenBlockEntity> COKE_OVEN_CONTROLLER =
        SupercompressedMachines.add(CokeOvens.COMPRESSED_CONTROLLER.block(), "supercompressed_coke_oven_controller",
            props -> new CokeOvenControllerBlock(props, true),
            (type, pos, state) -> new CokeOvenBlockEntity(type, pos, state, true),
            CokeOvens.shellProperties(true).lightLevel(state -> state.getValue(CokeOvenControllerBlock.LIT) ? 15 : 0),
            SupercompressedMachines4::cokeCaps);

    public static final Machine<BlastFurnaceControllerBlock, BlastFurnaceBlockEntity> BLAST_FURNACE_CONTROLLER =
        SupercompressedMachines.add(BlastFurnaces.COMPRESSED_CONTROLLER.block(), "supercompressed_blast_furnace_controller",
            props -> new BlastFurnaceControllerBlock(props, true),
            (type, pos, state) -> new BlastFurnaceBlockEntity(type, pos, state, true),
            BlastFurnaces.shell(true).lightLevel(state -> state.getValue(BlastFurnaceControllerBlock.LIT) ? 15 : 0),
            SupercompressedMachines4::furnaceCaps);

    private static void cokeCaps(RegisterCapabilitiesEvent event, BlockEntityType<CokeOvenBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler());
    }

    private static void furnaceCaps(RegisterCapabilitiesEvent event, BlockEntityType<BlastFurnaceBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
    }

    /** Loads this class so its entries register (called by {@link SupercompressedMachines#init()}). */
    public static void init() {}

    /** The multiblock controllers, for the client and JEI hooks. */
    public static List<Machine<?, ?>> all() {
        return List.of(COKE_OVEN_CONTROLLER, BLAST_FURNACE_CONTROLLER);
    }
}

package com.more_recipes.even_more_recipes.supercompressed;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.industry4.Industry4;
import com.more_recipes.even_more_recipes.industry4.Industry4Kind;
import com.more_recipes.even_more_recipes.industry4.Industry4MachineBlock;
import com.more_recipes.even_more_recipes.industry4.Industry4MachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Industry IV chat 8: the Supercompressed twins of the four Steel-line Compressed machines (Blazesteel Sheet Blocks;
 * guide/systems/industry4.md, "Chat 8"). Same pattern as the foundry line in {@link SupercompressedMachines5c}: the
 * Industry IV block and block entity read their tier from the block ({@code WorkshopMachines.tierOf}), so a Super twin has
 * 4x the Compressed tanks, 2x the output slots and runs and 1.5x the Compressed speed. Stress and Display Sources are
 * mirrored by {@link SupercompressedMachines#commonSetup()}. The Isothermal Forge is Titanium-graded and has no twin.
 */
public final class SupercompressedMachines8 {

    private SupercompressedMachines8() {}

    /** The four Steel-graded kinds of Industry IV chat 4 that have a Supercompressed twin. */
    public static final List<Industry4Kind> STEEL_KINDS = List.of(Industry4Kind.WIRE_DRAWING_BENCH, Industry4Kind.SHOT_PEENING_CABINET,
        Industry4Kind.TUBE_MILL, Industry4Kind.ULTRASONIC_FLAW_DETECTOR);

    private static final Map<Industry4Kind, Machine<Industry4MachineBlock, Industry4MachineBlockEntity>> STEEL =
        new EnumMap<>(Industry4Kind.class);

    static {
        for (Industry4Kind kind : STEEL_KINDS)
            STEEL.put(kind, SupercompressedMachines.add(Industry4.compressedMachine(kind).block(), "supercompressed_" + kind.id,
                props -> new Industry4MachineBlock(props, kind, true),
                (type, pos, state) -> new Industry4MachineBlockEntity(type, pos, state, true),
                WorkshopMachines.properties(kind.colour), SupercompressedMachines8::workshopCaps));
    }

    /** The Supercompressed machine of a Steel-line kind. */
    public static Machine<Industry4MachineBlock, Industry4MachineBlockEntity> steel(Industry4Kind kind) {
        return STEEL.get(kind);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <BE extends BlockEntity> void workshopCaps(RegisterCapabilitiesEvent event, BlockEntityType<BE> type) {
        WorkshopMachineBlockEntity.registerCapabilities(event, (BlockEntityType) type);
    }

    /** Loads this class so its entries register (called by {@link SupercompressedMachines#init()}). */
    public static void init() {}
}

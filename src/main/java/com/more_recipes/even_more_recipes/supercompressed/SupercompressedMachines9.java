package com.more_recipes.even_more_recipes.supercompressed;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.culinary.kitchen.HeatedStationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.culinary.kitchen.StationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.larder.ChilledStationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.twins.CulinaryTwins;
import com.more_recipes.even_more_recipes.millworks.kitchen.KitchenMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Culinary chat 5: the Supercompressed twins of the seven Compressed kitchen machines ({@link CulinaryTwins}). Same pattern as
 * {@link SupercompressedMachines8}: the block and block entity are the kitchen classes with the Compressed flag, and the block
 * entity reads its tier from the block ({@code WorkshopMachines.tierOf}), so a twin has 4x the Compressed tanks, 2x the output
 * slots and runs and 1.5x the Compressed speed. Stress and Display Sources are mirrored by {@link SupercompressedMachines#commonSetup()}.
 * Titanium line (Bronze-graded): Brick Oven, Noodle Press, Confectionery Kettle, Tea Press; Blazesteel line (Steel-graded): Deep
 * Fryer, Ice Cream Churn, Coffee Roaster.
 */
public final class SupercompressedMachines9 {

    private SupercompressedMachines9() {}

    private static final Map<Station, Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>>> TWINS =
        new EnumMap<>(Station.class);

    static {
        for (Station station : CulinaryTwins.STATIONS) {
            String id = "supercompressed_" + station.id;
            if (station.chilled())
                TWINS.put(station, build(id, station, ChilledStationBlockEntity.class,
                    (type, pos, state) -> new ChilledStationBlockEntity(type, pos, state, station, true)));
            else if (station.heated)
                TWINS.put(station, build(id, station, HeatedStationBlockEntity.class,
                    (type, pos, state) -> new HeatedStationBlockEntity(type, pos, state, station, true)));
            else
                TWINS.put(station, build(id, station, StationBlockEntity.class,
                    (type, pos, state) -> new StationBlockEntity(type, pos, state, station, true)));
        }
    }

    @SuppressWarnings("unchecked")
    private static <BE extends WorkshopMachineBlockEntity<?>> Machine<KitchenMachineBlock<BE>, BE> build(String id, Station station,
            Class<BE> beClass, WorkshopMachines.BlockEntityFactory<BE> factory) {
        Machine<KitchenMachineBlock<BE>, BE>[] self = new Machine[1];
        self[0] = SupercompressedMachines.add(CulinaryTwins.of(station).block(), id,
            props -> new KitchenMachineBlock<>(props, beClass, () -> self[0].type().get(), true), factory,
            WorkshopMachines.properties(station.colour), SupercompressedMachines9::workshopCaps);
        return self[0];
    }

    /** The Supercompressed twin of a station that has one. */
    public static Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>> of(Station station) {
        return TWINS.get(station);
    }

    /** The stations with a Supercompressed twin (the same as the Compressed ones). */
    public static List<Station> stations() {
        return CulinaryTwins.STATIONS;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <BE extends BlockEntity> void workshopCaps(RegisterCapabilitiesEvent event, BlockEntityType<BE> type) {
        WorkshopMachineBlockEntity.registerCapabilities(event, (BlockEntityType) type);
    }

    /** Loads this class so its entries register (called by {@link SupercompressedMachines#init()}). */
    public static void init() {}
}

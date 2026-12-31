package com.more_recipes.even_more_recipes.culinary.twins;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.culinary.chocolate.MoulderBlockEntity;
import com.more_recipes.even_more_recipes.culinary.kitchen.HeatedStationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.culinary.kitchen.StationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.larder.ChilledStationBlockEntity;
import com.more_recipes.even_more_recipes.millworks.kitchen.KitchenMachineBlock;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Culinary chat 5: the Compressed twins of seven kitchen machines (Brick Oven, Deep Fryer, Noodle Press, Confectionery Kettle,
 * Ice Cream Churn, Tea Press, Coffee Roaster); Culinary II chat 6 adds the thirteen Culinary II stations. They are not new classes: the same {@link KitchenMachineBlock} and station block
 * entities with the {@code compressed} flag, so a twin has {@code MachineLayout.compressed()} (8x the tanks, 2x the output slots,
 * up to 16 runs per cycle), twice the speed and 8x the stress of the plain machine and the SAME recipes (it is also a catalyst of
 * the plain machine's JEI page). Heat, cold and fluids work as on the plain machine. Their Supercompressed upgrades are
 * {@code supercompressed/SupercompressedMachines9}. Guide: {@code guide/systems/culinary.md}, "Chat 5 as built".
 */
public final class CulinaryTwins {

    /** The stations that have a Compressed twin, in the order of the tab and the JEI pages. */
    public static final List<Station> STATIONS = List.of(Station.BRICK_OVEN, Station.DEEP_FRYER, Station.NOODLE_PRESS,
        Station.CONFECTIONERY_KETTLE, Station.ICE_CREAM_CHURN, Station.TEA_PRESS, Station.COFFEE_ROASTER,
        // Culinary II chat 6: the thirteen stations of chats 2-4
        Station.COLD_PRESS, Station.CULTURING_CROCK, Station.BUTCHERS_BLOCK, Station.SAUSAGE_STUFFER, Station.BBQ_SMOKER,
        Station.WOK_STATION, Station.SOUP_POT, Station.GRIDDLE, Station.TORTILLA_PRESS, Station.TANDOOR_OVEN,
        Station.SUSHI_COUNTER, Station.SANDWICH_STATION, Station.STEAMER,
        // Bakery chat 5: the six Bakery machines
        Station.DECORATING_STATION, Station.PASTRY_SHEETER, Station.GLAZING_RACK, Station.SOURDOUGH_CROCK, Station.COOLING_RACK,
        Station.CHOCOLATE_FOUNTAIN,
        // gulab jamun
        Station.SYRUP_VAT,
        // Dessert Expansion chat 1: bean to bar
        Station.COCOA_CONCHE, Station.TEMPERING_TABLE, Station.CHOCOLATE_MOULDER,
        // Dessert Expansion chat 2
        Station.ENROBER,
        // Dessert Expansion chat 3: the frozen parlour
        Station.GELATO_FREEZER, Station.SOFT_SERVE_MACHINE, Station.CONE_IRON, Station.ICE_SHAVER,
        // Dessert Expansion chat 5: the candy works
        Station.COTTON_CANDY_SPINNER, Station.TAFFY_PULLER, Station.ROCK_CANDY_CRYSTALLIZER, Station.JAWBREAKER_DRUM,
        // Dessert Expansion chat 6
        Station.CUSTARD_POT,
        // Dessert Expansion chat 7
        Station.WAFFLE_IRON, Station.CREPE_GRIDDLE, Station.MOCHI_MORTAR);

    private static final Map<Station, Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>>> TWINS =
        new EnumMap<>(Station.class);

    static {
        for (Station station : STATIONS) {
            String id = "compressed_" + station.id;
            if (station.chilled())
                TWINS.put(station, build(id, station, ChilledStationBlockEntity.class,
                    (type, pos, state) -> new ChilledStationBlockEntity(type, pos, state, station, true)));
            else if (station == Station.CHOCOLATE_MOULDER)
                TWINS.put(station, build(id, station, MoulderBlockEntity.class,
                    (type, pos, state) -> new MoulderBlockEntity(type, pos, state, station, true)));
            else if (station.heated)
                TWINS.put(station, build(id, station, HeatedStationBlockEntity.class,
                    (type, pos, state) -> new HeatedStationBlockEntity(type, pos, state, station, true)));
            else
                TWINS.put(station, build(id, station, StationBlockEntity.class,
                    (type, pos, state) -> new StationBlockEntity(type, pos, state, station, true)));
        }
    }

    private CulinaryTwins() {}

    @SuppressWarnings("unchecked")
    private static <BE extends WorkshopMachineBlockEntity<?>> Machine<KitchenMachineBlock<BE>, BE> build(String id, Station station,
            Class<BE> beClass, WorkshopMachines.BlockEntityFactory<BE> factory) {
        Machine<KitchenMachineBlock<BE>, BE>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(id,
            props -> new KitchenMachineBlock<>(props, beClass, () -> self[0].type().get(), true), factory,
            WorkshopMachines.properties(station.colour));
        WorkshopMachines.armPoint(id, self[0].block());
        return self[0];
    }

    /** The Compressed twin of a station that has one. */
    public static Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>> of(Station station) {
        return TWINS.get(station);
    }

    /** Called from {@code Culinary.init()}: loading the class registers the twins. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 8x the plain stress per RPM and the Display Link source of each twin. */
    public static void commonSetup() {
        for (Station station : STATIONS) {
            Machine<? extends KitchenMachineBlock<?>, ? extends WorkshopMachineBlockEntity<?>> twin = TWINS.get(station);
            WorkshopMachines.stress(twin.block(), station.stress, true);
            DisplaySource.BY_BLOCK.add(twin.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        }
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Station station : STATIONS)
            WorkshopMachineBlockEntity.registerCapabilities(event, TWINS.get(station).type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Station station : STATIONS)
            items.add(TWINS.get(station).stack());
        return items;
    }
}

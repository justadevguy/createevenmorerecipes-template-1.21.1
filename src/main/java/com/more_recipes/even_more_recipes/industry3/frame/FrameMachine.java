package com.more_recipes.even_more_recipes.industry3.frame;

import java.util.List;

/**
 * One expandable multiblock of Industry III: its controller, its two segment kinds (a BODY that adds throughput and a
 * SPECIAL that unlocks the key recipes) and its shape. Every kind has a Steel and a Compressed (Blazesteel) block:
 * ids {@code <id>_body}, {@code <id>_special}, {@code compressed_<id>_body}, {@code compressed_<id>_special}.
 */
public record FrameMachine(String id, String name, FrameShape shape, String bodyName, String specialName, String info) {

    /** At most this many Steel segments take part in a structure. */
    public static final int STEEL_CAP = 16;
    /** At most this many Compressed segments take part (the higher cap of the Compressed tier). */
    public static final int COMPRESSED_CAP = 32;
    /** Throughput weight of one Compressed body segment (a Steel one is 1). */
    public static final int COMPRESSED_WEIGHT = 4;
    /** Most runs of a recipe in one cycle. */
    public static final int MAX_RUNS = 64;

    public static final List<FrameMachine> ALL = List.of(
        new FrameMachine("coke_battery", "Coke Battery", FrameShape.LINE, "Coke Chamber", "Quench Car",
            "Extends the 3x3x3 Coke Oven idea into a line of chambers."),
        new FrameMachine("cracking_tower", "Cracking Tower", FrameShape.TOWER, "Reactor Section", "Catalyst Bed",
            "Stacked reactor sections break heavy oil into light fractions."),
        new FrameMachine("reverb_smelter", "Reverberatory Smelter", FrameShape.HALL, "Hearth", "Flux Hopper",
            "A wide hearth that smelts bulk charge into molten metal and slag."),
        new FrameMachine("float_glass_line", "Float Glass Line", FrameShape.LINE, "Tin Bath", "Annealing Lehr",
            "Molten glass floats along a tin bath into flat glass."),
        new FrameMachine("tunnel_kiln", "Tunnel Kiln", FrameShape.LINE, "Kiln Car", "Glaze Chamber",
            "A long kiln that fires clay goods in bulk."),
        new FrameMachine("evaporation_hall", "Evaporation Hall", FrameShape.HALL, "Brine Pan", "Solar Roof",
            "Shallow pans that evaporate brine into salt and minerals."),
        new FrameMachine("recovery_boiler", "Recovery Boiler", FrameShape.TOWER, "Furnace Drum", "Superheater",
            "A tall boiler that burns waste liquors and recovers their chemicals."),
        new FrameMachine("scrubber_tower", "Scrubber Tower", FrameShape.TOWER, "Packed Bed", "Mist Eliminator",
            "Washes waste gas into clean gas and recovered chemicals."),
        new FrameMachine("rotary_calciner", "Rotary Calciner", FrameShape.LINE, "Drum Section", "Burner Hood",
            "A long drum that roasts minerals into oxides."),
        new FrameMachine("pickling_line", "Pickling Line", FrameShape.LINE, "Acid Bath", "Rinse Tank",
            "A line of baths that descales and finishes metal."),
        new FrameMachine("sintering_hall", "Sintering Hall", FrameShape.HALL, "Sinter Strand", "Ignition Hood",
            "A wide strand that fuses fines into lumps."),
        new FrameMachine("fermentation_hall", "Fermentation Hall", FrameShape.HALL, "Fermenting Vat", "Aeration Rack",
            "Rows of vats that turn plant matter into alcohols and acids."));

    public static FrameMachine byId(String id) {
        for (FrameMachine machine : ALL)
            if (machine.id.equals(id))
                return machine;
        return null;
    }

    public String controllerId() {
        return id + "_controller";
    }

    public String bodyId(boolean compressed) {
        return (compressed ? "compressed_" : "") + id + "_body";
    }

    public String specialId(boolean compressed) {
        return (compressed ? "compressed_" : "") + id + "_special";
    }
}

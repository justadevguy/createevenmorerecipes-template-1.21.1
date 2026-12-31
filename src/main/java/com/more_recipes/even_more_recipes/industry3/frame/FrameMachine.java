package com.more_recipes.even_more_recipes.industry3.frame;

import java.util.List;

/**
 * One expandable multiblock of Industry III: its controller, its two segment kinds (a BODY that adds throughput and a
 * SPECIAL that unlocks the key recipes) and its shape. Every kind has a block per {@link FrameTier} (Steel, Compressed, Cast Iron).
 */
public record FrameMachine(String id, String name, FrameShape shape, String bodyName, String specialName, String info, FrameHook hook) {

    public FrameMachine(String id, String name, FrameShape shape, String bodyName, String specialName, String info) {
        this(id, name, shape, bodyName, specialName, info, FrameHook.NONE);
    }

    /** Most runs of a recipe in one cycle without a Cast Iron segment (see {@link FrameTier#maxRuns()}). */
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
            "Rows of vats that turn plant matter into alcohols and acids."),
        new FrameMachine("spray_dryer_tower", "Spray Dryer Tower", FrameShape.TOWER, "Drying Stage", "Atomizer Nozzle",
            "Sprays liquids into hot air so they fall as dry powders and pellets."),
        new FrameMachine("paper_mill_line", "Paper Mill Line", FrameShape.LINE, "Press Section", "Steam Dryer Can",
            "Cooks plant fibre into pulp, then presses and dries it into paper."),
        new FrameMachine("hydroponics_hall", "Hydroponics Hall", FrameShape.HALL, "Grow Bench", "Grow Lamp Rack",
            "Rows of benches that grow crops on fertilizer water, with no soil."),
        new FrameMachine("water_treatment_tower", "Water Treatment Tower", FrameShape.TOWER, "Treatment Stage", "Dosing Chamber",
            "Softens, filters, disinfects and condenses groundwater, rain, brine and geothermal steam."),
        // Fluid Expansion III chat 2 (Exotic Chemistry): syngas and synthetic fuels.
        new FrameMachine("gasifier", "Gasifier", FrameShape.TOWER, "Gasifier Shaft", "Oxygen Tuyere",
            "Cooks coal, coke, charcoal, wood and heavy residues with steam into Syngas."),
        new FrameMachine("fischer_tropsch_reactor", "Fischer-Tropsch Reactor", FrameShape.LINE, "Catalyst Tube Bundle", "Slurry Bed",
            "Grows Syngas, Producer Gas or Wood Gas over a hot catalyst into Synthetic Crude and water."),
        // More Multiblocks chat 6: bulk chemistry (soda, sulfuric and nitric acid, chlorine), coal and soap.
        new FrameMachine("solvay_soda_tower", "Solvay Soda Tower", FrameShape.TOWER, "Carbonation Stage", "Ammonia Still",
            "Salt and ammonia pass through the tower and settle out as Soda Ash, recycling most of the ammonia."),
        new FrameMachine("contact_sulfuric_line", "Contact Sulfuric Line", FrameShape.LINE, "Converter Pass", "Vanadium Bed",
            "Burns sulfur and passes sulfur dioxide over a catalyst bed into strong Sulfuric Acid."),
        new FrameMachine("ostwald_nitric_tower", "Ostwald Nitric Tower", FrameShape.TOWER, "Absorption Stage", "Platinum Gauze",
            "Burns ammonia over a gauze and absorbs the fumes into Nitric Acid."),
        new FrameMachine("coal_washery", "Coal Washery", FrameShape.HALL, "Washing Table", "Jig Bed",
            "Washes coal, coke and charcoal on running water and skims off ash and sulfur."),
        new FrameMachine("soap_works", "Soap Works", FrameShape.HALL, "Saponification Kettle", "Salting-Out Tank",
            "Boils tallow with lye into Soap and Glycerin."),
        new FrameMachine("chlor_alkali_hall", "Chlor-Alkali Hall", FrameShape.HALL, "Membrane Cell", "Brine Polisher",
            "Splits purified brine into Chlorine, Hydrogen and Lye, and turns Chlorine into Hydrochloric Acid."),
        // Fluid Expansion IV chat 2 (Biorefinery): seed oil, biodiesel and bioplastic.
        new FrameMachine("oil_expeller", "Oil Expeller", FrameShape.LINE, "Expeller Screw", "Cake Chute",
            "Screws seeds, kelp and flowers into Plant Oil and Press Cake in bulk."),
        new FrameMachine("transesterifier", "Transesterifier", FrameShape.TOWER, "Reactor Stage", "Settling Tray",
            "Reacts oil and fat with Methoxide Solution into Crude Biodiesel and Crude Glycerin."),
        new FrameMachine("bioplastic_polymerizer", "Bioplastic Polymerizer", FrameShape.LINE, "Polycondensation Vessel", "Pellet Cutter",
            "Condenses Lactic Acid and Starch Slurry into bioplastic Pellets."),
        // Fluid Expansion IV chat 3 (Electronics chemistry): silicon, wafers and their wet and gas steps.
        new FrameMachine("siemens_reactor", "Siemens Reactor", FrameShape.TOWER, "Bell Jar", "Rod Heater",
            "Reduces sand to Silicon, makes Trichlorosilane and grows Polysilicon Rods."),
        new FrameMachine("photoresist_coater", "Photoresist Coater", FrameShape.LINE, "Spin Coater", "Soft Bake Oven",
            "Spins a thin layer of Photoresist onto Silicon Wafers."),
        new FrameMachine("lithography_cell", "Lithography Cell", FrameShape.LINE, "Stepper Stage", "Laser Chamber",
            "Exposes coated wafers with a noble-gas excimer laser."),
        new FrameMachine("doping_chamber", "Doping Chamber", FrameShape.TOWER, "Diffusion Furnace", "Gas Cabinet",
            "Grows epitaxial silicon with Silane and dopes etched wafers with Phosphine or Diborane."),
        new FrameMachine("wet_etch_bench", "Wet Etch Bench", FrameShape.HALL, "Etch Sink", "Rinse Station",
            "Develops exposed wafers and etches the pattern with a buffered oxide etch."),
        // Fluid Expansion IV chat 4 (Glass, ceramics and fibre): glaze, filaments, textile dye and composites.
        new FrameMachine("glaze_sprayer", "Glaze Sprayer", FrameShape.LINE, "Spray Booth", "Drying Rack",
            "Sprays Glaze Slip onto Bisque Tiles before they go into the Tunnel Kiln."),
        new FrameMachine("fibre_spinneret", "Fibre Spinneret", FrameShape.LINE, "Spin Pack", "Draw Roller",
            "Draws Nylon, Polyester and Molten Glass through a spinneret into continuous filaments."),
        new FrameMachine("dye_vat", "Dye Vat", FrameShape.HALL, "Dye Vessel", "Mordant Rack",
            "Rows of vessels that dye wool and carpet in bulk with Mordant and dye or with Paint."),
        // Written by tools/tables/gen_frames.py from tools/tables/frames_table.py.
        // <table>
        // </table>
        new FrameMachine("composite_press", "Composite Press", FrameShape.LINE, "Press Platen", "Autoclave Bay",
            "Presses Fiberglass Sheets and cloth with Epoxy Resin into Composite Panels."));

    public static FrameMachine byId(String id) {
        for (FrameMachine machine : ALL)
            if (machine.id.equals(id))
                return machine;
        return null;
    }

    public String controllerId() {
        return id + "_controller";
    }

    public String bodyId(FrameTier tier) {
        return tier.prefix() + id + "_body";
    }

    public String specialId(FrameTier tier) {
        return tier.prefix() + id + "_special";
    }

    public String bodyId(boolean compressed) {
        return bodyId(compressed ? FrameTier.COMPRESSED : FrameTier.STEEL);
    }

    public String specialId(boolean compressed) {
        return specialId(compressed ? FrameTier.COMPRESSED : FrameTier.STEEL);
    }
}

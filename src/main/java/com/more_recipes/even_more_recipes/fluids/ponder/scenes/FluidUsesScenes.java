package com.more_recipes.even_more_recipes.fluids.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.burnerHeat;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** Ponder scenes for the Fluid Expansion Uses update: Reformer, Gas Turbine, Oxygen Injector, Sprayer, Etcher, Cryo-Quench, Solvent Extractor, and Utility Diffusers. */
public final class FluidUsesScenes {

    private FluidUsesScenes() {}

    public static void register(PonderSceneRegistrationHelper<net.minecraft.resources.ResourceLocation> helper) {
        helper.forComponents(id("catalytic_reformer"), id("compressed_catalytic_reformer"))
            .addStoryBoard("fluids_uses_reformer", FluidUsesScenes::reformer);
        helper.forComponents(id("gas_turbine"), id("compressed_gas_turbine"))
            .addStoryBoard("fluids_uses_turbine", FluidUsesScenes::turbine);
        helper.forComponents(id("oxygen_injector"))
            .addStoryBoard("fluids_uses_oxygen_injector", FluidUsesScenes::oxygenInjector);
        helper.forComponents(id("liquid_sprayer"))
            .addStoryBoard("fluids_uses_sprayer", FluidUsesScenes::sprayer);
        helper.forComponents(id("acid_etcher"), id("compressed_acid_etcher"),
            id("parallel_acid_etcher"), id("routed_acid_etcher"))
            .addStoryBoard("fluids_uses_etcher", FluidUsesScenes::etcher);
        helper.forComponents(id("cryo_quench_chamber"), id("compressed_cryo_quench_chamber"))
            .addStoryBoard("fluids_uses_cryo_quench", FluidUsesScenes::cryoQuench);
        helper.forComponents(id("solvent_extractor"), id("compressed_solvent_extractor"),
            id("parallel_solvent_extractor"), id("routed_solvent_extractor"))
            .addStoryBoard("fluids_uses_extractor", FluidUsesScenes::extractor);
        helper.forComponents(id("discharge_lamp"), id("greenhouse_diffuser"), id("cryo_diffuser"))
            .addStoryBoard("fluids_uses_utilities", FluidUsesScenes::utilities);
    }

    private static void reformer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/catalytic_reformer", "Catalytic Reformer");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos burner = util.grid().at(3, 1, 3);
        BlockPos reformer = util.grid().at(3, 2, 3);
        scene.world().showSection(util.select().position(burner), Direction.DOWN);
        scene.world().showSection(util.select().position(reformer), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(3, 3, 3, 3, 4, 3), Direction.DOWN);
        burnerHeat(scene, burner, HeatLevel.SEETHING);
        scene.idle(15);

        scene.overlay().showText(70)
            .text("The Catalytic Reformer upgrades Naphtha, Methanol, Fuel Oil, and Coal Tar into Gasoline and aromatics.")
            .pointAt(util.vector().centerOf(reformer))
            .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(65)
            .text("Drive the shaft from above, place a Blaze Burner below, and insert a Zeolite Catalyst (wears 1 per run).")
            .pointAt(util.vector().topOf(reformer))
            .placeNearTarget();
        scene.idle(75);

        scene.overlay().showText(60)
            .text("Compressed Catalytic Reformers run 2x as fast with 8x tanks and 16 runs per cycle.")
            .pointAt(util.vector().centerOf(reformer))
            .placeNearTarget();
        scene.idle(65);
    }

    private static void turbine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/gas_turbine", "Gas Turbine");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos turb = util.grid().at(3, 1, 3);
        scene.world().showSection(util.select().fromTo(1, 1, 3, 5, 1, 3), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(70)
            .text("Gas Turbines burn Fuel Gas, Petroleum Gas, Hydrogen, Coal Gas, Wood Gas, Natural Gas, LPG, Kerosene or Jet Fuel to produce 8192 SU at 64 RPM.")
            .pointAt(util.vector().centerOf(turb))
            .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(65)
            .text("Pipe Oxygen into the secondary tank for Oxygen Overdrive, multiplying stress capacity by 1.5x.")
            .pointAt(util.vector().topOf(turb))
            .placeNearTarget();
        scene.idle(75);
    }

    private static void oxygenInjector(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/oxygen_injector", "Oxygen Injector");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos furnace = util.grid().at(3, 2, 3);
        BlockPos lance = util.grid().at(3, 2, 2);
        scene.world().showSection(util.select().position(3, 1, 3), Direction.DOWN);
        scene.world().showSection(util.select().position(furnace), Direction.DOWN);
        scene.world().showSection(util.select().position(lance), Direction.SOUTH);
        scene.idle(15);

        scene.overlay().showText(70)
            .text("Point an Oxygen Injector at a Blast Furnace Tuyere, Bessemer Converter, Hot Blast Stove, or Steel Crucible.")
            .pointAt(util.vector().centerOf(lance))
            .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(65)
            .text("Supply Oxygen or Liquid Oxygen for +150°C to +200°C and up to +65%% speed while the target works.")
            .pointAt(util.vector().centerOf(furnace))
            .placeNearTarget();
        scene.idle(75);
    }

    private static void sprayer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/liquid_sprayer", "Liquid Sprayer & Contraption Paver");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos sprayer = util.grid().at(3, 1, 2);
        scene.world().showSection(util.select().position(sprayer), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(70)
            .text("The Liquid Sprayer applies Liquid Concrete, Bitumen (Asphalt), Varnish, or Liquid Fertilizer in front of its nozzle.")
            .pointAt(util.vector().centerOf(sprayer))
            .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(65)
            .text("Mount it on a moving contraption with a tank (and a moving Concrete Mixer) to pave roads automatically.")
            .pointAt(util.vector().topOf(sprayer))
            .placeNearTarget();
        scene.idle(75);
    }

    private static void etcher(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/acid_etcher", "Acid Etching Bath");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos bath = util.grid().at(3, 1, 3);
        scene.world().showSection(util.select().position(bath), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(70)
            .text("Fill the PVC-lined Acid Etching Bath with industrial acids to polish Quartz, etch stone, or process Redstone.")
            .pointAt(util.vector().centerOf(bath))
            .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(65)
            .text("Hydrochloric Acid can also strip enchantments from gear into Experience Nuggets.")
            .pointAt(util.vector().topOf(bath))
            .placeNearTarget();
        scene.idle(75);
    }

    private static void cryoQuench(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/cryo_quench_chamber", "Cryo-Quench Chamber");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos chamber = util.grid().at(3, 1, 3);
        BlockPos plate = util.grid().at(2, 1, 3);
        scene.world().showSection(util.select().fromTo(3, 0, 3, 3, 1, 3), Direction.DOWN);
        scene.world().showSection(util.select().position(plate), Direction.EAST);
        scene.idle(15);

        scene.overlay().showText(70)
            .text("Cryo-Quench Chambers temper Red-Hot Steel and grow Frost Quartz rapidly using Chilled Brine or Liquid Nitrogen.")
            .pointAt(util.vector().centerOf(chamber))
            .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(65)
            .text("Place a Frozen or Cryogenic Cold Plate beside it for +50%% quenching speed.")
            .pointAt(util.vector().centerOf(plate))
            .colored(PonderPalette.BLUE)
            .placeNearTarget();
        scene.idle(75);
    }

    private static void extractor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/solvent_extractor", "Solvent Extractor");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos burner = util.grid().at(3, 1, 3);
        BlockPos ext = util.grid().at(3, 2, 3);
        scene.world().showSection(util.select().fromTo(3, 1, 3, 3, 4, 3), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(70)
            .text("Solvent Extractors recover Base Oil, Rosin, Paraffin Wax, Gypsum, and dyes using Benzene, Methanol, Turpentine, or Gasoline.")
            .pointAt(util.vector().centerOf(ext))
            .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(65)
            .text("Place a heated burner underneath for +50%% speed. Parallel and Routed rows triple throughput.")
            .pointAt(util.vector().centerOf(burner))
            .placeNearTarget();
        scene.idle(75);
    }

    private static void utilities(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/utility_diffusers", "Gas Lamps & Diffusers");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos green = util.grid().at(2, 1, 3);
        BlockPos cryo = util.grid().at(4, 1, 3);
        BlockPos lamp = util.grid().at(3, 1, 3);
        scene.world().showSection(util.select().fromTo(2, 1, 3, 4, 1, 3), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(65)
            .text("Greenhouse Diffusers emit CO2 or Ammonia (2x) to accelerate nearby crops and boost Bulk Growing fans.")
            .pointAt(util.vector().centerOf(green))
            .colored(PonderPalette.GREEN)
            .placeNearTarget();
        scene.idle(75);

        scene.overlay().showText(65)
            .text("Cryo Diffusers use Dry Ice or Liquid Nitrogen to freeze water, cool entities, and boost Bulk Freezing fans.")
            .pointAt(util.vector().centerOf(cryo))
            .colored(PonderPalette.BLUE)
            .placeNearTarget();
        scene.idle(75);

        scene.overlay().showText(60)
            .text("Multi-Gas Discharge Lamps glow violet, blue, green, cyan, or amber depending on the gas inside.")
            .pointAt(util.vector().centerOf(lamp))
            .placeNearTarget();
        scene.idle(65);
    }
}

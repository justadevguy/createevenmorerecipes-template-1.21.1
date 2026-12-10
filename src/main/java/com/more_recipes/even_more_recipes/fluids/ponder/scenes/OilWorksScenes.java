package com.more_recipes.even_more_recipes.fluids.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.burnerHeat;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * Ponder scenes of the Oil Works update: Fluid Catalytic Cracker, Delayed Coker + Vacuum Segment, Desalter + Amine
 * Treater, Gas Wellhead + Tar Sand, Offshore Platform, Flash Fire + Safety. Structures: {@code tools/ponder/oilworks.py}.
 * Scene text must stay inline and in order (read by {@code tools/gen_ponder_lang.py}).
 */
public final class OilWorksScenes {

    private OilWorksScenes() {}

    public static void register(PonderSceneRegistrationHelper<net.minecraft.resources.ResourceLocation> helper) {
        helper.forComponents(id("fluid_catalytic_cracker"), id("compressed_fluid_catalytic_cracker"),
            id("parallel_fluid_catalytic_cracker"), id("routed_fluid_catalytic_cracker"))
            .addStoryBoard("oilworks_fcc", OilWorksScenes::fcc);
        helper.forComponents(id("delayed_coker"), id("compressed_delayed_coker"), id("vacuum_segment"), id("vacuum_pump"))
            .addStoryBoard("oilworks_coker", OilWorksScenes::coker);
        helper.forComponents(id("desalter"), id("compressed_desalter"), id("amine_treater"), id("compressed_amine_treater"))
            .addStoryBoard("oilworks_desalter", OilWorksScenes::desalter);
        helper.forComponents(id("gas_wellhead"), id("tar_sand"))
            .addStoryBoard("oilworks_gas", OilWorksScenes::gas);
        helper.forComponents(id("offshore_wellhead"), id("platform_riser"), id("platform_deck"), id("oil_boom"),
            id("oil_skimmer"))
            .addStoryBoard("oilworks_offshore", OilWorksScenes::offshore);
        helper.forComponents(id("gas_detector"), id("pig_launcher"), id("pipeline_pig"))
            .addStoryBoard("oilworks_safety", OilWorksScenes::safety);
    }

    private static void fcc(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("oilworks/fluid_catalytic_cracker", "Fluid Catalytic Cracker");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos burner = util.grid().at(3, 1, 3);
        BlockPos cracker = util.grid().at(3, 2, 3);
        scene.world().showSection(util.select().position(burner), Direction.DOWN);
        scene.world().showSection(util.select().position(cracker), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(3, 3, 3, 3, 4, 3), Direction.DOWN);
        burnerHeat(scene, burner, HeatLevel.SEETHING);
        scene.idle(15);

        scene.overlay().showText(75)
            .text("The Fluid Catalytic Cracker splits Fuel Oil, Heavy Crude and Shale Oil into Gasoline, Diesel, Petroleum Gas, Propylene and Petroleum Coke.")
            .pointAt(util.vector().centerOf(cracker))
            .placeNearTarget();
        scene.idle(85);

        scene.overlay().showText(70)
            .text("It needs Superheated heat from below, a shaft above, and a Zeolite Catalyst in its slot that wears with every run.")
            .pointAt(util.vector().topOf(cracker))
            .placeNearTarget();
        scene.idle(80);

        scene.overlay().showText(60)
            .text("The coke lands in its output slots. Compressed, Parallel and Routed versions scale it up.")
            .pointAt(util.vector().centerOf(cracker))
            .placeNearTarget();
        scene.idle(65);
    }

    private static void coker(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("oilworks/delayed_coker", "Delayed Coker and Vacuum Segment");
        scene.configureBasePlate(0, 0, 9);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos coker = util.grid().at(2, 2, 3);
        BlockPos segment = util.grid().at(6, 2, 3);
        scene.world().showSection(util.select().fromTo(2, 1, 3, 2, 2, 3), Direction.DOWN);
        burnerHeat(scene, util.grid().at(2, 1, 3), HeatLevel.SEETHING);
        scene.idle(15);

        scene.overlay().showText(75)
            .text("The Delayed Coker cooks Bitumen, Coal Tar and Asphalt Binder for 600 ticks into Petroleum Coke, with Diesel and Naphtha on the side. It needs Superheated heat from below.")
            .pointAt(util.vector().centerOf(coker))
            .placeNearTarget();
        scene.idle(85);

        scene.world().showSection(util.select().fromTo(5, 0, 3, 6, 2, 3), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(75)
            .text("A Vacuum Segment in a Distillation Column, with a Vacuum Pump beside it running at 32 RPM or more, unlocks vacuum recipes: Asphalt Binder, Lube Cut and Paraffin Wax from Fuel Oil.")
            .pointAt(util.vector().centerOf(segment))
            .placeNearTarget();
        scene.idle(85);
    }

    private static void desalter(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("oilworks/desalter", "Desalter and Amine Treater");
        scene.configureBasePlate(0, 0, 9);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos desalter = util.grid().at(2, 1, 3);
        BlockPos treater = util.grid().at(6, 2, 3);
        scene.world().showSection(util.select().fromTo(2, 1, 3, 2, 3, 3), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(70)
            .text("The Desalter washes Crude Oil with a little Water into Desalted Crude and Brine. It needs 32 RPM, and the Column gets 15%% more from Desalted Crude.")
            .pointAt(util.vector().centerOf(desalter))
            .placeNearTarget();
        scene.idle(80);

        scene.world().showSection(util.select().fromTo(6, 1, 3, 6, 2, 3), Direction.DOWN);
        burnerHeat(scene, util.grid().at(6, 1, 3), HeatLevel.KINDLED);
        scene.idle(15);
        scene.overlay().showText(75)
            .text("The Amine Treater scrubs Sour Gas with Lean Amine into Natural Gas and Rich Amine. Heated, it regenerates the Rich Amine and gives off Hydrogen Sulfide.")
            .pointAt(util.vector().centerOf(treater))
            .placeNearTarget();
        scene.idle(85);
    }

    private static void gas(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("oilworks/gas_wellhead", "Gas Wellhead and Tar Sand");
        scene.configureBasePlate(0, 0, 9);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos well = util.grid().at(2, 1, 3);
        BlockPos sand = util.grid().at(6, 1, 3);
        scene.world().showSection(util.select().position(well), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(75)
            .text("A Gas Wellhead taps a gas pocket by itself, with no Pumpjack or shaft. It fills a tank that pipes drain with Natural Gas, or Sour Gas from a sour pocket. One per chunk.")
            .pointAt(util.vector().centerOf(well))
            .placeNearTarget();
        scene.idle(85);

        scene.world().showSection(util.select().fromTo(5, 1, 2, 7, 2, 4), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(75)
            .text("Tar Sand forms patches in deserts and badlands. Heat it in a Mixer with Water for Heavy Crude. Heavy deposits give Heavy Crude from a Pumpjack at 70%% rate.")
            .pointAt(util.vector().centerOf(sand))
            .placeNearTarget();
        scene.idle(85);
    }

    private static void offshore(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("oilworks/offshore_platform", "Offshore Platform");
        scene.configureBasePlate(0, 0, 9);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos wellhead = util.grid().at(4, 5, 4);
        scene.world().showSection(util.select().fromTo(1, 1, 1, 7, 3, 7), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(4, 1, 4, 4, 3, 4), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(3, 4, 3, 5, 4, 5), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().position(wellhead), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(80)
            .text("A column of Platform Risers from a 3x3 of Platform Decks down to the seabed lets an Offshore Wellhead pump the chunk below at twice the rate.")
            .pointAt(util.vector().centerOf(wellhead))
            .placeNearTarget();
        scene.idle(90);

        scene.world().showSection(util.select().position(1, 4, 1), Direction.DOWN);
        scene.world().showSection(util.select().position(7, 4, 7), Direction.DOWN);
        scene.world().showSection(util.select().position(1, 4, 7), Direction.DOWN);
        scene.world().showSection(util.select().position(7, 4, 1), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(80)
            .text("Without an Oil Boom within 4 blocks a running well can blow out and spill an Oil Slick. Booms stop it spreading and an Oil Skimmer collects it.")
            .pointAt(util.vector().centerOf(util.grid().at(1, 4, 1)))
            .placeNearTarget();
        scene.idle(90);
    }

    private static void safety(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("oilworks/safety", "Flash Fire, Gas Detector and Pipeline Pigs");
        scene.configureBasePlate(0, 0, 9);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos detector = util.grid().at(5, 1, 3);
        BlockPos launcher = util.grid().at(0, 1, 3);
        scene.world().showSection(util.select().fromTo(0, 1, 3, 3, 1, 3), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(75)
            .text("Leaking pipes and open pipe ends release flammable vapour. Pipes also corrode and thicken over time.")
            .pointAt(util.vector().centerOf(util.grid().at(3, 1, 3)))
            .placeNearTarget();
        scene.idle(85);

        scene.overlay().showText(75)
            .text("A Pig Launcher holds Pipeline Pigs. Each redstone pulse sends one down the pipe, lowering corrosion and clearing viscosity for a minute.")
            .pointAt(util.vector().centerOf(launcher))
            .placeNearTarget();
        scene.idle(85);

        scene.world().showSection(util.select().fromTo(5, 1, 3, 7, 1, 3), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(80)
            .text("A Gas Detector gives a redstone signal from the vapour around it. A thick cloud that meets a flame flashes over in a Flash Fire, so keep fires away and spray Fire Foam.")
            .pointAt(util.vector().centerOf(detector))
            .placeNearTarget();
        scene.idle(90);
    }
}

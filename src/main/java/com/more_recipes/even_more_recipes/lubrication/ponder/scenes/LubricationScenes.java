package com.more_recipes.even_more_recipes.lubrication.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;
import static com.more_recipes.even_more_recipes.lubrication.ponder.scenes.LubricationSceneKit.deployerHolds;
import static com.more_recipes.even_more_recipes.lubrication.ponder.scenes.LubricationSceneKit.lubricate;
import static com.more_recipes.even_more_recipes.lubrication.ponder.scenes.LubricationSceneKit.oil;
import static com.more_recipes.even_more_recipes.lubrication.ponder.scenes.LubricationSceneKit.spentOil;
import static com.more_recipes.even_more_recipes.lubrication.ponder.scenes.LubricationSceneKit.tank;

import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.Lubrication;
import com.more_recipes.even_more_recipes.lubrication.can.OilCans;
import com.more_recipes.even_more_recipes.lubrication.central.CentralLubricatorBlock;
import com.more_recipes.even_more_recipes.lubrication.central.CentralLubricatorBlockEntity;
import com.more_recipes.even_more_recipes.lubrication.oiler.DripOilerBlockEntity;
import com.more_recipes.even_more_recipes.lubrication.ponder.LubricationPonderTags;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

/**
 * The Lubrication update's scenes: Drip Oiler, Compressed Drip Oiler, Oil Cans and greases, Central Lubricator and a
 * Drip Oiler mounted on a contraption. Structures: {@code tools/ponder/lubrication.py}
 * ({@code ponder/lubrication/*.nbt}); text: inline literals numbered by {@code tools/gen_ponder_lang.py}.
 * <p>
 * Ponder has no server logic, so the scenes write the oil levels and the lubrication into the blocks by hand
 * ({@link LubricationSceneKit}). Numbers in the text are hand-copied from {@code Lubricant}, {@code Lubrications}, the
 * oilers and the Oil Can: change them together.
 */
public final class LubricationScenes {

    private LubricationScenes() {}

    /** Called from {@code LubricationPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("drip_oiler"), id("compressed_drip_oiler"))
            .addStoryBoard("lubrication/drip_oiler", LubricationScenes::dripOiler, LubricationPonderTags.LUBRICATION)
            .addStoryBoard("lubrication/compressed_drip_oiler", LubricationScenes::compressedDripOiler,
                LubricationPonderTags.LUBRICATION)
            .addStoryBoard("lubrication/mounted_oiler", LubricationScenes::mountedOiler, LubricationPonderTags.LUBRICATION);
        helper.forComponents(id("oil_can"), id("steel_oil_can"), id("grease"), id("gear_grease"),
                id("synthetic_grease"), id("blazing_grease"))
            .addStoryBoard("lubrication/oil_can_grease", LubricationScenes::oilCanGrease, LubricationPonderTags.LUBRICATION);
        helper.forComponents(id("central_lubricator"))
            .addStoryBoard("lubrication/central_lubricator", LubricationScenes::centralLubricator,
                LubricationPonderTags.LUBRICATION);
    }

    public static void dripOiler(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("lubrication/drip_oiler", "Speeding Machines Up with the Drip Oiler");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos millPos = util.grid().at(2, 1, 2);
        BlockPos oilerPos = util.grid().at(3, 1, 2);
        Selection mill = util.select().position(2, 0, 2).add(util.select().position(millPos));
        Selection oiler = util.select().position(oilerPos);
        Selection feed = util.select().fromTo(4, 1, 1, 4, 1, 2);
        Selection drain = util.select().fromTo(3, 1, 3, 3, 1, 4);

        scene.idle(5);
        scene.world().showSection(mill, Direction.DOWN);
        scene.world().setKineticSpeed(mill, 32);
        scene.idle(15);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(millPos))
            .text("A Millstone grinds at its own pace. Lubrication makes any machine work faster: more speed, never more output.");
        scene.idle(100);

        scene.world().showSection(oiler, Direction.WEST);
        scene.idle(10);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(oilerPos, Direction.EAST))
            .text("A Drip Oiler is placed on one face of a machine and keeps that machine, and only that one, oiled.");
        scene.idle(100);

        scene.world().showSection(feed, Direction.WEST);
        scene.idle(10);
        tank(scene, util.grid().at(4, 1, 1), oil(Lubricant.PLANT_OIL, 1000));
        scene.world().modifyBlockEntity(oilerPos, DripOilerBlockEntity.class,
            be -> be.lubricantTank().setFluid(oil(Lubricant.PLANT_OIL, 1000)));
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(4, 1, 2))
            .text("Pipe oil into it, or click it with a Fluid Canister. It holds 1,000 mB of Plant Oil, Gear Oil or Synthetic Lubricant.");
        scene.idle(100);

        lubricate(scene, millPos, Lubricant.PLANT_OIL);
        scene.effects().indicateSuccess(millPos);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(millPos))
            .text("While the machine turns, the oiler tops it up: 12 seconds of oil at a time. Plant Oil makes it 1.25x as fast, Gear Oil 1.5x and Synthetic Lubricant 2x.");
        scene.idle(60);
        lubricate(scene, millPos, Lubricant.GEAR_OIL);
        scene.world().modifyBlockEntity(oilerPos, DripOilerBlockEntity.class,
            be -> be.lubricantTank().setFluid(oil(Lubricant.GEAR_OIL, 1000)));
        tank(scene, util.grid().at(4, 1, 1), oil(Lubricant.GEAR_OIL, 1000));
        scene.idle(30);
        lubricate(scene, millPos, Lubricant.SYNTHETIC_LUBRICANT);
        scene.world().modifyBlockEntity(oilerPos, DripOilerBlockEntity.class,
            be -> be.lubricantTank().setFluid(oil(Lubricant.SYNTHETIC_LUBRICANT, 1000)));
        tank(scene, util.grid().at(4, 1, 1), oil(Lubricant.SYNTHETIC_LUBRICANT, 1000));
        scene.idle(40);

        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(oilerPos, Direction.EAST))
            .text("Better oil is cheaper per second as well: a top-up costs 12 mB of Plant Oil, 6 mB of Gear Oil or 4 mB of Synthetic Lubricant. A comparator reads how full it is.");
        scene.idle(110);

        scene.world().showSection(drain, Direction.NORTH);
        scene.idle(10);
        scene.world().modifyBlockEntity(oilerPos, DripOilerBlockEntity.class,
            be -> be.spentTank().setFluid(spentOil(700)));
        tank(scene, util.grid().at(3, 1, 4), spentOil(700));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(3, 1, 3))
            .text("Half the oil comes back as Spent Oil, out of every face but the one on the machine. Pipe it away: once its 2,000 mB tank is full the oiler stops. Spent Oil also burns in a Blaze Burner.");
        scene.idle(140);

        scene.world().setKineticSpeed(mill, 0);
        lubricate(scene, millPos, null);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(millPos))
            .text("A machine that stands still is not oiled and uses no oil. The oiler waits until it turns again.");
        scene.idle(100);
        scene.markAsFinished();
    }

    public static void compressedDripOiler(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("lubrication/compressed_drip_oiler", "Oiling Everything Around with the Compressed Drip Oiler");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos oilerPos = util.grid().at(2, 1, 2);
        BlockPos millPos = util.grid().at(1, 1, 2);
        BlockPos drillPos = util.grid().at(2, 1, 1);
        BlockPos sawPos = util.grid().at(3, 1, 2);
        Selection oiler = util.select().position(oilerPos);
        Selection mill = util.select().position(1, 0, 2).add(util.select().position(millPos));
        Selection drill = util.select().fromTo(1, 1, 1, 3, 1, 1);
        Selection saw = util.select().position(3, 1, 2).add(util.select().position(3, 1, 3));
        Selection feed = util.select().fromTo(2, 2, 1, 2, 2, 2);
        Selection drain = util.select().fromTo(2, 1, 3, 2, 1, 4);

        scene.idle(5);
        scene.world().showSection(oiler, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(oilerPos))
            .text("The Compressed Drip Oiler is a full block. Instead of one machine it oils every machine that touches it, up to six.");
        scene.idle(100);

        scene.world().showSection(mill, Direction.EAST);
        scene.world().showSection(drill, Direction.SOUTH);
        scene.world().showSection(saw, Direction.WEST);
        scene.idle(10);
        scene.world().setKineticSpeed(mill, 32);
        scene.world().setKineticSpeed(drill, 32);
        scene.world().setKineticSpeed(saw, 32);
        scene.idle(20);

        scene.world().showSection(feed, Direction.SOUTH);
        scene.idle(10);
        tank(scene, util.grid().at(2, 2, 1), oil(Lubricant.GEAR_OIL, 6000));
        scene.world().modifyBlockEntity(oilerPos, DripOilerBlockEntity.class,
            be -> be.lubricantTank().setFluid(oil(Lubricant.GEAR_OIL, 6000)));
        for (BlockPos machine : new BlockPos[] {millPos, drillPos, sawPos}) {
            lubricate(scene, machine, Lubricant.GEAR_OIL);
            scene.effects().indicateSuccess(machine);
            scene.idle(8);
        }
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(oilerPos))
            .text("Here a Millstone, a Drill and a Saw are all oiled at once, each on its own timer, with the same oils and speeds as the Drip Oiler.");
        scene.idle(120);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 2, 2))
            .text("Its tanks are 8 times larger: 8,000 mB of oil and 16,000 mB of Spent Oil. Every machine pays its own oil, and Compressed machines pay double and Parallel or Routed machines triple.");
        scene.idle(120);

        scene.world().showSection(drain, Direction.NORTH);
        scene.idle(10);
        scene.world().modifyBlockEntity(oilerPos, DripOilerBlockEntity.class,
            be -> be.spentTank().setFluid(spentOil(1200)));
        tank(scene, util.grid().at(2, 1, 4), spentOil(1200));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(2, 1, 3))
            .text("The oil and the Spent Oil use the same pipes, on any side that is not touching a machine. As with the small oiler, a full Spent Oil tank stops it.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void oilCanGrease(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("lubrication/oil_can_grease", "Oiling by Hand with Oil Cans and Grease");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos pressPos = util.grid().at(2, 3, 2);
        BlockPos deployerPos = util.grid().at(3, 3, 2);
        Selection press = util.select().fromTo(2, 1, 2, 2, 1, 3).add(util.select().fromTo(2, 2, 3, 2, 3, 3))
            .add(util.select().position(pressPos));
        Selection pressDrive = util.select().position(2, 3, 3).add(util.select().position(pressPos));
        Selection deployer = util.select().fromTo(3, 1, 3, 3, 3, 3).add(util.select().position(deployerPos));
        Selection deployerDrive = util.select().position(3, 3, 3).add(util.select().position(deployerPos));

        scene.idle(5);
        scene.world().showSection(press, Direction.DOWN);
        scene.world().setKineticSpeed(pressDrive, 32);
        scene.idle(20);

        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.RIGHT, 50).rightClick()
            .withItem(OilCans.OIL_CAN.toStack());
        scene.idle(15);
        lubricate(scene, pressPos, Lubricant.PLANT_OIL);
        scene.effects().indicateSuccess(pressPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pressPos, Direction.WEST))
            .text("Right-click a machine with an Oil Can to oil it for 5 minutes. The can holds 1,000 mB of one oil: a click costs 300 mB of Plant Oil, 150 mB of Gear Oil or 100 mB of Synthetic Lubricant.");
        scene.idle(130);

        scene.world().showSection(util.select().position(4, 1, 1), Direction.DOWN);
        scene.idle(10);
        tank(scene, util.grid().at(4, 1, 1), oil(Lubricant.PLANT_OIL, 2000));
        scene.overlay().showControls(util.vector().topOf(4, 1, 1), Pointing.DOWN, 50).rightClick()
            .withItem(OilCans.OIL_CAN.toStack());
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().topOf(4, 1, 1))
            .text("Refill a can by right-clicking any tank, Drip Oiler or Central Lubricator that holds oil. Sneak to click the block itself instead.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.RIGHT, 50).rightClick()
            .withItem(OilCans.STEEL_OIL_CAN.toStack());
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.WHITE, "area", new AABB(pressPos).inflate(1), 80);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pressPos, Direction.WEST))
            .text("The Steel Oil Can holds 4,000 mB and oils every machine in the 3x3x3 area around the block you click, each paying its own oil.");
        scene.idle(120);

        lubricate(scene, pressPos, null);
        scene.world().showSection(deployer, Direction.WEST);
        scene.world().setKineticSpeed(deployerDrive, 32);
        scene.idle(10);
        deployerHolds(scene, util, deployerPos, Lubrication.GREASE.get());
        scene.world().moveDeployer(deployerPos, 1, 25);
        scene.idle(25);
        lubricate(scene, pressPos, Lubricant.GREASE);
        scene.effects().indicateSuccess(pressPos);
        scene.world().moveDeployer(deployerPos, -1, 25);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(deployerPos))
            .text("Grease is an item: click a machine with it, or let a Deployer in Use mode hold it and apply it. Grease lasts 10 minutes (x1.15), Gear Grease 15 (x1.35), Synthetic Grease 20 (x1.75) and Blazing Grease 40 (x2).");
        scene.idle(140);

        deployerHolds(scene, util, deployerPos, Lubrication.BLAZING_GREASE.get());
        scene.world().moveDeployer(deployerPos, 1, 25);
        scene.idle(25);
        lubricate(scene, pressPos, Lubricant.BLAZING_GREASE);
        scene.effects().indicateSuccess(pressPos);
        scene.world().moveDeployer(deployerPos, -1, 25);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(pressPos))
            .text("A faster grade replaces a slower one. Oil of the same speed adds its time instead, up to 30 minutes.");
        scene.idle(110);

        deployerHolds(scene, util, deployerPos, Lubrication.GREASE.get());
        scene.world().moveDeployer(deployerPos, 1, 25);
        scene.idle(25);
        scene.effects().indicateRedstone(pressPos);
        scene.world().moveDeployer(deployerPos, -1, 25);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(pressPos))
            .text("A slower grade is refused while a faster one lasts, and nothing is used up, so a Deployer never wastes grease on a well oiled machine.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void centralLubricator(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("lubrication/central_lubricator", "Oiling a Whole Network with the Central Lubricator");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos lubPos = util.grid().at(4, 1, 3);
        BlockPos[] machines = {util.grid().at(3, 1, 3), util.grid().at(2, 1, 3), util.grid().at(1, 1, 3)};
        Selection line = util.select().fromTo(5, 1, 3, 6, 1, 3);
        Selection lubricator = util.select().position(lubPos);
        Selection machineLine = util.select().fromTo(0, 1, 3, 3, 1, 3);
        Selection kinetics = util.select().fromTo(0, 1, 3, 6, 1, 3);
        Selection feed = util.select().fromTo(4, 1, 4, 4, 1, 5);
        Selection drain = util.select().fromTo(4, 1, 1, 4, 1, 2);

        scene.idle(5);
        scene.world().showSection(machineLine, Direction.EAST);
        scene.world().showSection(line, Direction.WEST);
        scene.idle(10);
        scene.world().showSection(lubricator, Direction.DOWN);
        scene.world().setKineticSpeed(kinetics, 32);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(lubPos))
            .text("The Central Lubricator sits on a shaft, like a shaft-borne Drip Oiler for a whole machine line. It costs 4 stress units per RPM.");
        scene.idle(120);

        scene.world().showSection(feed, Direction.NORTH);
        scene.idle(10);
        tank(scene, util.grid().at(4, 1, 5), oil(Lubricant.PLANT_OIL, 4000));
        scene.world().modifyBlockEntity(lubPos, CentralLubricatorBlockEntity.class,
            be -> be.lubricantTank().setFluid(oil(Lubricant.PLANT_OIL, 4000)));
        scene.world().modifyBlock(lubPos, state -> state.setValue(CentralLubricatorBlock.OILED, true), false);
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().centerOf(4, 1, 4))
            .text("Fill its 8,000 mB tank by pipe or Fluid Canister, from any side except the two shaft ends.");
        scene.idle(110);

        for (BlockPos machine : machines) {
            lubricate(scene, machine, Lubricant.PLANT_OIL);
            scene.effects().indicateSuccess(machine);
            scene.idle(10);
        }
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(machines[1]))
            .text("Every 2 seconds it oils every machine on its kinetic network within 16 blocks, up to 64 machines, with no pipes or oilers on them. Each one pays its own share of the oil, as with a Drip Oiler.");
        scene.idle(140);

        scene.world().setKineticSpeed(util.select().fromTo(0, 1, 3, 2, 1, 3), 0);
        scene.overlay().showText(90)
            .placeNearTarget()
            .pointAt(util.vector().topOf(machines[2]))
            .text("Machines that stand still are skipped, and a faster oil already on a machine is left alone.");
        scene.idle(100);
        scene.world().setKineticSpeed(kinetics, 32);

        for (BlockPos machine : machines)
            lubricate(scene, machine, Lubricant.GEAR_OIL);
        scene.world().modifyBlockEntity(lubPos, CentralLubricatorBlockEntity.class,
            be -> be.lubricantTank().setFluid(oil(Lubricant.GEAR_OIL, 4000)));
        tank(scene, util.grid().at(4, 1, 5), oil(Lubricant.GEAR_OIL, 4000));
        scene.effects().indicateSuccess(lubPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(lubPos))
            .text("On Gear Oil or Synthetic Lubricant it also does the Lubricator's job: for 1 mB every half second the whole network's stress counts for only 75%%.");
        scene.idle(140);

        scene.world().showSection(drain, Direction.SOUTH);
        scene.idle(10);
        scene.world().modifyBlockEntity(lubPos, CentralLubricatorBlockEntity.class,
            be -> be.spentTank().setFluid(spentOil(3000)));
        tank(scene, util.grid().at(4, 1, 1), spentOil(3000));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(4, 1, 2))
            .text("Half the oil used returns as Spent Oil into a separate 16,000 mB tank, through the same faces. Pipe it away: when it is full the Central Lubricator stops.");
        scene.idle(140);
        scene.markAsFinished();
    }

    public static void mountedOiler(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("lubrication/mounted_oiler", "Oiling a Contraption with a Mounted Drip Oiler");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos bearingPos = util.grid().at(2, 2, 2);
        BlockPos oilerPos = util.grid().at(3, 4, 2);
        BlockPos drillPos = util.grid().at(4, 3, 2);
        Selection kinetics = util.select().fromTo(2, 1, 2, 2, 2, 2);
        Selection platform = util.select().fromTo(2, 3, 2, 4, 3, 2).add(util.select().position(oilerPos));

        scene.idle(5);
        scene.world().showSection(kinetics, Direction.DOWN);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.idle(10);
        ElementLink<WorldSectionElement> contraption = scene.world().showIndependentSection(platform, Direction.DOWN);
        scene.world().configureCenterOfRotation(contraption, util.vector().centerOf(bearingPos));
        scene.idle(20);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(oilerPos))
            .text("A Drip Oiler can ride on a contraption, glued or chassis-attached like any other block. Fill it before the contraption sets off.");
        scene.idle(110);

        scene.world().modifyBlockEntity(oilerPos, DripOilerBlockEntity.class,
            be -> be.lubricantTank().setFluid(oil(Lubricant.GEAR_OIL, 1000)));
        lubricate(scene, drillPos, Lubricant.GEAR_OIL);
        scene.world().rotateBearing(bearingPos, 360, 160);
        scene.world().rotateSection(contraption, 0, 360, 0, 160);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(oilerPos))
            .text("While the contraption moves, a mounted oiler keeps all of it lubricated, and its Drills and Saws break blocks faster: 1.25x with Plant Oil, 1.5x with Gear Oil and 2x with Synthetic Lubricant.");
        scene.idle(170);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(oilerPos))
            .text("It pays one machine's oil for the whole contraption, however many Drills and Saws it carries, and Spent Oil collects in its tank: it stops when that is full. Both stay in the oiler when the contraption stops.");
        scene.idle(130);
        scene.markAsFinished();
    }
}

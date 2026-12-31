package com.more_recipes.even_more_recipes.culinary.ponder.scenes;

import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.burnerHeat;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.clearItems;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.input;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.inputFluid;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.machineState;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.output;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.running;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.item;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.plate;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.tank;

import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * The Culinary Ponder scenes of the farm, the kitchen and the larder: crops, bakery, fryer and plating, sweets and dairy,
 * preserves. The drinks, the Food Factory, the twins and the pantry are in {@link CulinaryBarScenes}. Numbers are copied by hand
 * from {@code guide/systems/culinary.md} ("Chat 1 to 5 as built") and the recipe JSON under {@code recipe/<type>/culinary/}: change
 * them together. Structures: {@code tools/ponder/culinary.py}. {@code %} in scene text is {@code %%} in the source.
 */
public final class CulinaryScenes {

    private CulinaryScenes() {}

    // ---- Crops, Tea Bush, Grape Trellis, Spice Rack ------------------------------------------------------------------

    public static void crops(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/crops", "Crops, Tea Bushes and Spices");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos harvesterPos = util.grid().at(4, 1, 3);
        BlockPos teaPos = util.grid().at(9, 2, 1);
        BlockPos grapePos = util.grid().at(9, 2, 3);
        BlockPos rackPos = util.grid().at(9, 2, 6);
        Selection harvester = util.select().position(harvesterPos);
        Selection harvesterKinetics = util.select().position(4, 0, 3).add(harvester);
        Selection field = util.select().fromTo(1, 1, 1, 7, 2, 5).substract(harvester);
        Selection bushes = util.select().fromTo(9, 1, 1, 9, 2, 3);
        Selection rack = util.select().fromTo(9, 1, 5, 9, 2, 6);

        scene.idle(5);
        scene.world().showSection(field, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(2, 2, 2)))
            .text("Ten new crops grow on farmland like wheat, in four stages: Tomato, Rice, Corn, Onion, Chili, Lettuce, Garlic, Cucumber, Vanilla and Pepper. Corn and Pepper grow at half speed, Vanilla at a third.");
        scene.idle(160);

        scene.overlay().showControls(util.vector().topOf(util.grid().at(3, 1, 4)), Pointing.DOWN, 40)
            .rightClick().withItem(item("tomato_seeds", 1));
        scene.idle(10);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(3, 2, 4)))
            .text("Breaking grass, tall grass or a fern by hand or with a tool, not shears, has a 1 in 25 chance to drop a seed or cutting. Farmers sell them by level and the Wandering Trader sells Rice, Tea and Vanilla. Rice, Onion, Garlic and Peppercorns plant themselves.");
        scene.idle(180);

        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(util.grid().at(6, 2, 2)))
            .text("A ripe plant drops its produce: 2 to 4 for the crops that plant themselves, otherwise 1 to 3 produce and 1 to 2 seeds. An unripe one only drops a single seed.");
        scene.idle(160);

        scene.world().showSection(harvesterKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(harvesterKinetics, 16);
        scene.effects().rotationSpeedIndicator(harvesterPos);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(harvesterPos))
            .text("Every one is a normal crop block, so a Crop Harvester cuts the ripe ones around it, a Crop Planter sows and tills a field, and Create's Mechanical Harvester works as on wheat.");
        scene.idle(60);
        for (int x = 2; x <= 6; x++)
            for (int z = 1; z <= 5; z++)
                if (x != 4 || z != 3)
                    scene.world().modifyBlock(util.grid().at(x, 2, z), state -> state.hasProperty(BlockStateProperties.AGE_3)
                        && state.getValue(BlockStateProperties.AGE_3) == 3 ? state.setValue(BlockStateProperties.AGE_3, 0) : state, false);
        scene.idle(100);
        scene.world().setKineticSpeed(harvesterKinetics, 0);

        scene.world().showSection(bushes, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(teaPos), Pointing.DOWN, 40)
            .rightClick().withItem(item("tea_cuttings", 1));
        scene.idle(10);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(teaPos))
            .text("Plant Tea Cuttings or Grape Cuttings on farmland or dirt. A Tea Bush and a Grape Trellis grow like a Sweet Berry Bush: a right click at age 2 or 3 picks 1 to 3 Tea Leaves or Grapes (2 to 4 when ripe) and sets it back to age 1. The Crop Harvester cuts a ripe one back without uprooting it.");
        scene.idle(100);
        scene.world().modifyBlock(teaPos, state -> state.setValue(BlockStateProperties.AGE_3, 1), false);
        scene.world().modifyBlock(grapePos, state -> state.setValue(BlockStateProperties.AGE_3, 1), false);
        scene.effects().indicateSuccess(teaPos);
        scene.idle(90);

        scene.world().showSection(rack, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(rackPos), Pointing.DOWN, 40)
            .rightClick().withItem(item("chili_powder", 1));
        scene.idle(10);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(rackPos))
            .text("A Millstone grinds Peppercorns, Chili Peppers and Garlic into 2 spice powders each, and a Debarker gives a Cinnamon Stick from jungle wood. The Spice Rack holds nine slots of spices only: a right click stores, an empty hand lists them, sneaking takes the last stack. Hoppers and funnels fill it and a Comparator reads it.");
        scene.idle(200);
        scene.markAsFinished();
    }

    // ---- Proofing Cabinet, Brick Oven, Noodle Press ------------------------------------------------------------------

    public static void bakery(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/bakery", "Proofing, Baking and Noodles");
        scene.configureBasePlate(0, 0, 13);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();

        BlockPos cabinetPos = util.grid().at(2, 1, 3);
        BlockPos ovenPos = util.grid().at(6, 1, 3);
        BlockPos burnerPos = util.grid().at(6, 1, 2);
        BlockPos pressPos = util.grid().at(10, 1, 3);
        Selection cabinetKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection ovenKinetics = util.select().fromTo(6, 0, 3, 6, 1, 3);
        Selection burner = util.select().position(burnerPos);
        Selection pressKinetics = util.select().fromTo(10, 0, 3, 10, 1, 3);

        burnerHeat(scene, burnerPos, HeatLevel.NONE);
        scene.idle(5);
        scene.world().showSection(cabinetKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(cabinetKinetics, 16);
        scene.effects().rotationSpeedIndicator(cabinetPos);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(cabinetPos))
            .text("The Proofing Cabinet turns on a shaft from below, 2 su per RPM, and lets dough rise: 200 ticks at 16 RPM. Dough alone gives Risen Dough; with Sugar it gives Sweet Dough, with an Egg Rich Dough, with a Cinnamon Stick Cinnamon Dough. It always tries the recipe with the most ingredients first.");
        scene.idle(60);
        input(scene, cabinetPos, 0, item("create:dough", 1));
        input(scene, cabinetPos, 1, item("minecraft:sugar", 1));
        running(scene, cabinetPos, 200, 100);
        scene.overlay().showControls(util.vector().topOf(cabinetPos), Pointing.DOWN, 40).rightClick().withItem(item("minecraft:sugar", 1));
        scene.idle(120);
        clearItems(scene, cabinetPos);
        output(scene, cabinetPos, 0, item("sweet_dough", 1));
        machineState(scene, cabinetPos, State.IDLE);
        scene.effects().indicateSuccess(cabinetPos);
        scene.idle(40);

        scene.world().showSection(ovenKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(ovenKinetics, 16);
        scene.effects().rotationSpeedIndicator(ovenPos);
        input(scene, ovenPos, 0, item("pizza_base", 1));
        input(scene, ovenPos, 1, item("tomato", 1));
        input(scene, ovenPos, 2, item("cheese", 1));
        machineState(scene, ovenPos, State.NEEDS_HEAT);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(ovenPos))
            .text("The Brick Oven bakes 17 recipes at 4 su per RPM, but only with heat: a Kindled Blaze Burner or hotter against its back or above it. Without heat it waits and uses nothing. Breads, muffins and cupcakes take 160 ticks, pizzas and pies 200.");
        scene.idle(190);

        scene.world().showSection(burner, Direction.SOUTH);
        scene.idle(10);
        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        running(scene, ovenPos, 200, 100);
        scene.effects().indicateSuccess(burnerPos);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("A Pizza Base, a Tomato and a Cheese bake into a Pizza Margherita in 200 ticks; Risen Dough alone makes 2 Baguettes in 160. A Mechanical Press turns Risen Dough into a Pizza Base and Sweet Dough into a Pie Crust.");
        scene.idle(110);
        clearItems(scene, ovenPos);
        output(scene, ovenPos, 0, item("pizza_margherita", 1));
        machineState(scene, ovenPos, State.IDLE);
        scene.effects().indicateSuccess(ovenPos);
        scene.idle(70);

        scene.world().showSection(pressKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(pressKinetics, 16);
        scene.effects().rotationSpeedIndicator(pressPos);
        input(scene, pressPos, 0, item("create:dough", 1));
        running(scene, pressPos, 100, 50);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(pressPos))
            .text("The Noodle Press, 4 su per RPM and 100 ticks a run, presses Dough into 2 Raw Pasta, Dough and Salt into 3 Raw Ramen, 3 Rice into 2 Raw Rice Noodles and 2 Wheat Flour into 6 Dumpling Wrappers. A Pressure Cooker with water then cooks the noodles.");
        scene.idle(200);
        scene.markAsFinished();
    }

    // ---- Deep Fryer and Plating Station ------------------------------------------------------------------------------

    public static void fryerPlating(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/fryer_plating", "Deep Frying and Plating Meals");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos fryerPos = util.grid().at(2, 1, 3);
        BlockPos burnerPos = util.grid().at(2, 1, 2);
        BlockPos oilPos = util.grid().at(4, 1, 3);
        BlockPos platingPos = util.grid().at(8, 1, 3);
        Selection fryerKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection burner = util.select().position(burnerPos);
        Selection oilRig = util.select().fromTo(3, 1, 3, 4, 1, 3);
        Selection platingKinetics = util.select().fromTo(8, 0, 3, 8, 1, 3);

        burnerHeat(scene, burnerPos, HeatLevel.NONE);
        scene.idle(5);
        scene.world().showSection(fryerKinetics, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(burner, Direction.SOUTH);
        scene.idle(10);
        scene.world().setKineticSpeed(fryerKinetics, 16);
        scene.effects().rotationSpeedIndicator(fryerPos);
        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("The Deep Fryer needs a Kindled Blaze Burner or hotter behind or above it, 4 su per RPM, and Plant Oil: its tank holds 2,000 mB and every run of its 12 recipes takes 50 mB and 100 ticks.");
        scene.idle(190);

        scene.world().showSection(oilRig, Direction.WEST);
        scene.idle(10);
        tank(scene, oilPos, fluid("plant_oil", 2000));
        inputFluid(scene, fryerPos, fluid("plant_oil", 1000));
        input(scene, fryerPos, 0, item("minecraft:potato", 1));
        input(scene, fryerPos, 1, item("minecraft:potato", 1));
        running(scene, fryerPos, 100, 40);
        scene.overlay().showControls(util.vector().topOf(fryerPos), Pointing.DOWN, 40).rightClick().withItem(item("minecraft:potato", 2));
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(oilPos))
            .text("Pipes bring the oil. 2 Potatoes make 3 French Fries, a Chicken makes Fried Chicken, Sweet Dough makes 3 Doughnuts and Sweet Dough with a Cinnamon Stick makes 4 Churros.");
        scene.idle(100);
        clearItems(scene, fryerPos);
        output(scene, fryerPos, 0, item("french_fries", 3));
        inputFluid(scene, fryerPos, fluid("plant_oil", 950));
        machineState(scene, fryerPos, State.IDLE);
        scene.effects().indicateSuccess(fryerPos);
        scene.idle(80);

        scene.world().showSection(platingKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(platingKinetics, 16);
        scene.effects().rotationSpeedIndicator(platingPos);
        input(scene, platingPos, 0, item("dinner_plate", 1));
        input(scene, platingPos, 1, item("baguette", 1));
        input(scene, platingPos, 2, item("minecraft:cooked_beef", 1));
        input(scene, platingPos, 3, item("lettuce", 1));
        input(scene, platingPos, 4, item("tomato", 1));
        running(scene, platingPos, 60, 30);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(platingPos))
            .text("The Plating Station, 2 su per RPM and 60 ticks, puts a Dinner Plate and 3 or 4 ingredients together into a meal: a Burger is a Plate, a Baguette, Cooked Beef, Lettuce and a Tomato; Fish and Chips is a Plate, 2 French Fries and Fried Fish.");
        scene.idle(100);
        clearItems(scene, platingPos);
        output(scene, platingPos, 0, item("burger", 1));
        machineState(scene, platingPos, State.IDLE);
        scene.effects().indicateSuccess(platingPos);
        scene.idle(100);

        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(platingPos))
            .text("12 meals give 10 to 16 hunger, so each is a Feast: the long Well Fed effect, plus a level on the variety bonus. A Dinner Plate is smelted from a Clay Ball.");
        scene.idle(180);
        scene.markAsFinished();
    }

    // ---- Confectionery Kettle, Ice Cream Churn, Cheese Cave ----------------------------------------------------------

    public static void sweetsDairy(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/sweets_dairy", "Sweets, Ice Cream and Cheese");
        scene.configureBasePlate(0, 0, 15);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();

        BlockPos kettlePos = util.grid().at(2, 1, 3);
        BlockPos burnerPos = util.grid().at(2, 1, 2);
        BlockPos churnPos = util.grid().at(7, 1, 3);
        BlockPos platePos = util.grid().at(7, 1, 2);
        BlockPos cavePos = util.grid().at(12, 1, 3);
        Selection kettleKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection burner = util.select().position(burnerPos);
        Selection churnKinetics = util.select().fromTo(7, 0, 3, 7, 1, 3);
        Selection coldRig = util.select().fromTo(7, 1, 0, 7, 1, 2);
        Selection caveKinetics = util.select().fromTo(12, 0, 3, 12, 1, 3);

        burnerHeat(scene, burnerPos, HeatLevel.NONE);
        scene.idle(5);
        scene.world().showSection(kettleKinetics, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(burner, Direction.SOUTH);
        scene.idle(10);
        scene.world().setKineticSpeed(kettleKinetics, 16);
        scene.effects().rotationSpeedIndicator(kettlePos);
        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        input(scene, kettlePos, 0, item("minecraft:cocoa_beans", 2));
        input(scene, kettlePos, 1, item("minecraft:sugar", 1));
        running(scene, kettlePos, 120, 60);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("The Confectionery Kettle needs a Kindled Blaze Burner or hotter behind or above it, 4 su per RPM. Its 14 recipes take 120 ticks: 2 Sugar and Butter make 2 Caramel, 2 Cocoa Beans and Sugar make 2 Chocolate Bars, Sugar and Sweet Berries make Hard Candy, and there are jams, fudge, truffles, marshmallows and gummy bears.");
        scene.idle(110);
        clearItems(scene, kettlePos);
        output(scene, kettlePos, 0, item("chocolate_bar", 2));
        machineState(scene, kettlePos, State.IDLE);
        scene.effects().indicateSuccess(kettlePos);
        scene.idle(90);

        scene.world().showSection(churnKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(churnKinetics, 16);
        scene.effects().rotationSpeedIndicator(churnPos);
        inputFluid(scene, churnPos, fluid("minecraft:milk", 1000));
        input(scene, churnPos, 0, item("vanilla_extract", 1));
        input(scene, churnPos, 1, item("minecraft:sugar", 1));
        input(scene, churnPos, 2, item("minecraft:egg", 1));
        machineState(scene, churnPos, State.NEEDS_HEAT);
        scene.world().showSection(coldRig, Direction.SOUTH);
        scene.idle(10);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(churnPos))
            .text("The Ice Cream Churn, 4 su per RPM, makes no progress and uses nothing until a Cold Plate at Chilled or colder touches one of its sides or its top. The plate only drains coolant while a batch waits.");
        scene.idle(190);

        plate(scene, platePos, ColdLevel.CHILLED, fluid("chilled_water", 1000));
        tank(scene, util.grid().at(7, 1, 0), fluid("chilled_water", 2000));
        running(scene, churnPos, 200, 100);
        scene.effects().indicateSuccess(platePos);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(platePos))
            .text("The Churn keeps up to 2,000 mB of Milk or Water; each run takes 250 mB and 200 ticks. Vanilla Extract, Sugar, an Egg and Milk make 2 Vanilla Ice Cream, Grape Jelly, a Stick and Water make 2 Popsicles.");
        scene.idle(110);
        clearItems(scene, churnPos);
        output(scene, churnPos, 0, item("vanilla_ice_cream", 2));
        inputFluid(scene, churnPos, fluid("minecraft:milk", 750));
        machineState(scene, churnPos, State.IDLE);
        scene.effects().indicateSuccess(churnPos);
        scene.idle(90);

        scene.world().showSection(caveKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(caveKinetics, 16);
        scene.effects().rotationSpeedIndicator(cavePos);
        input(scene, cavePos, 0, item("cheese", 1));
        input(scene, cavePos, 1, item("salt", 1));
        running(scene, cavePos, 600, 150);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(cavePos))
            .text("The Cheese Cave needs no heat or cold and only 1 su per RPM, but it is slow: cheeses age 600 ticks, Salami and Cured Ham 1,200. Cheese and Salt make Aged Cheddar, Cheese and Sugar Gouda, and with a Brown Mushroom Blue Cheese. Cheese itself comes from Milk and Salt in a Fermentation Vat.");
        scene.idle(210);
        scene.markAsFinished();
    }

    // ---- Pickling Crock and Canning Line -----------------------------------------------------------------------------

    public static void preserves(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/preserves", "Pickling and Canning");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos crockPos = util.grid().at(2, 1, 3);
        BlockPos waterPos = util.grid().at(4, 1, 3);
        BlockPos canningPos = util.grid().at(8, 1, 3);
        BlockPos burnerPos = util.grid().at(8, 1, 2);
        Selection crockKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection waterRig = util.select().fromTo(3, 1, 3, 4, 1, 3);
        Selection canningKinetics = util.select().fromTo(8, 0, 3, 8, 1, 3);
        Selection burner = util.select().position(burnerPos);

        burnerHeat(scene, burnerPos, HeatLevel.NONE);
        scene.idle(5);
        scene.world().showSection(crockKinetics, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(waterRig, Direction.WEST);
        scene.idle(10);
        scene.world().setKineticSpeed(crockKinetics, 16);
        scene.effects().rotationSpeedIndicator(crockPos);
        tank(scene, waterPos, fluid("minecraft:water", 2000));
        inputFluid(scene, crockPos, fluid("minecraft:water", 1000));
        input(scene, crockPos, 0, item("cucumber", 2));
        input(scene, crockPos, 1, item("salt", 1));
        running(scene, crockPos, 400, 200);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(crockPos))
            .text("The Pickling Crock, 2 su per RPM, brines 7 recipes in 400 ticks, each with Salt and 250 mB of Water from its 2,000 mB tank: 2 Cucumbers make 2 Pickles, Lettuce with Chili Powder and Garlic Powder 2 Kimchi, and Carrots, Onions, Chili Peppers, Cod and Lettuce pickle the same way.");
        scene.idle(110);
        clearItems(scene, crockPos);
        output(scene, crockPos, 0, item("pickles", 2));
        inputFluid(scene, crockPos, fluid("minecraft:water", 750));
        machineState(scene, crockPos, State.IDLE);
        scene.effects().indicateSuccess(crockPos);
        scene.idle(100);

        scene.world().showSection(canningKinetics, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(burner, Direction.SOUTH);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(canningPos), Pointing.DOWN, 50).rightClick().withItem(item("minecraft:iron_nugget", 3));
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(canningPos))
            .text("Canned food needs an Empty Can: 3 Iron Nuggets make 2 in a crafting table, and no other recipe makes one. A can is used up, so it never gives the metal back.");
        scene.idle(180);

        scene.world().setKineticSpeed(canningKinetics, 16);
        scene.effects().rotationSpeedIndicator(canningPos);
        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        input(scene, canningPos, 0, item("empty_can", 1));
        input(scene, canningPos, 1, item("tomato", 1));
        input(scene, canningPos, 2, item("tomato", 1));
        running(scene, canningPos, 160, 80);
        scene.effects().indicateSuccess(burnerPos);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("The Canning Line, 6 su per RPM and 160 ticks, seals food in one Empty Can and needs a Kindled Blaze Burner or hotter behind or above it: 2 Tomatoes make Canned Tomatoes, Tomato Sauce and an Onion Canned Tomato Soup, and corn, fish, chili and fruit are canned the same way.");
        scene.idle(100);
        clearItems(scene, canningPos);
        output(scene, canningPos, 0, item("canned_tomatoes", 1));
        machineState(scene, canningPos, State.IDLE);
        scene.effects().indicateSuccess(canningPos);
        scene.idle(100);
        scene.markAsFinished();
    }

    public static void syrup(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/syrup", "Soaking Gulab Jamun");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();

        BlockPos vatPos = util.grid().at(2, 1, 3);
        BlockPos syrupPos = util.grid().at(4, 1, 3);
        BlockPos burnerPos = util.grid().at(2, 1, 2);
        BlockPos bowlPos = util.grid().at(6, 1, 3);
        Selection kinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection syrupRig = util.select().fromTo(3, 1, 3, 4, 1, 3);

        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        scene.idle(5);
        scene.world().showSection(kinetics, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(syrupRig, Direction.WEST);
        scene.world().showSection(util.select().position(burnerPos), Direction.SOUTH);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.effects().rotationSpeedIndicator(vatPos);
        tank(scene, syrupPos, fluid("createevenmorerecipes:gulab_syrup", 2000));
        inputFluid(scene, vatPos, fluid("createevenmorerecipes:gulab_syrup", 1000));
        input(scene, vatPos, 0, item("createevenmorerecipes:fried_jamun", 4));
        running(scene, vatPos, 200, 120);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vatPos))
            .text("The Syrup Vat, 4 su per RPM, soaks a Fried Jamun in 100 mB of Gulab Syrup in 200 ticks. It needs a Kindled Blaze Burner or hotter behind or above it.");
        scene.idle(120);
        clearItems(scene, vatPos);
        output(scene, vatPos, 0, item("createevenmorerecipes:gulab_jamun", 1));
        machineState(scene, vatPos, State.IDLE);
        scene.effects().indicateSuccess(vatPos);
        scene.idle(60);

        scene.world().showSection(util.select().position(bowlPos), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(bowlPos), Pointing.DOWN, 50).rightClick()
            .withItem(item("createevenmorerecipes:gulab_jamun", 1));
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bowlPos))
            .text("A Gulab Jamun Bowl holds four jamuns. Eat one with an empty hand for Sugar Rush, or sneak to take one out.");
        scene.idle(160);
        scene.markAsFinished();
    }
}

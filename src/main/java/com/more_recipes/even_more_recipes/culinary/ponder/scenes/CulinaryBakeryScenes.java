package com.more_recipes.even_more_recipes.culinary.ponder.scenes;

import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.clearItems;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.input;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.inputFluid;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.machineState;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.output;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.running;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.item;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.tank;

import com.more_recipes.even_more_recipes.culinary.bakery.BirthdayCakeBlock;
import com.more_recipes.even_more_recipes.culinary.bakery.CakeStandBlock;
import com.more_recipes.even_more_recipes.culinary.bakery.CupcakeTowerBlock;
import com.more_recipes.even_more_recipes.culinary.bakery.FlavorCakeBlock;
import com.more_recipes.even_more_recipes.culinary.bakery.PinataBlock;
import com.more_recipes.even_more_recipes.culinary.bakery.WeddingCakeBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * The Bakery Ponder scenes: Decorating Station, Pastry Sheeter and Glazing Rack, Sourdough Crock, Cooling Rack and Chocolate
 * Fountain, the placed cakes, and the showpieces. Numbers are copied by hand from {@code guide/systems/bakery.md} and the recipe
 * JSON under {@code recipe/<type>/culinary/}: change them together. Structures: {@code tools/ponder/bakery.py}. None of these
 * machines needs heat. Block scenes edit the block state by hand (nothing here runs server logic).
 */
public final class CulinaryBakeryScenes {

    private CulinaryBakeryScenes() {}

    // ---- Decorating Station ------------------------------------------------------------------------------------------

    public static void decorating(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/decorating", "Decorating Station");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();

        BlockPos stationPos = util.grid().at(2, 1, 3);
        BlockPos tankPos = util.grid().at(4, 1, 3);
        Selection kinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection rig = util.select().fromTo(3, 1, 3, 4, 1, 3);

        scene.idle(5);
        scene.world().showSection(kinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.effects().rotationSpeedIndicator(stationPos);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(stationPos))
            .text("The Decorating Station turns on a shaft from below, 2 su per RPM, needs no heat and has 4 input slots, 1 output slot and a 2,000 mB tank for one frosting. A recipe takes up to 4 items and exactly 250 mB of a frosting: 200 ticks at 16 RPM for a cake, 100 for a topping or a pastry.");
        scene.idle(190);

        scene.world().showSection(rig, Direction.WEST);
        scene.idle(10);
        tank(scene, tankPos, fluid("buttercream", 2000));
        inputFluid(scene, stationPos, fluid("buttercream", 1000));
        input(scene, stationPos, 0, item("vanilla_sponge", 1));
        input(scene, stationPos, 1, item("vanilla_sponge", 1));
        input(scene, stationPos, 2, item("sprinkles", 1));
        running(scene, stationPos, 200, 40);
        scene.overlay().showControls(util.vector().topOf(stationPos), Pointing.DOWN, 40).rightClick().withItem(item("vanilla_sponge", 2));
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(tankPos))
            .text("Pipes bring the frosting, which a Mixer makes from Butter, Cream, Sugar, Cheese and Chocolate Bars: Buttercream, Chocolate Ganache, Cream Cheese Frosting, Whipped Cream, Fondant, Sugar Glaze and Caramel Sauce. 2 Vanilla Sponge, Sprinkles and 250 mB of Buttercream make a Vanilla Cake.");
        scene.idle(110);
        clearItems(scene, stationPos);
        output(scene, stationPos, 0, item("vanilla_cake", 1));
        inputFluid(scene, stationPos, fluid("buttercream", 750));
        machineState(scene, stationPos, State.IDLE);
        scene.effects().indicateSuccess(stationPos);
        scene.idle(90);

        clearItems(scene, stationPos);
        input(scene, stationPos, 0, item("vanilla_cupcake", 3));
        input(scene, stationPos, 1, item("sprinkles", 1));
        inputFluid(scene, stationPos, fluid("buttercream", 750));
        running(scene, stationPos, 100, 50);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(stationPos))
            .text("The same machine finishes small things in 100 ticks: 3 Vanilla Cupcakes, a topping and 250 mB of Buttercream make 3 Buttercream Cupcakes. It also fills Eclairs, Cream Puffs and Cannoli, glazes Fruit Tarts and builds the Wedding Cake and the Gingerbread House. It tries the recipe with the most ingredients first.");
        scene.idle(100);
        clearItems(scene, stationPos);
        output(scene, stationPos, 0, item("buttercream_cupcake", 3));
        inputFluid(scene, stationPos, fluid("buttercream", 500));
        machineState(scene, stationPos, State.IDLE);
        scene.effects().indicateSuccess(stationPos);
        scene.idle(90);
        scene.markAsFinished();
    }

    // ---- Pastry Sheeter and Glazing Rack -----------------------------------------------------------------------------

    public static void pastry(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/pastry", "Laminating and Glazing");
        scene.configureBasePlate(0, 0, 12);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos sheeterPos = util.grid().at(2, 1, 3);
        BlockPos rackPos = util.grid().at(7, 1, 3);
        BlockPos tankPos = util.grid().at(9, 1, 3);
        Selection sheeterKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection rackKinetics = util.select().fromTo(7, 0, 3, 7, 1, 3);
        Selection rig = util.select().fromTo(8, 1, 3, 9, 1, 3);

        scene.idle(5);
        scene.world().showSection(sheeterKinetics, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(sheeterKinetics, 16);
        scene.effects().rotationSpeedIndicator(sheeterPos);
        input(scene, sheeterPos, 0, item("create:dough", 1));
        input(scene, sheeterPos, 1, item("butter", 1));
        running(scene, sheeterPos, 100, 50);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sheeterPos))
            .text("The Pastry Sheeter rolls and folds dough, 2 su per RPM and 100 ticks, with no heat: Dough and Butter make 2 Laminated Dough, Sweet Dough and Butter make 2 Danish Dough. The Brick Oven bakes them into Pain au Chocolat, Palmiers, Cinnamon Twists, Danishes and Turnovers, 2 each.");
        scene.idle(110);
        clearItems(scene, sheeterPos);
        output(scene, sheeterPos, 0, item("laminated_dough", 2));
        machineState(scene, sheeterPos, State.IDLE);
        scene.effects().indicateSuccess(sheeterPos);
        scene.idle(80);

        scene.world().showSection(rackKinetics, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(rig, Direction.WEST);
        scene.idle(10);
        scene.world().setKineticSpeed(rackKinetics, 16);
        scene.effects().rotationSpeedIndicator(rackPos);
        tank(scene, tankPos, fluid("sugar_glaze", 2000));
        inputFluid(scene, rackPos, fluid("sugar_glaze", 1000));
        input(scene, rackPos, 0, item("doughnut", 1));
        running(scene, rackPos, 100, 40);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(rackPos))
            .text("The Glazing Rack, 1 su per RPM, dips one Doughnut or Cinnamon Roll in exactly one frosting, 50 mB and 100 ticks: Sugar Glaze makes a Glazed Doughnut, Chocolate Ganache a Chocolate Doughnut, Caramel Sauce a Caramel Doughnut. Add Sprinkles for a Sprinkle Doughnut.");
        scene.idle(110);
        clearItems(scene, rackPos);
        output(scene, rackPos, 0, item("glazed_doughnut", 1));
        inputFluid(scene, rackPos, fluid("sugar_glaze", 950));
        machineState(scene, rackPos, State.IDLE);
        scene.effects().indicateSuccess(rackPos);
        scene.idle(90);
        scene.markAsFinished();
    }

    // ---- Sourdough Crock ---------------------------------------------------------------------------------------------

    public static void sourdough(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/sourdough", "Sourdough Crock");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();

        BlockPos crockPos = util.grid().at(2, 1, 3);
        BlockPos tankPos = util.grid().at(4, 1, 3);
        Selection kinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection rig = util.select().fromTo(3, 1, 3, 4, 1, 3);

        scene.idle(5);
        scene.world().showSection(kinetics, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(rig, Direction.WEST);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.effects().rotationSpeedIndicator(crockPos);
        tank(scene, tankPos, fluid("minecraft:water", 2000));
        inputFluid(scene, crockPos, fluid("minecraft:water", 1000));
        input(scene, crockPos, 0, item("create:wheat_flour", 2));
        running(scene, crockPos, 600, 30);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(crockPos))
            .text("The Sourdough Crock ferments slowly, 1 su per RPM, no heat, with a 2,000 mB tank of Water or Plant Oil. 2 Wheat Flour and 100 mB of Water grow a Sourdough Starter in 600 ticks. A Starter only ever comes from flour, never from food.");
        scene.idle(110);
        clearItems(scene, crockPos);
        output(scene, crockPos, 0, item("sourdough_starter", 1));
        inputFluid(scene, crockPos, fluid("minecraft:water", 900));
        machineState(scene, crockPos, State.IDLE);
        scene.effects().indicateSuccess(crockPos);
        scene.idle(80);

        input(scene, crockPos, 0, item("sourdough_starter", 1));
        input(scene, crockPos, 1, item("create:wheat_flour", 2));
        running(scene, crockPos, 400, 40);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(crockPos))
            .text("A Starter, 2 Flour and 100 mB of Water make 2 Sourdough Dough in 400 ticks; with Wheat and 1 Flour instead it makes Rye Dough. Sourdough Dough with Sugar and Water is Bagel Dough, with Salt and 50 mB of Plant Oil Focaccia Dough, and Rich Dough with Butter and Sugar is Brioche Dough with no fluid. The Brick Oven bakes each into 2 loaves.");
        scene.idle(110);
        clearItems(scene, crockPos);
        output(scene, crockPos, 0, item("sourdough_dough", 2));
        inputFluid(scene, crockPos, fluid("minecraft:water", 800));
        machineState(scene, crockPos, State.IDLE);
        scene.effects().indicateSuccess(crockPos);
        scene.idle(90);
        scene.markAsFinished();
    }

    // ---- Cooling Rack and Chocolate Fountain -------------------------------------------------------------------------

    public static void chocolatier(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/chocolatier", "Cooling Rack and Chocolate Fountain");
        scene.configureBasePlate(0, 0, 13);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();

        BlockPos rackPos = util.grid().at(2, 1, 3);
        BlockPos rackTank = util.grid().at(4, 1, 3);
        BlockPos fountainPos = util.grid().at(8, 1, 3);
        BlockPos fountainTank = util.grid().at(10, 1, 3);
        Selection rackKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection rackRig = util.select().fromTo(3, 1, 3, 4, 1, 3);
        Selection fountainKinetics = util.select().fromTo(8, 0, 3, 8, 1, 3);
        Selection fountainRig = util.select().fromTo(9, 1, 3, 10, 1, 3);

        scene.idle(5);
        scene.world().showSection(rackKinetics, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(rackRig, Direction.WEST);
        scene.idle(10);
        scene.world().setKineticSpeed(rackKinetics, 16);
        scene.effects().rotationSpeedIndicator(rackPos);
        tank(scene, rackTank, fluid("sugar_glaze", 2000));
        inputFluid(scene, rackPos, fluid("sugar_glaze", 1000));
        for (int slot = 0; slot < 4; slot++)
            input(scene, rackPos, slot, item("sugar_cookie", 1));
        running(scene, rackPos, 100, 40);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(rackPos))
            .text("The Cooling Rack, 1 su per RPM and no heat, sets glazes and chocolate in 100 ticks with 100 mB of one frosting: 4 Sugar Cookies and Sugar Glaze make 4 Iced Sugar Cookies; Brownies or Biscotti with Chocolate Ganache, Shortbread with Caramel Sauce, and Sponge with Fondant for Petit Fours work the same way.");
        scene.idle(110);
        clearItems(scene, rackPos);
        output(scene, rackPos, 0, item("iced_sugar_cookie", 4));
        inputFluid(scene, rackPos, fluid("sugar_glaze", 900));
        machineState(scene, rackPos, State.IDLE);
        scene.effects().indicateSuccess(rackPos);
        scene.idle(80);

        scene.world().showSection(fountainKinetics, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(fountainRig, Direction.WEST);
        scene.idle(10);
        scene.world().setKineticSpeed(fountainKinetics, 16);
        scene.effects().rotationSpeedIndicator(fountainPos);
        tank(scene, fountainTank, fluid("chocolate_ganache", 2000));
        inputFluid(scene, fountainPos, fluid("chocolate_ganache", 1000));
        for (int slot = 0; slot < 4; slot++)
            input(scene, fountainPos, slot, item("minecraft:sweet_berries", 1));
        running(scene, fountainPos, 100, 40);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(fountainPos))
            .text("The Chocolate Fountain, 2 su per RPM and no heat, dips fruit and snacks: 4 Sweet Berries, Pretzels or Marshmallows, or 2 Apples, with 100 mB of Chocolate Ganache make 4 dipped treats. 4 Pretzels with Caramel Sauce make Caramel Pretzels.");
        scene.idle(110);
        clearItems(scene, fountainPos);
        output(scene, fountainPos, 0, item("chocolate_strawberry", 4));
        inputFluid(scene, fountainPos, fluid("chocolate_ganache", 900));
        machineState(scene, fountainPos, State.IDLE);
        scene.effects().indicateSuccess(fountainPos);
        scene.idle(90);
        scene.markAsFinished();
    }

    // ---- Placed cakes, Wedding Cake tiers, Cake Stand and Dome -------------------------------------------------------

    public static void cakes(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/cakes", "Cakes, Tiers and the Cake Stand");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos standPos = util.grid().at(2, 1, 3);
        BlockPos vanillaPos = util.grid().at(2, 2, 3);
        BlockPos chocolatePos = util.grid().at(5, 1, 3);
        BlockPos weddingPos = util.grid().at(8, 1, 3);
        Selection chocolate = util.select().position(chocolatePos);
        Selection wedding = util.select().position(weddingPos);
        Selection stand = util.select().fromTo(2, 1, 3, 2, 2, 3);

        scene.idle(5);
        scene.world().showSection(chocolate, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(chocolatePos))
            .text("A finished cake from the Decorating Station is a block you place on any solid top: Vanilla, Chocolate, Carrot, Red Velvet, Honey, Cheesecake, Strawberry and Black Forest. An empty hand eats a bite, 7 bites in all, for a slice's food; a comparator reads the bites left.");
        scene.idle(60);
        for (int bites = 1; bites <= 3; bites++) {
            int b = bites;
            scene.world().modifyBlock(chocolatePos, state -> state.setValue(FlavorCakeBlock.BITES, b), false);
            scene.idle(15);
        }
        scene.overlay().showControls(util.vector().topOf(chocolatePos), Pointing.DOWN, 40).rightClick().withItem(item("cake_knife", 1));
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(chocolatePos))
            .text("A Cake Knife cuts a slice into your inventory instead of eating it, using 1 of its 128 durability. A Create saw cuts a cake item into 7 slices in 60 ticks. A slice never turns back into a cake or an ingredient.");
        scene.idle(110);
        scene.world().modifyBlock(chocolatePos, state -> state.setValue(FlavorCakeBlock.BITES, 0), false);

        scene.world().showSection(wedding, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(weddingPos))
            .text("The Wedding Cake is built from 2 Vanilla Sponge, 2 Fondant Flowers and 250 mB of Fondant.");
        scene.idle(70);
        scene.overlay().showControls(util.vector().topOf(weddingPos), Pointing.DOWN, 30).rightClick().withItem(item("wedding_cake", 1));
        scene.idle(20);
        scene.world().modifyBlock(weddingPos, state -> state.setValue(WeddingCakeBlock.TIERS, 2), false);
        scene.idle(30);
        scene.overlay().showControls(util.vector().topOf(weddingPos), Pointing.DOWN, 30).rightClick().withItem(item("wedding_cake", 1));
        scene.idle(20);
        scene.world().modifyBlock(weddingPos, state -> state.setValue(WeddingCakeBlock.TIERS, 3), false);
        scene.idle(15);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(weddingPos))
            .text("Right click it with another Wedding Cake to add a tier, up to 3. Eating or cutting works from the top down: 7 slices per tier, 21 at most, each a feast of 8 hunger. The comparator scales with the slices left.");
        scene.idle(210);

        scene.world().showSection(stand, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vanillaPos))
            .text("A Cake Stand holds a cake level with its plate and keeps it on display.");
        scene.idle(100);
        scene.overlay().showControls(util.vector().topOf(vanillaPos), Pointing.DOWN, 30).rightClick().withItem(item("cake_dome", 1));
        scene.idle(10);
        scene.world().modifyBlock(standPos, state -> state.setValue(CakeStandBlock.DOMED, true), false);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(vanillaPos))
            .text("A Cake Dome goes on the stand with a right click and covers the cake above it: a domed cake cannot be eaten or cut until you take the dome off with sneak and an empty hand.");
        scene.idle(200);
        scene.markAsFinished();
    }

    // ---- Birthday Cake, Cupcake Tower, Gingerbread House, Pinata, Sugar Rush -----------------------------------------

    public static void showpieces(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary/showpieces", "Birthday Cakes, Houses and Pinatas");
        scene.configureBasePlate(0, 0, 15);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();

        BlockPos birthdayPos = util.grid().at(2, 1, 3);
        BlockPos towerPos = util.grid().at(6, 1, 3);
        BlockPos housePos = util.grid().at(9, 1, 3);
        BlockPos pinataPos = util.grid().at(12, 1, 3);

        scene.idle(5);
        scene.world().showSection(util.select().position(birthdayPos), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(birthdayPos), Pointing.DOWN, 40).rightClick().withItem(item("number_candle_5", 1));
        scene.idle(15);
        scene.world().modifyBlock(birthdayPos, state -> state.setValue(BirthdayCakeBlock.DIGIT, 5), false);
        scene.idle(25);
        scene.overlay().showControls(util.vector().topOf(birthdayPos), Pointing.DOWN, 40).rightClick().withItem(item("minecraft:flint_and_steel", 1));
        scene.idle(10);
        scene.world().modifyBlock(birthdayPos, state -> state.setValue(BirthdayCakeBlock.LIT, true), false);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(birthdayPos))
            .text("The Birthday Cake takes 2 Vanilla Sponge, Sprinkles, a Candied Berry and 250 mB of Buttercream. Stand a Number Candle on it, cut from any Candle in a Stonecutter, and light it with Flint and Steel or a Fire Charge: it burns 1,200 ticks and gives light.");
        scene.idle(210);
        scene.world().modifyBlock(birthdayPos, state -> state.setValue(FlavorCakeBlock.BITES, 1).setValue(BirthdayCakeBlock.LIT, false), false);
        scene.overlay().showText(130)
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(birthdayPos))
            .text("The first bite or cut blows the candle out in a burst of confetti.");
        scene.idle(140);

        scene.world().showSection(util.select().position(towerPos), Direction.DOWN);
        scene.idle(15);
        for (int fill = 1; fill <= 3; fill++) {
            int f = fill;
            scene.world().modifyBlock(towerPos, state -> state.setValue(CupcakeTowerBlock.FILL, f), false);
            scene.idle(15);
        }
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(towerPos))
            .text("The Cupcake Tower holds up to 12 cupcakes, one per slot: a right click adds one, an empty hand lists them, sneaking takes the last. Hoppers and pipes fill it and a comparator reads it, and it shows a lower, middle and top ring as it fills.");
        scene.idle(200);

        scene.world().showSection(util.select().position(housePos), Direction.DOWN);
        scene.idle(15);
        for (int bites = 1; bites <= 4; bites++) {
            int b = bites;
            scene.world().modifyBlock(housePos, state -> state.setValue(FlavorCakeBlock.BITES, b), false);
            scene.idle(12);
        }
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(housePos))
            .text("The Gingerbread House, from 2 Gingerbread Cookies, a Candied Berry, Sprinkles and 250 mB of Sugar Glaze, is eaten piece by piece like a cake: roof, ridge, chimney and walls vanish one after another. A saw cuts it into 7 pieces.");
        scene.idle(190);

        scene.world().showSection(util.select().position(pinataPos), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(pinataPos), Pointing.DOWN, 30).rightClick().withItem(item("minecraft:stick", 1));
        for (int hits = 1; hits <= 3; hits++) {
            int h = hits;
            scene.idle(18);
            scene.world().modifyBlock(pinataPos, state -> state.setValue(PinataBlock.HITS, h), false);
        }
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(pinataPos))
            .text("Hit a Pinata with a Stick: the paper tears with each right click and the fourth hit bursts it into 4 to 6 sweets, such as Hard Candy, Lollipops, Gummy Bears, Marshmallows, Toffee and Sprinkles. It never drops metal or gems.");
        scene.idle(210);

        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(birthdayPos))
            .text("Every dessert and every cake bite gives Sugar Rush for 20 seconds: 20 percent faster walking, 10 percent faster attacks and 1 more mining efficiency, level I only. Eating again refreshes it and never stacks it, and there is no crash when it ends.");
        scene.idle(220);
        scene.markAsFinished();
    }
}

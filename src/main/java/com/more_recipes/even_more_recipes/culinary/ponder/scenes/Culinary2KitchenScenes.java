package com.more_recipes.even_more_recipes.culinary.ponder.scenes;

import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.burnerHeat;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.clearItems;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.input;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.inputFluid;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.machineState;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.output;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.outputFluid;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.running;
import static com.more_recipes.even_more_recipes.culinary.ponder.scenes.CulinarySceneKit.spin;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.item;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * The Culinary II Ponder scenes of the kitchen machines: Cold Press and Culturing Crock, the meat line, the wok line and the world
 * cuisines. Numbers are copied by hand from {@code guide/systems/culinary-2.md} ("Chat 2, 3 and 4 as built") and the recipe JSON under
 * {@code recipe/<type>/culinary2/}: change them together. Structures: {@code tools/ponder/culinary2.py}. {@code %} in scene text is
 * {@code %%} in the source.
 */
public final class Culinary2KitchenScenes {

    private Culinary2KitchenScenes() {}

    /** Shows the burner behind a heated machine, lights it to Kindled and marks it. */
    private static void kindle(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos burnerPos) {
        scene.world().showSection(util.select().position(burnerPos), Direction.SOUTH);
        scene.idle(10);
        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        scene.effects().indicateSuccess(burnerPos);
    }

    // ---- Cold Press and Culturing Crock -----------------------------------------------------------------------------

    public static void pressing(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary2/pressing", "Cold Pressing and Culturing");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos pressPos = util.grid().at(2, 1, 3);
        BlockPos crockPos = util.grid().at(8, 1, 3);
        Selection pressKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection crockKinetics = util.select().fromTo(8, 0, 3, 8, 1, 3);

        scene.idle(5);
        spin(scene, pressKinetics, pressPos);
        input(scene, pressPos, 0, item("olives", 3));
        running(scene, pressPos, 120, 100);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("The Cold Press turns on a shaft from below, 3 su per RPM, and needs no heat. 3 Olives make 250 mB of Olive Oil in 120 ticks; 3 Lemons, Oranges or Peaches make 250 mB of juice, and citrus also leaves a Citrus Zest.");
        scene.idle(130);
        clearItems(scene, pressPos);
        outputFluid(scene, pressPos, fluid("olive_oil", 250));
        machineState(scene, pressPos, State.IDLE);
        scene.effects().indicateSuccess(pressPos);
        scene.idle(60);

        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(pressPos))
            .text("Its tanks hold 2,000 mB each. 3 Soybeans and 250 mB of Water make Soy Milk, 3 Toasted Sesame make Sesame Oil. Pipes and Fluid Tanks move the fluids on; the juices and the milk can be bottled and drunk.");
        scene.idle(180);

        spin(scene, crockKinetics, crockPos);
        input(scene, crockPos, 0, item("lemon", 1));
        inputFluid(scene, crockPos, fluid("soy_milk", 250));
        running(scene, crockPos, 300, 100);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(crockPos))
            .text("The Culturing Crock is slower, 300 ticks a run, and takes up to 3 items and a 2,000 mB tank. A Lemon and 250 mB of Soy Milk curdle into 2 Tofu; Soy Sauce, Miso, Tempeh, Rice Vinegar and Natto are made here from Soybeans, Rice, Wheat, Salt and Water.");
        scene.idle(150);
        clearItems(scene, crockPos);
        inputFluid(scene, crockPos, fluid("soy_milk", 0));
        output(scene, crockPos, 0, item("tofu", 2));
        machineState(scene, crockPos, State.IDLE);
        scene.effects().indicateSuccess(crockPos);
        scene.idle(60);
        scene.markAsFinished();
    }

    // ---- Butcher's Block, Sausage Stuffer, BBQ Smoker ----------------------------------------------------------------

    public static void meat(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary2/meat", "Butchering, Sausages and Smoking");
        scene.configureBasePlate(0, 0, 15);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();

        BlockPos blockPos = util.grid().at(2, 1, 3);
        BlockPos stufferPos = util.grid().at(7, 1, 3);
        BlockPos smokerPos = util.grid().at(12, 1, 3);
        BlockPos burnerPos = util.grid().at(12, 1, 2);
        Selection blockKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection stufferKinetics = util.select().fromTo(7, 0, 3, 7, 1, 3);
        Selection smokerKinetics = util.select().fromTo(12, 0, 3, 12, 1, 3);

        burnerHeat(scene, burnerPos, HeatLevel.NONE);
        scene.idle(5);
        spin(scene, blockKinetics, blockPos);
        input(scene, blockPos, 0, item("minecraft:beef", 1));
        running(scene, blockPos, 100, 100);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(blockPos))
            .text("The Butcher's Block cuts raw meat in 100 ticks at 3 su per RPM: Beef into 2 Ground Beef, 2 Beef into a Brisket, a Porkchop into Ground Pork or Pork Belly, fish into Fillets. A stack in the filter slot on top picks the cut; it never gives back bones, leather or raw meat.");
        scene.idle(110);
        clearItems(scene, blockPos);
        output(scene, blockPos, 0, item("ground_beef", 2));
        machineState(scene, blockPos, State.IDLE);
        scene.effects().indicateSuccess(blockPos);
        scene.idle(30);
        scene.overlay().showText(150)
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(blockPos))
            .text("3 Bones and 250 mB of Water make 250 mB of Bone Stock in 200 ticks, the broth of the Soup Pot.");
        scene.idle(160);

        spin(scene, stufferKinetics, stufferPos);
        input(scene, stufferPos, 0, item("ground_pork", 1));
        input(scene, stufferPos, 1, item("sausage_casing", 1));
        input(scene, stufferPos, 2, item("salt", 1));
        running(scene, stufferPos, 100, 100);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(stufferPos))
            .text("The Sausage Stuffer fills a Sausage Casing: Ground Pork and Salt make 3 Raw Sausages, Ground Pork and Ground Beef make 3 Raw Bratwursts, Ground Beef and Paprika make 3 Raw Hot Dogs. The Butcher's Block cuts the casings from Dried Kelp.");
        scene.idle(110);
        clearItems(scene, stufferPos);
        output(scene, stufferPos, 0, item("raw_sausage", 3));
        machineState(scene, stufferPos, State.IDLE);
        scene.effects().indicateSuccess(stufferPos);
        scene.idle(60);

        spin(scene, smokerKinetics, smokerPos);
        input(scene, smokerPos, 0, item("pork_belly", 1));
        input(scene, smokerPos, 1, item("salt", 1));
        input(scene, smokerPos, 2, item("minecraft:charcoal", 1));
        machineState(scene, smokerPos, State.NEEDS_HEAT);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(smokerPos))
            .text("The BBQ Smoker, 4 su per RPM, only works with heat: a Kindled Blaze Burner or hotter against its back or above it. Every run burns one Charcoal.");
        scene.idle(180);
        kindle(scene, util, burnerPos);
        running(scene, smokerPos, 300, 100);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("Pork Belly, Salt and Charcoal smoke into 2 Bacon in 300 ticks. Sausages, Beef Jerky and smoked fish take as long, a Brisket with BBQ Rub 400 ticks.");
        scene.idle(110);
        clearItems(scene, smokerPos);
        output(scene, smokerPos, 0, item("bacon", 2));
        machineState(scene, smokerPos, State.IDLE);
        scene.effects().indicateSuccess(smokerPos);
        scene.idle(80);
        scene.markAsFinished();
    }

    // ---- Wok Station, Soup Pot, Griddle ------------------------------------------------------------------------------

    public static void wok(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary2/wok", "Stir Fry, Soups and the Griddle");
        scene.configureBasePlate(0, 0, 15);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();

        BlockPos wokPos = util.grid().at(2, 1, 3);
        BlockPos wokBurner = util.grid().at(2, 1, 2);
        BlockPos potPos = util.grid().at(7, 1, 3);
        BlockPos potBurner = util.grid().at(7, 1, 2);
        BlockPos griddlePos = util.grid().at(12, 1, 3);
        BlockPos griddleBurner = util.grid().at(12, 1, 2);
        Selection wokKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection potKinetics = util.select().fromTo(7, 0, 3, 7, 1, 3);
        Selection griddleKinetics = util.select().fromTo(12, 0, 3, 12, 1, 3);

        burnerHeat(scene, wokBurner, HeatLevel.NONE);
        burnerHeat(scene, potBurner, HeatLevel.NONE);
        burnerHeat(scene, griddleBurner, HeatLevel.NONE);
        scene.idle(5);
        spin(scene, wokKinetics, wokPos);
        input(scene, wokPos, 0, item("beef_strips", 1));
        input(scene, wokPos, 1, item("bell_pepper", 1));
        input(scene, wokPos, 2, item("stir_fry_sauce", 1));
        inputFluid(scene, wokPos, fluid("sesame_oil", 250));
        machineState(scene, wokPos, State.NEEDS_HEAT);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(wokPos))
            .text("The Wok Station, 4 su per RPM, needs a Kindled Blaze Burner or hotter and a tank of Sesame Oil: every stir fry uses 50 mB. It makes Beef, Chicken and Veggie Stir Fry, Teriyaki and Kung Pao Chicken, Chow Mein and Mapo Tofu in 100 ticks.");
        scene.idle(200);
        kindle(scene, util, wokBurner);
        running(scene, wokPos, 100, 100);
        scene.idle(110);
        clearItems(scene, wokPos);
        inputFluid(scene, wokPos, fluid("sesame_oil", 200));
        output(scene, wokPos, 0, item("beef_stir_fry", 1));
        machineState(scene, wokPos, State.IDLE);
        scene.effects().indicateSuccess(wokPos);
        scene.idle(40);

        spin(scene, potKinetics, potPos);
        input(scene, potPos, 0, item("minecraft:bowl", 1));
        input(scene, potPos, 1, item("tomato", 2));
        inputFluid(scene, potPos, fluid("minecraft:water", 250));
        machineState(scene, potPos, State.NEEDS_HEAT);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(potPos))
            .text("The Soup Pot, 3 su per RPM, simmers 7 soups and stews in 300 ticks: a Bowl, the ingredients and 250 mB of Water, Bone Stock or Milk. The Bowl is used up in the pot and handed back when you eat the soup.");
        scene.idle(200);
        kindle(scene, util, potBurner);
        running(scene, potPos, 300, 100);
        scene.idle(110);
        clearItems(scene, potPos);
        inputFluid(scene, potPos, fluid("minecraft:water", 0));
        output(scene, potPos, 0, item("tomato_soup", 1));
        machineState(scene, potPos, State.IDLE);
        scene.effects().indicateSuccess(potPos);
        scene.idle(40);

        spin(scene, griddleKinetics, griddlePos);
        input(scene, griddlePos, 0, item("minecraft:egg", 2));
        machineState(scene, griddlePos, State.NEEDS_HEAT);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(griddlePos))
            .text("The Griddle, 3 su per RPM and heated like the others, flips breakfast in 100 ticks: 2 Eggs make 2 Fried Eggs, Bread, Cheese and Butter a Grilled Cheese. Scrambled Eggs, Omelettes, Hash Browns, Quesadillas, Patties and grilled sausages come from here too.");
        scene.idle(60);
        kindle(scene, util, griddleBurner);
        running(scene, griddlePos, 100, 100);
        scene.idle(120);
        clearItems(scene, griddlePos);
        output(scene, griddlePos, 0, item("fried_eggs", 2));
        machineState(scene, griddlePos, State.IDLE);
        scene.effects().indicateSuccess(griddlePos);
        scene.idle(80);
        scene.markAsFinished();
    }

    // ---- Tortilla Press, Tandoor Oven, Steamer, Sushi Counter, Sandwich Station ----------------------------------------

    public static void world(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary2/world", "Tortillas, Tandoor, Sushi and Sandwiches");
        scene.configureBasePlate(0, 0, 15);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();

        BlockPos pressPos = util.grid().at(2, 1, 2);
        BlockPos tandoorPos = util.grid().at(7, 1, 2);
        BlockPos tandoorBurner = util.grid().at(7, 1, 1);
        BlockPos steamerPos = util.grid().at(12, 1, 2);
        BlockPos steamerBurner = util.grid().at(12, 1, 1);
        BlockPos sushiPos = util.grid().at(2, 1, 6);
        BlockPos sandwichPos = util.grid().at(7, 1, 6);
        Selection pressKinetics = util.select().fromTo(2, 0, 2, 2, 1, 2);
        Selection tandoorKinetics = util.select().fromTo(7, 0, 2, 7, 1, 2);
        Selection steamerKinetics = util.select().fromTo(12, 0, 2, 12, 1, 2);
        Selection sushiKinetics = util.select().fromTo(2, 0, 6, 2, 1, 6);
        Selection sandwichKinetics = util.select().fromTo(7, 0, 6, 7, 1, 6);

        burnerHeat(scene, tandoorBurner, HeatLevel.NONE);
        burnerHeat(scene, steamerBurner, HeatLevel.NONE);
        scene.idle(5);
        spin(scene, pressKinetics, pressPos);
        input(scene, pressPos, 0, item("corn_tortilla", 3));
        running(scene, pressPos, 100, 100);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("The Tortilla Press needs no heat, 3 su per RPM. 2 Wheat Flour and Salt press 4 Flour Tortillas, 2 Corn Masa and Salt 4 Corn Tortillas, and those become Taco Shells, Tostadas or 3 Tortilla Chips in 100 ticks. A Millstone grinds Corn Masa from a Corn Cob.");
        scene.idle(110);
        clearItems(scene, pressPos);
        output(scene, pressPos, 0, item("tortilla_chips", 3));
        machineState(scene, pressPos, State.IDLE);
        scene.effects().indicateSuccess(pressPos);
        scene.idle(30);

        spin(scene, tandoorKinetics, tandoorPos);
        input(scene, tandoorPos, 0, item("risen_dough", 1));
        input(scene, tandoorPos, 1, item("butter", 1));
        machineState(scene, tandoorPos, State.NEEDS_HEAT);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(tandoorPos))
            .text("The Tandoor Oven, 4 su per RPM, bakes with heat like the Brick Oven: Risen Dough and Butter make 2 Naan, Chicken Strips, Curry Powder and Tomato Sauce 2 Chicken Tikka, in 200 ticks. Kebabs, Samosas and Tandoori Fish are made here too.");
        scene.idle(60);
        kindle(scene, util, tandoorBurner);
        running(scene, tandoorPos, 200, 100);
        scene.idle(140);
        clearItems(scene, tandoorPos);
        output(scene, tandoorPos, 0, item("naan", 2));
        machineState(scene, tandoorPos, State.IDLE);
        scene.effects().indicateSuccess(tandoorPos);
        scene.idle(20);

        spin(scene, steamerKinetics, steamerPos);
        input(scene, steamerPos, 0, item("risen_dough", 1));
        input(scene, steamerPos, 1, item("ground_pork", 1));
        input(scene, steamerPos, 2, item("cabbage", 1));
        inputFluid(scene, steamerPos, fluid("minecraft:water", 100));
        machineState(scene, steamerPos, State.NEEDS_HEAT);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(steamerPos))
            .text("The Steamer, 3 su per RPM, is heated and has a 2,000 mB Water tank. Each 200-tick run uses 100 mB: Risen Dough, Ground Pork and Cabbage make 2 Pork Bao. Veggie Bao, Mantou, Siu Mai, Rice Rolls and steamed fish and eggs need it too.");
        scene.idle(60);
        kindle(scene, util, steamerBurner);
        running(scene, steamerPos, 200, 100);
        scene.idle(140);
        clearItems(scene, steamerPos);
        inputFluid(scene, steamerPos, fluid("minecraft:water", 0));
        output(scene, steamerPos, 0, item("pork_bao", 2));
        machineState(scene, steamerPos, State.IDLE);
        scene.effects().indicateSuccess(steamerPos);
        scene.idle(20);

        spin(scene, sushiKinetics, sushiPos);
        input(scene, sushiPos, 0, item("nori", 1));
        input(scene, sushiPos, 1, item("cooked_rice", 1));
        input(scene, sushiPos, 2, item("fish_fillet", 1));
        running(scene, sushiPos, 100, 100);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(sushiPos))
            .text("The Sushi Counter rolls with no heat, 2 su per RPM, 4 ingredients and 100 ticks a run: Nori, Cooked Rice and a Fish Fillet make 2 Salmon Maki. Nigiri, Onigiri, Temaki and the California Roll are rolled here; Nori is Dried Kelp dried in bulk with a fan.");
        scene.idle(110);
        clearItems(scene, sushiPos);
        output(scene, sushiPos, 0, item("salmon_maki", 2));
        machineState(scene, sushiPos, State.IDLE);
        scene.effects().indicateSuccess(sushiPos);
        scene.idle(20);

        spin(scene, sandwichKinetics, sandwichPos);
        input(scene, sandwichPos, 0, item("brioche", 1));
        input(scene, sandwichPos, 1, item("beef_patty", 1));
        input(scene, sandwichPos, 2, item("cheese", 1));
        input(scene, sandwichPos, 3, item("lettuce", 1));
        running(scene, sandwichPos, 60, 100);
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sandwichPos))
            .text("The Sandwich Station stacks in 60 ticks, 2 su per RPM: a Brioche, a Beef Patty, Cheese and Lettuce make a Cheeseburger, Bread, Bacon, Lettuce and Tomato a BLT. 25 plated meals, from tacos to bento boxes, are made from these dishes in the Plating Station.");
        scene.idle(80);
        clearItems(scene, sandwichPos);
        output(scene, sandwichPos, 0, item("cheeseburger", 1));
        machineState(scene, sandwichPos, State.IDLE);
        scene.effects().indicateSuccess(sandwichPos);
        scene.idle(150);
        scene.markAsFinished();
    }
}

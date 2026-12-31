package com.more_recipes.even_more_recipes.culinary.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.item;

import com.more_recipes.even_more_recipes.culinary2.orchard.FruitLeavesBlock;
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
 * The Culinary II Ponder scenes of the farm and the orchard. Numbers are copied by hand from {@code guide/systems/culinary-2.md}
 * ("Chat 1 / Chat 2 as built"): change them together. Structures: {@code tools/ponder/culinary2.py}. {@code %} in scene text is
 * {@code %%} in the source.
 */
public final class Culinary2FarmScenes {

    private Culinary2FarmScenes() {}

    // ---- Ten crops, berries, herbs, spices, Large Spice Rack, farm decor -----------------------------------------------

    public static void farm(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary2/farm", "Crops, Berries, Herbs and Spices");
        scene.configureBasePlate(0, 0, 13);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();

        BlockPos strawberryPos = util.grid().at(1, 2, 4);
        BlockPos blueberryPos = util.grid().at(2, 2, 4);
        BlockPos rackPos = util.grid().at(10, 2, 5);
        Selection field = util.select().fromTo(1, 1, 1, 10, 2, 2);
        Selection bushes = util.select().fromTo(1, 1, 4, 7, 2, 4);
        Selection rack = util.select().fromTo(10, 1, 4, 10, 2, 5);
        Selection decor = util.select().fromTo(1, 1, 7, 5, 1, 7);

        scene.idle(5);
        scene.world().showSection(field, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(2, 2, 1)))
            .text("Ten more crops grow on farmland like wheat, in four stages: Soybean, Ginger, Sesame, Bell Pepper, Eggplant, Cabbage, Spinach, Zucchini, Sweet Potato and Peanut. Ginger and Peanut grow at half speed.");
        scene.idle(180);

        scene.overlay().showControls(util.vector().topOf(util.grid().at(5, 2, 2)), Pointing.DOWN, 40)
            .rightClick().withItem(item("eggplant_seeds", 1));
        scene.idle(10);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(5, 2, 2)))
            .text("Farmers sell the seeds by level (Cabbage and Spinach first, Ginger and Sesame at level 5), the Wandering Trader sells Ginger and Sesame, and tall grass drops them rarely. Soybean, Ginger, Sesame, Sweet Potato and Peanut plant themselves.");
        scene.idle(200);

        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(util.grid().at(8, 2, 1)))
            .text("A ripe plant drops 2 to 4 of its produce when it plants itself, otherwise 1 to 3 produce and 1 to 2 seeds. A Crop Harvester, a Crop Planter and Create's Mechanical Harvester all work on them.");
        scene.idle(160);

        scene.world().showSection(bushes, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(strawberryPos), Pointing.DOWN, 40)
            .rightClick();
        scene.idle(10);
        scene.world().modifyBlock(strawberryPos, state -> state.setValue(BlockStateProperties.AGE_3, 1), false);
        scene.effects().indicateSuccess(strawberryPos);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(blueberryPos))
            .text("Plant Strawberry, Blueberry or Raspberry Cuttings on farmland or dirt. A right click on a ripe bush picks 2 to 3 berries (1 to 2 at age 2) and sets it back to age 1. Farmers sell the cuttings from level 4, and a broken bush drops berries and sometimes cuttings.");
        scene.idle(200);

        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(6, 2, 4)))
            .text("Basil, Mint, Rosemary and Thyme grow the same way but give herbs, not food: seasonings for the Spice Rack and the Pantry Cabinet.");
        scene.idle(180);

        scene.world().showSection(rack, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(rackPos), Pointing.DOWN, 40)
            .rightClick().withItem(item("paprika", 1));
        scene.idle(10);
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(rackPos))
            .text("A Millstone grinds Ginger and Bell Peppers into 2 Ginger Powder or 2 Paprika each, a Mixer turns Ginger Powder, Black Pepper and a Dandelion into Turmeric Powder, and a furnace toasts Sesame Seeds. The Large Spice Rack, 2 Spice Racks over 2 planks, holds 18 slots of spices and herbs.");
        scene.idle(220);

        scene.world().showSection(decor, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(3, 1, 7)))
            .text("Four farm blocks are only decoration: Compost Bin, Produce Crate, Garden Trough and Herb Planter. A Millstone grinds Soybeans and Sweet Potatoes into flour, and a Mixer makes Peanut Butter from Peanuts and Tahini from Toasted Sesame.");
        scene.idle(180);
        scene.markAsFinished();
    }

    // ---- The four fruit trees ----------------------------------------------------------------------------------------

    public static void orchard(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("culinary2/orchard", "The Fruit Trees");
        scene.configureBasePlate(0, 0, 13);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();

        BlockPos leafPos = util.grid().at(4, 5, 4);
        Selection trees = util.select().fromTo(1, 1, 1, 11, 6, 5).substract(util.select().position(4, 1, 4));
        Selection saplings = util.select().fromTo(5, 1, 6, 8, 2, 6);
        Selection decor = util.select().position(1, 1, 6).add(util.select().position(4, 1, 4)).add(util.select().position(11, 1, 6));

        scene.idle(5);
        scene.world().showSection(saplings, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(6, 2, 6)))
            .text("Lemon, Orange, Olive and Peach saplings grow into small trees like an oak. Farmers sell Olive and Peach saplings at level 4 and Lemon and Orange at level 5, the Wandering Trader sells Lemon and Orange, and their leaves drop one rarely.");
        scene.idle(200);

        scene.world().showSection(trees, Direction.DOWN);
        scene.idle(20);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(3, 6, 3)))
            .text("The leaves carry the fruit. An unripe leaf block ripens on a random tick, about 1 time in 8, and then shows its fruit. A ripe leaf block stops ticking until it is picked.");
        scene.idle(200);

        scene.overlay().showControls(util.vector().topOf(leafPos), Pointing.DOWN, 40).rightClick();
        scene.idle(10);
        scene.world().modifyBlock(leafPos, state -> state.setValue(FruitLeavesBlock.RIPE, false), false);
        scene.effects().indicateSuccess(leafPos);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(leafPos))
            .text("A right click on a ripe leaf block picks 1 to 2 fruit (1 to 3 Olives) and sets it back to unripe, so one tree gives fruit again and again. Breaking a ripe leaf block drops the fruit too, and shears or Silk Touch keep the leaves.");
        scene.idle(200);

        scene.world().showSection(decor, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(1, 1, 6)))
            .text("Lemons and Olives feed 1 hunger, Oranges and Peaches 3. A Cold Press turns them into oil and juice, the Kettle, Churn, Canning Line and drying fans into preserves. The Fruit Crate, Orchard Ladder and Picking Basket are only decoration.");
        scene.idle(200);
        scene.markAsFinished();
    }
}

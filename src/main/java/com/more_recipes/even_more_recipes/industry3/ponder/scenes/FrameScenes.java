package com.more_recipes.even_more_recipes.industry3.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry3.frame.FrameMachine;
import com.more_recipes.even_more_recipes.industry3.frame.FrameShape;
import com.more_recipes.even_more_recipes.industry3.frame.FrameTier;
import com.more_recipes.even_more_recipes.industry3.frame.Frames;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/**
 * Industry III scenes, one per framework shape. Structures: {@code tools/ponder/industry3.py}; text: inline literals
 * numbered by {@code tools/gen_ponder_lang.py}. Tower shows the Cracking Tower, Line the Coke Battery (with the Control
 * Console), Hall the Reverberatory Smelter. The numbers quoted in the text come from {@link FrameMachine}: Steel cap
 * 16, Compressed cap 32 (each Compressed body counts 4), Cast Iron cap 24 (counts 8), Titanium cap 24 (counts 6), Carbon Steel cap 20 (counts 12), at most 64 runs per cycle (96 Titanium, 128 Cast Iron, 192 Carbon Steel), a stalled machine vents after 10
 * seconds.
 */
public final class FrameScenes {

    private FrameScenes() {}

    private static final ResourceLocation INFRASTRUCTURE = id("infrastructure");

    /** Registers each scene on every controller and segment of its shape (plus the shared hatch and console). */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        for (FrameShape shape : FrameShape.values()) {
            List<ResourceLocation> items = new ArrayList<>();
            for (FrameMachine machine : FrameMachine.ALL) {
                if (machine.shape() != shape)
                    continue;
                {
                    items.add(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, machine.controllerId()));
                    for (FrameTier tier : FrameTier.values()) {
                        items.add(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, machine.bodyId(tier)));
                        items.add(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, machine.specialId(tier)));
                    }
                }
            }
            if (shape == FrameShape.LINE) {
                items.add(Frames.CONTROL_CONSOLE.getId());
                items.add(Frames.RELIEF_HATCH.getId());
            }
            var story = helper.forComponents(items);
            switch (shape) {
                case TOWER -> story.addStoryBoard("industry3_tower", FrameScenes::tower, INFRASTRUCTURE);
                case LINE -> story.addStoryBoard("industry3_line", FrameScenes::line, INFRASTRUCTURE);
                case HALL -> story.addStoryBoard("industry3_hall", FrameScenes::hall, INFRASTRUCTURE);
            }
        }
    }

    // ---- Tower ---------------------------------------------------------------------------------------------------

    public static void tower(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("industry3/tower", "Tower Multiblocks");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos controller = util.grid().at(2, 2, 2);
        Selection heat = util.select().position(2, 1, 2);
        Selection ctrl = util.select().position(controller);
        Selection bodies = util.select().fromTo(2, 3, 2, 2, 5, 2);
        Selection special = util.select().position(2, 6, 2);
        Selection hatch = util.select().position(2, 7, 2);
        Selection stack = util.select().fromTo(2, 8, 2, 2, 10, 2);

        scene.world().showSection(heat, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(ctrl, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(controller))
            .text("A tower multiblock is a Controller with segments stacked straight up on top of it. Here a Cracking Tower stands on a Blaze Burner, which sets the heat.");
        scene.idle(100);

        scene.world().showSection(bodies, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(2, 4, 2))
            .text("Every body segment adds throughput: more runs per cycle (up to 64) and bigger tanks. Add as many as you like, up to 16 Steel segments. Upgrade to Compressed (32 max, weight 4), Titanium (24 max, weight 6, up to 96 runs), Cast Iron (24 max, weight 8, up to 128 runs), Carbon Steel (20 max, weight 12, up to 192 runs) or Cryosteel (16 max, weight 16, up to 256 runs).");
        scene.idle(120);

        scene.world().showSection(special, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().centerOf(2, 6, 2))
            .text("A special segment, here the Catalyst Bed, unlocks the key recipes. Without it the tower only runs the basic ones.");
        scene.idle(120);

        scene.world().showSection(hatch, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(2, 7, 2))
            .text("A Relief Hatch joins the structure. If the output stays full for 10 seconds, the machine vents its output fluids instead of jamming for good.");
        scene.idle(120);

        scene.world().showSection(stack, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 9, 2))
            .text("A Smokestack column on the top of the tower adds draft. More draft makes the machine work faster.");
        scene.idle(120);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 5, 2))
            .text("The Compressed twins of the segments, made with Blazesteel, count 4 body segments each and lift the cap to 32 segments.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Line ----------------------------------------------------------------------------------------------------

    public static void line(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("industry3/line", "Line Multiblocks");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos controller = util.grid().at(2, 2, 1);
        Selection heat = util.select().position(2, 1, 1);
        Selection ctrl = util.select().position(controller);
        Selection chambers = util.select().fromTo(2, 2, 2, 2, 2, 5);
        Selection special = util.select().position(2, 2, 6);
        Selection hatch = util.select().position(2, 2, 7);
        Selection console = util.select().position(3, 2, 1);
        Selection lever = util.select().position(3, 3, 1);
        Selection stack = util.select().fromTo(2, 3, 1, 2, 5, 1);

        scene.world().showSection(heat, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(ctrl, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(controller))
            .text("A line multiblock grows in a straight line behind its Controller, away from the side the Controller faces. This Coke Battery replaces the fixed Coke Oven.");
        scene.idle(110);

        scene.world().showSection(chambers, Direction.NORTH);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(2, 2, 3))
            .text("Each Coke Chamber adds throughput and tank size. The line may be up to 16 Steel segments long, 32 Compressed, 24 Titanium or Cast Iron, or 20 Carbon Steel. Insulated Casing and Glass Roof can wrap it for free.");
        scene.idle(120);

        scene.world().showSection(special, Direction.NORTH);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().centerOf(2, 2, 6))
            .text("The Quench Car is the special segment: it unlocks the quenching recipes.");
        scene.idle(110);

        scene.world().showSection(hatch, Direction.NORTH);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(2, 2, 7))
            .text("The Relief Hatch at the end vents the output fluids when the machine has been stalled for 10 seconds.");
        scene.idle(110);

        scene.world().showSection(console, Direction.DOWN);
        scene.world().showSection(lever, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(3, 2, 1))
            .text("A Control Console against the Controller reads redstone. A signal of 1 to 14 slows the machine down, and 15 pauses it.");
        scene.idle(60);
        scene.world().toggleRedstonePower(lever);
        scene.idle(70);
        scene.world().toggleRedstonePower(lever);
        scene.idle(10);

        scene.world().showSection(stack, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 4, 1))
            .text("A Smokestack column above the Controller adds draft. The Controller also gives a comparator signal for how busy it is.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Hall ----------------------------------------------------------------------------------------------------

    public static void hall(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("industry3/hall", "Hall Multiblocks");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos controller = util.grid().at(3, 2, 3);
        Selection heat = util.select().position(3, 1, 3);
        Selection ctrl = util.select().position(controller);
        Selection hearths = util.select().fromTo(1, 2, 2, 5, 2, 4)
            .substract(util.select().position(controller));
        Selection special = util.select().position(3, 2, 1);
        Selection hatch = util.select().position(3, 2, 5);
        Selection stack = util.select().fromTo(3, 3, 3, 3, 5, 3);

        scene.world().showSection(heat, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(ctrl, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(controller))
            .text("A hall multiblock spreads over one flat layer, at the height of its Controller, in every direction. This is a Reverberatory Smelter.");
        scene.idle(110);

        scene.world().showSection(hearths, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(2, 2, 3))
            .text("Every Hearth that touches the structure adds throughput. Segments only count when they connect to the Controller, and a Steel hall is capped at 16 segments (32 Compressed, 24 Titanium or Cast Iron, 20 Carbon Steel).");
        scene.idle(120);

        scene.world().showSection(special, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().centerOf(3, 2, 1))
            .text("The Flux Hopper is the special segment. It unlocks the slag and flux recipes.");
        scene.idle(110);

        scene.world().showSection(hatch, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(3, 2, 5))
            .text("A Relief Hatch anywhere on the layer keeps a stalled hall from jamming.");
        scene.idle(110);

        scene.world().showSection(stack, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(3, 4, 3))
            .text("Put a Smokestack column on the Controller for draft. Compressed segments, made with Blazesteel, each count as 4 and raise the cap to 32.");
        scene.idle(120);
        scene.markAsFinished();
    }
}

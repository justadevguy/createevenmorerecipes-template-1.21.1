package com.more_recipes.even_more_recipes.extension.ponder.scenes;

import com.more_recipes.even_more_recipes.extension.ExtensionClutchBlock;
import com.more_recipes.even_more_recipes.extension.ExtensionGaugeBlock;
import com.more_recipes.even_more_recipes.extension.ponder.ExtensionPonderTags;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * The Extensions update's scenes: how an extension boosts the machine it touches, the Compressed Extension and the
 * Clutch with the Gauge. Structures: {@code tools/ponder/extensions.py} ({@code ponder/extensions/*.nbt}); text: inline
 * literals numbered by {@code tools/gen_ponder_lang.py}. Ponder runs no server logic, so the scenes set the kinetic
 * speeds and block states by hand. Numbers in the text are hand-copied from {@code ExtensionBlockEntity},
 * {@code CompressedExtensionBlockEntity}, {@code ExtensionClutchBlock} and {@code ExtensionGaugeBlockEntity}: change
 * them together.
 */
public final class ExtensionScenes {

    private ExtensionScenes() {}

    public static void basics(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("extensions/basics", "Boosting a Machine with an Extension");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos millPos = util.grid().at(2, 1, 2);
        BlockPos extensionPos = util.grid().at(3, 1, 2);
        Selection mill = util.select().position(2, 0, 2).add(util.select().position(millPos));
        Selection extension = util.select().position(extensionPos);
        Selection drive = util.select().position(4, 1, 2);
        Selection shaftLine = util.select().fromTo(3, 1, 2, 4, 1, 2);

        scene.idle(5);
        scene.world().showSection(mill, Direction.DOWN);
        scene.world().setKineticSpeed(mill, 32);
        scene.idle(20);
        scene.world().showSection(extension, Direction.WEST);
        scene.world().showSection(drive, Direction.WEST);
        scene.idle(15);
        scene.world().setKineticSpeed(shaftLine, 64);
        scene.world().setKineticSpeed(mill, 48);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(extensionPos))
            .text("An Extension bolts onto the side of a machine, with its shaft input on the back. Turning, it makes the machine it touches work faster. Every kind of machine has its own Extension.");
        scene.idle(120);

        scene.world().setKineticSpeed(shaftLine, 128);
        scene.world().setKineticSpeed(mill, 64);
        scene.effects().indicateSuccess(millPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(extensionPos))
            .text("The RPM sets the stage: below 128 RPM the machine runs 1.5 times as fast, from 128 RPM twice as fast and from 256 RPM three times. A Thermal Extension boosts 1.5 times more.");
        scene.idle(130);

        scene.world().setKineticSpeed(shaftLine, 256);
        scene.world().setKineticSpeed(mill, 96);
        scene.effects().indicateSuccess(millPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(extensionPos))
            .text("The Extension costs 2 / 4 / 6 stress per RPM in the same stages (a Thermal one twice that). Its boost multiplies with oil and cooling, but never past the machine's speed cap: x4 to start with.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(millPos))
            .text("Presses, Mixers, Millstones, Deployers, Saws, Drills, Crushing Wheels, Arms, Pumps and Crafters speed up. A Burner Bellows makes a heater's fuel last longer instead. Goggles on the Extension show the stage and the boost.");
        scene.idle(140);
        scene.markAsFinished();
    }

    public static void compressed(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("extensions/compressed", "One Shaft, Five Machines");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos corePos = util.grid().at(2, 1, 2);
        BlockPos westPos = util.grid().at(1, 1, 2);
        BlockPos eastPos = util.grid().at(3, 1, 2);
        BlockPos drillPos = util.grid().at(2, 1, 1);
        Selection core = util.select().position(corePos).add(util.select().position(2, 1, 3));
        Selection west = util.select().position(1, 0, 2).add(util.select().position(westPos));
        Selection east = util.select().position(3, 0, 2).add(util.select().position(eastPos));
        Selection drill = util.select().fromTo(1, 1, 1, 3, 1, 1);

        scene.idle(5);
        scene.world().showSection(core, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(corePos))
            .text("The Compressed Extension is a full block: one shaft drives up to five machines at once, one on each side except the shaft input.");
        scene.idle(120);

        scene.world().showSection(west, Direction.EAST);
        scene.world().showSection(east, Direction.WEST);
        scene.world().showSection(drill, Direction.SOUTH);
        scene.idle(10);
        scene.world().setKineticSpeed(west, 32);
        scene.world().setKineticSpeed(east, 32);
        scene.world().setKineticSpeed(drill, 32);
        scene.idle(20);
        scene.world().setKineticSpeed(core, 128);
        scene.world().setKineticSpeed(west, 64);
        scene.world().setKineticSpeed(east, 64);
        scene.world().setKineticSpeed(drill, 64);
        for (BlockPos machine : new BlockPos[] {westPos, eastPos, drillPos})
            scene.effects().indicateSuccess(machine);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(westPos))
            .text("Any mix of machines works. Each one gets the boost a plain Extension would give at this RPM: 1.5 times, twice or three times as fast, inside its own speed cap.");
        scene.idle(130);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(corePos))
            .text("The stress adds up: 1.5 / 3 / 4.5 per RPM for every machine it reaches, a quarter less than separate Extensions. The Thermal version boosts 1.5 times more for twice the stress. Encased Fans keep their own Fan Extension.");
        scene.idle(140);
        scene.markAsFinished();
    }

    public static void clutchGauge(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("extensions/clutch_gauge", "Switching and Reading Extensions");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos millPos = util.grid().at(2, 1, 2);
        BlockPos extensionPos = util.grid().at(3, 1, 2);
        BlockPos clutchPos = util.grid().at(3, 2, 2);
        BlockPos gaugePos = util.grid().at(2, 1, 1);
        Selection mill = util.select().position(2, 0, 2).add(util.select().position(millPos));
        Selection line = util.select().fromTo(3, 1, 2, 4, 1, 2);
        Selection clutch = util.select().position(clutchPos);
        Selection lever = util.select().position(3, 3, 2);
        Selection gauge = util.select().position(gaugePos);

        scene.idle(5);
        scene.world().showSection(mill, Direction.DOWN);
        scene.world().showSection(line, Direction.WEST);
        scene.world().setKineticSpeed(mill, 32);
        scene.world().setKineticSpeed(line, 256);
        scene.idle(20);
        scene.world().showSection(clutch, Direction.DOWN);
        scene.world().showSection(lever, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(clutchPos))
            .text("An Extension Clutch touching an Extension holds its stage down by redstone. Without a signal the Extension is disengaged: no boost, and no stress either, even at 256 RPM.");
        scene.idle(130);

        scene.world().toggleRedstonePower(lever.add(clutch));
        scene.world().modifyBlock(clutchPos, state -> state.setValue(ExtensionClutchBlock.STAGE, 3), false);
        scene.effects().indicateRedstone(clutchPos);
        scene.world().setKineticSpeed(mill, 96);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(clutchPos))
            .text("Signal 1 to 5 allows stage 1, 6 to 10 stage 2 and 11 to 15 stage 3, which is no limit. The lowest touching Clutch counts, and a Fan Extension or a Compressed Extension can be clutched too.");
        scene.idle(140);

        scene.world().showSection(gauge, Direction.SOUTH);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(gaugePos))
            .text("An Extension Gauge on the machine reads the boost for comparators: 5 for x1.5 up to 15 for x4.5. A Display Link can show it too.");
        scene.idle(140);

        scene.world().modifyBlock(gaugePos, state -> state.setValue(ExtensionGaugeBlock.POWERED, true), false);
        scene.effects().indicateRedstone(gaugePos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(gaugePos))
            .text("It also emits redstone while the machine's buffs add up to more than its speed cap. Then some of the boost is wasted, so lower the stage or leave a Heat Sink on the machine.");
        scene.idle(140);
        scene.markAsFinished();
    }
}

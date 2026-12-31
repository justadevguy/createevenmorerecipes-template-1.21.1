package com.more_recipes.even_more_recipes.logext.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.item;

import com.more_recipes.even_more_recipes.logext.LogExtLockBlock;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * The Logistics Extensions Ponder scenes. Numbers are copied by hand from {@code guide/systems/logistics-extensions.md}: change them
 * together. Structures: {@code tools/ponder/logext.py}. {@code %} in scene text is {@code %%} in the source.
 */
public final class LogExtScenes {

    private LogExtScenes() {}

    private static void lock(CreateSceneBuilder scene, BlockPos pos, boolean powered) {
        scene.world().modifyBlock(pos, state -> state.setValue(LogExtLockBlock.POWERED, powered), false);
    }

    // ---- Vault plates -----------------------------------------------------------------------------------------------

    public static void vault(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("logext/vault", "Vault Extensions");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos vault = util.grid().at(3, 1, 3);
        BlockPos lockPos = util.grid().at(4, 1, 3);
        Selection vaultOnly = util.select().position(vault);

        scene.idle(5);
        scene.world().showSection(vaultOnly, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vault))
            .text("Extension plates bolt flat onto a vault and change what it does. They need no kinetic power and work on any Item Vault, tier vault or Locked Vault.");
        scene.idle(120);

        scene.world().showSection(util.select().position(3, 2, 3), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(3, 2, 3))
            .text("A Vault Stack makes every slot hold 2, 4 or 8 times the usual stack size (I, II, III). The best one wins and they do not add up. Stacks above 99 are saved safely.");
        scene.idle(140);

        scene.world().showSection(util.select().position(2, 1, 3), Direction.EAST);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 1, 3))
            .text("A Vault Filter takes a ghost item: the vault then only takes in what passes. Empty means everything.");
        scene.idle(120);

        scene.world().showSection(util.select().position(lockPos), Direction.WEST);
        scene.idle(10);
        lock(scene, lockPos, true);
        scene.effects().indicateRedstone(lockPos);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(lockPos))
            .text("A Vault Lock closes the vault while it is powered: nothing can be taken out, but items can still go in.");
        scene.idle(120);
        lock(scene, lockPos, false);

        scene.world().showSection(util.select().position(3, 1, 2), Direction.SOUTH);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(3, 1, 2))
            .text("A Vault Magnet pulls dropped items into the vault from 3, 5 or 8 blocks away (I, II, III), up to 8 items every half second.");
        scene.idle(130);

        scene.world().showSection(util.select().position(3, 1, 4), Direction.NORTH);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(3, 1, 4))
            .text("A Vault Ledger counts the contents: a Display Link shows the 8 biggest kinds and a Comparator reads how full the vault is.");
        scene.idle(130);

        scene.world().showSection(util.select().fromTo(6, 1, 3, 8, 1, 3), Direction.DOWN);
        scene.world().showSection(util.select().position(8, 1, 2), Direction.SOUTH);
        scene.idle(15);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(7, 1, 3))
            .text("More plates: Overflow passes what does not fit to the inventory in front, Void destroys a chosen item when the vault is full, Label draws the main item and its count, Tidy sorts on a redstone pulse and Ejector pushes one kind out a second.");
        scene.idle(210);
    }

    // ---- Stock Link plates ------------------------------------------------------------------------------------------

    public static void link(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("logext/link", "Stock Link Extensions");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();

        BlockPos link = util.grid().at(3, 2, 3);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(3, 1, 3, 3, 2, 3), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(link))
            .text("Plates on a Stock Link, Priority Link or Reserve Link decide what its packager offers and sends to the network.");
        scene.idle(120);

        scene.world().showSection(util.select().position(2, 2, 3), Direction.EAST);
        scene.world().showSection(util.select().position(4, 2, 3), Direction.WEST);
        scene.idle(15);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 2, 3))
            .text("Link Filter answers only for the ghost items. Link Reserve keeps 8 to 512 of every item unrequestable (scroll it).");
        scene.idle(170);

        scene.world().showSection(util.select().position(3, 2, 4), Direction.NORTH);
        scene.world().showSection(util.select().position(3, 3, 3), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(3, 3, 3))
            .text("Link Gate answers nothing while powered. Link Quota caps the items sent per minute (16 to 1024). A request may show a second late in a Stock Keeper.");
        scene.idle(180);

        scene.world().showSection(util.select().position(3, 2, 2), Direction.SOUTH);
        scene.idle(15);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().centerOf(3, 2, 2))
            .text("Link Alarm gives redstone while the packager holds less than 16 to 1024 of its filtered item. Link Ledger and Link Address count sent items and answer only matching addresses.");
        scene.idle(180);
    }

    // ---- Factory Gauge plates ---------------------------------------------------------------------------------------

    public static void gauge(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("logext/gauge", "Factory Gauge Extensions");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();

        BlockPos gate = util.grid().at(2, 1, 3);
        scene.idle(5);
        scene.world().showSection(util.select().position(3, 1, 3), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(3, 1, 3))
            .text("A plate beside a Factory Gauge (also the Advanced and Parallel gauges) acts on every panel of that gauge block.");
        scene.idle(120);

        scene.world().showSection(util.select().position(gate), Direction.EAST);
        scene.idle(10);
        lock(scene, gate, true);
        scene.effects().indicateRedstone(gate);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(gate))
            .text("Gauge Gate pauses all requests while powered. Stock is still checked, so the light and outputs stay right.");
        scene.idle(150);
        lock(scene, gate, false);

        scene.world().showSection(util.select().position(4, 1, 3), Direction.WEST);
        scene.world().showSection(util.select().position(3, 1, 2), Direction.SOUTH);
        scene.idle(15);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(4, 1, 3))
            .text("Gauge Eco checks stock only every 1 to 10 seconds while the target is covered. Gauge Dial sets the target from a redstone signal: signal times the full value divided by 15.");
        scene.idle(200);

        scene.world().showSection(util.select().position(3, 1, 4), Direction.NORTH);
        scene.idle(10);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().centerOf(3, 1, 4))
            .text("Gauge Output gives redstone while the chosen state holds: satisfied, short or requesting.");
        scene.idle(170);

        scene.world().showSection(util.select().position(3, 2, 3), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(3, 2, 3))
            .text("Gauge Guard holds one panel back when too many items (16 to 1024) are already promised or its target inventory is full. Gauge Ledger counts requests and Gauge Priority makes a gauge claim stock first.");
        scene.idle(200);
    }

    // ---- Compressed Hub and Readout Gauge ---------------------------------------------------------------------------

    public static void hub(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("logext/hub", "The Compressed Hub");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();

        BlockPos hub = util.grid().at(3, 2, 3);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(3, 1, 2, 4, 2, 3), Direction.DOWN);
        scene.world().showSection(util.select().position(3, 1, 3), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(hub))
            .text("The Compressed Hub is a cube that serves up to 5 touching hosts of any kind: vaults, Stock Links and Factory Gauges.");
        scene.idle(140);

        scene.world().modifyBlock(hub, state -> state.setValue(LogExtLockBlock.POWERED, true), false);
        scene.effects().indicateRedstone(hub);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(hub))
            .text("While it is shut (powered, or the other way round when scrolled) the vault gives nothing out, the link answers nothing and the gauge sends no requests. A Comparator reads 3 per host.");
        scene.idle(200);
        scene.world().modifyBlock(hub, state -> state.setValue(LogExtLockBlock.POWERED, false), false);

        scene.world().showSection(util.select().position(2, 2, 3), Direction.EAST);
        scene.idle(10);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().centerOf(2, 2, 3))
            .text("An Extension Readout Gauge is a comparator for any host: a vault gives its fill, a link the kinds it offers (15 for 15 or more), a gauge its satisfied panels.");
        scene.idle(180);
    }

    // ---- Extension Copier and the Extension Rack decor --------------------------------------------------------------

    public static void copier(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("logext/copier", "Extension Copier and Rack");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos first = util.grid().at(2, 2, 3);
        BlockPos second = util.grid().at(6, 2, 3);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(2, 1, 3, 2, 2, 3), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(6, 1, 3, 6, 2, 3), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showControls(util.vector().topOf(first), Pointing.DOWN, 40).rightClick().withItem(item("extension_copier", 1));
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(first))
            .text("Use the Extension Copier on an extension to copy its settings: ghost filters and scroll values.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().topOf(second), Pointing.DOWN, 40).rightClick().withItem(item("extension_copier", 1));
        scene.idle(10);
        scene.effects().indicateSuccess(second);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(second))
            .text("Use it on another extension of the same kind to paste the settings onto it.");
        scene.idle(140);

        scene.world().showSection(util.select().fromTo(1, 1, 6, 8, 1, 6), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(4, 1, 6))
            .text("The Extension Rack is eight decor blocks in logistics blue: Casing, Plating, Panel, Grate, Vent, Lamp, Pillar and Cabinet. Cut them from the Casing at a Stonecutter.");
        scene.idle(170);
    }
}

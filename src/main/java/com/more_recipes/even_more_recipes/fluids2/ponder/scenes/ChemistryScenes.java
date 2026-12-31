package com.more_recipes.even_more_recipes.fluids2.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.Chem2SceneKit.clearDepot;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.Chem2SceneKit.clientData;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.Chem2SceneKit.depotItem;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.Chem2SceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.Chem2SceneKit.item;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.Chem2SceneKit.kettleInput;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.Chem2SceneKit.kettleRun;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.Chem2SceneKit.lineSide;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.Chem2SceneKit.plate;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.Chem2SceneKit.pressSpeed;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.Chem2SceneKit.pressStroke;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.Chem2SceneKit.putItems;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.Chem2SceneKit.putTank;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.Chem2SceneKit.tank;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.Chem2SceneKit.towerState;

import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids2.dewar.DewarBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.hydraulics.AccumulatorBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.hydraulics.HydraulicLineBlock.Connection;
import com.more_recipes.even_more_recipes.fluids2.hydraulics.PowerUnitBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.mending.MendingBathBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.nitrator.NitratorBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.pharmacy.PharmacyReactorBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.soulstill.SoulStillBlockEntity;
import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Fluid Expansion II chemistry and hydraulics scenes: the Nitrator on a Cold Plate, the Soul Still and Mending Bath,
 * the Pharmacy Reactor, noble gases and Neon Tubes, and power through a Hydraulic Line. Structures:
 * {@code tools/ponder/fluids2_chemistry.py} ({@code ponder/fluids2/<name>.nbt}). Ponder runs no server logic, so every
 * run, fill and network state is set by hand (see {@link Chem2SceneKit}). Every {@code .text(...)} call has to stay in a
 * scene method: {@code tools/gen_ponder_lang.py} numbers them in source order and writes the lang keys.
 */
public final class ChemistryScenes {

    private ChemistryScenes() {}

    // ---- Nitrator and Cold Plate -------------------------------------------------------------------------------------

    public static void nitratorCold(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids2/nitrator_cold", "Nitrating in the Cold");
        scene.configureBasePlate(0, 0, 8);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos nitratorPos = util.grid().at(3, 1, 3);
        BlockPos platePos = util.grid().at(4, 1, 3);
        BlockPos coolantTank = util.grid().at(6, 1, 3);
        BlockPos nitricTank = util.grid().at(1, 1, 3);
        BlockPos glycerinTank = util.grid().at(3, 1, 1);
        BlockPos sulfuricTank = util.grid().at(3, 1, 5);
        Selection machine = util.select().fromTo(3, 1, 3, 3, 2, 3);
        Selection inputs = util.select().fromTo(1, 1, 3, 2, 1, 3)
            .add(util.select().fromTo(3, 1, 1, 3, 1, 2))
            .add(util.select().fromTo(3, 1, 4, 3, 1, 5));
        Selection coolantRig = util.select().fromTo(4, 1, 3, 6, 1, 3);

        scene.idle(5);
        scene.world().showSection(machine, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(nitratorPos))
            .text("The Nitrator is a Kettle of Steel and a Chemical Mechanism, turned by a shaft on its top. It needs at least 16 RPM, uses 8 SU per RPM and mixes up to three fluids: a recipe takes 600 ticks (30 s) at 64 RPM.");
        scene.idle(140);

        tank(scene, nitricTank, fluid("nitric_acid", 4000));
        tank(scene, glycerinTank, fluid("glycerin", 4000));
        tank(scene, sulfuricTank, fluid("sulfuric_acid", 4000));
        scene.world().showSection(inputs, Direction.DOWN);
        scene.idle(10);
        clientData(scene, nitratorPos, NitratorBlockEntity.class, (tag, registries) -> {
            kettleInput(tag, registries, 0, fluid("glycerin", 500));
            kettleInput(tag, registries, 1, fluid("nitric_acid", 500));
            kettleInput(tag, registries, 2, fluid("sulfuric_acid", 500));
            kettleRun(tag, false, true);
        });
        scene.world().setKineticSpeed(machine, 64);
        scene.effects().rotationSpeedIndicator(nitratorPos);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(nitratorPos, Direction.NORTH))
            .text("Nitration must be kept cold. With no Cold Plate beside the Nitrator it will not start, and its goggles say Too warm.");
        scene.idle(140);

        scene.world().showSection(coolantRig, Direction.DOWN);
        tank(scene, coolantTank, fluid("coolant", 4000));
        plate(scene, platePos, ColdLevel.CHILLED, fluid("coolant", 2000));
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().blockSurface(platePos, Direction.NORTH))
            .text("A Chilled Cold Plate on any of its six sides is enough. Feed the plate Coolant or Antifreeze: it uses 10 mB per 20 ticks, only while the Nitrator asks for cold, and gives back Spent Coolant.");
        scene.idle(150);

        clientData(scene, nitratorPos, NitratorBlockEntity.class, (tag, registries) -> {
            kettleInput(tag, registries, 0, fluid("glycerin", 250));
            kettleInput(tag, registries, 1, fluid("nitric_acid", 250));
            kettleInput(tag, registries, 2, fluid("sulfuric_acid", 250));
            putTank(tag, registries, "Output", 4000, fluid("nitroglycerin", 500));
            kettleRun(tag, true, false);
        });
        scene.effects().indicateSuccess(nitratorPos);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(nitratorPos))
            .text("Cold, it runs: 250 mB each of Glycerin, Nitric Acid and Sulfuric Acid make 500 mB of Nitroglycerin.");
        scene.idle(140);

        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(nitratorPos, Direction.WEST))
            .text("The same machine also makes Nitrogen Tetroxide (250 mB Nitric Acid and 500 mB Sulfur Dioxide give 250 mB) and Nitrocellulose (250 mB Cellulose Pulp and 250 mB Nitric Acid give 2). Both take 600 ticks and the same cold.");
        scene.idle(160);
        scene.markAsFinished();
    }

    // ---- Soul Still and Mending Bath ---------------------------------------------------------------------------------

    public static void soulMending(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids2/soul_mending", "Soul Oil and the Mending Bath");
        scene.configureBasePlate(0, 0, 12);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(3, 1, 3);
        BlockPos stillPos = util.grid().at(3, 2, 3);
        BlockPos oilTank = util.grid().at(5, 2, 3);
        BlockPos bathPos = util.grid().at(8, 1, 3);
        BlockPos xpTank = util.grid().at(10, 1, 3);
        Selection depot = util.select().position(8, 1, 4);
        Selection still = util.select().fromTo(3, 1, 3, 3, 2, 3);
        Selection oilOut = util.select().fromTo(4, 2, 3, 5, 2, 3).add(util.select().position(5, 1, 3));
        Selection bath = util.select().fromTo(8, 1, 3, 8, 1, 4);
        Selection xpRig = util.select().fromTo(9, 1, 3, 10, 1, 3);

        ItemStack worn = new ItemStack(Items.IRON_PICKAXE);
        worn.setDamageValue(200);

        scene.idle(5);
        scene.world().showSection(still, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(stillPos))
            .text("The Soul Still is a Kettle that needs no shaft: stand it on a Blaze Burner that is at least heated and it runs on its own. The Compressed Soul Still is 4 times as fast.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().topOf(stillPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.SOUL_SAND));
        scene.idle(10);
        clientData(scene, stillPos, SoulStillBlockEntity.class, (tag, registries) -> {
            putItems(tag, registries, "InputItems", 4, new ItemStack(Items.SOUL_SAND, 4));
            kettleRun(tag, true, false);
        });
        scene.effects().indicateSuccess(stillPos);
        scene.idle(20);
        scene.world().showSection(oilOut, Direction.DOWN);
        tank(scene, oilTank, fluid("soul_oil", 1000));
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(oilTank))
            .text("One Soul Sand or Soul Soil gives 250 mB of Soul Oil and leaves Sand or Dirt, in 400 ticks. Chorus Juice (1,000 mB) is distilled in 600 ticks into 200 mB of Ender Vapor and a Popped Chorus Fruit.");
        scene.idle(150);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(oilTank, Direction.NORTH))
            .text("Soul Oil is a fuel for a Blaze Burner (100 mB lasts 1,800 ticks) and fills the Soul Oil Lantern: light 10, 4,000 mB, 1 mB per 10 s.");
        scene.idle(140);

        scene.world().showSection(bath, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(xpRig, Direction.DOWN);
        tank(scene, xpTank, fluid("liquid_experience", 4000));
        clientData(scene, bathPos, MendingBathBlockEntity.class, (tag, registries) -> {
            putTank(tag, registries, "Tank", 4000, fluid("liquid_experience", 2000));
            tag.putBoolean("Working", false);
        });
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bathPos))
            .text("The Mending Bath repairs a damaged item, one at a time, with Liquid Experience from its 4,000 mB tank. It needs no shaft and no heat.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().topOf(bathPos), Pointing.DOWN, 40).rightClick().withItem(worn);
        scene.idle(10);
        clientData(scene, bathPos, MendingBathBlockEntity.class, (tag, registries) -> {
            putItems(tag, registries, "Work", 1, worn);
            tag.putBoolean("Working", true);
        });
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(bathPos, Direction.NORTH))
            .text("It spends 5 mB per point of durability and mends 10 durability every 2 ticks: 100 durability per second. Enchantments stay.");
        scene.idle(150);

        clientData(scene, bathPos, MendingBathBlockEntity.class, (tag, registries) -> {
            putItems(tag, registries, "Work", 1);
            putTank(tag, registries, "Tank", 4000, fluid("liquid_experience", 1000));
            tag.putBoolean("Working", false);
        });
        depotItem(scene, depot, new ItemStack(Items.IRON_PICKAXE));
        scene.effects().indicateSuccess(bathPos);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(8, 1, 4)))
            .text("The mended item comes out of the front. Top the tank up with a pipe, or by hand: an Experience Bottle gives 70 mB (and leaves a Glass Bottle), an Experience Nugget 30 mB.");
        scene.idle(160);
        clearDepot(scene, depot);
        scene.markAsFinished();
    }

    // ---- Pharmacy Reactor --------------------------------------------------------------------------------------------

    public static void pharmacy(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids2/pharmacy", "The Pharmacy Reactor");
        scene.configureBasePlate(0, 0, 8);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos reactorPos = util.grid().at(3, 1, 3);
        BlockPos antisepticTank = util.grid().at(1, 1, 3);
        BlockPos salveTank = util.grid().at(3, 1, 5);
        Selection machine = util.select().fromTo(3, 1, 3, 3, 2, 3);
        Selection antisepticRig = util.select().fromTo(1, 1, 3, 2, 1, 3);
        Selection salveRig = util.select().fromTo(3, 1, 4, 3, 1, 5);

        scene.idle(5);
        scene.world().showSection(machine, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(reactorPos))
            .text("The Pharmacy Reactor is a Kettle for medicines: a shaft on its top, at least 16 RPM, 8 SU per RPM, no heat. It has 2 fluid inputs and 4 item slots in and out. The Compressed one is 4 times as fast.");
        scene.idle(140);

        tank(scene, antisepticTank, fluid("antiseptic", 4000));
        scene.world().showSection(antisepticRig, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(reactorPos), Pointing.DOWN, 40).rightClick()
            .withItem(item("canvas", 1));
        scene.idle(10);
        scene.world().setKineticSpeed(machine, 64);
        clientData(scene, reactorPos, PharmacyReactorBlockEntity.class, (tag, registries) -> {
            kettleInput(tag, registries, 0, fluid("antiseptic", 500));
            putItems(tag, registries, "InputItems", 4, item("canvas", 4));
            kettleRun(tag, true, false);
        });
        scene.effects().rotationSpeedIndicator(reactorPos);
        scene.idle(20);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(reactorPos, Direction.NORTH))
            .text("A Bandage is 50 mB of Antiseptic and a piece of Canvas, 100 ticks. The Vials and Shots take a Glass Bottle and 100 mB of their fluid.");
        scene.idle(140);

        clientData(scene, reactorPos, PharmacyReactorBlockEntity.class, (tag, registries) -> {
            kettleInput(tag, registries, 0, fluid("antiseptic", 0));
            kettleRun(tag, false, false);
            putItems(tag, registries, "InputItems", 4);
            putItems(tag, registries, "Items", 4, item("bandage", 2), item("antidote_vial", 1), item("stim_shot", 1));
        });
        scene.world().setKineticSpeed(machine, 0);
        scene.idle(10);
        tank(scene, salveTank, fluid("healing_salve", 4000));
        scene.world().showSection(salveRig, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(reactorPos), Pointing.DOWN, 40).rightClick()
            .withItem(item("bandage", 2));
        scene.idle(10);
        scene.world().setKineticSpeed(machine, 64);
        clientData(scene, reactorPos, PharmacyReactorBlockEntity.class, (tag, registries) -> {
            kettleInput(tag, registries, 1, fluid("healing_salve", 500));
            putItems(tag, registries, "InputItems", 4, item("bandage", 2), item("antidote_vial", 1), item("stim_shot", 1));
            putItems(tag, registries, "Items", 4);
            kettleRun(tag, true, false);
        });
        scene.idle(20);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(reactorPos, Direction.EAST))
            .text("A Medkit is 2 Bandages, an Antidote Vial, a Stim Shot and 100 mB of Healing Salve, 300 ticks. It has 6 uses, gives Regeneration IV for 5 s and cleanses, takes 3 s to use and stacks to 1.");
        scene.idle(160);

        clientData(scene, reactorPos, PharmacyReactorBlockEntity.class, (tag, registries) -> {
            kettleInput(tag, registries, 1, fluid("healing_salve", 400));
            putItems(tag, registries, "InputItems", 4);
            putItems(tag, registries, "Items", 4, item("medkit", 1));
            kettleRun(tag, false, false);
        });
        scene.world().setKineticSpeed(machine, 0);
        scene.effects().indicateSuccess(reactorPos);
        scene.idle(10);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(reactorPos, Direction.WEST))
            .text("The fluids come from the same reactor, 500 mB each: Healing Salve is Plant Oil 250 and Honey 250 with a Glistering Melon Slice; Antidote is Charcoal with Saline Solution 250 and Milk 250; Stimulant is Coffee 250 and Ammonia 250 with a Glistering Melon Slice; Tonic is Mineral Water 250, Honey 250 and Antidote 250.");
        scene.idle(170);

        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(reactorPos))
            .text("Bandage: Regeneration II for 7.5 s, cures Slowness. Antidote Vial: cures Poison, Wither, Nausea and Hunger. Stim Shot: Speed II for 20 s and Regeneration I for 10 s, then Weakness for 10 s. Tonic Flask: Absorption I and Regeneration I for 30 s.");
        scene.idle(170);
        scene.markAsFinished();
    }

    // ---- Noble gases and Neon Tubes ----------------------------------------------------------------------------------

    public static void nobleNeon(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids2/noble_neon", "Noble Gases and Neon Tubes");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.5f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos platePos = util.grid().at(3, 1, 3);
        BlockPos coolantTank = util.grid().at(1, 1, 3);
        BlockPos baseSel = util.grid().at(3, 2, 3);
        BlockPos feedTank = util.grid().at(3, 2, 5);
        BlockPos neonTank = util.grid().at(5, 4, 3);
        BlockPos kryptonTank = util.grid().at(6, 6, 3);
        BlockPos xenonTank = util.grid().at(7, 8, 3);
        BlockPos dewarPos = util.grid().at(8, 10, 3);
        Selection plateRig = util.select().fromTo(1, 1, 3, 3, 1, 3);
        Selection columnBase = util.select().fromTo(3, 2, 3, 3, 2, 3);
        Selection segments = util.select().fromTo(3, 3, 3, 3, 10, 3);
        Selection feed = util.select().fromTo(3, 1, 5, 3, 2, 5).add(util.select().position(3, 2, 4));
        Selection neonOut = util.select().fromTo(4, 4, 3, 5, 4, 3).add(util.select().fromTo(5, 1, 3, 5, 3, 3));
        Selection kryptonOut = util.select().fromTo(4, 6, 3, 6, 6, 3).add(util.select().fromTo(6, 1, 3, 6, 5, 3));
        Selection xenonOut = util.select().fromTo(4, 8, 3, 7, 8, 3).add(util.select().fromTo(7, 1, 3, 7, 7, 3));
        Selection dewarOut = util.select().fromTo(4, 10, 3, 8, 10, 3).add(util.select().fromTo(8, 1, 3, 8, 9, 3));
        Selection tubes = util.select().fromTo(5, 1, 1, 9, 1, 1);

        scene.idle(5);
        scene.world().showSection(plateRig, Direction.DOWN);
        tank(scene, coolantTank, fluid("liquid_nitrogen", 4000));
        plate(scene, platePos, ColdLevel.CRYOGENIC, fluid("liquid_nitrogen", 2000));
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().blockSurface(platePos, Direction.NORTH))
            .text("Noble gases come out of cooled Argon. Liquid Nitrogen makes a Cold Plate Cryogenic, Liquid Helium Absolute, and the plate gives back 40 mB of Nitrogen or Helium.");
        scene.idle(140);

        scene.world().showSection(columnBase, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(feed, Direction.NORTH);
        tank(scene, feedTank, fluid("argon", 4000));
        scene.idle(5);
        scene.world().showSection(segments, Direction.DOWN);
        towerState(scene, columnBase, 8, true);
        tank(scene, feedTank, fluid("argon", 4000));
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(baseSel, Direction.EAST))
            .text("The Noble Gas Column needs all 8 levels and a Cryogenic plate under or beside its base. It takes 2,000 mB of Argon and splits it by boiling point in 300 ticks.");
        scene.idle(150);

        scene.world().showSection(neonOut, Direction.WEST);
        scene.idle(4);
        scene.world().showSection(kryptonOut, Direction.WEST);
        scene.idle(4);
        scene.world().showSection(xenonOut, Direction.WEST);
        scene.idle(4);
        tank(scene, neonTank, fluid("neon", 150));
        tank(scene, kryptonTank, fluid("krypton", 80));
        tank(scene, xenonTank, fluid("xenon", 40));
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(kryptonTank))
            .text("Level 2 gives 150 mB of Neon, level 4 gives 80 mB of Krypton and level 6 gives 40 mB of Xenon. Level 8 gives 1,500 mB of the Argon back.");
        scene.idle(160);

        scene.world().showSection(dewarOut, Direction.WEST);
        scene.idle(10);
        scene.world().modifyBlockEntity(dewarPos, DewarBlockEntity.class, be -> be.tank().setFluid(fluid("argon", 1500)));
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(dewarPos))
            .text("The returned Argon can go into a Cryo Dewar: 32,000 mB per block (128,000 for the Compressed one), 1x1 up to 3x3 and up to 4 high, for gases and cryogenic liquids only.");
        scene.idle(160);

        scene.world().showSection(tubes, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(util.grid().at(5, 1, 1)))
            .text("Glass is blown into 4 Glass Tubes (superheated, 80 ticks). A Spout fills a tube with 100 mB of Neon for a white Neon Tube, 100 mB of Krypton for a Krypton Tube or 100 mB of Xenon for a Xenon Tube. A white tube and a dye make a coloured one: 18 in all.");
        scene.idle(170);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(8, 1, 1)))
            .text("A tube gives light 12, has no collision and joins other tubes and solid faces on its sides, so it runs along walls and ceilings.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Hydraulics --------------------------------------------------------------------------------------------------

    public static void hydraulicLine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids2/hydraulic_line", "Power through a Line");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos unitPos = util.grid().at(3, 1, 3);
        BlockPos motorPos = util.grid().at(6, 1, 3);
        BlockPos accumulatorPos = util.grid().at(5, 1, 2);
        BlockPos junctionPos = util.grid().at(5, 1, 3);
        BlockPos branchPos = util.grid().at(5, 1, 4);
        BlockPos pressPos = util.grid().at(6, 3, 5);
        Selection depot = util.select().position(6, 1, 5);
        Selection driveRig = util.select().fromTo(1, 1, 3, 3, 1, 3);
        Selection mainLines = util.select().fromTo(4, 1, 3, 5, 1, 3);
        Selection motorRig = util.select().fromTo(6, 1, 3, 8, 1, 3);
        Selection pressRig = util.select().fromTo(5, 1, 4, 5, 1, 5)
            .add(util.select().fromTo(5, 2, 5, 5, 3, 5))
            .add(util.select().position(6, 1, 5))
            .add(util.select().position(6, 3, 5));
        Selection accumulator = util.select().position(5, 1, 2);

        scene.idle(5);
        scene.world().showSection(driveRig, Direction.DOWN);
        scene.world().modifyBlockEntity(unitPos, PowerUnitBlockEntity.class,
            be -> be.tank().setFluid(fluid("hydraulic_fluid", 2000)));
        scene.idle(10);
        scene.world().setKineticSpeed(driveRig, 16);
        scene.effects().rotationSpeedIndicator(unitPos);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(unitPos))
            .text("The Hydraulic Power Unit takes shaft rotation and turns it into drive for its network. It uses 24 SU per RPM (48 for Steel) and burns 1 mB of Hydraulic Fluid from its 2,000 mB tank per 600 ticks of work, or per 3,000 with Synthetic Hydraulic Fluid.");
        scene.idle(150);

        scene.world().showSection(mainLines, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(motorRig, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(motorRig, 16);
        scene.effects().rotationSpeedIndicator(util.grid().at(8, 1, 3));
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(junctionPos))
            .text("Hydraulic Lines carry no fluid. Every line and machine that touches makes one network, up to 64 blocks of Cast Iron line or 160 of Steel, and the Hydraulic Motor at the far end turns at the speed of the Unit.");
        scene.idle(160);

        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(motorPos))
            .text("Lines lose a little: efficiency is 85%% for Cast Iron and 92%% for Steel, minus 1%% per 16 blocks of line from the nearest Unit, plus 3%% with Synthetic. Two Cast Iron lines give 20.4 SU per RPM of the Unit's 24. The Motor's scroll value sets a ratio of 1/2, 1 or 2, up to 128 RPM (256 for Steel).");
        scene.idle(170);

        scene.world().showSection(pressRig, Direction.DOWN);
        pressSpeed(scene, pressPos, 48, true);
        depotItem(scene, depot, new ItemStack(Items.IRON_INGOT));
        scene.idle(15);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(pressPos, Direction.NORTH))
            .text("A machine joins through at least one line. The Hydrostatic Press has no shaft: it runs Create's pressing and basin packing recipes from the network, at 3 times the network's press speed (6 times for the Compressed one), and counts as 20 SU per RPM.");
        scene.idle(10);
        pressStroke(scene, pressPos);
        scene.idle(30);
        depotItem(scene, depot, item("create:iron_sheet", 1));
        scene.idle(120);

        scene.overlay().showControls(util.vector().blockSurface(junctionPos, Direction.SOUTH), Pointing.RIGHT, 40).rightClick()
            .withItem(AllItems.WRENCH.asStack());
        scene.idle(10);
        lineSide(scene, junctionPos, Direction.SOUTH, Connection.CUT);
        lineSide(scene, branchPos, Direction.NORTH, Connection.NONE);
        pressSpeed(scene, pressPos, 0, false);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(junctionPos, Direction.SOUTH))
            .text("A Wrench on a side of a line cuts it, and a second click joins it again. Cut off, the press is on a network of its own and has no drive.");
        scene.idle(160);

        scene.overlay().showControls(util.vector().blockSurface(junctionPos, Direction.SOUTH), Pointing.RIGHT, 40).rightClick()
            .withItem(AllItems.WRENCH.asStack());
        scene.idle(10);
        lineSide(scene, junctionPos, Direction.SOUTH, Connection.LINK);
        lineSide(scene, branchPos, Direction.NORTH, Connection.LINK);
        pressSpeed(scene, pressPos, 48, true);
        scene.idle(20);

        scene.world().showSection(accumulator, Direction.SOUTH);
        scene.world().modifyBlockEntity(accumulatorPos, AccumulatorBlockEntity.class,
            be -> be.tank().setFluid(fluid("hydraulic_fluid", 1000)));
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(accumulatorPos))
            .text("An Accumulator holds 1,000 mB of Hydraulic Fluid, up to 4 to a network. When the drive stops, each one holding 100 mB spends 100 mB on 100 ticks of fading speed, up to 400 ticks, so the Motors do not stop dead.");
        scene.idle(20);
        scene.world().setKineticSpeed(driveRig, 0);
        scene.world().setKineticSpeed(motorRig, 12);
        pressSpeed(scene, pressPos, 36, true);
        scene.idle(40);
        scene.world().setKineticSpeed(motorRig, 8);
        pressSpeed(scene, pressPos, 24, true);
        scene.idle(40);
        scene.world().setKineticSpeed(motorRig, 4);
        pressSpeed(scene, pressPos, 12, true);
        scene.idle(40);
        scene.world().setKineticSpeed(motorRig, 0);
        pressSpeed(scene, pressPos, 0, true);
        scene.idle(30);
        scene.markAsFinished();
    }
}

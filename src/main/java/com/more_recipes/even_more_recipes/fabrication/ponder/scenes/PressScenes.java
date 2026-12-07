package com.more_recipes.even_more_recipes.fabrication.ponder.scenes;

import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressSceneKit.die;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressSceneKit.input;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressSceneKit.machineState;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressSceneKit.output;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressSceneKit.put;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressSceneKit.stroke;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressSceneKit.supply;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressSceneKit.tank;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressSceneKit.worn;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fabrication.extruder.ExtruderBlockEntity;
import com.more_recipes.even_more_recipes.fabrication.extruder.Extruders;
import com.more_recipes.even_more_recipes.fabrication.ponder.FabricationPonderTags;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPressBlockEntity;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPresses;
import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammers;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.ponder.element.BeltItemElement;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Fabrication scenes, group A: the Stamping Press (placing it, the dies, the supply slot, the filter, Offcuts, die wear)
 * and the Extruder (heat, the shaft on top, parts, the filter, lubrication). Structures: {@code tools/ponder/fabrication_press.py}.
 * Text: inline literals, numbered by {@code tools/gen_ponder_lang.py}.
 * <p>
 * Nothing processes in Ponder, so every scene scripts its machines by hand: a stroke is started through the press's
 * public stroke fields ({@link PressSceneKit#stroke}) and the item on the Depot or belt is swapped for the result after
 * the head has landed (at 64 RPM it lands after 15 ticks and is back up after 30). The Extruder's state and slots are set
 * the same way ({@link PressSceneKit#machineState}).
 */
public class PressScenes {

    /** Called from {@code FabricationPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = FabricationPonderTags.FABRICATION;

        helper.forComponents(id("stamping_press"), id("parallel_stamping_press"), id("routed_stamping_press"))
            .addStoryBoard("fabrication_stamping_press", PressScenes::stampingPress, tag);
        helper.forComponents(id("stamping_press"), id("parallel_stamping_press"), id("routed_stamping_press"),
                id("plate_die"), id("frame_die"), id("shell_die"), id("rail_die"))
            .addStoryBoard("fabrication_stamping_depot", PressScenes::stampingDies, tag);
        helper.forComponents(id("stamping_press"), id("parallel_stamping_press"), id("routed_stamping_press"),
                id("plate_die"), id("frame_die"), id("shell_die"), id("rail_die"),
                id("iron_offcuts"), id("copper_offcuts"), id("gold_offcuts"), id("brass_offcuts"))
            .addStoryBoard("fabrication_stamping_depot", PressScenes::stampingWear, tag);

        helper.forComponents(id("extruder"))
            .addStoryBoard("fabrication_extruder", PressScenes::extruder, tag)
            .addStoryBoard("fabrication_extruder", PressScenes::extruderOil, tag);
    }

    // ---- Stamping Press: placing, die, one run ----------------------------------------------------------------------

    public static void stampingPress(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fabrication/stamping_press", "Stamping Parts with the Stamping Press");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.75f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos depotPos = util.grid().at(1, 1, 2);
        BlockPos pressPos = util.grid().at(1, 3, 2);
        BlockPos beltPos = util.grid().at(5, 1, 2);
        BlockPos beltStart = util.grid().at(3, 1, 2);
        BlockPos beltPressPos = util.grid().at(5, 3, 2);
        Selection depot = util.select().position(depotPos);
        Selection press = util.select().position(pressPos);
        Selection drive = util.select().fromTo(1, 1, 3, 1, 3, 3);
        Selection depotKinetics = press.copy().add(util.select().position(1, 3, 3));
        Selection belt = util.select().fromTo(3, 1, 2, 7, 1, 2);
        Selection beltMotor = util.select().position(3, 1, 3);
        Selection beltKinetics = belt.copy().add(beltMotor);
        Selection beltPress = util.select().position(beltPressPos);
        Selection beltDrive = util.select().fromTo(5, 1, 3, 5, 3, 3);
        Selection beltPressKinetics = beltPress.copy().add(util.select().position(5, 3, 3));
        // The scene starts with the Depot alone: the press is "placed" on it.
        scene.world().setKineticSpeed(depotKinetics, 0);

        scene.idle(10);
        scene.world().showSection(depot, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(depotPos), Pointing.DOWN, 40).rightClick()
            .withItem(StampingPresses.STAMPING_PRESS_ITEM.toStack());
        scene.idle(15);
        scene.world().showSection(drive, Direction.DOWN);
        scene.world().showSection(press, Direction.DOWN);
        scene.world().setKineticSpeed(depotKinetics, 64);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("Right-click the top of a flat belt segment or a Depot with the Stamping Press and it is placed two blocks above, like a Mechanical Press. It is turned from the side and needs 8 stress units per RPM.");
        scene.idle(120);

        put(scene, depotPos, new ItemStack(Items.IRON_INGOT, 7));
        scene.idle(15);
        scene.overlay().showText(100)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(depotPos))
            .text("It stamps the item stack lying two blocks below it, on a plain belt or a Depot (a Trip Anvil is a Depot). With no Die fitted it does nothing.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.LEFT, 40).rightClick()
            .withItem(new ItemStack(StampingPresses.PLATE_DIE.get()));
        scene.idle(10);
        die(scene, pressPos, new ItemStack(StampingPresses.PLATE_DIE.get()));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pressPos, Direction.WEST))
            .text("Fit a Stamping Die by right-clicking the press with it. The die decides what the press stamps. Another die swaps the fitted one back into your hand; sneaking with an empty hand takes it out.");
        scene.idle(120);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(depotPos))
            .text("Each strike stamps the whole stack in runs. With the Plate Die, 7 Iron Ingots become 5 Heavy Weighted Pressure Plates. Several recipes fit the same stack; the filter or the first recipe by id picks one, as the next scene shows.");
        scene.idle(10);
        stroke(scene, pressPos);
        scene.idle(18);
        put(scene, depotPos, new ItemStack(Items.HEAVY_WEIGHTED_PRESSURE_PLATE, 5));
        scene.effects().indicateSuccess(depotPos);
        scene.idle(80);

        scene.world().showSection(belt, Direction.DOWN);
        scene.world().showSection(beltMotor, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(beltDrive, Direction.DOWN);
        scene.world().showSection(beltPress, Direction.DOWN);
        die(scene, beltPressPos, new ItemStack(StampingPresses.PLATE_DIE.get()));
        scene.world().setKineticSpeed(beltKinetics, -32);
        scene.world().setKineticSpeed(beltPressKinetics, 64);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(beltPos))
            .text("A belt works too: items stop under the press, are stamped and travel on. A stack bigger than one run is stamped again and again; what is left over, too little for a run, passes on untouched.");
        scene.idle(10);
        ElementLink<BeltItemElement> ingots =
            scene.world().createItemOnBelt(beltPos, Direction.DOWN, new ItemStack(Items.IRON_INGOT, 14));
        scene.world().stallBeltItem(ingots, true);
        scene.idle(10);
        stroke(scene, beltPressPos);
        scene.idle(45);
        stroke(scene, beltPressPos);
        scene.idle(25);
        scene.world().removeItemsFromBelt(beltPos);
        ElementLink<BeltItemElement> brackets =
            scene.world().createItemOnBelt(beltPos, Direction.UP, new ItemStack(Items.HEAVY_WEIGHTED_PRESSURE_PLATE, 10));
        scene.world().stallBeltItem(brackets, true);
        scene.effects().indicateSuccess(beltPos);
        scene.idle(30);
        scene.world().stallBeltItem(brackets, false);
        scene.idle(60);
        scene.markAsFinished();
    }

    // ---- Stamping Press: the four dies, the supply slot, the filter -------------------------------------------------

    public static void stampingDies(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fabrication/stamping_dies", "The Four Stamping Dies");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos depotPos = util.grid().at(2, 1, 2);
        BlockPos pressPos = util.grid().at(2, 3, 2);
        Selection depot = util.select().position(depotPos);
        Selection press = util.select().position(pressPos);
        Selection drive = util.select().fromTo(2, 1, 3, 2, 3, 3);
        Selection kinetics = press.copy().add(util.select().position(2, 3, 3));
        scene.world().setKineticSpeed(kinetics, 64);

        scene.idle(10);
        scene.world().showSection(depot, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(drive, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(press, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("There are four Stamping Dies, one for each family of parts. A recipe only matches while its die is fitted, and a die is worn by use but never used up by a recipe.");
        scene.idle(120);

        // Plate Die: seven ingots fit four recipes; the first by id (the pressure plate) runs when no filter is set.
        die(scene, pressPos, new ItemStack(StampingPresses.PLATE_DIE.get()));
        put(scene, depotPos, new ItemStack(Items.IRON_INGOT, 7));
        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 40)
            .withItem(new ItemStack(StampingPresses.PLATE_DIE.get()));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(depotPos))
            .text("The Plate Die stamps plates and doors: Metal Brackets, Iron and Copper Doors and Trapdoors, weighted Pressure Plates. 7 Iron Ingots become 5 Heavy Weighted Pressure Plates in one strike.");
        scene.idle(20);
        stroke(scene, pressPos);
        scene.idle(18);
        put(scene, depotPos, new ItemStack(Items.HEAVY_WEIGHTED_PRESSURE_PLATE, 5));
        scene.effects().indicateSuccess(depotPos);
        scene.idle(90);

        // Frame Die.
        die(scene, pressPos, new ItemStack(StampingPresses.FRAME_DIE.get()));
        put(scene, depotPos, new ItemStack(Items.IRON_INGOT, 3));
        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 40)
            .withItem(new ItemStack(StampingPresses.FRAME_DIE.get()));
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().topOf(depotPos))
            .text("The Frame Die stamps lattices: bars, ladders, scaffolding and Metal Girders. 3 Iron Ingots become 11 Iron Bars.");
        scene.idle(20);
        stroke(scene, pressPos);
        scene.idle(18);
        put(scene, depotPos, new ItemStack(Items.IRON_BARS, 11));
        scene.effects().indicateSuccess(depotPos);
        scene.idle(80);

        // Shell Die: two strikes per run.
        die(scene, pressPos, new ItemStack(StampingPresses.SHELL_DIE.get()));
        put(scene, depotPos, new ItemStack(Items.IRON_INGOT, 9));
        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 40)
            .withItem(new ItemStack(StampingPresses.SHELL_DIE.get()));
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(depotPos))
            .text("The Shell Die shapes hollow parts: Chutes, Buckets, Cauldrons, Minecarts and Hoppers. Each run takes two strikes: 9 Iron Ingots become 4 Buckets.");
        scene.idle(20);
        stroke(scene, pressPos);
        scene.idle(35);
        stroke(scene, pressPos);
        scene.idle(18);
        put(scene, depotPos, new ItemStack(Items.BUCKET, 4));
        scene.effects().indicateSuccess(depotPos);
        scene.idle(80);

        // Rail Die and the supply slot.
        die(scene, pressPos, new ItemStack(StampingPresses.RAIL_DIE.get()));
        put(scene, depotPos, new ItemStack(Items.IRON_INGOT, 3));
        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 40)
            .withItem(new ItemStack(StampingPresses.RAIL_DIE.get()));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(depotPos))
            .text("The Rail Die stamps rails, but a rail needs a Stick as well. With nothing in the supply slot the 3 Iron Ingots just wait under the press.");
        scene.idle(120);
        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.LEFT, 40).rightClick()
            .withItem(new ItemStack(Items.STICK, 8));
        scene.idle(10);
        supply(scene, pressPos, new ItemStack(Items.STICK, 8));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pressPos, Direction.WEST))
            .text("The supply slot holds a recipe's second item. Click a side face to swap the held item with it; funnels, chutes and arms fill it too. Each run takes what it needs from it.");
        scene.idle(130);
        stroke(scene, pressPos);
        scene.idle(18);
        put(scene, depotPos, new ItemStack(Items.RAIL, 11));
        supply(scene, pressPos, new ItemStack(Items.STICK, 7));
        scene.effects().indicateSuccess(depotPos);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(depotPos))
            .text("3 Iron Ingots and 1 Stick become 11 Rails. Girders, Hoppers and the Powered, Detector and Activator Rails take a supply item too. The slot holds one kind of item at a time.");
        scene.idle(120);

        // The filter.
        put(scene, depotPos, ItemStack.EMPTY);
        supply(scene, pressPos, ItemStack.EMPTY);
        die(scene, pressPos, new ItemStack(StampingPresses.PLATE_DIE.get()));
        put(scene, depotPos, new ItemStack(Items.IRON_INGOT, 7));
        scene.idle(10);
        scene.world().setFilterData(press, StampingPressBlockEntity.class, new ItemStack(Items.IRON_DOOR));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("When several recipes match the same stack, the filter on top picks one by its first result. Without a filter the recipe that comes first by id runs. Set to an Iron Door, the 7 ingots become 5 Doors.");
        scene.idle(20);
        stroke(scene, pressPos);
        scene.idle(18);
        put(scene, depotPos, new ItemStack(Items.IRON_DOOR, 5));
        scene.effects().indicateSuccess(depotPos);
        scene.idle(100);
        scene.markAsFinished();
    }

    // ---- Stamping Press: Offcuts and die wear -----------------------------------------------------------------------

    public static void stampingWear(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fabrication/stamping_wear", "Offcuts and Die Wear");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos depotPos = util.grid().at(2, 1, 2);
        BlockPos pressPos = util.grid().at(2, 3, 2);
        Selection press = util.select().position(pressPos);
        Selection kinetics = press.copy().add(util.select().position(2, 3, 3));
        scene.world().setKineticSpeed(kinetics, 64);
        die(scene, pressPos, new ItemStack(StampingPresses.FRAME_DIE.get()));

        scene.idle(10);
        scene.world().showSection(util.select().position(depotPos), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(2, 1, 3, 2, 3, 3), Direction.DOWN);
        scene.world().showSection(press, Direction.DOWN);
        scene.idle(15);

        put(scene, depotPos, new ItemStack(Items.IRON_INGOT, 3));
        scene.idle(10);
        stroke(scene, pressPos);
        scene.idle(18);
        put(scene, depotPos, new ItemStack(Items.IRON_BARS, 11));
        scene.effects().indicateSuccess(depotPos);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(depotPos).add(0, .5, 0), Pointing.RIGHT, 60)
            .withItem(new ItemStack(StampingPresses.IRON_OFFCUTS.get()));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(depotPos))
            .text("Every run has a 10%% chance to leave an Offcut of the metal as well: Iron, Copper, Gold or Brass (Andesite Alloy parts leave Iron). An Offcut is worth one nugget, but it is not a nugget.");
        scene.idle(130);
        scene.overlay().showText(120)
            .placeNearTarget()
            .pointAt(util.vector().topOf(depotPos))
            .text("12 Offcuts of one metal compact into an ingot under a heater, and a superheated Mixer melts one into 5 mB of the molten metal. Both give back less than the Offcuts cost: they are scrap, not a loop.");
        scene.idle(130);
        put(scene, depotPos, ItemStack.EMPTY);

        ItemStack fresh = worn(StampingPresses.FRAME_DIE.get(), 0);
        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 60).withItem(fresh);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("A fitted die is worn by 1 for every finished run and lasts 256 runs. Goggles show the uses left, in red once there are 16 or fewer.");
        scene.idle(70);
        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 60)
            .withItem(worn(StampingPresses.FRAME_DIE.get(), 128));
        scene.idle(70);
        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 60)
            .withItem(worn(StampingPresses.FRAME_DIE.get(), 240));
        scene.idle(50);

        die(scene, pressPos, worn(StampingPresses.FRAME_DIE.get(), 255));
        put(scene, depotPos, new ItemStack(Items.IRON_INGOT, 3));
        scene.idle(10);
        stroke(scene, pressPos);
        scene.idle(18);
        put(scene, depotPos, new ItemStack(Items.IRON_BARS, 11));
        die(scene, pressPos, ItemStack.EMPTY);
        scene.effects().indicateSuccess(depotPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(pressPos))
            .text("On its last use the die breaks: the run still finishes, then the press is empty until you fit a new die. Breaking the press drops the die and the supply.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Extruder: heat, shaft on top, parts, the filter ------------------------------------------------------------

    public static void extruder(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fabrication/extruder", "Extruding Parts with the Extruder");
        scene.configureBasePlate(0, 0, 6);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos extruderPos = util.grid().at(2, 2, 2);
        BlockPos burnerPos = util.grid().at(2, 1, 2);
        Selection extruder = util.select().position(extruderPos);
        Selection burner = util.select().position(burnerPos);
        Selection drive = util.select().fromTo(2, 3, 2, 2, 4, 2);
        Selection kinetics = drive.copy().add(extruder);
        scene.world().setKineticSpeed(kinetics, 0);

        scene.idle(10);
        scene.world().showSection(extruder, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(drive, Direction.DOWN);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(extruderPos))
            .text("The Extruder squeezes metal into parts at twice the yield of crafting. It is turned by a shaft on its top face and needs 8 stress units per RPM.");
        scene.idle(110);

        input(scene, extruderPos, 0, new ItemStack(AllItems.ANDESITE_ALLOY.get()));
        machineState(scene, extruderPos, State.NEEDS_HEAT);
        scene.overlay().showControls(util.vector().blockSurface(extruderPos, Direction.WEST), Pointing.LEFT, 40).rightClick()
            .withItem(new ItemStack(AllItems.ANDESITE_ALLOY.get()));
        scene.idle(20);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(extruderPos, Direction.DOWN))
            .text("It also needs heat from directly below. With no heater it makes no progress and uses up nothing.");
        scene.idle(120);

        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(15);
        machineState(scene, extruderPos, State.RUNNING);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(burnerPos))
            .text("A lit Blaze Burner is enough; a Lava Heater or an Extreme Blaze Burner works too. A Lava Heater only burns lava while the Extruder has work to do.");
        scene.idle(70);

        input(scene, extruderPos, 0, ItemStack.EMPTY);
        output(scene, extruderPos, 0, new ItemStack(AllBlocks.SHAFT.get(), 8));
        machineState(scene, extruderPos, State.IDLE);
        scene.effects().indicateSuccess(extruderPos);
        scene.overlay().showControls(util.vector().topOf(extruderPos).add(0, .5, 0), Pointing.RIGHT, 70)
            .withItem(new ItemStack(AllBlocks.SHAFT.get(), 8));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(extruderPos))
            .text("1 Andesite Alloy becomes 8 Shafts, twice what crafting makes. Rods, Nails, Rivets, Wire, Chains, Fluid Pipes, Piston Poles, Lightning Rods and more are extruded at about twice the yield too.");
        scene.idle(130);
        output(scene, extruderPos, 0, ItemStack.EMPTY);

        input(scene, extruderPos, 0, new ItemStack(Items.IRON_INGOT));
        machineState(scene, extruderPos, State.RUNNING);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(extruderPos))
            .text("Several recipes can take the same input, and the one that comes first by id runs. 1 Iron Ingot makes 24 Iron Nails.");
        scene.idle(70);
        input(scene, extruderPos, 0, ItemStack.EMPTY);
        output(scene, extruderPos, 0, new ItemStack(TripHammers.IRON_NAILS.get(), 24));
        machineState(scene, extruderPos, State.IDLE);
        scene.overlay().showControls(util.vector().topOf(extruderPos).add(0, .5, 0), Pointing.RIGHT, 50)
            .withItem(new ItemStack(TripHammers.IRON_NAILS.get(), 24));
        scene.idle(60);
        output(scene, extruderPos, 0, ItemStack.EMPTY);

        scene.world().setFilterData(extruder, ExtruderBlockEntity.class, new ItemStack(TripHammers.IRON_ROD.get()));
        input(scene, extruderPos, 0, new ItemStack(Items.IRON_INGOT));
        machineState(scene, extruderPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(extruderPos, Direction.NORTH))
            .text("The filter on a side face picks the recipe by its first result. Set to an Iron Rod, the same Iron Ingot makes 4 Iron Rods instead.");
        scene.idle(70);
        input(scene, extruderPos, 0, ItemStack.EMPTY);
        output(scene, extruderPos, 0, new ItemStack(TripHammers.IRON_ROD.get(), 4));
        machineState(scene, extruderPos, State.IDLE);
        scene.overlay().showControls(util.vector().topOf(extruderPos).add(0, .5, 0), Pointing.RIGHT, 50)
            .withItem(new ItemStack(TripHammers.IRON_ROD.get(), 4));
        scene.idle(60);
        scene.markAsFinished();
    }

    // ---- Extruder: lubrication -------------------------------------------------------------------------------------

    public static void extruderOil(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fabrication/extruder_oil", "Lubricating the Extruder");
        scene.configureBasePlate(0, 0, 6);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos extruderPos = util.grid().at(2, 2, 2);
        BlockPos tankPos = util.grid().at(4, 2, 2);
        Selection machine = util.select().fromTo(2, 1, 2, 2, 4, 2);
        Selection kinetics = util.select().fromTo(2, 2, 2, 2, 4, 2);
        Selection feed = util.select().fromTo(3, 1, 2, 4, 2, 2);
        scene.world().setKineticSpeed(kinetics, 16);

        FluidStack plant = new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 1000);
        FluidStack gear = new FluidStack(KineticTier.GEAR_OIL.source().get(), 1000);

        scene.idle(10);
        scene.world().showSection(machine, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(feed, Direction.WEST);
        scene.idle(15);
        tank(scene, tankPos, plant);
        scene.world().modifyBlockEntity(extruderPos, ExtruderBlockEntity.class,
            be -> be.lubricantTank().setFluid(plant.copy()));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(extruderPos, Direction.EAST))
            .text("The Extruder has a 1,000 mB lubricant tank. Pipes and pumps fill it from any side but the bottom; it takes Plant Oil, Gear Oil or Synthetic Lubricant, and nothing can be drained out of it.");
        scene.idle(120);

        input(scene, extruderPos, 0, new ItemStack(AllItems.ANDESITE_ALLOY.get()));
        machineState(scene, extruderPos, State.RUNNING);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(extruderPos))
            .text("Each run uses 1 mB and makes 12.5%% more items: a run of 8 Shafts gives 9. A run of one item gives an extra one in 1 run out of 8, so on average it is exactly 12.5%% more.");
        scene.idle(75);
        input(scene, extruderPos, 0, ItemStack.EMPTY);
        output(scene, extruderPos, 0, new ItemStack(AllBlocks.SHAFT.get(), 9));
        machineState(scene, extruderPos, State.IDLE);
        scene.world().modifyBlockEntity(extruderPos, ExtruderBlockEntity.class,
            be -> be.lubricantTank().setFluid(new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 999)));
        scene.effects().indicateSuccess(extruderPos);
        scene.overlay().showControls(util.vector().topOf(extruderPos).add(0, .5, 0), Pointing.RIGHT, 70)
            .withItem(new ItemStack(AllBlocks.SHAFT.get(), 9));
        scene.idle(90);
        output(scene, extruderPos, 0, ItemStack.EMPTY);

        tank(scene, tankPos, gear);
        scene.world().modifyBlockEntity(extruderPos, ExtruderBlockEntity.class,
            be -> be.lubricantTank().setFluid(gear.copy()));
        input(scene, extruderPos, 0, new ItemStack(AllItems.ANDESITE_ALLOY.get()));
        machineState(scene, extruderPos, State.RUNNING);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(extruderPos))
            .text("Every oil gives the same 12.5%% more items, and each also speeds the Extruder up: Plant Oil 25%%, Gear Oil 50%%, Synthetic Lubricant 2x. On Gear Oil an 80 tick run takes about 53 ticks.");
        scene.idle(60);
        input(scene, extruderPos, 0, ItemStack.EMPTY);
        output(scene, extruderPos, 0, new ItemStack(AllBlocks.SHAFT.get(), 9));
        machineState(scene, extruderPos, State.IDLE);
        scene.effects().indicateSuccess(extruderPos);
        scene.idle(60);
        scene.markAsFinished();
    }
}

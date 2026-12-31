package com.more_recipes.even_more_recipes.trades.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.block;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.item;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.tank;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * The Trades (Workshop Machines) Ponder scenes. Numbers are copied by hand from the block entities under {@code trades/} and
 * {@code guide/systems/trades.md}: change them together. Structures: {@code tools/ponder/trades.py}. Ponder runs no server
 * logic, so each scene sets what the server would do (block states, tanks, slots) by hand. Keep every {@code .text(...)} call
 * inside its scene method: {@code tools/gen_ponder_lang.py} numbers them in source order.
 */
public final class TradesScenes {

    @SuppressWarnings("unchecked")
    private static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    private TradesScenes() {}

    // ---- helpers -----------------------------------------------------------------------------------------------------

    private static void start(CreateSceneBuilder scene, int plate, float scale) {
        scene.configureBasePlate(0, 0, plate);
        scene.scaleSceneView(scale);
        scene.showBasePlate();
        scene.idle(5);
    }

    private static void show(CreateSceneBuilder scene, Selection selection) {
        scene.world().showSection(selection, Direction.DOWN);
        scene.idle(15);
    }

    private static <T extends Comparable<T>> void set(CreateSceneBuilder scene, BlockPos pos, Property<T> property, T value) {
        scene.world().modifyBlock(pos, state -> state.hasProperty(property) ? state.setValue(property, value) : state, false);
    }

    private static void working(CreateSceneBuilder scene, BlockPos pos, State state, int time, float progress) {
        com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.clientData(scene, pos, MACHINE, (tag, registries) -> {
            tag.putInt("State", state.ordinal());
            tag.putInt("Time", time);
            tag.putFloat("Progress", progress);
        });
    }

    private static void input(CreateSceneBuilder scene, BlockPos pos, int slot, String id, int count) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.inputInv.setStackInSlot(slot, item(id, count)));
    }

    /** Empties the inputs and puts this stack in the first output slot. */
    private static void done(CreateSceneBuilder scene, BlockPos pos, String id, int count) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> {
            for (int i = 0; i < be.inputInv.getSlots(); i++)
                be.inputInv.setStackInSlot(i, net.minecraft.world.item.ItemStack.EMPTY);
            be.outputInv.setStackInSlot(0, item(id, count));
        });
    }

    private static void place(CreateSceneBuilder scene, BlockPos pos, BlockState state) {
        scene.world().setBlock(pos, state, false);
    }

    // ---- the powered bench -------------------------------------------------------------------------------------------

    public static void poweredBench(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trades/powered_bench", "Powered Trade Benches");
        start(scene, 11, .75f);
        BlockPos bench = util.grid().at(2, 1, 3);
        BlockPos compressed = util.grid().at(5, 1, 3);
        BlockPos supercompressed = util.grid().at(8, 1, 3);
        show(scene, util.select().fromTo(2, 0, 3, 2, 1, 3));
        scene.world().setKineticSpeed(util.select().fromTo(2, 0, 3, 2, 1, 3), 16);
        scene.effects().rotationSpeedIndicator(bench);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(2, 0, 3), Direction.WEST))
            .text("Trade benches take their rotation from a shaft underneath. Stress differs from bench to bench; the Thresher shown here takes 4 su per RPM.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(bench), Pointing.DOWN, 40).withItem(item("minecraft:wheat", 2));
        input(scene, bench, 0, "minecraft:wheat", 2);
        working(scene, bench, State.RUNNING, 60, 30);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bench))
            .text("Drop the ingredients on top, or feed them with a belt, funnel or Mechanical Arm. The Thresher turns 2 Wheat into 3 Straw and Wheat Seeds in 60 ticks at 16 RPM; faster rotation works faster.");
        scene.idle(140);

        done(scene, bench, "straw", 3);
        working(scene, bench, State.IDLE, 60, 0);
        scene.overlay().showControls(util.vector().topOf(bench), Pointing.DOWN, 40).rightClick();
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(bench))
            .text("An empty hand takes the results out. The Engineer's Goggles show what the bench is doing, and JEI lists every bench's recipes.");
        scene.idle(130);

        show(scene, util.select().fromTo(5, 0, 3, 8, 1, 3));
        scene.world().setKineticSpeed(util.select().fromTo(5, 0, 3, 8, 1, 3), 16);
        scene.effects().indicateSuccess(compressed);
        scene.effects().indicateSuccess(supercompressed);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(compressed))
            .text("Many of the benches have Compressed and Supercompressed versions, and a few a Calloy version: stronger twins that run the same recipes and cost more stress.");
        scene.idle(150);
    }

    // ---- Minecart Station --------------------------------------------------------------------------------------------

    public static void minecartStation(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trades/minecart_station", "Loading Minecarts");
        start(scene, 9, .85f);
        BlockPos station = util.grid().at(4, 1, 4);
        BlockPos chest = util.grid().at(4, 1, 5);
        BlockPos lever = util.grid().at(3, 1, 4);
        show(scene, util.select().fromTo(0, 1, 3, 8, 1, 3));
        show(scene, util.select().fromTo(4, 1, 4, 4, 1, 5));
        ElementLink<EntityElement> cart = scene.world().createEntity(level -> {
            MinecartChest entity = new MinecartChest(level, 4.5, 1.0625, 3.5);
            entity.setYRot(0);
            return entity;
        });
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(station))
            .text("Place a Minecart Station beside a rail, with a container on its other side. It works with chest and hopper minecarts.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().topOf(chest), Pointing.DOWN, 40).withItem(item("minecraft:iron_ingot", 64));
        scene.effects().indicateSuccess(station);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(chest))
            .text("Every 8 ticks it moves up to 8 items from the container into the cart. No shaft is needed.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(station), Pointing.DOWN, 30).rightClick();
        scene.idle(10);
        set(scene, station, com.more_recipes.even_more_recipes.trades.water.MinecartStationBlock.UNLOAD, true);
        scene.effects().indicateRedstone(station);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(station))
            .text("Click it with an empty hand to switch between loading and unloading the cart.");
        scene.idle(120);

        show(scene, util.select().position(lever));
        scene.world().toggleRedstonePower(util.select().position(lever));
        scene.effects().indicateRedstone(lever);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(lever))
            .text("A redstone signal pauses the transfer. A comparator reads how full the cart is, for example to send it off when it is full.");
        scene.idle(130);
        scene.world().modifyEntity(cart, Entity::discard);
    }

    // ---- Archimedes Screw --------------------------------------------------------------------------------------------

    public static void archimedesScrew(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trades/archimedes_screw", "Lifting Water");
        start(scene, 5, 1f);
        BlockPos water = util.grid().at(2, 1, 2);
        BlockPos screw = util.grid().at(2, 2, 2);
        BlockPos tankPos = util.grid().at(2, 3, 2);
        Selection kinetics = util.select().fromTo(2, 2, 2, 3, 2, 2);
        show(scene, util.select().fromTo(1, 1, 1, 3, 1, 3));
        show(scene, util.select().position(screw));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(water))
            .text("The Archimedes Screw draws from a water source or a waterlogged block directly below it. The source is not used up.");
        scene.idle(120);

        show(scene, util.select().position(3, 2, 2));
        scene.world().setKineticSpeed(kinetics, 16);
        scene.effects().rotationSpeedIndicator(screw);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(screw))
            .text("A shaft through its side turns it, at 3 su per RPM. It lifts 5 mB per second for every RPM into a 1000 mB buffer.");
        scene.idle(130);

        show(scene, util.select().position(tankPos));
        tank(scene, tankPos, fluid("minecraft:water", 2000));
        scene.idle(10);
        tank(scene, tankPos, fluid("minecraft:water", 6000));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(tankPos))
            .text("The water is pushed into a tank or pipe directly above. Pipes can also pull it from the sides.");
        scene.idle(120);
    }

    // ---- Water Clock -------------------------------------------------------------------------------------------------

    public static void waterClock(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trades/water_clock", "The Water Clock");
        start(scene, 7, 1f);
        BlockPos clock = util.grid().at(3, 1, 3);
        BlockPos comparator = util.grid().at(2, 1, 3);
        BlockPos wire = util.grid().at(4, 1, 3);
        BlockPos lamp = util.grid().at(5, 1, 3);
        show(scene, util.select().position(clock));
        scene.overlay().showControls(util.vector().topOf(clock), Pointing.DOWN, 40).rightClick()
            .withItem(item("minecraft:water_bucket", 1));
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(clock))
            .text("Fill the Water Clock with a bucket or a pipe. It holds 1000 mB and needs no shaft.");
        scene.idle(110);

        show(scene, util.select().fromTo(4, 1, 3, 5, 1, 3));
        for (int i = 0; i < 3; i++) {
            set(scene, clock, BlockStateProperties.POWERED, true);
            set(scene, wire, BlockStateProperties.POWER, 15);
            set(scene, lamp, BlockStateProperties.LIT, true);
            scene.effects().indicateRedstone(clock);
            scene.idle(10);
            set(scene, clock, BlockStateProperties.POWERED, false);
            set(scene, wire, BlockStateProperties.POWER, 0);
            set(scene, lamp, BlockStateProperties.LIT, false);
            scene.idle(20);
        }
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(wire))
            .text("The water drains away, and every 250 mB the clock gives a short redstone pulse. A full tank lasts four pulses.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(clock), Pointing.DOWN, 30).rightClick();
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(clock))
            .text("An empty hand switches between slow, medium and fast: one pulse every 12.5, 6.25 or about 3.1 seconds.");
        scene.idle(130);

        show(scene, util.select().position(comparator));
        scene.effects().indicateRedstone(comparator);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(comparator))
            .text("A comparator reads how much water is left.");
        scene.idle(100);
    }

    // ---- Portcullis --------------------------------------------------------------------------------------------------

    public static void portcullisWinch(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trades/portcullis_winch", "Raising a Portcullis");
        start(scene, 9, .75f);
        BlockPos winch = util.grid().at(4, 4, 3);
        BlockPos lever = util.grid().at(3, 4, 3);
        Selection kinetics = util.select().fromTo(4, 4, 3, 5, 4, 3);
        BlockState grille = block("portcullis_grille");
        show(scene, util.select().fromTo(3, 1, 3, 3, 3, 3).add(util.select().fromTo(5, 1, 3, 5, 3, 3)));
        show(scene, kinetics);
        scene.overlay().showControls(util.vector().topOf(winch), Pointing.DOWN, 40).rightClick()
            .withItem(item("portcullis_grille", 1));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(winch))
            .text("Click the Portcullis Winch with Portcullis Grilles to stock it, up to 32. A shaft along the line of the gate turns it, at 2 su per RPM.");
        scene.idle(130);

        scene.world().setKineticSpeed(kinetics, 16);
        scene.effects().rotationSpeedIndicator(winch);
        for (int y = 3; y >= 1; y--) {
            place(scene, util.grid().at(4, y, 3), grille);
            scene.idle(6);
        }
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(4, 2, 3)))
            .text("While it turns and has no redstone signal, it lowers one grille at a time until something is in the way, at most 16 blocks down. Faster rotation moves it faster.");
        scene.idle(140);

        show(scene, util.select().position(lever));
        scene.world().toggleRedstonePower(util.select().position(lever));
        scene.effects().indicateRedstone(lever);
        for (int y = 1; y <= 3; y++) {
            scene.idle(6);
            place(scene, util.grid().at(4, y, 3), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        }
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(lever))
            .text("With a redstone signal it hauls the grilles back up into its stock.");
        scene.idle(120);

        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(winch))
            .text("Sneak and click with an empty hand to take a grille back out. Breaking the winch drops the stock.");
        scene.idle(110);
    }

    // ---- Sand Filter Bed ---------------------------------------------------------------------------------------------

    public static void sandFilter(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trades/sand_filter", "Filtering Water");
        start(scene, 7, .9f);
        BlockPos bed = util.grid().at(2, 1, 3);
        BlockPos tankPos = util.grid().at(4, 1, 3);
        Selection kinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        show(scene, kinetics);
        show(scene, util.select().fromTo(3, 1, 3, 4, 1, 3));
        tank(scene, tankPos, fluid("minecraft:water", 4000));
        scene.world().setKineticSpeed(kinetics, 16);
        scene.effects().rotationSpeedIndicator(bed);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bed))
            .text("The Sand Filter Bed is turned from below, at 4 su per RPM. Pipe water into it.");
        scene.idle(110);

        scene.world().modifyBlockEntity(bed, MACHINE, be -> be.inputTank.setFluid(fluid("minecraft:water", 2000)));
        input(scene, bed, 0, "minecraft:sand", 1);
        input(scene, bed, 1, "minecraft:gravel", 1);
        input(scene, bed, 2, "minecraft:charcoal", 1);
        working(scene, bed, State.RUNNING, 200, 100);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bed))
            .text("Sand, Gravel and Charcoal filter 1000 mB of Water into 1000 mB of Potable Water in 200 ticks at 16 RPM. All three solids are used up.");
        scene.idle(160);

        input(scene, bed, 2, "bone_char", 1);
        working(scene, bed, State.RUNNING, 120, 60);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(bed))
            .text("Bone Char in place of the Charcoal does it in 120 ticks. Pump the Potable Water out with pipes.");
        scene.idle(120);
    }

    // ---- Heliograph --------------------------------------------------------------------------------------------------

    public static void heliograph(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trades/heliograph", "Signalling by Sunlight");
        start(scene, 11, .75f);
        BlockPos lever = util.grid().at(0, 1, 3);
        BlockPos sender = util.grid().at(1, 1, 3);
        BlockPos receiver = util.grid().at(8, 1, 3);
        BlockPos lamp = util.grid().at(9, 1, 3);
        show(scene, util.select().position(sender).add(util.select().position(receiver)));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sender))
            .text("Two Heliographs that face each other, at most 24 blocks apart with no opaque block between them, carry a redstone signal across the gap.");
        scene.idle(130);

        show(scene, util.select().position(lever).add(util.select().position(lamp)));
        scene.world().toggleRedstonePower(util.select().position(lever));
        scene.effects().indicateRedstone(lever);
        set(scene, sender, com.more_recipes.even_more_recipes.trades.fine.HeliographBlock.SENDING, true);
        scene.idle(20);
        set(scene, receiver, com.more_recipes.even_more_recipes.trades.fine.HeliographBlock.RECEIVING, true);
        set(scene, lamp, BlockStateProperties.LIT, true);
        scene.effects().indicateRedstone(receiver);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(receiver))
            .text("Power one and the other gives a full strength redstone signal. It checks once a second, so it answers with a short delay.");
        scene.idle(130);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(sender))
            .text("Sending needs sunlight: daytime, open sky above the sender and no rain on it. At night the line goes dark.");
        scene.idle(140);
    }

    // ---- Barrel Organ and Roll Punch ---------------------------------------------------------------------------------

    public static void barrelOrgan(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trades/barrel_organ", "Music Rolls and the Barrel Organ");
        start(scene, 9, .85f);
        BlockPos punch = util.grid().at(2, 1, 3);
        BlockPos organ = util.grid().at(5, 1, 3);
        BlockPos lever = util.grid().at(5, 1, 2);
        Selection punchKinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        Selection organKinetics = util.select().fromTo(5, 1, 3, 6, 1, 3);
        show(scene, punchKinetics);
        scene.world().setKineticSpeed(punchKinetics, 16);
        input(scene, punch, 0, "parchment", 2);
        input(scene, punch, 1, "minecraft:stick", 1);
        working(scene, punch, State.RUNNING, 60, 30);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(punch))
            .text("The Roll Punch turns 2 Parchment and a Stick into 2 Blank Music Rolls.");
        scene.idle(110);

        done(scene, punch, "music_roll_march", 1);
        working(scene, punch, State.IDLE, 80, 0);
        scene.overlay().showControls(util.vector().topOf(punch), Pointing.DOWN, 40).withItem(item("minecraft:redstone", 1));
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(punch))
            .text("A Blank Roll and a marker punch a tune: Redstone, Gold Nugget, Amethyst Shard, Lapis Lazuli, Iron Nugget or Bone Meal each give a different one.");
        scene.idle(170);

        show(scene, organKinetics);
        scene.world().setKineticSpeed(organKinetics, 16);
        scene.overlay().showControls(util.vector().topOf(organ), Pointing.DOWN, 40).rightClick()
            .withItem(item("music_roll_march", 1));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(organ))
            .text("Click the Barrel Organ with a roll to load it. Turned by a shaft through its side, at 3 su per RPM, it plays the tune over and over; faster rotation plays faster.");
        scene.idle(140);

        show(scene, util.select().position(lever));
        scene.world().toggleRedstonePower(util.select().position(lever));
        scene.effects().indicateRedstone(lever);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(lever))
            .text("A redstone signal pauses the music, and a comparator reads how far into the tune it is. Sneak and click with an empty hand to take the roll out.");
        scene.idle(140);
    }

    // ---- Locksmith's Bench, key and gate -----------------------------------------------------------------------------

    public static void locksmith(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trades/locksmith", "Locks and Keys");
        start(scene, 11, .75f);
        BlockPos bench = util.grid().at(2, 1, 3);
        BlockPos gate = util.grid().at(7, 1, 3);
        Selection kinetics = util.select().fromTo(2, 0, 3, 2, 1, 3);
        show(scene, kinetics);
        scene.world().setKineticSpeed(kinetics, 16);
        input(scene, bench, 0, "create:brass_ingot", 1);
        input(scene, bench, 1, "minecraft:iron_nugget", 2);
        working(scene, bench, State.RUNNING, 80, 40);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bench))
            .text("The Locksmith's Bench makes Brass Keys and Padlocks. A Padlock and 4 Iron Bars become a Locked Gate.");
        scene.idle(140);

        show(scene, util.select().fromTo(6, 1, 3, 8, 2, 3));
        scene.overlay().showControls(util.vector().topOf(gate), Pointing.DOWN, 30).rightClick();
        scene.idle(10);
        set(scene, gate, BlockStateProperties.OPEN, true);
        scene.idle(30);
        set(scene, gate, BlockStateProperties.OPEN, false);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(gate))
            .text("A gate without a lock opens and closes by hand.");
        scene.idle(100);

        scene.overlay().showControls(util.vector().topOf(gate), Pointing.DOWN, 40).rightClick()
            .withItem(item("brass_key", 1));
        scene.effects().indicateSuccess(gate);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(gate))
            .text("Click an unlocked gate with a new Brass Key to bind them together. From then on only that key opens and closes this gate.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(gate))
            .text("Other keys and empty hands are refused. It is a door, not a vault: a pickaxe still breaks it.");
        scene.idle(140);
    }

    // ---- Tree Feller -------------------------------------------------------------------------------------------------

    public static void treeFeller(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trades/tree_feller", "Felling Trees");
        start(scene, 7, .8f);
        BlockPos feller = util.grid().at(2, 1, 3);
        Selection kinetics = util.select().fromTo(2, 1, 2, 2, 1, 3);
        Selection tree = util.select().fromTo(3, 1, 2, 5, 5, 4);
        show(scene, kinetics);
        show(scene, tree);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.effects().rotationSpeedIndicator(feller);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(feller))
            .text("The Tree Feller looks at the one block in front of it. Its shaft runs sideways through it; it needs at least 8 RPM and takes 8 su per RPM.");
        scene.idle(150);

        for (int y = 5; y >= 1; y--) {
            for (int x = 3; x <= 5; x++)
                for (int z = 2; z <= 4; z++)
                    scene.world().destroyBlock(util.grid().at(x, y, z));
            scene.idle(2);
        }
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(util.grid().at(3, 1, 3)))
            .text("When that block is a log of a natural tree, all the connected logs fall at once and drop where they stood.");
        scene.idle(140);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(feller))
            .text("Logs with no naturally grown leaves against them, such as a log house, are left alone. So is anything with more than 96 connected logs.");
        scene.idle(150);
    }

    // ---- Carillon ----------------------------------------------------------------------------------------------------

    public static void carillon(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trades/carillon", "The Carillon");
        start(scene, 7, 1f);
        BlockPos bells = util.grid().at(3, 1, 3);
        BlockPos lever = util.grid().at(5, 1, 3);
        BlockPos wire = util.grid().at(4, 1, 3);
        show(scene, util.select().position(bells));
        scene.overlay().showControls(util.vector().topOf(bells), Pointing.DOWN, 40).rightClick();
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bells))
            .text("Click the Carillon to ring its middle bell.");
        scene.idle(100);

        show(scene, util.select().fromTo(4, 1, 3, 5, 1, 3));
        scene.world().toggleRedstonePower(util.select().position(lever));
        set(scene, wire, BlockStateProperties.POWER, 15);
        scene.effects().indicateRedstone(bells);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(wire))
            .text("Each time the redstone signal changes to a new strength, it rings once: strength 1 is the deepest bell and 15 the brightest.");
        scene.idle(140);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(bells))
            .text("Feed it changing signal strengths, for example from comparators, to play a melody.");
        scene.idle(130);
    }

    // ---- Tally Counter -----------------------------------------------------------------------------------------------

    public static void tallyCounter(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trades/tally_counter", "Counting Pulses");
        start(scene, 7, 1f);
        BlockPos lever = util.grid().at(1, 1, 3);
        BlockPos counter = util.grid().at(2, 1, 3);
        BlockPos comparator = util.grid().at(3, 1, 3);
        BlockPos wire = util.grid().at(4, 1, 3);
        show(scene, util.select().fromTo(1, 1, 3, 2, 1, 3));
        for (int i = 0; i < 3; i++) {
            scene.world().toggleRedstonePower(util.select().position(lever));
            scene.effects().indicateRedstone(counter);
            scene.idle(10);
            scene.world().toggleRedstonePower(util.select().position(lever));
            scene.idle(10);
        }
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(counter))
            .text("The Tally Counter adds one every time a redstone signal turns on. After 15 it starts again at 0.");
        scene.idle(120);

        show(scene, util.select().fromTo(3, 1, 3, 4, 1, 3));
        set(scene, comparator, BlockStateProperties.POWERED, true);
        set(scene, wire, BlockStateProperties.POWER, 3);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(wire))
            .text("A comparator reads the count as its signal strength.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().topOf(counter), Pointing.DOWN, 40).rightClick().whileSneaking();
        set(scene, comparator, BlockStateProperties.POWERED, false);
        set(scene, wire, BlockStateProperties.POWER, 0);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(counter))
            .text("Click it to add one by hand. Sneak and click with an empty hand to reset it.");
        scene.idle(120);
    }

    // ---- Telescope ---------------------------------------------------------------------------------------------------

    public static void telescope(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trades/telescope", "Reading the Sky");
        start(scene, 5, 1.1f);
        BlockPos scope = util.grid().at(2, 1, 2);
        show(scene, util.select().position(scope));
        scene.overlay().showControls(util.vector().topOf(scope), Pointing.DOWN, 40).rightClick();
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(scope))
            .text("Click the Telescope to read the time of day, the weather, the phase of the moon and whether the sky above it is open.");
        scene.idle(140);
    }

    // ---- Clockwork Timer ---------------------------------------------------------------------------------------------

    public static void clockworkTimer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trades/clockwork_timer", "The Clockwork Timer");
        start(scene, 7, 1f);
        BlockPos timer = util.grid().at(3, 1, 3);
        BlockPos comparator = util.grid().at(2, 1, 3);
        BlockPos wire = util.grid().at(3, 1, 2);
        BlockPos lamp = util.grid().at(3, 1, 1);
        Selection kinetics = util.select().fromTo(3, 1, 3, 4, 1, 3);
        show(scene, kinetics);
        show(scene, util.select().fromTo(3, 1, 1, 3, 1, 2));
        scene.world().setKineticSpeed(kinetics, 16);
        scene.effects().rotationSpeedIndicator(timer);
        for (int i = 0; i < 3; i++) {
            scene.idle(30);
            set(scene, timer, BlockStateProperties.POWERED, true);
            set(scene, wire, BlockStateProperties.POWER, 15);
            set(scene, lamp, BlockStateProperties.LIT, true);
            scene.effects().indicateRedstone(timer);
            scene.idle(5);
            set(scene, timer, BlockStateProperties.POWERED, false);
            set(scene, wire, BlockStateProperties.POWER, 0);
            set(scene, lamp, BlockStateProperties.LIT, false);
        }
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(timer))
            .text("A shaft through its side drives the Clockwork Timer, at 1 su per RPM. It gives a short redstone pulse again and again.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(timer))
            .text("The faster it turns, the sooner the next pulse: about every 1280 divided by RPM ticks, so 80 ticks at 16 RPM.");
        scene.idle(140);

        show(scene, util.select().position(comparator));
        scene.effects().indicateRedstone(comparator);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(comparator))
            .text("A comparator reads how close the next pulse is.");
        scene.idle(110);
    }
}

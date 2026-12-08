package com.more_recipes.even_more_recipes.quartz.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzDeviceSceneKit.chestItem;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzDeviceSceneKit.collectorCharge;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzDeviceSceneKit.dust;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzDeviceSceneKit.lamp;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzDeviceSceneKit.machineInput;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzDeviceSceneKit.machineState;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzDeviceSceneKit.mob;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzDeviceSceneKit.receptacleSlot;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzDeviceSceneKit.redstoneBlock;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzDeviceSceneKit.relaySlot;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzDeviceSceneKit.tankFluid;

import java.util.Random;

import com.more_recipes.even_more_recipes.quartz.ender.Ender;
import com.more_recipes.even_more_recipes.quartz.ender.EnderLens;
import com.more_recipes.even_more_recipes.quartz.ender.EnderRelayBlockEntity;
import com.more_recipes.even_more_recipes.quartz.extras.CrystalChimesBlock;
import com.more_recipes.even_more_recipes.quartz.ponder.QuartzDevicePonderTags;
import com.more_recipes.even_more_recipes.quartz.prismatic.PrismLampBlock;
import com.more_recipes.even_more_recipes.quartz.rose.QuartzSequencerBlockEntity;
import com.more_recipes.even_more_recipes.quartz.tuning.TuningCrystals;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingBehaviour.Mode;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Quartz update's device scenes (Q16d): Oscillator, Sequencer, Piezo Generator, Tesla Coil, Storm Engine, Growth
 * Crystal, Greenhouse Controller, Sound Dampener, Onyx Ward, Null Field Generator, Prism Lamp, Crystal Chimes and the
 * Dispatch Core, plus the Ender scenes of Q16e (Receptacle, Relay, Lens and Amplifier). Structures: {@code tools/ponder/quartz_devices.py} ({@code ponder/quartz_devices_*.nbt}); text: inline
 * literals numbered by {@code tools/gen_ponder_lang.py}.
 * <p>
 * Ponder has no server logic, so the scenes write pulses, lamp states, crop ages and collector charge by hand
 * ({@link QuartzDeviceSceneKit}). Numbers in the text are hand-copied from the block entities (see
 * {@code guide/systems/quartz.md}): change them together.
 */
public final class QuartzDeviceScenes {

    private QuartzDeviceScenes() {}

    /** Called from {@code QuartzDevicePonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = QuartzDevicePonderTags.QUARTZ_DEVICES;
        helper.forComponents(id("quartz_oscillator"))
            .addStoryBoard("quartz_devices_oscillator", QuartzDeviceScenes::oscillator, tag);
        helper.forComponents(id("quartz_sequencer"))
            .addStoryBoard("quartz_devices_sequencer", QuartzDeviceScenes::sequencer, tag);
        helper.forComponents(id("piezo_generator"))
            .addStoryBoard("quartz_devices_piezo", QuartzDeviceScenes::piezo, tag);
        helper.forComponents(id("tesla_coil"))
            .addStoryBoard("quartz_devices_tesla", QuartzDeviceScenes::tesla, tag);
        helper.forComponents(id("storm_engine"))
            .addStoryBoard("quartz_devices_storm_engine", QuartzDeviceScenes::stormEngine, tag);
        helper.forComponents(id("growth_crystal"))
            .addStoryBoard("quartz_devices_growth_crystal", QuartzDeviceScenes::growthCrystal, tag);
        helper.forComponents(id("greenhouse_controller"))
            .addStoryBoard("quartz_devices_greenhouse", QuartzDeviceScenes::greenhouse, tag);
        helper.forComponents(id("sound_dampener"))
            .addStoryBoard("quartz_devices_sound_dampener", QuartzDeviceScenes::soundDampener, tag);
        helper.forComponents(id("onyx_ward"))
            .addStoryBoard("quartz_devices_onyx_ward", QuartzDeviceScenes::onyxWard, tag);
        helper.forComponents(id("null_field_generator"))
            .addStoryBoard("quartz_devices_null_field", QuartzDeviceScenes::nullField, tag);
        helper.forComponents(id("prism_lamp"))
            .addStoryBoard("quartz_devices_prism_lamp", QuartzDeviceScenes::prismLamp, tag);
        helper.forComponents(id("crystal_chimes"))
            .addStoryBoard("quartz_devices_crystal_chimes", QuartzDeviceScenes::crystalChimes, tag);
        helper.forComponents(id("dispatch_core"))
            .addStoryBoard("quartz_devices_dispatch_core", QuartzDeviceScenes::dispatchCore, tag);
        helper.forComponents(id("ender_receptacle"), id("ender_tuning_crystal"))
            .addStoryBoard("quartz_devices_ender_receptacle", QuartzDeviceScenes::enderReceptacle, tag);
        helper.forComponents(id("ender_relay"))
            .addStoryBoard("quartz_devices_ender_relay", QuartzDeviceScenes::enderRelay, tag);
        helper.forComponents(id("ender_lens"), id("ender_amplifier"))
            .addStoryBoard("quartz_devices_ender_upgrades", QuartzDeviceScenes::enderUpgrades, tag);
    }

    // ---- Oscillator --------------------------------------------------------------------------------------------

    /** One 3 tick pulse of the Oscillators of the given rows (z); each is at (1,1,z) with its lamp at (2,1,z). */
    private static void pulse(CreateSceneBuilder scene, int... rows) {
        for (int z : rows) {
            scene.world().modifyBlock(new BlockPos(1, 1, z), s -> s.setValue(BlockStateProperties.POWERED, true), false);
            lamp(scene, new BlockPos(2, 1, z), true);
        }
        scene.idle(3);
        for (int z : rows) {
            scene.world().modifyBlock(new BlockPos(1, 1, z), s -> s.setValue(BlockStateProperties.POWERED, false), false);
            lamp(scene, new BlockPos(2, 1, z), false);
        }
    }

    public static void oscillator(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_oscillator", "Keeping Time with the Quartz Oscillator");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos first = util.grid().at(1, 1, 1);
        Selection rowOne = util.select().fromTo(1, 1, 1, 2, 1, 1);
        Selection rowTwo = util.select().fromTo(1, 1, 3, 2, 1, 3);
        Selection rowThree = util.select().fromTo(1, 1, 5, 2, 1, 5);

        scene.idle(5);
        scene.world().showSection(rowOne, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(first))
            .text("The Quartz Oscillator is a redstone clock. It sends a 1 tick pulse out of its front, at full strength, once every period.");
        scene.idle(10);
        for (int i = 0; i < 5; i++) {
            pulse(scene, 1);
            scene.idle(17);
        }
        scene.idle(10);

        scene.overlay().showControls(util.vector().topOf(first), Pointing.DOWN, 60).rightClick();
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(first))
            .text("Set the period in the value box: from 2 to 1,200 ticks, as ticks or as seconds. It starts at 20 ticks, one second.");
        scene.idle(10);
        for (int i = 0; i < 5; i++) {
            pulse(scene, 1);
            scene.idle(17);
        }
        scene.idle(10);

        scene.world().showSection(rowTwo, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(1, 1, 3)))
            .text("The pulse is locked to the world clock, not to when the block was placed. Oscillators with the same period always pulse together, however far apart or whenever they were set up.");
        scene.idle(10);
        for (int i = 0; i < 4; i++) {
            pulse(scene, 1, 3);
            scene.idle(17);
        }
        scene.idle(10);

        scene.world().showSection(rowThree, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(1, 1, 5)))
            .text("A longer period fits the shorter ones: this one pulses every 40 ticks, always on the same tick as every second pulse of the others. Nothing is scheduled, so even hundreds of them cost almost nothing.");
        scene.idle(10);
        for (int i = 0; i < 6; i++) {
            if (i % 2 == 0)
                pulse(scene, 1, 3, 5);
            else
                pulse(scene, 1, 3);
            scene.idle(17);
        }
        scene.idle(20);
        scene.markAsFinished();
    }

    // ---- Sequencer ---------------------------------------------------------------------------------------------

    /** The sequencer's output at {@code strength}: three pieces of dust and a lamp, which lights when any power reaches it. */
    private static void output(CreateSceneBuilder scene, int strength) {
        for (int i = 0; i < 3; i++)
            dust(scene, new BlockPos(3 + i, 1, 2), strength - i);
        lamp(scene, new BlockPos(6, 1, 2), strength - 2 > 0);
    }

    public static void sequencer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_sequencer", "Playing Patterns with the Quartz Sequencer");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.75f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos oscPos = util.grid().at(1, 1, 2);
        BlockPos seqPos = util.grid().at(2, 1, 2);
        Selection osc = util.select().position(oscPos);
        Selection seq = util.select().position(seqPos);
        Selection line = util.select().fromTo(3, 1, 2, 6, 1, 2);

        // The pattern of the first six steps; the rest stay at 0.
        int[] pattern = {15, 0, 9, 4, 0, 12};
        scene.world().modifyBlockEntity(seqPos, QuartzSequencerBlockEntity.class, be -> {
            for (int i = 0; i < pattern.length; i++)
                be.setStrength(i, pattern[i]);
        });

        scene.idle(5);
        scene.world().showSection(seq, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(seqPos))
            .text("The Quartz Sequencer plays a pattern of 16 steps. Each step has its own output strength from 0 to 15, and the output leaves the front.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(seqPos), Pointing.DOWN, 70).rightClick();
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(seqPos))
            .text("Right-click it to edit the pattern: click or drag a column to set a strength, right-click a column for 0. Buttons clear the pattern or send it back to step 1. A new sequencer plays 15 on step 1 and 0 on the rest.");
        scene.idle(130);

        scene.world().showSection(line, Direction.WEST);
        scene.idle(5);
        output(scene, 15);
        scene.world().showSection(osc, Direction.EAST);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(seqPos))
            .text("Every time the signal on the back turns on, the sequencer moves one step on, and after step 16 it starts again. Here an Oscillator gives the beat; only the rising edge counts, so a long signal moves it once.");
        scene.idle(10);
        for (int i = 1; i <= 12; i++) {
            scene.world().modifyBlock(oscPos, s -> s.setValue(BlockStateProperties.POWERED, true), false);
            scene.world().modifyBlock(seqPos, s -> s.setValue(BlockStateProperties.POWERED, true), false);
            scene.world().modifyBlockEntity(seqPos, QuartzSequencerBlockEntity.class, QuartzSequencerBlockEntity::advance);
            output(scene, i < pattern.length ? pattern[i] : 0);
            scene.idle(3);
            scene.world().modifyBlock(oscPos, s -> s.setValue(BlockStateProperties.POWERED, false), false);
            scene.world().modifyBlock(seqPos, s -> s.setValue(BlockStateProperties.POWERED, false), false);
            scene.idle(17);
        }

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(seqPos))
            .text("A Comparator next to it reads the step number, 0 to 15, so a sequencer can also drive a counter. Goggles show the current step and the whole pattern.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Piezo Generator ---------------------------------------------------------------------------------------

    public static void piezo(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_piezo", "Power from Pressing with the Piezo Generator");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos piezoPos = util.grid().at(3, 1, 2);
        BlockPos pressPos = util.grid().at(3, 3, 2);
        Selection generator = util.select().fromTo(1, 1, 2, 5, 1, 2);
        Selection press = util.select().fromTo(3, 1, 3, 3, 3, 3).add(util.select().position(pressPos));
        Selection pressDrive = util.select().position(3, 3, 3).add(util.select().position(pressPos));

        scene.idle(5);
        scene.world().showSection(generator, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(piezoPos))
            .text("The Piezo Generator makes rotation from impact: every time a Mechanical Press hammers it, it spins.");
        scene.idle(110);

        scene.world().showSection(press, Direction.DOWN);
        scene.world().setKineticSpeed(pressDrive, 32);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pressPos, Direction.WEST))
            .text("Put a press two blocks above it, with one block of air between. The press hammers the block under its head, and that is the generator.");
        scene.idle(110);

        scene.world().modifyBlockEntity(pressPos, MechanicalPressBlockEntity.class,
            be -> be.getPressingBehaviour().start(Mode.WORLD));
        scene.idle(32);
        scene.world().setKineticSpeed(generator, 32);
        scene.effects().indicateSuccess(piezoPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(piezoPos))
            .text("Each strike gives 32 RPM at 8 stress units per RPM, 256 in all, for 3 seconds. The press has to keep working: a strike inside those 3 seconds starts them again.");
        scene.idle(30);
        scene.world().modifyBlockEntity(pressPos, MechanicalPressBlockEntity.class,
            be -> be.getPressingBehaviour().start(Mode.WORLD));
        scene.idle(100);

        scene.world().setKineticSpeed(generator, 0);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(piezoPos))
            .text("With no more strikes it stops by itself. A press working on a Depot or Basin over the generator also works, from three blocks up, because the hit goes through the block between.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Tesla Coil --------------------------------------------------------------------------------------------

    public static void tesla(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_tesla", "Zapping Monsters with the Tesla Coil");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.75f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos coilPos = util.grid().at(2, 1, 3);
        Selection drive = util.select().fromTo(0, 1, 3, 2, 1, 3);
        Vec3 coilCentre = new Vec3(2.5, 1.5, 3.5);
        Vec3 zombieCentre = new Vec3(5.5, 1.9, 3.5);

        scene.idle(5);
        scene.world().showSection(drive, Direction.EAST);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(coilPos))
            .text("The Tesla Coil is a defence for your base. It is a stress consumer, 8 stress units per RPM, and it needs 64 RPM to work.");
        scene.idle(110);

        ElementLink<EntityElement> zombie = mob(scene, EntityType.ZOMBIE, new Vec3(5.5, 1, 3.5), 90);
        mob(scene, EntityType.SHEEP, new Vec3(5.5, 1, 5.5), 90);
        scene.idle(10);
        scene.world().setKineticSpeed(drive, 32);
        scene.overlay().showText(90)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(coilPos))
            .text("Turning slower than 64 RPM, it does nothing at all.");
        scene.idle(100);

        scene.world().setKineticSpeed(drive, 64);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(zombieCentre)
            .text("At 64 RPM or more, once a second it zaps up to 3 hostile mobs within 8 blocks, the nearest first, for 4 damage each. Animals, villagers and players are never touched.");
        scene.idle(5);
        for (int zap = 0; zap < 4; zap++) {
            for (int step = 0; step <= 8; step++) {
                Vec3 point = coilCentre.add(zombieCentre.subtract(coilCentre).scale(step / 8.0));
                scene.effects().emitParticles(point, scene.effects().simpleParticleEmitter(ParticleTypes.ELECTRIC_SPARK, Vec3.ZERO),
                    1f, 2);
            }
            scene.effects().emitParticles(zombieCentre, scene.effects().simpleParticleEmitter(ParticleTypes.END_ROD, Vec3.ZERO),
                3f, 2);
            scene.world().modifyEntity(zombie, entity -> {
                if (entity instanceof LivingEntity living) {
                    living.hurtTime = 10;
                    living.hurtDuration = 10;
                }
            });
            scene.idle(20);
        }
        scene.idle(30);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(coilPos))
            .text("It stops while the network is overstressed. A few coils around a door or a farm keep the night shift quiet without a single sword.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Storm Engine ------------------------------------------------------------------------------------------

    public static void stormEngine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_storm_engine", "Burning Lightning with the Storm Engine");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos enginePos = util.grid().at(3, 1, 2);
        BlockPos northCollector = util.grid().at(3, 1, 1);
        BlockPos southCollector = util.grid().at(3, 1, 3);
        BlockPos northRod = util.grid().at(3, 2, 1);
        BlockPos southRod = util.grid().at(3, 2, 3);
        Selection line = util.select().fromTo(1, 1, 2, 5, 1, 2);
        Selection collectors = util.select().fromTo(3, 1, 1, 3, 2, 1).add(util.select().fromTo(3, 1, 3, 3, 2, 3));

        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(enginePos))
            .text("The Storm Engine is a generator that burns stored lightning. It draws it from the Storm Collectors touching it.");
        scene.idle(110);

        scene.world().showSection(collectors, Direction.DOWN);
        scene.idle(20);
        scene.overlay().showText(100)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(enginePos))
            .text("With no charge in any collector next to it, it stands still and tries again every half second.");
        scene.idle(110);

        for (BlockPos rod : new BlockPos[] {northRod, southRod})
            scene.world().modifyBlock(rod, s -> s.setValue(BlockStateProperties.POWERED, true), false);
        scene.effects().emitParticles(util.vector().topOf(northRod), scene.effects().simpleParticleEmitter(
            ParticleTypes.ELECTRIC_SPARK, new Vec3(0, .15, 0)), 8f, 12);
        scene.effects().emitParticles(util.vector().topOf(southRod), scene.effects().simpleParticleEmitter(
            ParticleTypes.ELECTRIC_SPARK, new Vec3(0, .15, 0)), 8f, 12);
        scene.idle(6);
        collectorCharge(scene, northCollector, 1000);
        collectorCharge(scene, southCollector, 1000);
        scene.world().setKineticSpeed(line, 64);
        scene.effects().indicateSuccess(enginePos);
        scene.idle(10);
        for (BlockPos rod : new BlockPos[] {northRod, southRod})
            scene.world().modifyBlock(rod, s -> s.setValue(BlockStateProperties.POWERED, false), false);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(enginePos))
            .text("With charge it turns at 64 RPM and gives 256 stress units per RPM, 16,384 in all. Every half second it takes 1 charge from the first collector that has any, and runs on that.");
        scene.idle(140);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(southCollector))
            .text("That is 2 charge a second. One lightning strike on a rod, 1,000 charge, runs it for over 8 minutes. Rain refills 1 charge a second and a thunderstorm 5, so under a thunderstorm one collector keeps it going for good.");
        scene.idle(150);

        collectorCharge(scene, northCollector, 0);
        collectorCharge(scene, southCollector, 0);
        scene.world().setKineticSpeed(line, 0);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(enginePos))
            .text("When the collectors run dry it stops, and starts again by itself the moment one has charge. A collector's own comparator output tells you how much is left.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Growth Crystal ----------------------------------------------------------------------------------------

    public static void growthCrystal(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_growth_crystal", "Speeding Crops Up with the Growth Crystal");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos crystalPos = util.grid().at(3, 1, 3);
        Selection crystal = util.select().position(crystalPos);
        Selection crops = util.select().fromTo(0, 1, 0, 6, 1, 6).substract(crystal);

        scene.idle(5);
        scene.world().showSection(crops, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(crystal, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(crystalPos))
            .text("The Growth Crystal gives the plants around it extra growth ticks. It needs no power, no water and no fuel: just place it among the crops.");
        scene.idle(10);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.WHITE, "reach", new AABB(0, 0, 0, 7, 3, 7), 110);
        scene.idle(110);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(crystalPos))
            .text("Every 2 seconds it picks random spots in a box 3 blocks to each side and 1 up and down. Up to 4 crops, saplings or other growing plants it finds get a growth tick, the same one that grows them naturally.");
        Random random = new Random(7);
        for (int i = 0; i < 22; i++) {
            int x = random.nextInt(7), z = random.nextInt(7);
            if (x == 3 && z == 3)
                continue;
            BlockPos pos = util.grid().at(x, 1, z);
            scene.world().modifyBlock(pos, s -> s.setValue(BlockStateProperties.AGE_7, Math.min(7, s.getValue(BlockStateProperties.AGE_7) + 2)), false);
            scene.effects().emitParticles(util.vector().centerOf(pos), scene.effects().particleEmitterWithinBlockSpace(
                ParticleTypes.HAPPY_VILLAGER, Vec3.ZERO), 1f, 2);
            scene.idle(8);
        }
        scene.idle(10);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(crystalPos))
            .text("It does not scan the box, so it costs next to nothing. It also wakes sleeping Budding Quartz, and the crystals of several Growth Crystals add up where their boxes overlap.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Greenhouse Controller ---------------------------------------------------------------------------------

    public static void greenhouse(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_greenhouse", "Farming Indoors with the Greenhouse Controller");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos controllerPos = util.grid().at(3, 1, 5);
        Selection room = util.select().fromTo(2, 1, 2, 4, 2, 4);
        Selection crops = util.select().fromTo(2, 1, 2, 4, 1, 4);
        Selection walls = util.select().fromTo(1, 1, 1, 5, 2, 5).substract(room).substract(util.select().position(controllerPos));
        Selection roof = util.select().fromTo(1, 3, 1, 5, 3, 5);
        Selection controller = util.select().fromTo(3, 1, 5, 3, 1, 6);

        scene.idle(5);
        scene.world().showSection(crops, Direction.DOWN);
        scene.world().showSection(walls, Direction.DOWN);
        scene.idle(20);
        scene.world().showSection(roof, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(3, 3, 3)))
            .text("A Greenhouse Controller turns an enclosed room into an automatic farm. The room can be up to 9 by 9 blocks and 6 high.");
        scene.idle(130);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(util.grid().at(3, 3, 3)))
            .text("The walls must be full blocks, glass, farmland or the controller itself. Every block over the room must be glass, so the sun shines in. Any gap or other roof and it does not work.");
        scene.idle(140);

        scene.world().showSection(controller, Direction.NORTH);
        scene.world().setKineticSpeed(controller, 64);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(controllerPos, Direction.EAST))
            .text("Put it in a wall facing the room, with a shaft behind it. It takes 16 stress units per RPM and needs 64 RPM.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().blockSurface(controllerPos, Direction.EAST), Pointing.LEFT, 50).rightClick()
            .withItem(new ItemStack(Items.WATER_BUCKET));
        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(controllerPos, Direction.EAST))
            .text("It drinks water, nothing else: a 1,000 mB tank filled by pipe, Fluid Canister or bucket from any side but the shaft. Each pass that grows something costs 10 mB.");
        scene.idle(120);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(3, 1, 3)))
            .text("Every second it gives 16 of the room's plants a growth tick, using the sunlight that shines in through the glass.");
        for (int i = 0; i < 7; i++) {
            scene.world().modifyBlocks(crops, s -> s.setValue(BlockStateProperties.AGE_7, Math.min(7, s.getValue(BlockStateProperties.AGE_7) + 1)), false);
            scene.effects().emitParticles(util.vector().centerOf(3, 1, 3), scene.effects().particleEmitterWithinBlockSpace(
                ParticleTypes.HAPPY_VILLAGER, Vec3.ZERO), 2f, 2);
            scene.idle(20);
        }
        scene.idle(10);

        scene.world().modifyBlocks(crops, s -> s.setValue(BlockStateProperties.AGE_7, 0), false);
        scene.effects().indicateSuccess(controllerPos);
        scene.overlay().showControls(util.vector().topOf(3, 1, 3), Pointing.DOWN, 40).withItem(new ItemStack(Items.WHEAT));
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(controllerPos, Direction.EAST))
            .text("Fully grown crops are harvested and replanted for free, up to 32 per pass. The drops go into a 27 slot output that funnels and pipes can empty from any side. Trees, stems, cane and cactus are only grown, never cut.");
        scene.idle(150);

        scene.world().destroyBlock(util.grid().at(3, 3, 3));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(util.grid().at(3, 3, 3)))
            .text("Break the roof and the room is open again: the controller stops. Goggles tell you why, and how many plants it found.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Sound Dampener ----------------------------------------------------------------------------------------

    public static void soundDampener(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_sound_dampener", "Quieting Machines with the Sound Dampener");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos notePos = util.grid().at(1, 1, 2);
        BlockPos dampenerPos = util.grid().at(3, 1, 2);

        scene.idle(5);
        scene.world().showSection(util.select().position(notePos), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(notePos))
            .text("Presses, saws, mixers and fans make a lot of noise when you build a big factory.");
        for (int i = 0; i < 3; i++) {
            scene.effects().emitParticles(util.vector().topOf(notePos), scene.effects().simpleParticleEmitter(
                ParticleTypes.NOTE, new Vec3(0, .1, 0)), 3f, 3);
            scene.idle(25);
        }
        scene.idle(20);

        scene.world().showSection(util.select().position(dampenerPos), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(dampenerPos))
            .text("The Sound Dampener quiets every block sound that starts within 8 blocks of it to a tenth of its volume: machines, doors, note blocks and more.");
        for (int i = 0; i < 4; i++) {
            scene.effects().emitParticles(util.vector().topOf(notePos), scene.effects().simpleParticleEmitter(
                ParticleTypes.NOTE, new Vec3(0, .1, 0)), 1f, 1);
            scene.idle(30);
        }
        scene.idle(10);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(dampenerPos))
            .text("Mobs, music, weather and your own footsteps are left alone. It needs no power, and each player hears the difference on their own client.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Onyx Ward ---------------------------------------------------------------------------------------------

    public static void onyxWard(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_onyx_ward", "Keeping Monsters Away with the Onyx Ward");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos wardPos = util.grid().at(3, 1, 3);

        scene.idle(5);
        scene.world().showSection(util.select().position(wardPos), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(wardPos))
            .text("The Onyx Ward stops monsters from spawning on their own within 16 blocks of it, by day, by night and in the dark. It needs no power.");
        scene.idle(10);
        for (int[] spot : new int[][] {{0, 1}, {5, 0}, {6, 4}, {1, 5}, {4, 6}}) {
            scene.effects().createRedstoneParticles(util.grid().at(spot[0], 1, spot[1]), 0xFF3030, 12);
            scene.idle(12);
        }
        scene.idle(60);

        mob(scene, EntityType.SHEEP, new Vec3(1.5, 1, 4.5), 0);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(new Vec3(1.5, 1.8, 4.5))
            .text("Only monsters are stopped, and only natural spawning and world generation. Animals and villagers still spawn, and spawners, spawn eggs, commands, raids, patrols and structures are not affected.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Null Field Generator ----------------------------------------------------------------------------------

    public static void nullField(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_null_field", "Safe Blasting with the Null Field Generator");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos generatorPos = util.grid().at(2, 1, 3);
        BlockPos tntPos = util.grid().at(6, 1, 3);
        Selection generator = util.select().position(2, 0, 3).add(util.select().position(generatorPos));
        Selection wall = util.select().fromTo(7, 1, 1, 7, 2, 5);
        Selection tnt = util.select().position(tntPos);

        scene.idle(5);
        scene.world().showSection(wall, Direction.WEST);
        scene.world().showSection(tnt, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(generator, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(generatorPos))
            .text("Explosions break blocks, throw them around and start fires. Idle, the Null Field Generator changes nothing.");
        scene.idle(120);

        scene.world().destroyBlock(tntPos);
        scene.effects().emitParticles(util.vector().centerOf(tntPos), scene.effects().simpleParticleEmitter(
            ParticleTypes.EXPLOSION_EMITTER, Vec3.ZERO), 1f, 1);
        for (int z = 2; z <= 4; z++)
            for (int y = 1; y <= 2; y++)
                scene.world().destroyBlock(util.grid().at(7, y, z));
        scene.overlay().showText(90)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(7, 1, 3))
            .text("An explosion with the field off blows a hole in the wall.");
        scene.idle(100);

        scene.world().restoreBlocks(wall);
        scene.world().restoreBlocks(tnt);
        scene.idle(15);
        scene.world().setKineticSpeed(generator, 64);
        scene.effects().indicateSuccess(generatorPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(generatorPos))
            .text("Turning at 64 RPM or more, at 32 stress units per RPM, it makes a field with a radius of 24 blocks.");
        scene.idle(130);

        scene.world().destroyBlock(tntPos);
        scene.effects().emitParticles(util.vector().centerOf(tntPos), scene.effects().simpleParticleEmitter(
            ParticleTypes.EXPLOSION_EMITTER, Vec3.ZERO), 1f, 1);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(7, 1, 3))
            .text("Any explosion centred inside the field breaks no blocks, drops nothing and starts no fire. Creepers and TNT become harmless to your build. Creatures standing close still take the damage.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Prism Lamp --------------------------------------------------------------------------------------------

    public static void prismLamp(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_prism_lamp", "Colours on Demand with the Prism Lamp");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        int[] lampX = {1, 3, 5};
        // The step on which each lamp is powered.
        int[] start = {0, 4, 7};

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 1, 5, 1, 1), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(lampX[0], 1, 1))
            .text("A Prism Lamp shines when powered, and its colour changes once a second: red, orange, yellow, green, cyan, blue, violet, and round again.");
        for (int step = 0; step < 14; step++) {
            for (int l = 0; l < 3; l++) {
                if (step == start[l])
                    redstoneBlock(scene, new BlockPos(lampX[l], 1, 2), true);
                if (step >= start[l]) {
                    int colour = (step - start[l]) % PrismLampBlock.COLOR.getPossibleValues().size();
                    scene.world().modifyBlock(new BlockPos(lampX[l], 1, 1),
                        s -> s.setValue(PrismLampBlock.LIT, true).setValue(PrismLampBlock.COLOR, colour), false);
                }
            }
            if (step == 5)
                scene.overlay().showText(120)
                    .attachKeyFrame()
                    .placeNearTarget()
                    .colored(PonderPalette.FAST)
                    .pointAt(util.vector().topOf(lampX[1], 1, 1))
                    .text("Each lamp starts on red when it gets power, so lamps powered at different moments show different colours side by side.");
            scene.idle(20);
        }

        for (int l = 0; l < 3; l++) {
            redstoneBlock(scene, new BlockPos(lampX[l], 1, 2), false);
            scene.world().modifyBlock(new BlockPos(lampX[l], 1, 1), s -> s.setValue(PrismLampBlock.LIT, false), false);
        }
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(lampX[1], 1, 1))
            .text("Without power it goes dark at once and lights up red again next time. It gives full light, like a Redstone Lamp. Prisms come from the Glassworks.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Crystal Chimes ----------------------------------------------------------------------------------------

    public static void crystalChimes(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_crystal_chimes", "Wind Chimes for Fans: the Crystal Chimes");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos chimesPos = util.grid().at(4, 1, 2);
        BlockPos comparatorPos = util.grid().at(4, 1, 3);
        BlockPos lampPos = util.grid().at(4, 1, 4);
        Selection chimes = util.select().position(4, 1, 2).add(util.select().position(4, 2, 2));
        Selection fan = util.select().fromTo(0, 1, 2, 1, 1, 2);
        Selection redstone = util.select().fromTo(4, 1, 3, 4, 1, 4);

        scene.idle(5);
        scene.world().showSection(chimes, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(chimesPos))
            .text("Crystal Chimes hang from the underside of a solid block or a chain, and ring when an air current from a fan blows through them.");
        scene.idle(120);

        scene.world().showSection(fan, Direction.EAST);
        scene.idle(10);
        scene.world().setKineticSpeed(fan, 32);
        scene.idle(25);
        scene.world().showSection(redstone, Direction.NORTH);
        scene.idle(10);
        for (int i = 0; i < 4; i++) {
            scene.world().modifyBlock(chimesPos, s -> s.setValue(CrystalChimesBlock.RINGING, true), false);
            scene.world().modifyBlock(comparatorPos, s -> s.setValue(BlockStateProperties.POWERED, true), false);
            lamp(scene, lampPos, true);
            scene.effects().emitParticles(util.vector().centerOf(chimesPos), scene.effects().particleEmitterWithinBlockSpace(
                ParticleTypes.NOTE, new Vec3(0, .1, 0)), 2f, 3);
            if (i == 0)
                scene.overlay().showText(140)
                    .attachKeyFrame()
                    .placeNearTarget()
                    .colored(PonderPalette.FAST)
                    .pointAt(util.vector().topOf(chimesPos))
                    .text("Any Encased Fan, Fan Extension or nozzle whose current reaches them sets them off, from up to 12 blocks away in a straight line. A full block in between blocks the sound. They chime every 1 to 2 seconds.");
            scene.idle(35);
        }

        scene.world().setKineticSpeed(fan, 0);
        scene.world().modifyBlock(chimesPos, s -> s.setValue(CrystalChimesBlock.RINGING, false), false);
        scene.world().modifyBlock(comparatorPos, s -> s.setValue(BlockStateProperties.POWERED, false), false);
        lamp(scene, lampPos, false);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(comparatorPos))
            .text("A Comparator reads 15 while they ring, which makes them a wind sensor: use it to know when a fan line is running, or to alarm when it is not.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Dispatch Core -----------------------------------------------------------------------------------------

    public static void dispatchCore(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_dispatch_core", "Keeping Stock with the Dispatch Core");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos corePos = util.grid().at(1, 1, 2);
        BlockPos portOne = util.grid().at(5, 1, 1);
        BlockPos portTwo = util.grid().at(5, 1, 3);
        Selection core = util.select().position(corePos);
        Selection rigOne = util.select().position(4, 0, 1).add(util.select().fromTo(4, 1, 1, 5, 1, 1))
            .add(util.select().position(5, 2, 1));
        Selection rigTwo = util.select().fromTo(4, 1, 3, 5, 1, 3).add(util.select().position(5, 2, 3));

        scene.idle(5);
        scene.world().showSection(core, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(corePos), Pointing.DOWN, 50).rightClick()
            .withItem(AllBlocks.STOCK_LINK.asStack());
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(corePos))
            .text("The Dispatch Core keeps your storage stocked. Tune it to a logistics network by clicking a Stock Link with it, like a Factory Gauge. Use it to set goals: up to 18 items, each with the amount to keep in stock.");
        scene.idle(130);

        scene.world().showSection(rigOne, Direction.WEST);
        scene.idle(5);
        scene.world().showSection(rigTwo, Direction.WEST);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(portOne))
            .text("It works through Production Ports on your machines. About every 5 seconds it counts the network's stock and, for each goal that is short, orders whole crafts from the ports that make that item, sharing them out starting with the idle ones.");
        scene.idle(10);
        scene.effects().indicateSuccess(portOne);
        scene.effects().indicateSuccess(portTwo);
        scene.idle(130);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(portTwo))
            .text("If an ingredient is short and another port makes it, that becomes a goal of its own, up to 3 steps deep. An ingredient nothing makes is never ordered: the goal reads Missing and shows what is lacking.");
        scene.idle(150);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(corePos))
            .text("Ports it manages pause when nothing is needed, and other ports are left alone. Use one core per network. A Display Link on it can show each goal with its stock, its target and its status.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Ender Receptacle (Q16e) -------------------------------------------------------------------------------

    public static void enderReceptacle(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_ender_receptacle", "Sending Outputs Away with the Ender Receptacle");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.75f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos crusherPos = util.grid().at(1, 1, 4);
        BlockPos receptaclePos = util.grid().at(6, 1, 4);
        BlockPos funnelPos = util.grid().at(7, 1, 4);
        Selection crusher = util.select().position(crusherPos);
        Selection kinetics = util.select().position(1, 0, 4).add(crusher);
        Selection receptacle = util.select().position(receptaclePos);
        Selection outFunnel = util.select().fromTo(7, 1, 4, 8, 1, 4);

        scene.idle(5);
        scene.world().showSection(crusher, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 32);
        scene.idle(5);
        scene.world().showSection(receptacle, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(receptaclePos), Pointing.DOWN, 50).rightClick()
            .withItem(TuningCrystals.ENDER.toStack());
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(receptaclePos))
            .text("The Ender Receptacle holds 9 stacks. Right-click it with an Ender Tuning Crystal to bind the crystal to it: the crystal remembers the receptacle's position and dimension.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(crusherPos), Pointing.DOWN, 50).rightClick()
            .withItem(TuningCrystals.ENDER.toStack());
        scene.idle(10);
        scene.effects().indicateSuccess(crusherPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(crusherPos))
            .text("Then fit the bound crystal into a Workshop machine's crystal slot, like any Machine Upgrade: right-click the machine with it. Here a Jaw Crusher has one slot, and Compressed machines have two.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().topOf(crusherPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.COBBLESTONE));
        scene.idle(10);
        machineInput(scene, crusherPos, 0, new ItemStack(Items.COBBLESTONE, 16));
        machineState(scene, crusherPos, State.RUNNING);
        scene.idle(50);
        machineInput(scene, crusherPos, 0, ItemStack.EMPTY);
        machineState(scene, crusherPos, State.IDLE);
        receptacleSlot(scene, receptaclePos, 0, new ItemStack(Items.GRAVEL, 16));
        scene.effects().indicateSuccess(receptaclePos);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(receptaclePos))
            .text("When a run finishes, the machine's item outputs (results and leftovers) appear in the receptacle instead of its own output. It must be in the same dimension, in a loaded chunk and within 64 blocks. Otherwise the machine keeps its outputs.");
        scene.idle(150);

        scene.world().showSection(outFunnel, Direction.WEST);
        scene.idle(15);
        scene.world().flapFunnel(funnelPos, true);
        receptacleSlot(scene, receptaclePos, 0, ItemStack.EMPTY);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(funnelPos))
            .text("The receptacle is output only. Funnels, chutes, hoppers and arms can take items out of it, but nothing can be put in from outside, so a machine's crystal is the only way in.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(receptaclePos))
            .text("An empty-handed click gives you everything inside, and a Comparator reads how full it is. Fluids are not sent, only items, and a full receptacle makes the machine keep what does not fit.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Ender Relay (Q16e) ------------------------------------------------------------------------------------

    public static void enderRelay(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_ender_relay", "Moving Items and Fluids with Ender Relays");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos sourcePos = util.grid().at(0, 1, 5);
        BlockPos senderPos = util.grid().at(1, 1, 5);
        BlockPos receiverPos = util.grid().at(9, 1, 5);
        BlockPos targetPos = util.grid().at(10, 1, 5);
        BlockPos signalPos = util.grid().at(1, 2, 5);
        Selection senderSide = util.select().fromTo(0, 1, 5, 3, 1, 5).add(util.select().position(3, 0, 5));
        Selection receiverSide = util.select().fromTo(7, 1, 5, 10, 1, 5).add(util.select().position(7, 0, 5));
        Selection senderKinetics = util.select().fromTo(1, 1, 5, 3, 1, 5);
        Selection receiverKinetics = util.select().fromTo(7, 1, 5, 9, 1, 5);
        Selection sender = util.select().position(senderPos);
        Selection receiver = util.select().position(receiverPos);

        ItemStack iron = new ItemStack(Items.IRON_INGOT);
        ItemStack gold = new ItemStack(Items.GOLD_INGOT);

        scene.idle(5);
        scene.world().showSection(senderSide, Direction.EAST);
        scene.idle(15);
        scene.world().setKineticSpeed(senderKinetics, 32);
        chestItem(scene, sourcePos, new ItemStack(Items.COBBLESTONE, 4 * EnderRelayBlockEntity.ITEMS_PER_PASS));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(senderPos))
            .text("An Ender Relay works on the block it faces, here a chest, and takes rotation on the shaft behind it. It needs 16 stress units per RPM and at least 32 RPM, and does nothing while it turns slower.");
        scene.idle(140);

        scene.overlay().showControls(relaySlot(senderPos, true), Pointing.DOWN, 30).withItem(iron);
        scene.idle(5);
        scene.overlay().showControls(relaySlot(senderPos, false), Pointing.DOWN, 30).withItem(gold);
        scene.idle(10);
        scene.world().modifyBlockEntityNBT(sender, EnderRelayBlockEntity.class, nbt -> {
            nbt.put("FrequencyFirst", iron.saveOptional(scene.world().getHolderLookupProvider()));
            nbt.put("FrequencyLast", gold.saveOptional(scene.world().getHolderLookupProvider()));
        });
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(relaySlot(senderPos, true))
            .text("Set a frequency with two items on its top face, like a Redstone Link. A relay with both slots empty is not on any frequency.");
        scene.idle(120);

        scene.world().showSection(receiverSide, Direction.WEST);
        scene.idle(10);
        scene.world().setKineticSpeed(receiverKinetics, 32);
        scene.idle(5);
        scene.overlay().showControls(relaySlot(receiverPos, true), Pointing.DOWN, 30).withItem(iron);
        scene.idle(5);
        scene.overlay().showControls(relaySlot(receiverPos, false), Pointing.DOWN, 30).withItem(gold);
        scene.idle(10);
        scene.world().modifyBlockEntityNBT(receiver, EnderRelayBlockEntity.class, nbt -> {
            nbt.put("FrequencyFirst", iron.saveOptional(scene.world().getHolderLookupProvider()));
            nbt.put("FrequencyLast", gold.saveOptional(scene.world().getHolderLookupProvider()));
        });
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(receiverPos))
            .text("A second relay with the same two items is its pair. It can stand at any distance, as long as it is in the same dimension, and it needs its own shaft turning at 32 RPM or more.");
        scene.idle(140);

        redstoneBlock(scene, signalPos, true);
        scene.effects().indicateRedstone(signalPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(signalPos))
            .text("A relay that has a redstone signal is the sender. Every other running relay on its frequency is a receiver.");
        scene.idle(130);

        for (int pass = 1; pass <= 4; pass++) {
            chestItem(scene, sourcePos, new ItemStack(Items.COBBLESTONE, (4 - pass) * EnderRelayBlockEntity.ITEMS_PER_PASS));
            chestItem(scene, targetPos, new ItemStack(Items.COBBLESTONE, pass * EnderRelayBlockEntity.ITEMS_PER_PASS));
            scene.effects().indicateSuccess(targetPos);
            if (pass == 1)
                scene.overlay().showText(130)
                    .attachKeyFrame()
                    .placeNearTarget()
                    .colored(PonderPalette.FAST)
                    .pointAt(util.vector().topOf(targetPos))
                    .text("Every 10 ticks the sender moves up to 16 items from its chest into the receivers' chests, one by one in turn. Items are only moved, never made.");
            scene.idle(EnderRelayBlockEntity.INTERVAL * 2);
        }
        scene.idle(100);

        scene.world().setBlock(sourcePos, AllBlocks.FLUID_TANK.getDefaultState(), true);
        scene.world().setBlock(targetPos, AllBlocks.FLUID_TANK.getDefaultState(), true);
        scene.idle(5);
        tankFluid(scene, sourcePos, new FluidStack(Fluids.WATER, 4 * EnderRelayBlockEntity.FLUID_PER_PASS));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(targetPos))
            .text("Facing a tank, a relay moves fluid. The sender sends up to 1000 mB of one fluid per pass, so the same pair of relays moves items and fluids.");
        scene.idle(30);
        for (int pass = 1; pass <= 4; pass++) {
            tankFluid(scene, sourcePos, new FluidStack(Fluids.WATER, (4 - pass) * EnderRelayBlockEntity.FLUID_PER_PASS));
            tankFluid(scene, targetPos, new FluidStack(Fluids.WATER, pass * EnderRelayBlockEntity.FLUID_PER_PASS));
            scene.effects().indicateSuccess(targetPos);
            scene.idle(EnderRelayBlockEntity.INTERVAL * 2);
        }
        scene.idle(100);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(receiverPos))
            .text("With several receivers the sender takes them in turn. A receiver whose shaft is too slow, or whose target is full, is skipped. Wrench a relay to turn it towards another block.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Ender Lens and Ender Amplifier (Q16e) -----------------------------------------------------------------

    public static void enderUpgrades(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_devices_ender_upgrades", "Reaching Further with the Ender Lens and Amplifier");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos vacPos = util.grid().at(2, 1, 2);
        BlockPos receiverPos = util.grid().at(6, 1, 6);
        Vec3 centre = util.vector().centerOf(vacPos);
        Selection vacuum = util.select().position(vacPos);
        Selection vacuumKinetics = util.select().position(2, 0, 2).add(vacuum);
        Selection wireless = util.select().fromTo(0, 1, 6, 8, 1, 6);

        scene.idle(5);
        scene.world().showSection(vacuum, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(vacuumKinetics, 16);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.GREEN, "plain", new AABB(centre, centre).inflate(2), 70);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vacPos))
            .text("An Item Vacuum's reach is a sphere around it: 2 blocks at 16 RPM, up to 8 blocks at 256 RPM for the Andesite one.");
        scene.idle(90);

        scene.overlay().showControls(util.vector().topOf(vacPos), Pointing.DOWN, 50).rightClick()
            .withItem(Ender.ENDER_LENS.toStack());
        scene.idle(10);
        scene.effects().indicateSuccess(vacPos);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.FAST, "lens",
            new AABB(centre, centre).inflate(2 + EnderLens.EXTRA_RADIUS), 110);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(vacPos))
            .text("Right-click a vacuum of any tier with an Ender Lens to fit it: the reach grows by 2 blocks while the vacuum runs. One lens per vacuum, and it drops again when the vacuum is broken.");
        scene.idle(140);

        scene.world().showSection(wireless, Direction.NORTH);
        scene.world().setKineticSpeed(wireless, 32);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(receiverPos), Pointing.DOWN, 50).rightClick()
            .withItem(Ender.ENDER_AMPLIFIER.toStack());
        scene.idle(10);
        scene.effects().indicateSuccess(receiverPos);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(receiverPos))
            .text("Right-click a Kinetic Receiver with an Ender Amplifier and it hears its Transmitter from up to 1024 blocks instead of 256. One amplifier per receiver, and only the receiver needs it.");
        scene.idle(150);
        scene.markAsFinished();
    }
}

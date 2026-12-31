package com.more_recipes.even_more_recipes.bitsbobs.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import java.util.List;

import com.more_recipes.even_more_recipes.bitsbobs.BitsDrives;
import com.more_recipes.even_more_recipes.bitsbobs.ponder.BitsBobsPonderTags;
import com.more_recipes.even_more_recipes.hardware.Hardware;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlock;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlock.PistonState;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Bits & Bobs drives: Worm Drive, Screw Jack, Fastener Deployer and the Sprocket Chain Drives. Structures:
 * {@code tools/ponder/bitsbobs.py} ({@code ponder/bitsbobs/<name>.nbt}); text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}.
 * <p>
 * The Screw Jack and Fastener Deployer scenes copy the Steel piston scene's rig (the head row is slid onto the piston's
 * row and one pole is shown per block of travel). Glue is shown the way the Nail Gun scene shows it: Create's
 * {@code superGlue} particles plus a green outline; Ponder cannot spawn a real {@code SuperGlueEntity}. The chains of a
 * Sprocket Chain Drive are drawn by its renderer from the link positions, which the scene writes into the block entity.
 */
public final class DriveScenes {

    private DriveScenes() {}

    /** Called from {@code BitsBobsPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("worm_drive"))
            .addStoryBoard("bitsbobs/worm_drive", DriveScenes::wormDrive,
                AllCreatePonderTags.KINETIC_RELAYS, BitsBobsPonderTags.BITS_BOBS);
        helper.forComponents(id("screw_jack"))
            .addStoryBoard("bitsbobs/screw_jack", DriveScenes::screwJack,
                AllCreatePonderTags.CONTRAPTION_ASSEMBLY, BitsBobsPonderTags.BITS_BOBS);
        helper.forComponents(id("fastener_deployer"))
            .addStoryBoard("bitsbobs/fastener_deployer", DriveScenes::fastenerDeployer,
                AllCreatePonderTags.CONTRAPTION_ACTOR, BitsBobsPonderTags.BITS_BOBS);
        helper.forComponents(id("sprocket_chain_drive"), id("titanium_sprocket_chain_drive"),
                id("carbon_steel_sprocket_chain_drive"))
            .addStoryBoard("bitsbobs/sprocket_chain_drive", DriveScenes::sprocketChainDrive,
                AllCreatePonderTags.KINETIC_RELAYS, BitsBobsPonderTags.BITS_BOBS);
    }

    /** Pushes the contraption one block west in {@code ticks} ticks and puts a pole behind it. */
    private static ElementLink<WorldSectionElement> step(CreateSceneBuilder scene, SceneBuildingUtil util,
                                                         ElementLink<WorldSectionElement> contraption, int poleX, int ticks) {
        scene.world().moveSection(contraption, util.vector().of(-1, 0, 0), ticks);
        scene.idle(ticks);
        ElementLink<WorldSectionElement> pole =
            scene.world().showIndependentSection(util.select().position(poleX, 1, 0), Direction.EAST);
        scene.world().moveSection(pole, util.vector().of(0, 0, 3), 0);
        return pole;
    }

    public static void wormDrive(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("bitsbobs/worm_drive", "Slowing Down with the Worm Drive");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos worm = util.grid().at(3, 1, 2);
        Selection input = util.select().fromTo(0, 1, 2, 3, 1, 2);
        Selection outputSide = util.select().fromTo(4, 1, 2, 6, 1, 2);
        Selection line = util.select().fromTo(0, 1, 2, 6, 1, 2);
        Selection firstMotor = util.select().position(0, 1, 2);
        Selection secondMotor = util.select().position(7, 1, 2);

        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.idle(15);
        scene.world().setKineticSpeed(input, 16);
        scene.world().setKineticSpeed(outputSide, 4);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(worm))
            .text("The Worm Drive is an inline shaft block. The end it faces is the worm, the input: here the west end, next to the motor.");
        scene.idle(120);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.SLOW)
            .pointAt(util.vector().topOf(util.grid().at(5, 1, 2)))
            .text("The other end, the wheel, turns 4 times slower in the same direction: 16 RPM in, 4 RPM out. It costs 2 stress units per RPM.");
        scene.idle(130);

        // Jam: power from the wheel end.
        scene.world().hideSection(firstMotor, Direction.WEST);
        scene.idle(10);
        scene.world().setKineticSpeed(line, 0);
        scene.world().showSection(secondMotor, Direction.WEST);
        scene.idle(15);
        scene.overlay().showOutline(PonderPalette.RED, "jam", util.select().position(worm), 100);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(worm, Direction.UP))
            .text("It is self-locking: power entering through the wheel end jams it and overstresses the whole network. Nothing can back-drive it, so it holds a lift or a bearing in place when nothing turns the worm.");
        scene.idle(140);
        scene.markAsFinished();
    }

    /** The Screw Jack in the rig's position: facing west, extended along Z (its "moving" state). */
    private static BlockState screwJack() {
        return BitsDrives.SCREW_JACK.get().defaultBlockState()
            .setValue(MechanicalPistonBlock.FACING, Direction.WEST)
            .setValue(MechanicalPistonBlock.AXIS_ALONG_FIRST_COORDINATE, false)
            .setValue(MechanicalPistonBlock.STATE, PistonState.MOVING);
    }

    public static void screwJack(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("bitsbobs/screw_jack", "Lifting Far with the Screw Jack");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);

        BlockPos piston = util.grid().at(6, 1, 3);
        Selection kinetics = util.select().fromTo(6, 1, 3, 6, 1, 5);
        Selection head = util.select().fromTo(4, 1, 1, 5, 1, 1);

        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(kinetics, Direction.DOWN);
        scene.idle(10);
        ElementLink<WorldSectionElement> contraption = scene.world().showIndependentSection(head, Direction.DOWN);
        scene.world().moveSection(contraption, util.vector().of(0, 0, 2), 0);
        scene.idle(20);

        scene.world().setKineticSpeed(kinetics, 16);
        scene.overlay().showText(70)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(piston))
            .text("At 16 RPM, Create's Mechanical Piston pushes its structure a block in this time.");
        ElementLink<WorldSectionElement> pole1 = step(scene, util, contraption, 5, 40);
        scene.idle(40);

        scene.world().setKineticSpeed(kinetics, 0);
        scene.world().moveSection(contraption, util.vector().of(1, 0, 0), 20);
        scene.world().hideIndependentSection(pole1, Direction.WEST);
        scene.idle(30);

        scene.world().setBlock(piston, screwJack(), false);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.SLOW)
            .pointAt(util.vector().topOf(piston))
            .text("The Screw Jack is a Mechanical Piston variant. It moves its structure at half the speed, so a block takes twice as long, but needs only half the stress.");
        step(scene, util, contraption, 5, 80);
        scene.idle(60);

        scene.overlay().showOutlineWithText(util.select().fromTo(0, 1, 3, 5, 1, 3), 120)
            .placeNearTarget()
            .attachKeyFrame()
            .colored(PonderPalette.GREEN)
            .text("It takes four times Create's limit of Piston Extension Poles (the Steel Mechanical Piston reaches twice), so it reaches very far. It uses Create's poles and piston head, and there is no sticky version.");
        scene.idle(130);
        scene.markAsFinished();
    }

    public static void fastenerDeployer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("bitsbobs/fastener_deployer", "Gluing on the Move with the Fastener Deployer");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);

        BlockPos piston = util.grid().at(6, 1, 3);
        Selection kinetics = util.select().fromTo(6, 1, 3, 6, 1, 5);
        Selection wall = util.select().fromTo(0, 1, 1, 2, 1, 2);
        Selection rig = util.select().fromTo(3, 1, 1, 5, 1, 1);

        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(kinetics, Direction.DOWN);
        scene.world().showSection(wall, Direction.DOWN);
        scene.idle(10);
        ElementLink<WorldSectionElement> contraption = scene.world().showIndependentSection(rig, Direction.DOWN);
        scene.world().moveSection(contraption, util.vector().of(0, 0, 2), 0);
        scene.idle(20);

        scene.overlay().showControls(util.vector().topOf(util.grid().at(4, 1, 3)), Pointing.DOWN, 50)
            .withItem(Hardware.STEEL_BOLTS.toStack());
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(3, 1, 3), Direction.UP))
            .text("The Fastener Deployer is a contraption actor. Carry it on a moving contraption, here a piston, with its nozzle facing sideways at a wall beside the track (not along the way it travels: it would push the wall), and give the contraption a chest or barrel with fasteners in it.");
        scene.idle(120);

        scene.world().setKineticSpeed(kinetics, 16);
        scene.world().moveSection(contraption, util.vector().of(-1, 0, 0), 40);
        scene.idle(40);
        scene.world().setKineticSpeed(kinetics, 0);
        ElementLink<WorldSectionElement> pole =
            scene.world().showIndependentSection(util.select().position(5, 1, 0), Direction.EAST);
        scene.world().moveSection(pole, util.vector().of(0, 0, 3), 0);
        scene.idle(5);
        scene.overlay().showOutline(PonderPalette.GREEN, "fastened", util.select().fromTo(2, 1, 1, 2, 1, 2), 70);
        scene.effects().superGlue(util.grid().at(2, 1, 2), Direction.NORTH, true);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(util.grid().at(2, 1, 2), Direction.UP))
            .text("Each new block that passes in front of the nozzle is glued to the block behind it: a 1x1x2 box of Super Glue, the same box a Nail Gun makes.");
        scene.idle(130);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(4, 1, 3)))
            .text("It pays from the contraption's storage with the cheapest exact fasteners: 2 Iron Nails, else a Bronze Rivet (2 blocks), else a Steel Bolt (4 blocks, the rest is lost). Blocks already glued are skipped, and with no fasteners in storage it does nothing.");
        scene.idle(150);
        scene.markAsFinished();
    }

    public static void sprocketChainDrive(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("bitsbobs/sprocket_chain_drive", "Linking Sprockets with Chains");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos left = util.grid().at(1, 2, 2);
        BlockPos right = util.grid().at(5, 2, 2);
        Selection leftSide = util.select().fromTo(1, 1, 2, 1, 3, 2);
        Selection leftDrive = util.select().fromTo(1, 0, 2, 1, 3, 2);
        Selection rightSide = util.select().fromTo(5, 1, 2, 5, 3, 2);

        scene.idle(5);
        scene.world().showSection(leftSide, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(rightSide, Direction.DOWN);
        scene.world().setKineticSpeed(leftDrive, 16);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(left))
            .text("A Sprocket Chain Drive is a wheel on a shaft. Right-click one with a vanilla Chain, then right-click another one that turns on the same axis, in a straight line from the first.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().blockSurface(left, Direction.NORTH), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.CHAIN));
        scene.idle(35);
        scene.overlay().showControls(util.vector().blockSurface(right, Direction.NORTH), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.CHAIN));
        scene.idle(10);
        BitsSceneKit.links(scene, left, List.of(right));
        BitsSceneKit.links(scene, right, List.of(left));
        scene.world().setKineticSpeed(rightSide, 16);
        scene.effects().indicateSuccess(right);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(right))
            .text("Both sprockets now turn at the same speed and in the same direction, as one network. A link costs 1 Chain for every 2 blocks of distance, rounded up: 4 blocks apart is 2 Chains.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().blockSurface(left, Direction.NORTH), Pointing.DOWN, 40).rightClick()
            .whileSneaking();
        scene.idle(10);
        BitsSceneKit.links(scene, left, List.of());
        BitsSceneKit.links(scene, right, List.of());
        scene.world().setKineticSpeed(rightSide, 0);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(left))
            .text("Sneak and click a sprocket with an empty hand to cut its newest link. The Chains are refunded, and also when a sprocket is broken.");
        scene.idle(130);

        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(left))
            .text("Three tiers: Steel reaches 8 blocks, holds 2 links and costs 2 stress units per RPM; Titanium reaches 16, holds 3 links and costs 1.5; Carbon Steel reaches 32, holds 4 links and costs 1. The shorter range of the two sprockets counts.");
        scene.idle(160);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(right))
            .text("This is not the Rope Drive Pulley, which joins pulleys end to end along their own shafts. A chain drive links wheels side by side, across any gap up to its range.");
        scene.idle(140);
        scene.markAsFinished();
    }
}

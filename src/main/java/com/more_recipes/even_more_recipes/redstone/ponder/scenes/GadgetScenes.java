package com.more_recipes.even_more_recipes.redstone.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.redstone.gadget.CapacitorBankBlock;
import com.more_recipes.even_more_recipes.redstone.gadget.MercuryTiltSwitchBlock;
import com.more_recipes.even_more_recipes.redstone.gadget.SignalAmplifierBlock;
import com.more_recipes.even_more_recipes.redstone.ponder.RedstonePonderTags;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Redstone Synthesis Ponder group R12c: Mercury Tilt Switch, Capacitor Bank, Signal Amplifier. Structures:
 * {@code tools/ponder/redstone_gadgets.py} ({@code assets/createevenmorerecipes/ponder/redstone/<name>.nbt}); text:
 * inline literals numbered by {@code tools/gen_ponder_lang.py}. Ponder runs no server logic, so every power, tilt and
 * charge is set by hand. Numbers are copied from {@code guide/systems/redstone.md} (Gadgets, R9).
 */
public final class GadgetScenes {

    private GadgetScenes() {}

    private static final ResourceLocation TAG = RedstonePonderTags.REDSTONE_SYNTHESIS;

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("mercury_tilt_switch"))
            .addStoryBoard("redstone/mercury_tilt_switch", GadgetScenes::tiltSwitch, TAG);
        helper.forComponents(id("capacitor_bank"))
            .addStoryBoard("redstone/capacitor_bank", GadgetScenes::capacitorBank, TAG);
        helper.forComponents(id("signal_amplifier"))
            .addStoryBoard("redstone/signal_amplifier", GadgetScenes::signalAmplifier, TAG);
    }

    // ---- Helpers -------------------------------------------------------------------------------------------------

    private static void power(CreateSceneBuilder scene, BlockPos pos, int value) {
        scene.world().modifyBlock(pos, s -> s.setValue(RedStoneWireBlock.POWER, value), false);
    }

    private static void lamp(CreateSceneBuilder scene, BlockPos pos, boolean lit) {
        scene.world().modifyBlock(pos, s -> s.setValue(BlockStateProperties.LIT, lit), false);
    }

    private static void lever(CreateSceneBuilder scene, BlockPos pos, boolean on) {
        scene.world().modifyBlock(pos, s -> s.setValue(BlockStateProperties.POWERED, on), false);
    }

    // ---- Mercury Tilt Switch -------------------------------------------------------------------------------------

    public static void tiltSwitch(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("redstone/mercury_tilt_switch", "Tilt Switch");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos[] switches = {util.grid().at(2, 1, 1), util.grid().at(2, 1, 3), util.grid().at(2, 1, 5)};
        Selection upright = util.select().fromTo(2, 1, 1, 5, 1, 1);
        Selection side = util.select().fromTo(1, 1, 3, 5, 1, 3);
        Selection upside = util.select().fromTo(2, 1, 5, 5, 2, 5);

        scene.idle(5);
        scene.world().showSection(upright, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(switches[0]))
            .text("A Mercury Tilt Switch gives off a redstone signal that follows how far it is tilted. Upright, with its base down, the signal is 0.");
        scene.idle(120);

        scene.world().showSection(side, Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlock(switches[1], s -> s.setValue(MercuryTiltSwitchBlock.TILT, 3), false);
        power(scene, util.grid().at(3, 1, 3), 15);
        power(scene, util.grid().at(4, 1, 3), 14);
        lamp(scene, util.grid().at(5, 1, 3), true);
        scene.effects().indicateRedstone(switches[1]);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(switches[1], Direction.NORTH))
            .text("Placed on its side it is tipped 90 degrees: full signal 15. The angle from upright, 0 to 90 degrees, becomes a signal of 0 to 15.");
        scene.idle(130);

        scene.world().showSection(upside, Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlock(switches[2], s -> s.setValue(MercuryTiltSwitchBlock.TILT, 3), false);
        power(scene, util.grid().at(3, 1, 5), 15);
        power(scene, util.grid().at(4, 1, 5), 14);
        lamp(scene, util.grid().at(5, 1, 5), true);
        scene.effects().indicateRedstone(switches[2]);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(switches[2], Direction.NORTH))
            .text("Hanging upside down is past 90 degrees, which also reads 15. In the world a switch is always upright (0), on a side (15) or upside down (15).");
        scene.idle(120);

        scene.overlay().showText(90)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(switches[0], Direction.NORTH))
            .text("Weak signal on every side. A Comparator reads the same value.");
        scene.idle(100);

        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(switches[1]))
            .text("The real use is on a Sable sub-level, like a ship from Create: Aeronautics. There the switch reads the true tilt of the whole ship, so any angle gives 0 to 15: a level gauge, a tipping alarm or an autopilot.");
        scene.idle(170);
    }

    // ---- Capacitor Bank ------------------------------------------------------------------------------------------

    public static void capacitorBank(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("redstone/capacitor_bank", "Storing Pulses");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos bank = util.grid().at(4, 1, 3);
        BlockPos inLever = util.grid().at(1, 1, 3);
        BlockPos sideLever = util.grid().at(4, 1, 2);
        BlockPos[] inDust = {util.grid().at(2, 1, 3), util.grid().at(3, 1, 3)};
        BlockPos[] outDust = {util.grid().at(5, 1, 3), util.grid().at(6, 1, 3)};
        BlockPos outLamp = util.grid().at(7, 1, 3);
        BlockPos readDust = util.grid().at(4, 1, 5);
        Selection bankSel = util.select().position(bank);
        Selection input = util.select().fromTo(1, 1, 3, 3, 1, 3);
        Selection output = util.select().fromTo(5, 1, 3, 7, 1, 3);
        Selection sideRig = util.select().position(sideLever);
        Selection readout = util.select().fromTo(4, 1, 4, 4, 1, 5);

        scene.idle(5);
        scene.world().showSection(bankSel, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(input, Direction.EAST);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(bank, Direction.WEST))
            .text("A Capacitor Bank counts redstone pulses. Like a repeater it has a back, the input, and a front on the other side.");
        scene.idle(120);

        scene.world().showSection(output, Direction.WEST);
        scene.idle(15);
        for (int i = 0; i < 3; i++) {
            lever(scene, inLever, true);
            power(scene, inDust[0], 15);
            power(scene, inDust[1], 14);
            if (i == 0)
                scene.world().modifyBlock(bank, s -> s.setValue(CapacitorBankBlock.CHARGE, 1), false);
            scene.effects().indicateRedstone(inLever);
            scene.idle(12);
            lever(scene, inLever, false);
            power(scene, inDust[0], 0);
            power(scene, inDust[1], 0);
            scene.idle(12);
        }
        scene.overlay().showControls(util.vector().blockSurface(inLever, Direction.UP), Pointing.DOWN, 30).rightClick();
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(bank, Direction.WEST))
            .text("Every pulse into the back is stored, nothing comes out of the front yet. It keeps up to 64 pulses, and the count survives a restart.");
        scene.idle(130);

        scene.world().showSection(readout, Direction.NORTH);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(4, 1, 4), Direction.EAST))
            .text("A Comparator reads how full it is: stored pulses x 15 / 64, rounded down. A few pulses read 0, a full bank of 64 reads 15.");
        scene.idle(130);

        scene.world().showSection(sideRig, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().blockSurface(sideLever, Direction.UP), Pointing.DOWN, 30).rightClick();
        lever(scene, sideLever, true);
        scene.effects().indicateRedstone(sideLever);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(sideLever, Direction.NORTH))
            .text("A signal on either side discharges it. It sends one short pulse out of the front every 4 ticks for each stored charge, until it is empty.");
        scene.idle(30);

        for (int i = 0; i < 3; i++) {
            power(scene, outDust[0], 15);
            power(scene, outDust[1], 14);
            lamp(scene, outLamp, true);
            if (i == 2)
                scene.world().modifyBlock(bank, s -> s.setValue(CapacitorBankBlock.CHARGE, 0), false);
            scene.idle(8);
            power(scene, outDust[0], 0);
            power(scene, outDust[1], 0);
            lamp(scene, outLamp, false);
            scene.idle(12);
        }
        lever(scene, sideLever, false);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(outLamp, Direction.NORTH))
            .text("The three stored pulses came out as three, slowed down to a steady beat. It keeps paying out even if the side signal drops, and pulses that arrive meanwhile are paid out too.");
        scene.idle(120);

        scene.world().modifyBlock(bank, s -> s.setValue(CapacitorBankBlock.CHARGE, 4), false);
        power(scene, readDust, 15);
        scene.effects().indicateRedstone(readDust);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(bank, Direction.NORTH))
            .text("Its glass fills up as it charges. Full at 64 pulses, the comparator reads 15. Goggles show the exact count.");
        scene.idle(120);
    }

    // ---- Signal Amplifier ----------------------------------------------------------------------------------------

    public static void signalAmplifier(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("redstone/signal_amplifier", "Boosting Signals");
        scene.configureBasePlate(0, 0, 15);
        scene.scaleSceneView(.55f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos leverPos = util.grid().at(0, 1, 2);
        BlockPos ampPos = util.grid().at(10, 1, 2);
        BlockPos lampPos = util.grid().at(13, 1, 2);
        Selection line = util.select().fromTo(0, 1, 2, 9, 1, 2);
        Selection amp = util.select().position(ampPos);
        Selection out = util.select().fromTo(11, 1, 2, 13, 1, 2);

        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.idle(10);
        lever(scene, leverPos, true);
        for (int x = 1; x <= 9; x++)
            power(scene, util.grid().at(x, 1, 2), 16 - x);
        scene.effects().indicateRedstone(leverPos);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(9, 1, 2)))
            .text("Redstone dust loses 1 power every block. After a long line a signal is too weak to do anything: here it is down to 7.");
        scene.idle(120);

        scene.world().showSection(out, Direction.WEST);
        scene.idle(5);
        scene.world().showSection(amp, Direction.DOWN);
        scene.idle(15);
        scene.world().modifyBlock(ampPos, s -> s.setValue(SignalAmplifierBlock.POWERED, true), false);
        power(scene, util.grid().at(11, 1, 2), 15);
        power(scene, util.grid().at(12, 1, 2), 14);
        lamp(scene, lampPos, true);
        scene.effects().indicateRedstone(ampPos);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(ampPos, Direction.NORTH))
            .text("A Signal Amplifier takes any input at or above its threshold and gives back a full 15 after 1 tick. Place it like a repeater: input at the back.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(ampPos), Pointing.DOWN, 60).scroll();
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(ampPos))
            .text("The threshold is set with the mouse wheel on its top face, from 1 to 15. At 1, any signal at all is boosted.");
        scene.idle(140);

        scene.world().modifyBlock(ampPos, s -> s.setValue(SignalAmplifierBlock.POWERED, false), false);
        power(scene, util.grid().at(11, 1, 2), 0);
        power(scene, util.grid().at(12, 1, 2), 0);
        lamp(scene, lampPos, false);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(ampPos, Direction.NORTH))
            .text("Set to 8, it ignores the 7 that arrives: below the threshold the output is 0. It filters out weak or noisy signals.");
        scene.idle(130);

        scene.world().modifyBlock(ampPos, s -> s.setValue(SignalAmplifierBlock.POWERED, true), false);
        power(scene, util.grid().at(11, 1, 2), 15);
        power(scene, util.grid().at(12, 1, 2), 14);
        lamp(scene, lampPos, true);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(ampPos, Direction.NORTH))
            .text("Set to 7 it passes again. Only two states come out: 0 or 15.");
        scene.idle(120);
    }
}

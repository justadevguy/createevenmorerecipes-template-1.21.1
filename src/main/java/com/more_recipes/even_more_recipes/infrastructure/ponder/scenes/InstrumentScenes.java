package com.more_recipes.even_more_recipes.infrastructure.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.infrastructure.instruments.PressureGaugeBlock;
import com.more_recipes.even_more_recipes.infrastructure.instruments.ReliefValveBlock;
import com.more_recipes.even_more_recipes.infrastructure.water.FaucetBlock;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Infrastructure group P1: the Pressure Gauge, Flow Meter, Relief Valve, Fluid Manifold and Faucet scenes. Structures:
 * {@code tools/ponder/infrastructure_instruments.py} ({@code assets/createevenmorerecipes/ponder/infrastructure/<name>.nbt});
 * text: inline literals numbered by {@code tools/gen_ponder_lang.py}. Ponder runs no server logic (the instruments tick on
 * the server only), so needles, valve and faucet states and tank contents are set by hand. Numbers come from
 * {@code guide/systems/infrastructure.md} (I2, I3).
 */
public final class InstrumentScenes {

    private InstrumentScenes() {}

    private static final ResourceLocation INFRASTRUCTURE = id("infrastructure");

    /** Called from {@code InfrastructurePonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("pressure_gauge"))
            .addStoryBoard("infrastructure/pressure_gauge", InstrumentScenes::pressureGauge, AllCreatePonderTags.FLUIDS, INFRASTRUCTURE);
        helper.forComponents(id("flow_meter"))
            .addStoryBoard("infrastructure/flow_meter", InstrumentScenes::flowMeter, AllCreatePonderTags.FLUIDS, INFRASTRUCTURE);
        helper.forComponents(id("relief_valve"))
            .addStoryBoard("infrastructure/relief_valve", InstrumentScenes::reliefValve, AllCreatePonderTags.FLUIDS, INFRASTRUCTURE);
        helper.forComponents(id("fluid_manifold"))
            .addStoryBoard("infrastructure/fluid_manifold", InstrumentScenes::fluidManifold, AllCreatePonderTags.FLUIDS, INFRASTRUCTURE);
        helper.forComponents(id("faucet"))
            .addStoryBoard("infrastructure/faucet", InstrumentScenes::faucet, AllCreatePonderTags.FLUIDS, INFRASTRUCTURE);
    }

    private static FluidStack water(int amount) {
        return new FluidStack(Fluids.WATER, amount);
    }

    /** Sets a Create (or tiered) Fluid Tank to exactly this much water. */
    private static void setWater(CreateSceneBuilder scene, BlockPos pos, int amount) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class, be -> {
            be.getTankInventory().setFluid(water(amount));
        });
    }

    /** Fills a tank by this much water at once. */
    private static void addWater(CreateSceneBuilder scene, BlockPos pos, int amount) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().fill(water(amount), FluidAction.EXECUTE));
    }

    /** Turns a gauge or meter needle (0 to 8). */
    private static void needle(CreateSceneBuilder scene, BlockPos pos, int reading) {
        scene.world().modifyBlock(pos, state -> state.setValue(PressureGaugeBlock.READING, reading), false);
    }

    // ---- Pressure Gauge ------------------------------------------------------------------------------------------

    public static void pressureGauge(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/pressure_gauge", "Reading Fill and Pressure with the Pressure Gauge");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos tankPos = util.grid().at(3, 1, 2);
        BlockPos gaugePos = util.grid().at(3, 1, 3);
        BlockPos lampPos = util.grid().at(5, 1, 3);
        BlockPos linkPos = util.grid().at(3, 2, 3);
        BlockPos pumpPos = util.grid().at(1, 1, 6);
        BlockPos pipeGaugePos = util.grid().at(3, 1, 7);
        Selection tank = util.select().position(tankPos);
        Selection gauge = util.select().position(gaugePos);
        Selection comparator = util.select().fromTo(4, 1, 3, 5, 1, 3);
        Selection link = util.select().position(linkPos);
        Selection pumpLine = util.select().fromTo(0, 1, 6, 6, 1, 6);
        Selection drive = util.select().fromTo(1, 1, 6, 1, 1, 7);
        Selection pipeGauge = util.select().position(pipeGaugePos);

        scene.idle(5);
        scene.world().showSection(tank, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(gauge, Direction.NORTH);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(gaugePos, Direction.SOUTH))
            .text("The Pressure Gauge sticks to the side of any block that holds fluid, like a Fluid Tank. Its needle shows how full the tank is.");
        scene.idle(120);

        for (int fill = 1; fill <= 4; fill++) {
            addWater(scene, tankPos, 2000);
            needle(scene, gaugePos, fill * 2);
            scene.idle(12);
        }
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(gaugePos, Direction.SOUTH))
            .text("The needle follows the fill level in eighths, from empty to full. It refreshes about every half second.");
        scene.idle(110);
        setWater(scene, tankPos, 3000);
        needle(scene, gaugePos, 3);
        scene.idle(10);

        scene.world().showSection(comparator, Direction.WEST);
        scene.idle(15);
        scene.world().modifyBlock(lampPos, state -> state.setValue(BlockStateProperties.LIT, true), false);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(gaugePos, Direction.EAST))
            .text("A Redstone Comparator next to the gauge reads the fill level as a signal from 0 to 15, so a tank can switch a lamp or a pump.");
        scene.idle(120);

        scene.world().showSection(link, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(linkPos))
            .text("A Display Link can read it too and write the fluid, the amount, the capacity or the percent onto any display, like 'Water: 3000 / 8000 mB (37%%)'.");
        scene.idle(130);

        scene.world().hideSection(tank.copy().add(gauge).add(comparator).add(link), Direction.UP);
        scene.idle(25);
        scene.world().showSection(pumpLine, Direction.DOWN);
        scene.world().showSection(drive, Direction.DOWN);
        setWater(scene, util.grid().at(0, 1, 6), 8000);
        scene.idle(15);
        scene.world().showSection(pipeGauge, Direction.NORTH);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pipeGaugePos, Direction.SOUTH))
            .text("On a pipe, the gauge shows pressure instead: the highest pressure on the pipe's connections. It reads zero while nothing pumps.");
        scene.idle(120);

        scene.world().setKineticSpeed(drive, 128);
        scene.world().propagatePipeChange(pumpPos);
        needle(scene, pipeGaugePos, 1);
        scene.idle(20);
        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(pipeGaugePos, Direction.SOUTH))
            .text("A pump's pressure is its speed in RPM, so the needle rises with the pump. The scale runs to 1024.");
        scene.idle(120);

        scene.world().setKineticSpeed(drive, 256);
        scene.world().propagatePipeChange(pumpPos);
        needle(scene, pipeGaugePos, 2);
        scene.idle(20);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pipeGaugePos, Direction.SOUTH))
            .text("Pressure is a different number from flow: use a Flow Meter to measure how much fluid actually moves.");
        scene.idle(120);
    }

    // ---- Flow Meter ----------------------------------------------------------------------------------------------

    public static void flowMeter(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/flow_meter", "Measuring Flow with the Flow Meter");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos meterPos = util.grid().at(4, 1, 2);
        BlockPos pumpPos = util.grid().at(1, 1, 2);
        Selection source = util.select().position(0, 1, 2);
        Selection pump = util.select().fromTo(1, 1, 2, 1, 1, 3);
        Selection pipes = util.select().fromTo(2, 1, 2, 3, 1, 2);
        Selection meter = util.select().position(meterPos);
        Selection farPipes = util.select().fromTo(5, 1, 2, 7, 1, 2);

        scene.idle(5);
        scene.world().showSection(source, Direction.DOWN);
        setWater(scene, util.grid().at(0, 1, 2), 8000);
        scene.idle(5);
        scene.world().showSection(pump, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(pipes, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(meter, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(farPipes, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(meterPos))
            .text("The Flow Meter is a pipe piece with a needle. Put it in line like any pipe and it shows how much fluid passes through, in mB per tick.");
        scene.idle(130);

        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(meterPos))
            .text("It is a Steel part: it only joins Steel pipes, Steel pumps and Steel tanks, so build the line from Steel Fluid Pipes.");
        scene.idle(120);

        scene.overlay().showText(80)
            .placeNearTarget()
            .pointAt(util.vector().topOf(meterPos))
            .text("With the pump stopped, nothing flows and the needle rests at zero.");
        scene.idle(90);

        scene.world().setKineticSpeed(pump, 64);
        scene.world().propagatePipeChange(pumpPos);
        scene.idle(10);
        needle(scene, meterPos, 1);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(meterPos))
            .text("A slow pump moves little fluid, and the needle only lifts a little.");
        scene.idle(110);

        scene.world().setKineticSpeed(pump, 128);
        scene.world().propagatePipeChange(pumpPos);
        scene.idle(10);
        needle(scene, meterPos, 4);
        scene.overlay().showText(100)
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(meterPos))
            .text("Speed the pump up and the reading rises with it.");
        scene.idle(110);

        scene.world().setKineticSpeed(pump, 256);
        scene.world().propagatePipeChange(pumpPos);
        scene.idle(10);
        needle(scene, meterPos, 8);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(meterPos))
            .text("The scale ends at 512 mB per tick, what a Steel Pump gives at 256 RPM. It averages the last second, and a Comparator or Display Link reads it, in mB per tick or per second.");
        scene.idle(140);
    }

    // ---- Relief Valve --------------------------------------------------------------------------------------------

    public static void reliefValve(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/relief_valve", "Venting a Full Tank with the Relief Valve");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos tankPos = util.grid().at(0, 1, 2);
        BlockPos overflowPos = util.grid().at(6, 1, 2);
        BlockPos valvePos = util.grid().at(1, 1, 2);
        BlockPos pumpPos = util.grid().at(2, 1, 2);
        Selection tank = util.select().position(tankPos);
        Selection valve = util.select().position(valvePos);
        Selection line = util.select().fromTo(2, 1, 2, 5, 1, 3);
        Selection overflow = util.select().position(overflowPos);

        scene.idle(5);
        scene.world().showSection(tank, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(valve, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(line, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(overflow, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(valvePos))
            .text("The Relief Valve sits on a tank's outlet. It stays shut until the tank is filled past a set level, then it opens and lets the extra out into the pipe behind it.");
        scene.idle(130);

        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(valvePos, Direction.WEST))
            .text("Its arrow points the way the fluid leaves. The input side must touch the tank, and the pipe behind it must be Steel: the valve only joins Steel pipes.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(valvePos), Pointing.DOWN, 50).scroll();
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(valvePos))
            .text("Scroll on the spring housing to set the threshold, from 10%% to 100%% of the tank. It starts at 80%%.");
        scene.idle(130);

        scene.world().setKineticSpeed(util.select().fromTo(2, 1, 2, 2, 1, 3), 64);
        scene.world().propagatePipeChange(pumpPos);
        setWater(scene, tankPos, 3000);
        scene.idle(30);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(tankPos))
            .text("Below the threshold the valve stays closed. Even with the pump running, nothing leaves the tank.");
        scene.idle(120);

        setWater(scene, tankPos, 6800);
        scene.idle(25);
        scene.world().modifyBlock(valvePos, state -> state.setValue(ReliefValveBlock.OPEN, true), false);
        scene.world().propagatePipeChange(pumpPos);
        scene.effects().indicateSuccess(valvePos);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(valvePos))
            .text("Once the tank passes the threshold, the valve opens and the pump pulls the extra into the overflow tank.");
        scene.idle(30);
        for (int step = 1; step <= 4; step++) {
            setWater(scene, tankPos, 6800 - step * 200);
            addWater(scene, overflowPos, 200);
            scene.idle(20);
        }
        scene.idle(30);

        scene.world().modifyBlock(valvePos, state -> state.setValue(ReliefValveBlock.OPEN, false), false);
        scene.world().propagatePipeChange(pumpPos);
        scene.effects().indicateRedstone(valvePos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(valvePos))
            .text("It checks every half second and shuts again as soon as the tank drops back under the level, so the tank never runs dry.");
        scene.idle(130);
    }

    // ---- Fluid Manifold ------------------------------------------------------------------------------------------

    public static void fluidManifold(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/fluid_manifold", "Splitting Fluid Evenly with the Fluid Manifold");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos manifoldPos = util.grid().at(4, 1, 3);
        BlockPos pumpPos = util.grid().at(1, 1, 3);
        BlockPos north = util.grid().at(4, 1, 2);
        BlockPos south = util.grid().at(4, 1, 4);
        BlockPos east = util.grid().at(5, 1, 3);
        BlockPos up = util.grid().at(4, 2, 3);
        Selection source = util.select().position(0, 1, 3);
        Selection pumpLine = util.select().fromTo(1, 1, 3, 3, 1, 4);
        Selection manifold = util.select().position(manifoldPos);
        Selection pump = util.select().fromTo(1, 1, 3, 1, 1, 4);
        Selection northTank = util.select().position(north);
        Selection southTank = util.select().position(south);
        Selection eastTank = util.select().position(east);
        Selection upTank = util.select().position(up);

        scene.idle(5);
        scene.world().showSection(source, Direction.DOWN);
        setWater(scene, util.grid().at(0, 1, 3), 8000);
        scene.idle(5);
        scene.world().showSection(pumpLine, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(manifold, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(manifoldPos))
            .text("The Fluid Manifold takes fluid in through one face and splits it between its other five faces. Every side that touches a tank, a pipe or a machine is an output.");
        scene.idle(130);

        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(manifoldPos, Direction.WEST))
            .text("The input is the face it was placed on, so it points away from the block it was placed against. A pipe or a pump feeds it there.");
        scene.idle(120);

        scene.world().showSection(northTank, Direction.SOUTH);
        scene.idle(5);
        scene.world().showSection(southTank, Direction.NORTH);
        scene.idle(5);
        scene.world().showSection(eastTank, Direction.WEST);
        scene.idle(5);
        scene.world().showSection(upTank, Direction.DOWN);
        scene.idle(15);

        scene.world().setKineticSpeed(pump, 128);
        scene.world().propagatePipeChange(pumpPos);
        scene.idle(10);
        for (int step = 1; step <= 4; step++) {
            for (BlockPos out : new BlockPos[] {north, south, east, up})
                addWater(scene, out, 500);
            scene.idle(18);
        }
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(up))
            .text("Fluid is shared evenly: the emptiest outputs are topped up first, so all four tanks fill at the same rate.");
        scene.idle(130);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(manifoldPos))
            .text("It holds 1000 mB per output and only one fluid at a time. Faces with nothing attached keep their share, so the others can take more once they have room.");
        scene.idle(130);
    }

    // ---- Faucet --------------------------------------------------------------------------------------------------

    public static void faucet(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infrastructure/faucet", "Pouring Water with the Faucet");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos tankA = util.grid().at(2, 2, 2);
        BlockPos tankB = util.grid().at(5, 2, 2);
        BlockPos faucetA = util.grid().at(2, 2, 3);
        BlockPos faucetB = util.grid().at(5, 2, 3);
        BlockPos cauldron = util.grid().at(5, 1, 3);
        BlockPos redstone = util.grid().at(6, 2, 3);
        Selection leftTank = util.select().fromTo(2, 1, 2, 2, 2, 2);
        Selection rightTank = util.select().fromTo(5, 1, 2, 5, 2, 2);
        Selection leftFaucet = util.select().position(faucetA);
        Selection basin = util.select().position(2, 1, 3);
        Selection rightFaucet = util.select().position(faucetB);
        Selection cauldronSel = util.select().position(cauldron);
        Selection block = util.select().position(redstone);

        scene.idle(5);
        scene.world().showSection(leftTank, Direction.DOWN);
        setWater(scene, tankA, 6000);
        scene.idle(8);
        scene.world().showSection(leftFaucet, Direction.NORTH);
        scene.idle(8);
        scene.world().showSection(basin, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(faucetA, Direction.SOUTH))
            .text("The Faucet sticks to the side of a tank or any other block that holds fluid. It pours from the block it is on into a fluid container one or two blocks below it.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(faucetA), Pointing.DOWN, 40).rightClick();
        scene.idle(10);
        scene.world().modifyBlock(faucetA, state -> state.setValue(FaucetBlock.OPEN, true), false);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(faucetA))
            .text("Right-click it to open and close it. While open it pours up to 50 mB every few ticks, into a Basin or a tank below.");
        scene.idle(20);
        for (int step = 1; step <= 4; step++) {
            setWater(scene, tankA, 6000 - step * 400);
            scene.idle(18);
        }
        scene.idle(30);
        scene.world().modifyBlock(faucetA, state -> state.setValue(FaucetBlock.OPEN, false), false);
        scene.idle(10);

        scene.world().showSection(rightTank, Direction.DOWN);
        setWater(scene, tankB, 6000);
        scene.idle(8);
        scene.world().showSection(rightFaucet, Direction.NORTH);
        scene.idle(8);
        scene.world().showSection(cauldronSel, Direction.DOWN);
        scene.idle(15);
        scene.world().modifyBlock(faucetB, state -> state.setValue(FaucetBlock.OPEN, true), false);
        scene.idle(20);
        scene.world().setBlock(cauldron, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3), false);
        setWater(scene, tankB, 5000);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(cauldron))
            .text("Over an empty or part-filled Cauldron it fills it in one go: 1000 mB of water becomes a full Water Cauldron.");
        scene.idle(120);
        scene.world().modifyBlock(faucetB, state -> state.setValue(FaucetBlock.OPEN, false), false);
        scene.world().setBlock(cauldron, Blocks.CAULDRON.defaultBlockState(), false);
        scene.idle(10);

        scene.world().showSection(block, Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlock(faucetB, state -> state.setValue(FaucetBlock.POWERED, true), false);
        scene.effects().indicateRedstone(redstone);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(faucetB, Direction.EAST))
            .text("A redstone signal opens it too, so a lever, a pressure plate or a Comparator can control the pour. It stays open as long as the signal lasts.");
        scene.idle(20);
        scene.world().setBlock(cauldron, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3), false);
        setWater(scene, tankB, 4000);
        scene.idle(100);

        scene.overlay().showControls(util.vector().blockSurface(faucetA, Direction.SOUTH), Pointing.DOWN, 50)
            .rightClick().withItem(new ItemStack(Items.BUCKET));
        scene.idle(12);
        setWater(scene, tankA, 3000);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(faucetA, Direction.SOUTH))
            .text("Right-click it with an empty Bucket to take 1000 mB of water straight from the tank, or with a Glass Bottle for 250 mB. It works with water only.");
        scene.idle(140);

        scene.overlay().showText(100)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(faucetA, Direction.NORTH))
            .text("A Faucet needs a block with fluid behind it: take the tank away and it falls off.");
        scene.idle(110);
    }
}

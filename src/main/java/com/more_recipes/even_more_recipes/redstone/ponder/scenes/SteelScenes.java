package com.more_recipes.even_more_recipes.redstone.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.SteelSceneKit.BATH_IDLE;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.SteelSceneKit.BATH_MISSING;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.SteelSceneKit.BATH_STABILIZING;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.SteelSceneKit.bath;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.SteelSceneKit.input;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.SteelSceneKit.machineState;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.SteelSceneKit.machineTank;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.SteelSceneKit.output;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.SteelSceneKit.setTank;

import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.more_recipes.even_more_recipes.redstone.ponder.RedstonePonderTags;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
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
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Redstone Synthesis, Steel group: Amalgamator, Charge Infuser and Stabilizing Bath scenes. Structures:
 * {@code tools/ponder/redstone_steel.py} ({@code ponder/redstone/<name>.nbt}); text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. Ponder runs no server logic, so every machine is scripted by hand
 * ({@link SteelSceneKit}). Numbers come from the three block entities and the recipes in
 * {@code recipe/{amalgamating,charge_infusing,stabilizing}/redstone/}.
 */
public final class SteelScenes {

    private SteelScenes() {}

    private static final ResourceLocation REDSTONE = RedstonePonderTags.REDSTONE_SYNTHESIS;

    /** Called from {@code RedstonePonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("amalgamator"), id("compressed_amalgamator"), id("parallel_amalgamator"),
            id("routed_amalgamator"))
            .addStoryBoard("redstone/amalgamator", SteelScenes::amalgamator,
                AllCreatePonderTags.KINETIC_APPLIANCES, REDSTONE);
        helper.forComponents(id("charge_infuser"), id("compressed_charge_infuser"), id("parallel_charge_infuser"),
            id("routed_charge_infuser"))
            .addStoryBoard("redstone/charge_infuser", SteelScenes::chargeInfuser,
                AllCreatePonderTags.KINETIC_APPLIANCES, REDSTONE);
        helper.forComponents(id("stabilizing_bath"), id("compressed_stabilizing_bath"),
            id("parallel_stabilizing_bath"), id("routed_stabilizing_bath"))
            .addStoryBoard("redstone/stabilizing_bath", SteelScenes::stabilizingBath,
                AllCreatePonderTags.FLUIDS, REDSTONE);
    }

    private static FluidStack quicksilver(int amount) {
        return new FluidStack(RedstoneSynthesis.REFINED_QUICKSILVER.source().get(), amount);
    }

    private static FluidStack coolant(int amount) {
        return new FluidStack(IndustryFluids.COOLANT.source().get(), amount);
    }

    private static FluidStack spent(int amount) {
        return amount <= 0 ? FluidStack.EMPTY : new FluidStack(RedstoneSynthesis.SPENT_QUICKSILVER.source().get(), amount);
    }

    // ---- Amalgamator ---------------------------------------------------------------------------------------------

    public static void amalgamator(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("redstone/amalgamator", "Mixing Signal Amalgam");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos machinePos = util.grid().at(2, 3, 2);
        BlockPos depotPos = util.grid().at(2, 1, 2);
        Selection machine = util.select().position(machinePos);
        Selection drive = util.select().fromTo(2, 3, 2, 2, 5, 2);
        Selection shaftAndMotor = util.select().fromTo(2, 4, 2, 2, 5, 2);
        Selection feed = util.select().fromTo(0, 1, 2, 1, 3, 2);
        Selection funnel = util.select().position(3, 3, 2);
        Selection outChute = util.select().fromTo(2, 1, 2, 2, 2, 2);

        scene.idle(5);
        scene.world().showSection(machine, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(shaftAndMotor, Direction.DOWN);
        scene.world().setKineticSpeed(drive, 32);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(machinePos))
            .text("The Amalgamator is turned by a shaft from above and needs 8 stress units per RPM. It needs no heat. Its recipe time is counted at 32 RPM.");
        scene.idle(130);

        scene.world().showSection(feed, Direction.EAST);
        scene.idle(15);
        machineTank(scene, machinePos, quicksilver(1000));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(1, 3, 2)))
            .text("Refined Quicksilver is piped in from a side or from below, never from the top. A batch takes 1,000 mB. The tank takes only fluids a recipe uses.");
        scene.idle(130);

        scene.world().showSection(funnel, Direction.WEST);
        scene.idle(10);
        scene.world().flapFunnel(util.grid().at(3, 3, 2), false);
        input(scene, machinePos, 0, new ItemStack(Items.GLOWSTONE_DUST, 2));
        input(scene, machinePos, 1, RedstoneSynthesis.SULFUR.toStack());
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(3, 3, 2), Direction.UP))
            .text("2 Glowstone Dust and 1 Sulfur go in the 4 input slots, by hand, funnel, chute or arm. Items are accepted from the four sides, never from the top.");
        scene.idle(130);

        machineState(scene, machinePos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(machinePos))
            .text("The stirrer works for 160 ticks at 32 RPM, or 320 at 16 RPM, and then makes 5 Signal Amalgam from one batch.");
        scene.idle(100);
        machineTank(scene, machinePos, FluidStack.EMPTY);
        input(scene, machinePos, 0, ItemStack.EMPTY);
        input(scene, machinePos, 1, ItemStack.EMPTY);
        output(scene, machinePos, 0, RedstoneSynthesis.SIGNAL_AMALGAM.toStack(5));
        machineState(scene, machinePos, State.IDLE);
        scene.effects().indicateSuccess(machinePos);
        scene.idle(20);

        scene.world().showSection(outChute, Direction.UP);
        scene.idle(10);
        output(scene, machinePos, 0, ItemStack.EMPTY);
        scene.world().createItemOnBeltLike(depotPos, Direction.UP, RedstoneSynthesis.SIGNAL_AMALGAM.toStack(5));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(2, 2, 2)))
            .text("Only the 4 output slots can be emptied, and only from below: a chute, funnel, belt or arm underneath takes the Signal Amalgam out. A full output pauses the machine until there is room.");
        scene.idle(130);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(machinePos))
            .text("Oil makes it faster, like any machine: Plant Oil x1.25, Gear Oil x1.5, Synthetic Lubricant x2, or a grease. Speed only: a batch still gives the same 5 Signal Amalgam.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Charge Infuser ------------------------------------------------------------------------------------------

    public static void chargeInfuser(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("redstone/charge_infuser", "Charging Lattices");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos machinePos = util.grid().at(2, 3, 2);
        BlockPos depotPos = util.grid().at(2, 1, 2);
        BlockPos comparatorPos = util.grid().at(2, 3, 3);
        BlockPos lampPos = util.grid().at(2, 3, 4);
        Selection machine = util.select().position(machinePos);
        Selection drive = util.select().fromTo(0, 3, 2, 2, 3, 2);
        Selection motorAndShaft = util.select().fromTo(0, 3, 2, 1, 3, 2);
        Selection funnel = util.select().position(2, 3, 1);
        Selection outChute = util.select().fromTo(2, 1, 2, 2, 2, 2);
        Selection comparator = util.select().fromTo(2, 3, 3, 2, 3, 4);

        scene.idle(5);
        scene.world().showSection(machine, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(motorAndShaft, Direction.EAST);
        scene.world().setKineticSpeed(drive, 32);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(1, 3, 2)))
            .text("The Charge Infuser is turned by a shaft through its side and needs 32 stress units per RPM. It needs no heat, but it is picky about speed.");
        scene.idle(140);

        scene.world().showSection(funnel, Direction.SOUTH);
        scene.idle(10);
        scene.world().flapFunnel(util.grid().at(2, 3, 1), false);
        input(scene, machinePos, 0, RedstoneSynthesis.FACETED_REDSTONE_LATTICE.toStack(2));
        machineState(scene, machinePos, State.TOO_SLOW);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(machinePos))
            .text("Faceted Lattices go in from the top or the sides. Below 128 RPM it will not run at all: it shows Too slow and the progress stays at zero.");
        scene.idle(140);

        scene.world().setKineticSpeed(drive, 128);
        machineState(scene, machinePos, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(machinePos))
            .text("At 128 RPM a lattice takes 200 ticks. Faster is better: at 256 RPM it takes 100.");
        scene.idle(60);
        scene.world().setKineticSpeed(drive, 256);
        scene.idle(60);

        scene.world().showSection(comparator, Direction.NORTH);
        scene.idle(10);
        scene.world().modifyBlock(comparatorPos, s -> s.setValue(ComparatorBlock.POWERED, true), false);
        scene.world().modifyBlock(lampPos, s -> s.setValue(RedstoneLampBlock.LIT, true), false);
        scene.effects().indicateRedstone(comparatorPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(comparatorPos))
            .text("A Comparator reads the progress, from 0 to 15, while it works.");
        scene.idle(130);

        input(scene, machinePos, 0, RedstoneSynthesis.FACETED_REDSTONE_LATTICE.toStack(1));
        output(scene, machinePos, 0, RedstoneSynthesis.CHARGED_REDSTONE_LATTICE.toStack(1));
        machineState(scene, machinePos, State.IDLE);
        scene.world().modifyBlock(comparatorPos, s -> s.setValue(ComparatorBlock.POWERED, false), false);
        scene.world().modifyBlock(lampPos, s -> s.setValue(RedstoneLampBlock.LIT, false), false);
        scene.effects().indicateSuccess(machinePos);
        scene.idle(20);

        scene.world().showSection(outChute, Direction.UP);
        scene.idle(10);
        output(scene, machinePos, 0, ItemStack.EMPTY);
        scene.world().createItemOnBeltLike(depotPos, Direction.UP, RedstoneSynthesis.CHARGED_REDSTONE_LATTICE.toStack(1));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(2, 2, 2)))
            .text("Charged Lattices come out below. A full output stalls the machine with its progress kept.");
        scene.idle(130);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(machinePos))
            .text("To go further, put a Charged Lattice in a Storm Collector that lightning has struck: it takes 400 charge to supercharge it.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Stabilizing Bath ----------------------------------------------------------------------------------------

    public static void stabilizingBath(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("redstone/stabilizing_bath", "Sealing the Charge");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos bathPos = util.grid().at(3, 1, 3);
        Selection bathBlock = util.select().position(bathPos);
        Selection quicksilverFeed = util.select().fromTo(0, 1, 3, 2, 1, 3);
        Selection coolantFeed = util.select().fromTo(3, 1, 0, 3, 1, 2);
        Selection drain = util.select().fromTo(4, 1, 3, 6, 1, 3);
        BlockPos quicksilverTank = util.grid().at(0, 1, 3);
        BlockPos coolantTank = util.grid().at(3, 1, 0);
        BlockPos spentTank = util.grid().at(6, 1, 3);

        ItemStack supercharged = RedstoneSynthesis.SUPERCHARGED_REDSTONE_LATTICE.toStack();
        ItemStack stabilized = RedstoneSynthesis.STABILIZED_REDSTONE_LATTICE.toStack();

        scene.idle(5);
        scene.world().showSection(bathBlock, Direction.DOWN);
        bath(scene, bathPos, BATH_IDLE, 0, 200, "", FluidStack.EMPTY, FluidStack.EMPTY, FluidStack.EMPTY,
            ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bathPos))
            .text("The Stabilizing Bath is an open steel tub. It needs no power and no heat: it needs two fluids. It has two input tanks and one output tank, 2,000 mB each.");
        scene.idle(140);

        scene.world().showSection(quicksilverFeed, Direction.EAST);
        setTank(scene, quicksilverTank, quicksilver(2000));
        bath(scene, bathPos, BATH_IDLE, 0, 200, "", quicksilver(1000), FluidStack.EMPTY, FluidStack.EMPTY,
            ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(2, 1, 3)))
            .text("Pipes fill the tanks with Refined Quicksilver and Coolant. Only fluids the bath uses are accepted, and nothing can be drained from the input tanks.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(bathPos), Pointing.DOWN, 40).rightClick()
            .withItem(supercharged);
        scene.idle(10);
        bath(scene, bathPos, BATH_MISSING, 0, 200, "createevenmorerecipes:coolant", quicksilver(1000),
            FluidStack.EMPTY, FluidStack.EMPTY, supercharged, ItemStack.EMPTY, ItemStack.EMPTY);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(bathPos))
            .text("A Supercharged Lattice goes in the input slot, by hand, funnel or belt. With a fluid missing, here Coolant, it just waits, and the goggles name what is lacking.");
        scene.idle(140);

        scene.world().showSection(coolantFeed, Direction.SOUTH);
        setTank(scene, coolantTank, coolant(2000));
        bath(scene, bathPos, BATH_STABILIZING, 0, 200, "", quicksilver(1000), coolant(1000), FluidStack.EMPTY,
            ItemStack.EMPTY, supercharged, ItemStack.EMPTY);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(bathPos))
            .text("With both fluids in, the lattice is dipped for 200 ticks. Each lattice uses 100 mB of Refined Quicksilver and 100 mB of Coolant.");
        scene.idle(110);

        bath(scene, bathPos, BATH_IDLE, 0, 200, "", quicksilver(900), coolant(900), spent(100),
            ItemStack.EMPTY, ItemStack.EMPTY, stabilized);
        scene.effects().indicateSuccess(bathPos);
        scene.idle(20);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bathPos))
            .text("The Stabilized Lattice waits in the output slot: an empty hand, a funnel from below or an arm takes it. The Quicksilver is left behind as 100 mB of Spent Quicksilver.");
        scene.idle(130);

        scene.world().showSection(drain, Direction.WEST);
        setTank(scene, spentTank, spent(100));
        bath(scene, bathPos, BATH_IDLE, 0, 200, "", quicksilver(900), coolant(900), FluidStack.EMPTY,
            ItemStack.EMPTY, ItemStack.EMPTY, stabilized);
        scene.idle(15);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(5, 1, 3)))
            .text("Only the output tank can be drained. A full one stalls the bath with nothing used. Send the Spent Quicksilver to a heated Mercury Still, which cleans 1,000 mB back into 900 mB of Refined Quicksilver.");
        scene.idle(150);
        scene.markAsFinished();
    }
}

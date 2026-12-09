package com.more_recipes.even_more_recipes.fluids.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.addTank;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.clearDepot;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.depotItem;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.mb;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.setTank;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.stack;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.dip.DipTankBlockEntity;
import com.more_recipes.even_more_recipes.fluids.evaporation.EvaporationPanBlock;
import com.more_recipes.even_more_recipes.fluids.evaporation.EvaporationPanBlockEntity;
import com.more_recipes.even_more_recipes.fluids.fermentation.FermentationVatBlockEntity;
import com.more_recipes.even_more_recipes.fluids.intake.SeawaterIntakeBlockEntity;
import com.more_recipes.even_more_recipes.fluids.ponder.FluidPonderTags;
import com.more_recipes.even_more_recipes.fluids.settling.SettlingTankBlockEntity;
import com.more_recipes.even_more_recipes.fluids.tap.TreeTapBlockEntity;
import com.more_recipes.even_more_recipes.fluids.vulcanizer.VulcanizerBlockEntity;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Bronze tier of Fluid Expansion: Tree Tap, Fermentation Vat, Evaporation Pan with the Seawater Intake, Settling
 * Tank, Dip Tank and Vulcanizer. Structures: {@code tools/ponder/fluids_a.py} ({@code ponder/fluids/<name>.nbt}); text:
 * inline literals numbered by {@code tools/gen_ponder_lang.py}. Numbers come from the machines' block entities and the
 * {@code tree_tapping}, {@code fermenting}, {@code evaporating}, {@code settling}, {@code dipping} and {@code vulcanizing}
 * recipes. Ponder runs no server logic: tanks, slots and results are set by hand, and the Pan's sun is taken as given.
 */
public final class FluidBronzeScenes {

    private FluidBronzeScenes() {}

    private static final ResourceLocation FLUIDS = FluidPonderTags.FLUIDS;

    /** Called from {@code FluidPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("tree_tap"))
            .addStoryBoard("fluids/tree_tap", FluidBronzeScenes::treeTap, FLUIDS);
        helper.forComponents(id("fermentation_vat"), id("compressed_fermentation_vat"), id("parallel_fermentation_vat"),
                id("routed_fermentation_vat"))
            .addStoryBoard("fluids/fermentation_vat", FluidBronzeScenes::fermentationVat, FLUIDS);
        helper.forComponents(id("evaporation_pan"), id("seawater_intake"))
            .addStoryBoard("fluids/evaporation_pan", FluidBronzeScenes::evaporationPan, FLUIDS);
        helper.forComponents(id("settling_tank"))
            .addStoryBoard("fluids/settling_tank", FluidBronzeScenes::settlingTank, FLUIDS);
        helper.forComponents(id("dip_tank"), id("compressed_dip_tank"), id("parallel_dip_tank"), id("routed_dip_tank"))
            .addStoryBoard("fluids/dip_tank", FluidBronzeScenes::dipTank, FLUIDS);
        helper.forComponents(id("vulcanizer"))
            .addStoryBoard("fluids/vulcanizer", FluidBronzeScenes::vulcanizer, FLUIDS);
    }

    private static FluidStack water(int amount) {
        return new FluidStack(Fluids.WATER, amount);
    }

    // ---- Tree Tap -----------------------------------------------------------------------------------------------

    public static void treeTap(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/tree_tap", "Tapping Trees for Latex, Resin and Sap");
        scene.configureBasePlate(0, 0, 12);
        scene.scaleSceneView(.55f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos tapPos = util.grid().at(10, 2, 3);
        BlockPos tankPos = util.grid().at(11, 1, 3);
        BlockPos bareTap = util.grid().at(2, 2, 7);
        Selection tree = util.select().fromTo(7, 1, 1, 11, 6, 5);
        Selection bare = util.select().fromTo(1, 1, 7, 2, 3, 7);

        scene.idle(5);
        scene.world().showSection(tree, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(tapPos, Direction.NORTH))
            .text("A Tree Tap sticks to the side of a log. It needs no power: every 200 ticks it takes 25 mB of sap into its pot, which holds 1,000 mB. Pipes and buckets empty the pot.");
        for (int i = 0; i < 5; i++) {
            scene.world().modifyBlockEntity(tapPos, TreeTapBlockEntity.class, be -> be.pot.fill(mb(ExpansionFluids.TREE_SAP, 100),
                net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE));
            scene.idle(24);
        }
        scene.world().modifyBlockEntity(tapPos, TreeTapBlockEntity.class, be -> be.pot.setFluid(FluidStack.EMPTY));
        addTank(scene, tankPos, mb(ExpansionFluids.TREE_SAP, 500));
        scene.idle(10);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(util.grid().at(9, 5, 3)))
            .text("What flows depends on the tree. Jungle logs give Latex, spruce logs Pine Resin, and birch, oak and dark oak logs give Tree Sap.");
        scene.idle(140);

        scene.world().showSection(bare, Direction.DOWN);
        scene.idle(15);
        scene.effects().indicateRedstone(bareTap);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(bareTap, Direction.NORTH))
            .text("The tree must be alive: at least three natural leaf blocks within 4 blocks of the trunk. A bare log gives nothing, and neither do leaves you placed yourself.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(util.grid().at(9, 6, 3)))
            .text("Rain falling on the tree makes the tap 1.5 times faster. Goggles on a tap say if it is working, has no recipe, has no tree or is full.");
        scene.idle(140);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(tankPos))
            .text("Latex goes to a Vulcanizer for Rubber, Pine Resin to a Pot Still for Turpentine and Rosin, and Tree Sap to an Evaporation Pan: 1,000 mB boils down to 100 mB of Maple Syrup.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Fermentation Vat ---------------------------------------------------------------------------------------

    public static void fermentationVat(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/fermentation_vat", "Brewing with the Fermentation Vat");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos vatPos = util.grid().at(3, 1, 2);
        BlockPos waterTank = util.grid().at(0, 1, 2);
        BlockPos outTank = util.grid().at(5, 1, 2);
        Selection vat = util.select().position(vatPos);
        Selection feed = util.select().fromTo(0, 1, 2, 2, 1, 2);
        Selection out = util.select().fromTo(4, 1, 2, 5, 1, 2);

        scene.idle(5);
        scene.world().showSection(vat, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vatPos))
            .text("The Fermentation Vat is a slow, unpowered brewer: two 8,000 mB input tanks, four item slots, a 4,000 mB tank for the liquid and a 2,000 mB tank for the gas it gives off. Runs take 1,200 to 2,400 ticks.");
        scene.idle(140);

        scene.world().showSection(feed, Direction.EAST);
        setTank(scene, waterTank, water(4000));
        scene.world().modifyBlockEntity(vatPos, FermentationVatBlockEntity.class, be -> be.inputs[0].setFluid(water(1000)));
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(vatPos), Pointing.DOWN, 40).rightClick().withItem(new ItemStack(Items.APPLE, 3));
        scene.world().modifyBlockEntity(vatPos, FermentationVatBlockEntity.class, be -> be.inputInv.setStackInSlot(0, new ItemStack(Items.APPLE, 3)));
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vatPos))
            .text("Fluids come in by pipe and items by click, hopper or funnel. Three Apples and 1,000 mB of Water make 1,000 mB of Cider and 100 mB of Carbon Dioxide in 1,800 ticks. Inputs are used up at the end of the run.");
        scene.idle(140);

        scene.world().showSection(out, Direction.WEST);
        scene.world().modifyBlockEntity(vatPos, FermentationVatBlockEntity.class, be -> {
            be.inputs[0].setFluid(FluidStack.EMPTY);
            be.inputInv.setStackInSlot(0, ItemStack.EMPTY);
            be.fluidOut.setFluid(mb(ExpansionFluids.CIDER, 1000));
            be.gasOut.setFluid(mb(ExpansionFluids.CARBON_DIOXIDE, 100));
        });
        setTank(scene, outTank, mb(ExpansionFluids.CIDER, 1000));
        scene.effects().indicateSuccess(vatPos);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(outTank))
            .text("Pipes take the liquid out of its output tank. The Carbon Dioxide is a gas with its own tank, so pipe it away into a pressure-rated container (Bronze or better) rather than letting it leak.");
        scene.idle(140);

        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vatPos))
            .text("The other recipes: 500 mB Honey and 500 mB Water make 1,000 mB of Mead (1,800 ticks); 1,000 mB of Cider turns into Vinegar (2,400); four Wheat and 1,000 mB of Water make Mash (1,200).");
        scene.idle(160);

        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(vatPos))
            .text("The Compressed Vat works twice as fast with eight times the tanks. A Parallel Vat is a row of three sharing their tanks, three batches at once, and the Routed one also takes whole packages.");
        scene.idle(160);
        scene.markAsFinished();
    }

    // ---- Evaporation Pan and Seawater Intake --------------------------------------------------------------------

    public static void evaporationPan(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/evaporation_pan", "Salt from the Sun: Seawater Intake and Evaporation Pan");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.75f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos intakePos = util.grid().at(2, 1, 2);
        BlockPos panPos = util.grid().at(5, 1, 2);
        BlockPos burnerPos = util.grid().at(5, 0, 2);
        Selection intake = util.select().fromTo(2, 1, 2, 2, 1, 4);
        Selection pipes = util.select().fromTo(3, 1, 2, 4, 1, 2);
        Selection pan = util.select().position(panPos);

        scene.idle(5);
        scene.world().showSection(intake, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(intake, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(2, 1, 3));
        scene.world().modifyBlockEntity(intakePos, SeawaterIntakeBlockEntity.class,
            be -> be.tank.setFluid(mb(ExpansionFluids.SEAWATER, 2000)));
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(intakePos, Direction.NORTH))
            .text("The Seawater Intake pumps Seawater, 250 mB a second at 64 RPM for 4 su per RPM, but only in an ocean or beach biome and with water touching it. It keeps 8,000 mB for pipes. Goggles say why it is idle.");
        scene.idle(160);

        scene.world().showSection(pipes, Direction.WEST);
        scene.idle(5);
        scene.world().showSection(pan, Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlockEntity(panPos, EvaporationPanBlockEntity.class,
            be -> be.input.setFluid(mb(ExpansionFluids.SEAWATER, 1000)));
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(panPos))
            .text("The Evaporation Pan holds 2,000 mB and works only with open sky above, in daylight and with no rain: 1,000 mB of Seawater leaves 2 Salt, Brine 4 Salt and Tree Sap 100 mB of Maple Syrup, each in 2,400 sunny ticks.");
        scene.idle(160);

        scene.world().modifyBlockEntity(panPos, EvaporationPanBlockEntity.class, be -> {
            be.input.setFluid(FluidStack.EMPTY);
            be.outputInv.setStackInSlot(0, stack("salt", 2));
        });
        scene.world().modifyBlock(panPos, state -> state.setValue(EvaporationPanBlock.SALT, 1), false);
        scene.effects().indicateSuccess(panPos);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(panPos))
            .text("The salt piles up in the pan, thicker as it grows, and comes out by hand, hopper or funnel. Syrup goes into the pan's own 1,000 mB tank.");
        scene.idle(130);

        scene.world().setBlock(burnerPos, AllBlocks.BLAZE_BURNER.getDefaultState().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.KINDLED), true);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("Heat from below, a lit Blaze Burner or better as under a Basin, doubles the speed, so a run takes 1,200 sunny ticks. At night or in the rain the pan simply waits.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Settling Tank ------------------------------------------------------------------------------------------

    public static void settlingTank(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/settling_tank", "Letting Fluids Separate in the Settling Tank");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos tankPos = util.grid().at(3, 1, 2);
        BlockPos inTank = util.grid().at(0, 1, 2);
        BlockPos outTank = util.grid().at(5, 1, 2);
        Selection settler = util.select().position(tankPos);
        Selection feed = util.select().fromTo(0, 1, 2, 2, 1, 2);
        Selection out = util.select().fromTo(4, 1, 2, 5, 1, 2);

        scene.idle(5);
        scene.world().showSection(settler, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(tankPos))
            .text("The Settling Tank needs no power. It holds 8,000 mB of input and has two 4,000 mB output tanks and an item slot. A fluid is let stand until it separates into layers.");
        scene.idle(140);

        scene.world().showSection(feed, Direction.EAST);
        setTank(scene, inTank, mb(ExpansionFluids.SEAWATER, 4000));
        scene.world().modifyBlockEntity(tankPos, SettlingTankBlockEntity.class, be -> be.input.setFluid(mb(ExpansionFluids.SEAWATER, 1000)));
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(tankPos))
            .text("A run needs the full 1,000 mB. In 600 ticks Seawater settles into 600 mB of Brine and 400 mB of Water. If an output has no room, nothing is used and the tank waits.");
        scene.idle(140);

        scene.world().showSection(out, Direction.WEST);
        scene.world().modifyBlockEntity(tankPos, SettlingTankBlockEntity.class, be -> {
            be.input.setFluid(FluidStack.EMPTY);
            be.outputA.setFluid(mb(ExpansionFluids.BRINE, 600));
            be.outputB.setFluid(water(400));
        });
        setTank(scene, outTank, mb(ExpansionFluids.BRINE, 600));
        scene.effects().indicateSuccess(tankPos);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(outTank))
            .text("Each result goes into the output tank that already holds it, else an empty one, and pipes drain them. Brine is the feed for salt and chlorine.");
        scene.idle(140);

        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(tankPos))
            .text("Other recipes: Crude Oil 1,000 mB leaves 900 mB of oil and 100 mB of Brine knocked out (600 ticks); Milk gives 250 mB Cream and 700 mB Water (1,200); Spent Oil gives 800 mB Spent Oil and an Oil Sludge fuel item (1,200).");
        scene.idle(170);
        scene.markAsFinished();
    }

    // ---- Dip Tank -----------------------------------------------------------------------------------------------

    public static void dipTank(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/dip_tank", "Coating and Pickling in the Dip Tank");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos dipPos = util.grid().at(3, 1, 3);
        BlockPos feedTank = util.grid().at(3, 1, 5);
        Selection dip = util.select().position(dipPos);
        Selection feed = util.select().fromTo(3, 1, 4, 3, 1, 5);
        Selection depot = util.select().position(util.grid().at(4, 1, 3));

        scene.idle(5);
        scene.world().showSection(dip, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(depot, Direction.WEST);
        scene.idle(5);
        scene.world().showSection(feed, Direction.NORTH);
        setTank(scene, feedTank, mb(ExpansionFluids.LATEX, 4000));
        scene.world().modifyBlockEntity(dipPos, DipTankBlockEntity.class, be -> be.tank.setFluid(mb(ExpansionFluids.LATEX, 2000)));
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(dipPos))
            .text("The Dip Tank is a bath of up to 4,000 mB that coats one item at a time, like a Spout over a depot. Pipes fill the bath, and it only takes fluids that some dipping recipe uses.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().topOf(dipPos), Pointing.DOWN, 40).rightClick().withItem(stack("waterproof_canvas", 1));
        scene.world().modifyBlockEntity(dipPos, DipTankBlockEntity.class, be -> be.inputInv.setStackInSlot(0, stack("waterproof_canvas", 1)));
        scene.idle(40);
        scene.world().modifyBlockEntity(dipPos, DipTankBlockEntity.class, be -> {
            be.inputInv.setStackInSlot(0, ItemStack.EMPTY);
            be.tank.setFluid(mb(ExpansionFluids.LATEX, 1900));
        });
        depotItem(scene, depot, stack("rubberised_canvas", 1));
        scene.effects().indicateSuccess(dipPos);
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(dipPos))
            .text("Items go in by hand, hopper, funnel or belt on the top, back and sides. Waterproof Canvas takes 100 mB of Latex and 40 ticks to become Rubberised Canvas, which leaves out of the front onto a belt, depot or into a hopper.");
        scene.idle(150);

        clearDepot(scene, depot);
        setTank(scene, feedTank, mb(ExpansionFluids.SULFURIC_ACID, 4000));
        scene.world().modifyBlockEntity(dipPos, DipTankBlockEntity.class, be -> be.tank.setFluid(mb(ExpansionFluids.SULFURIC_ACID, 1000)));
        scene.overlay().showControls(util.vector().topOf(dipPos), Pointing.DOWN, 40).rightClick().withItem(new ItemStack(Items.OXIDIZED_COPPER));
        scene.world().modifyBlockEntity(dipPos, DipTankBlockEntity.class, be -> be.inputInv.setStackInSlot(0, new ItemStack(Items.OXIDIZED_COPPER)));
        scene.idle(40);
        scene.world().modifyBlockEntity(dipPos, DipTankBlockEntity.class, be -> be.inputInv.setStackInSlot(0, ItemStack.EMPTY));
        depotItem(scene, depot, new ItemStack(Items.COPPER_BLOCK));
        scene.effects().indicateSuccess(dipPos);
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(dipPos))
            .text("Pickling: 25 mB of Sulfuric or Hydrochloric Acid turns any exposed, weathered or oxidized copper block, cut copper, stairs, slab, door, grate or bulb, waxed or not, back into plain bright copper.");
        scene.idle(150);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(dipPos))
            .text("Varnish dips planks, slabs and stairs of every wood into their varnished versions: 25 mB each, 40 mB for a stair. Each item is one cycle of its own, whatever the stack size.");
        scene.idle(150);

        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(dipPos))
            .text("The Compressed Dip Tank dips twice as fast with a 32,000 mB bath. A Parallel one is a row of three tubs sharing a 12,000 mB bath, and the Routed one also dips whole packages and hands them back.");
        scene.idle(160);
        scene.markAsFinished();
    }

    // ---- Vulcanizer ---------------------------------------------------------------------------------------------

    public static void vulcanizer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/vulcanizer", "Making Rubber in the Vulcanizer");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos vulcPos = util.grid().at(3, 1, 2);
        BlockPos latexTank = util.grid().at(0, 1, 2);
        Selection vulc = util.select().position(vulcPos);
        Selection feed = util.select().fromTo(0, 1, 2, 2, 1, 2);

        scene.idle(5);
        scene.world().showSection(vulc, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(vulcPos, Direction.DOWN))
            .text("The Vulcanizer cooks Rubber. Like a Basin it reads the heat of the block below: a lit Blaze Burner works, and a Heat Exchanger burns fuel for it when it is needed. Without heat it stalls.");
        scene.idle(140);

        scene.world().showSection(feed, Direction.EAST);
        setTank(scene, latexTank, mb(ExpansionFluids.LATEX, 4000));
        scene.world().modifyBlockEntity(vulcPos, VulcanizerBlockEntity.class, be -> be.input.setFluid(mb(ExpansionFluids.LATEX, 1000)));
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(vulcPos), Pointing.DOWN, 40).rightClick().withItem(stack("sulfur", 1));
        scene.world().modifyBlockEntity(vulcPos, VulcanizerBlockEntity.class, be -> be.inputInv.setStackInSlot(0, stack("sulfur", 1)));
        scene.idle(15);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vulcPos))
            .text("Its 2,000 mB tank takes Latex by pipe and a Sulfur goes in by click or hopper. 250 mB of Latex and 1 Sulfur make 2 Rubber in 200 ticks, with 2 input slots and 9 output slots.");
        scene.idle(150);

        scene.world().modifyBlockEntity(vulcPos, VulcanizerBlockEntity.class, be -> {
            be.input.setFluid(mb(ExpansionFluids.LATEX, 750));
            be.inputInv.setStackInSlot(0, ItemStack.EMPTY);
            be.outputInv.setStackInSlot(0, stack("rubber", 2));
        });
        scene.effects().indicateSuccess(vulcPos);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(vulcPos))
            .text("A run only finishes if the Rubber fits. Take it with an empty hand, or let a hopper, funnel or arm do it.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vulcPos))
            .text("The plastics line has a second route: 2 Synthetic Rubber Blend and 1 Sulfur make 3 Rubber. Rubber goes into Hoses, Gaskets and Pipe Patches.");
        scene.idle(140);
        scene.markAsFinished();
    }
}

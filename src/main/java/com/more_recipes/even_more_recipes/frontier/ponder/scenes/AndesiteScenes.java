package com.more_recipes.even_more_recipes.frontier.ponder.scenes;

import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.funnelIn;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.ginData;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.horse;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.horseGear;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.funnelOut;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.input;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.item;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.kilnData;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.kilnFuel;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.kilnFuelTank;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.kilnInput;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.kilnLit;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.kilnOutput;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.kilnOutputTank;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.kilnState;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.machineState;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.output;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.setInputFluid;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.setTank;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.AndesiteSceneKit.walkCircle;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import java.util.concurrent.atomic.AtomicInteger;

import com.more_recipes.even_more_recipes.frontier.FrontierFluids;
import com.more_recipes.even_more_recipes.frontier.horse_gin.HorseGinBlockEntity;
import com.more_recipes.even_more_recipes.frontier.jaw_crusher.JawCrushers;
import com.more_recipes.even_more_recipes.frontier.kiln.PotteryKilnBlockEntity;
import com.more_recipes.even_more_recipes.frontier.kiln.PotteryKilns;
import com.more_recipes.even_more_recipes.frontier.materials.FrontierMaterials;
import com.more_recipes.even_more_recipes.frontier.ponder.FrontierPonderTags;
import com.more_recipes.even_more_recipes.frontier.tanning.Tanning;
import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.more_recipes.even_more_recipes.workshop.bellows.Bellows;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Frontier update's Andesite tier: Andesite Mechanism, Jaw Crusher, Debarker, Tanning Vat, Pottery Kiln and Horse Gin
 * scenes. Structures: {@code tools/ponder/frontier_andesite.py}
 * ({@code assets/createevenmorerecipes/ponder/frontier/<name>.nbt}); text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. Ponder runs no server logic, so every machine is scripted by hand through
 * {@link AndesiteSceneKit}. The numbers quoted come from {@code guide/systems/frontier.md} (FR1 to FR4) and the
 * machines' classes: stress {@code JawCrusherBlockEntity} / {@code DebarkerBlockEntity} / {@code TanningVatBlockEntity},
 * the kiln constants in {@code PotteryKilnBlockEntity}, the recipes in {@code recipe/{jaw_crushing,debarking,tanning,
 * kiln_firing}/}.
 */
public final class AndesiteScenes {

    private AndesiteScenes() {}

    /** Called from {@code FrontierPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation tag = FrontierPonderTags.FRONTIER;
        helper.forComponents(id("andesite_mechanism"))
            .addStoryBoard("frontier/andesite_mechanism", AndesiteScenes::andesiteMechanism, tag);
        helper.forComponents(id("jaw_crusher"), id("compressed_jaw_crusher"))
            .addStoryBoard("frontier/jaw_crusher", AndesiteScenes::jawCrusher, tag);
        helper.forComponents(id("debarker"), id("bark"), id("bark_mulch"))
            .addStoryBoard("frontier/debarking", AndesiteScenes::debarking, tag);
        helper.forComponents(id("tanning_vat"))
            .addStoryBoard("frontier/tanning_vat", AndesiteScenes::tanningVat, tag);
        helper.forComponents(id("pottery_kiln"), id("compressed_pottery_kiln"))
            .addStoryBoard("frontier/pottery_kiln", AndesiteScenes::potteryKiln, tag);
        helper.forComponents(id("horse_gin"))
            .addStoryBoard("frontier/horse_gin", AndesiteScenes::horseGin, tag);
    }

    // ---- Andesite Mechanism ----------------------------------------------------------------------------------------

    /** Station {@code x} of the line: its casing pillar, motor and tool (a Deployer, or the Press at x = 4), with its Depot if asked. */
    private static Selection station(SceneBuildingUtil util, int x, boolean depot) {
        Selection station = util.select().fromTo(x, 1, 3, x, 3, 3).add(util.select().position(x, 3, 2));
        return depot ? station.add(util.select().position(x, 1, 2)) : station;
    }

    private static void hold(CreateSceneBuilder scene, Selection deployer, ItemStack stack) {
        scene.world().modifyBlockEntityNBT(deployer, DeployerBlockEntity.class,
            nbt -> nbt.put("HeldItem", stack.saveOptional(scene.world().getHolderLookupProvider())));
    }

    public static void andesiteMechanism(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier/andesite_mechanism", "Making the Andesite Mechanism");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos depot1 = util.grid().at(1, 1, 2);
        BlockPos depot2 = util.grid().at(2, 1, 2);
        BlockPos depot3 = util.grid().at(3, 1, 2);
        BlockPos depot4 = util.grid().at(4, 1, 2);
        BlockPos pressPos = util.grid().at(4, 3, 2);
        Selection depotOne = util.select().position(depot1);
        Selection deployerOne = util.select().position(1, 3, 2);
        Selection deployerTwo = util.select().position(2, 3, 2);
        Selection deployerThree = util.select().position(3, 3, 2);
        Selection kinetics = util.select().fromTo(1, 3, 2, 4, 3, 3);
        ItemStack mechanism = new ItemStack(FrontierMaterials.ANDESITE_MECHANISM.get());
        ItemStack incomplete = new ItemStack(FrontierMaterials.INCOMPLETE_ANDESITE_MECHANISM.get());
        ItemStack cogwheel = AllBlocks.COGWHEEL.asStack();

        scene.idle(5);
        scene.world().showSection(depotOne, Direction.DOWN);
        scene.idle(10);
        scene.world().createItemOnBeltLike(depot1, Direction.NORTH, new ItemStack(FrontierMaterials.ANDESITE_MECHANISM.get(), 2));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(depot1))
            .text("The Andesite Mechanism is the first Mechanism of the Frontier, and every Andesite machine is built around one. By hand, 4 Iron Nails, 2 Andesite Alloy, 2 Iron Gears and a Cogwheel craft 2 of them.");
        scene.idle(140);
        scene.world().removeItemsFromBelt(depot1);

        scene.world().showSection(station(util, 1, false), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(station(util, 2, true), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(station(util, 3, true), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(station(util, 4, true), Direction.DOWN);
        scene.idle(10);
        hold(scene, deployerOne, item("iron_gear", 1));
        hold(scene, deployerTwo, item("iron_nails", 1));
        hold(scene, deployerThree, cogwheel);
        scene.world().setKineticSpeed(kinetics, 32);
        scene.world().createItemOnBeltLike(depot1, Direction.NORTH, new ItemStack(AllItems.ANDESITE_ALLOY.get()));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(depot1))
            .text("Or let a machine line make them from a single Andesite Alloy, as a Sequenced Assembly: a Deployer with an Iron Gear, one with Iron Nails, one with a Cogwheel, and a Mechanical Press, in that order.");
        scene.idle(140);

        scene.world().moveDeployer(util.grid().at(1, 3, 2), 1, 25);
        scene.idle(26);
        scene.world().moveDeployer(util.grid().at(1, 3, 2), -1, 25);
        scene.world().removeItemsFromBelt(depot1);
        scene.world().createItemOnBeltLike(depot2, Direction.NORTH, incomplete.copy());
        scene.idle(20);
        scene.world().moveDeployer(util.grid().at(2, 3, 2), 1, 25);
        scene.idle(26);
        scene.world().moveDeployer(util.grid().at(2, 3, 2), -1, 25);
        scene.world().removeItemsFromBelt(depot2);
        scene.world().createItemOnBeltLike(depot3, Direction.NORTH, incomplete.copy());
        scene.idle(20);
        scene.world().moveDeployer(util.grid().at(3, 3, 2), 1, 25);
        scene.idle(26);
        scene.world().moveDeployer(util.grid().at(3, 3, 2), -1, 25);
        scene.world().removeItemsFromBelt(depot3);
        scene.world().createItemOnBeltLike(depot4, Direction.NORTH, incomplete.copy());
        scene.idle(20);
        scene.world().modifyBlockEntity(pressPos, MechanicalPressBlockEntity.class,
            be -> be.getPressingBehaviour().start(Mode.WORLD));
        scene.idle(40);
        scene.world().removeItemsFromBelt(depot4);
        scene.world().createItemOnBeltLike(depot4, Direction.NORTH, mechanism.copy());
        scene.effects().indicateSuccess(depot4);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(depot4))
            .text("The line has one loop and never fails: every Andesite Alloy comes out as 1 Andesite Mechanism, and nothing is lost on the way.");
        scene.idle(130);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(depot4))
            .text("It gates the Frontier: the Jaw Crusher, Debarker, Tanning Vat, Pottery Kiln, Copper Kettle, Pot Still, Irrigation Sprinkler and Galvanizing Vat are all crafted with one.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Jaw Crusher -----------------------------------------------------------------------------------------------

    public static void jawCrusher(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier/jaw_crusher", "Crushing Stone and Ore with the Jaw Crusher");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos crusherPos = util.grid().at(3, 1, 3);
        BlockPos feedPos = util.grid().at(2, 1, 3);
        BlockPos outPos = util.grid().at(4, 1, 3);
        BlockPos depotPos = util.grid().at(5, 1, 3);
        Selection crusher = util.select().position(crusherPos);
        Selection kinetics = util.select().position(3, 0, 3).add(crusher);
        Selection feedFunnel = util.select().position(feedPos);
        Selection outFunnel = util.select().fromTo(4, 1, 3, 5, 1, 3);

        scene.idle(10);
        scene.world().showSection(crusher, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 32);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(crusherPos))
            .text("The Jaw Crusher is the first crusher, made of Andesite. It is powered by a shaft from below and needs 6 stress units per RPM.");
        scene.idle(100);

        scene.overlay().showControls(util.vector().topOf(crusherPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.COBBLESTONE));
        scene.idle(10);
        input(scene, crusherPos, 0, new ItemStack(Items.COBBLESTONE, 16));
        machineState(scene, crusherPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(crusherPos))
            .text("Click it with an item, drop it on top, or feed it with belts, funnels and arms. Stone becomes Cobblestone, Cobblestone becomes Gravel, and Gravel becomes Sand with a 10%% chance of Flint.");
        scene.idle(130);

        output(scene, crusherPos, 0, new ItemStack(Items.GRAVEL, 8));
        input(scene, crusherPos, 0, new ItemStack(Items.SANDSTONE, 8));
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(crusherPos))
            .text("Sandstone gives 4 Sand, Bone gives 4 Bone Meal and Glowstone gives 4 Glowstone Dust. Recipe times are counted at 16 RPM: faster shafts crush faster.");
        scene.idle(120);

        output(scene, crusherPos, 0, new ItemStack(Items.SAND, 32));
        input(scene, crusherPos, 0, new ItemStack(Items.RAW_IRON, 8));
        scene.overlay().showControls(util.vector().topOf(crusherPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.RAW_IRON));
        scene.idle(60);
        output(scene, crusherPos, 0, new ItemStack(AllItems.CRUSHED_IRON.get(), 8));
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(crusherPos))
            .text("Ores are crushed too, but a Raw Ore gives exactly 1 Crushed Raw Ore: no bonus rolls and no experience. A pair of Crushing Wheels gives more, so the Jaw Crusher is only the first step.");
        scene.idle(150);

        output(scene, crusherPos, 0, ItemStack.EMPTY);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(crusherPos))
            .text("Iron, copper, zinc, gold and the modded ores work: an Ore block gives 1 Crushed Raw Ore and a Cobblestone, a Block of Raw Ore gives 9.");
        scene.idle(120);

        scene.world().showSection(feedFunnel, Direction.EAST);
        scene.world().showSection(outFunnel, Direction.WEST);
        scene.idle(15);
        funnelIn(scene, util, feedPos, new ItemStack(Items.COBBLESTONE, 4));
        output(scene, crusherPos, 0, ItemStack.EMPTY);
        funnelOut(scene, outPos, depotPos, new ItemStack(Items.GRAVEL, 4));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(feedPos, Direction.WEST))
            .text("Funnels, chutes, belts and arms fill it and empty its 9 output slots by themselves.");
        scene.idle(120);

        scene.world().setBlock(crusherPos, JawCrushers.COMPRESSED_CRUSHER.block().get().defaultBlockState(), true);
        scene.world().setKineticSpeed(kinetics, 32);
        scene.idle(10);
        input(scene, crusherPos, 0, new ItemStack(Items.COBBLESTONE, 64));
        machineState(scene, crusherPos, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(crusherPos))
            .text("The Compressed Jaw Crusher works twice as fast and crushes up to 16 items per cycle, with 18 output slots. It needs 8 times the stress, 48 per RPM.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Debarker, Bark and Bark Mulch -----------------------------------------------------------------------------

    public static void debarking(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier/debarking", "Stripping Logs with the Debarker");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos debarkerPos = util.grid().at(3, 1, 3);
        BlockPos feedPos = util.grid().at(2, 1, 3);
        BlockPos outPos = util.grid().at(4, 1, 3);
        BlockPos depotPos = util.grid().at(5, 1, 3);
        BlockPos furnacePos = util.grid().at(1, 1, 5);
        BlockPos mulchPos = util.grid().at(5, 1, 5);
        Selection debarker = util.select().position(debarkerPos);
        Selection kinetics = util.select().position(3, 0, 3).add(debarker);
        Selection feedFunnel = util.select().position(feedPos);
        Selection outFunnel = util.select().fromTo(4, 1, 3, 5, 1, 3);
        Selection furnace = util.select().position(furnacePos);
        Selection mulch = util.select().position(mulchPos);
        ItemStack bark = new ItemStack(Tanning.BARK.get());

        scene.idle(10);
        scene.world().showSection(debarker, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 32);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(debarkerPos))
            .text("The Debarker strips logs and gives their Bark back. It is powered by a shaft from below and needs 4 stress units per RPM.");
        scene.idle(100);

        scene.overlay().showControls(util.vector().topOf(debarkerPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.OAK_LOG));
        scene.idle(10);
        input(scene, debarkerPos, 0, new ItemStack(Items.OAK_LOG, 16));
        machineState(scene, debarkerPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(debarkerPos))
            .text("Click it with a log, drop it on top, or feed it with belts, funnels and arms. Every log or wood block of a tree, and crimson and warped stems, comes out stripped, with 2 Bark.");
        scene.idle(130);

        output(scene, debarkerPos, 0, new ItemStack(Items.STRIPPED_OAK_LOG, 4));
        output(scene, debarkerPos, 1, new ItemStack(Tanning.BARK.get(), 8));
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(debarkerPos))
            .text("A log takes 60 ticks at 16 RPM: faster shafts strip faster. A block of Bamboo gives a single Bark.");
        scene.idle(120);

        scene.world().showSection(feedFunnel, Direction.EAST);
        scene.world().showSection(outFunnel, Direction.WEST);
        scene.idle(15);
        funnelIn(scene, util, feedPos, new ItemStack(Items.OAK_LOG, 4));
        output(scene, debarkerPos, 0, ItemStack.EMPTY);
        output(scene, debarkerPos, 1, ItemStack.EMPTY);
        funnelOut(scene, outPos, depotPos, bark.copy());
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(feedPos, Direction.WEST))
            .text("Funnels, chutes, belts and arms fill it and empty its 9 output slots by themselves.");
        scene.idle(110);
        machineState(scene, debarkerPos, State.IDLE);

        // Uses of Bark.
        scene.world().showSection(furnace, Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlockEntity(furnacePos, FurnaceBlockEntity.class, be -> {
            be.setItem(0, new ItemStack(Items.IRON_ORE, 4));
            be.setItem(1, new ItemStack(Tanning.BARK.get(), 8));
        });
        scene.world().modifyBlock(furnacePos, state -> state.setValue(AbstractFurnaceBlock.LIT, true), false);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(furnacePos))
            .text("Bark burns as a furnace fuel, 100 ticks for each piece.");
        scene.idle(120);

        scene.world().showSection(mulch, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(mulchPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Tanning.BARK_MULCH_ITEM.get()));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(mulchPos))
            .text("Four Bark craft 2 Bark Mulch, a soft block that works as a Bulk Growing catalyst for fans. Fans blow through it, and a Composter Drum turns Bark and Bone Meal into Rich Compost.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().topOf(depotPos), Pointing.DOWN, 40).rightClick()
            .withItem(bark.copy());
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(depotPos))
            .text("Steeped in water in a Mechanical Mixer, Bark makes Tannin, the fluid the Tanning Vat tans leather with.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Tanning Vat -----------------------------------------------------------------------------------------------

    public static void tanningVat(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier/tanning_vat", "Tanning Leather in the Tanning Vat");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos vatPos = util.grid().at(3, 1, 3);
        BlockPos feedPos = util.grid().at(2, 1, 3);
        BlockPos outPos = util.grid().at(4, 1, 3);
        BlockPos depotPos = util.grid().at(5, 1, 3);
        BlockPos basinPos = util.grid().at(5, 1, 1);
        BlockPos mixerPos = util.grid().at(5, 3, 1);
        BlockPos tankPos = util.grid().at(3, 1, 1);
        Selection vat = util.select().position(vatPos);
        Selection vatKinetics = util.select().position(3, 0, 3).add(vat);
        Selection mixerRig = util.select().fromTo(5, 1, 1, 6, 3, 1);
        Selection mixerKinetics = util.select().fromTo(5, 3, 1, 6, 3, 1);
        Selection supply = util.select().fromTo(3, 1, 1, 4, 1, 2);
        Selection feedFunnel = util.select().position(feedPos);
        Selection outFunnel = util.select().fromTo(4, 1, 3, 5, 1, 3);
        FluidStack tannin = new FluidStack(FrontierFluids.TANNIN.source().get(), 2000);

        scene.idle(10);
        scene.world().showSection(mixerRig, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(mixerKinetics, 32);
        scene.world().createItemOnBeltLike(basinPos, Direction.UP, new ItemStack(Tanning.BARK.get(), 2));
        scene.world().modifyBlockEntity(mixerPos, MechanicalMixerBlockEntity.class, MechanicalMixerBlockEntity::startProcessingBasin);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(basinPos, Direction.NORTH))
            .text("Tannin is made in a Basin under a Mechanical Mixer: 2 Bark and 250 mB of Water give 250 mB of Tannin, with no heat. Heated, 3 Bark and 500 mB of Water give 500 mB.");
        scene.idle(140);

        scene.world().showSection(supply, Direction.DOWN);
        scene.idle(10);
        setTank(scene, tankPos, tannin);
        scene.world().showSection(vat, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(vatKinetics, 32);
        setInputFluid(scene, vatPos, tannin);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vatPos))
            .text("Pipe the Tannin into the Tanning Vat. It is powered by a shaft from below, needs 4 stress units per RPM and holds 4,000 mB, but takes in nothing but Tannin.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(vatPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.ROTTEN_FLESH));
        scene.idle(10);
        input(scene, vatPos, 0, new ItemStack(Items.ROTTEN_FLESH, 12));
        machineState(scene, vatPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vatPos))
            .text("Click it with items, drop them on top, or feed it with belts, funnels and arms. 3 Rotten Flesh and 250 mB of Tannin make 1 Leather, in 200 ticks at 16 RPM.");
        scene.idle(130);

        input(scene, vatPos, 0, new ItemStack(Items.RABBIT_HIDE, 4));
        output(scene, vatPos, 0, new ItemStack(Items.LEATHER, 4));
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().topOf(vatPos))
            .text("2 Rabbit Hide and 100 mB of Tannin make 1 Leather as well, in 100 ticks.");
        scene.idle(110);

        input(scene, vatPos, 0, new ItemStack(Items.LEATHER, 5));
        input(scene, vatPos, 1, new ItemStack(Items.IRON_NUGGET, 2));
        output(scene, vatPos, 0, ItemStack.EMPTY);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(vatPos))
            .text("The Vat also makes a Saddle: 5 Leather, 2 Iron Nuggets and 500 mB of Tannin, in 400 ticks. Nothing turns Leather back into hide or flesh.");
        scene.idle(100);
        input(scene, vatPos, 0, ItemStack.EMPTY);
        input(scene, vatPos, 1, ItemStack.EMPTY);
        output(scene, vatPos, 0, new ItemStack(Items.SADDLE));
        scene.idle(40);

        scene.world().showSection(feedFunnel, Direction.EAST);
        scene.world().showSection(outFunnel, Direction.WEST);
        scene.idle(15);
        funnelIn(scene, util, feedPos, new ItemStack(Items.ROTTEN_FLESH, 3));
        output(scene, vatPos, 0, ItemStack.EMPTY);
        funnelOut(scene, outPos, depotPos, new ItemStack(Items.LEATHER, 2));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(feedPos, Direction.WEST))
            .text("Funnels, chutes, belts and arms fill it and empty its 9 output slots by themselves.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Pottery Kiln ----------------------------------------------------------------------------------------------

    public static void potteryKiln(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier/pottery_kiln", "Firing Clay in the Pottery Kiln");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos kilnPos = util.grid().at(3, 1, 3);
        BlockPos fuelTankPos = util.grid().at(1, 1, 3);
        BlockPos creosoteTankPos = util.grid().at(3, 1, 5);
        Selection kiln = util.select().position(kilnPos);
        Selection fuelPipes = util.select().fromTo(1, 1, 3, 2, 1, 3);
        Selection creosotePipes = util.select().fromTo(3, 1, 4, 3, 1, 5);
        Selection bellowsRig = util.select().fromTo(4, 1, 3, 5, 1, 3);
        Selection bellowsKinetics = bellowsRig.copy();
        PotteryKilnBlockEntity.State firing = PotteryKilnBlockEntity.State.FIRING;

        scene.idle(10);
        scene.world().showSection(kiln, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(kilnPos, Direction.NORTH))
            .text("The Pottery Kiln fires clay into bricks and terracotta, glass, smooth stone and more. It needs no shaft: it only needs fuel.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(kilnPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.CLAY_BALL));
        scene.idle(10);
        kilnInput(scene, kilnPos, 0, new ItemStack(Items.CLAY_BALL, 8));
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().topOf(kilnPos))
            .text("Click it with the material, drop it on top, or feed it with funnels and arms. The first slot takes the material.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().blockSurface(kilnPos, Direction.NORTH), Pointing.RIGHT, 40).rightClick()
            .withItem(new ItemStack(Items.COAL));
        scene.idle(10);
        kilnFuel(scene, kilnPos, new ItemStack(Items.COAL, 4));
        kilnLit(scene, kilnPos, true);
        kilnData(scene, kilnPos, firing, 100, 10, 1600);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(kilnPos, Direction.NORTH))
            .text("Any furnace fuel goes in the fuel slot. The kiln only lights while it has work, and then fires up to 8 items at once: 8 Clay Balls become 8 Bricks in 100 ticks.");
        scene.idle(140);
        kilnInput(scene, kilnPos, 0, ItemStack.EMPTY);
        kilnOutput(scene, kilnPos, 0, new ItemStack(Items.BRICK, 8));

        scene.world().showSection(fuelPipes, Direction.EAST);
        scene.idle(10);
        kilnFuel(scene, kilnPos, ItemStack.EMPTY);
        kilnFuelTank(scene, kilnPos, new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 2000));
        setTank(scene, fuelTankPos, new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 2000));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 1, 3))
            .text("Liquid fuel works too: pipes fill a 2,000 mB fuel tank with a burner fuel such as Plant Oil. A burning fuel runs down every tick, used or not, like a furnace.");
        scene.idle(130);

        // Glazes.
        kilnOutput(scene, kilnPos, 0, ItemStack.EMPTY);
        kilnInput(scene, kilnPos, 0, new ItemStack(Items.TERRACOTTA, 8));
        scene.overlay().showControls(util.vector().topOf(kilnPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(PotteryKilns.GLAZES.get("red").get()));
        scene.idle(10);
        kilnInput(scene, kilnPos, 1, new ItemStack(PotteryKilns.GLAZES.get("red").get(), 8));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(kilnPos))
            .text("The second slot takes a Glaze, one for each item fired. Plain Terracotta with a Red Glaze becomes Red Glazed Terracotta. Glazes come in all 16 colours: a Dye, a Clay Ball and Sand craft 4.");
        scene.idle(140);
        kilnInput(scene, kilnPos, 0, ItemStack.EMPTY);
        kilnInput(scene, kilnPos, 1, ItemStack.EMPTY);
        kilnOutput(scene, kilnPos, 0, new ItemStack(Items.RED_GLAZED_TERRACOTTA, 8));
        scene.idle(10);

        // Charcoal and Creosote.
        scene.world().showSection(creosotePipes, Direction.NORTH);
        scene.idle(10);
        kilnOutput(scene, kilnPos, 0, ItemStack.EMPTY);
        kilnInput(scene, kilnPos, 0, new ItemStack(Items.OAK_LOG, 8));
        kilnData(scene, kilnPos, firing, 200, 10, 1600);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(kilnPos))
            .text("Logs are fired into Charcoal, 200 ticks for up to 8 of them, and give 25 mB of Creosote each as a bonus.");
        scene.idle(120);
        kilnInput(scene, kilnPos, 0, ItemStack.EMPTY);
        kilnOutput(scene, kilnPos, 0, new ItemStack(Items.CHARCOAL, 8));
        FluidStack creosote = new FluidStack(WorkshopFluids.CREOSOTE.source().get(), 200);
        kilnOutputTank(scene, kilnPos, creosote);
        setTank(scene, creosoteTankPos, creosote);
        scene.overlay().showText(130)
            .placeNearTarget()
            .pointAt(util.vector().centerOf(3, 1, 4))
            .text("The Creosote collects in a 1,000 mB output tank that pipes drain from any side. Charcoal and other items wait in 9 output slots that funnels and arms can empty.");
        scene.idle(140);
        kilnOutput(scene, kilnPos, 0, ItemStack.EMPTY);
        kilnOutputTank(scene, kilnPos, FluidStack.EMPTY);
        setTank(scene, creosoteTankPos, FluidStack.EMPTY);

        // Bellows.
        scene.world().showSection(bellowsRig, Direction.WEST);
        scene.idle(10);
        kilnInput(scene, kilnPos, 0, new ItemStack(Items.CLAY, 8));
        scene.world().setKineticSpeed(bellowsKinetics, 128);
        kilnData(scene, kilnPos, firing, 100, 30, 1600);
        scene.overlay().showControls(util.vector().topOf(util.grid().at(4, 1, 3)), Pointing.DOWN, 40).rightClick()
            .withItem(Bellows.BELLOWS.stack());
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(util.grid().at(4, 1, 3), Direction.NORTH))
            .text("A Bellows blowing into the kiln speeds the firing up to 3 times, with enough shaft speed. The fuel burns at the same rate, so it saves fuel for every item fired.");
        scene.idle(140);

        // Compressed.
        scene.world().setBlock(kilnPos, kilnState(true, true), true);
        scene.idle(10);
        kilnInput(scene, kilnPos, 0, new ItemStack(Items.CLAY_BALL, 32));
        kilnData(scene, kilnPos, firing, 100, 60, 1600);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(kilnPos, Direction.NORTH))
            .text("The Compressed Pottery Kiln fires twice as fast, up to 32 items per cycle, and up to 6 times as fast with a Bellows. It has 18 output slots, a 16,000 mB fuel tank and an 8,000 mB output tank.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Horse Gin -------------------------------------------------------------------------------------------------

    /**
     * Ponder has no server (the gin never steers anything) and no entity lookup by id (so the gin's rope, drawn from
     * the animal found by id, does not show), so the horse is walked round by hand and the gin's synced data is
     * written through {@link AndesiteSceneKit#ginData}. Numbers: {@code HorseGinBlockEntity} (8 RPM, 12 with Golden
     * Horse Armor, capacity 128 su per RPM for a horse times the harness multiplier, circle of 3 blocks, 1.5 block
     * tolerance, 1 second of grace, 8 block release range, 600 tick lost timer).
     */
    public static void horseGin(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier/horse_gin", "Turning a Horse Gin with an Animal");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos ginPos = util.grid().at(4, 1, 4);
        Selection gin = util.select().position(ginPos);
        Selection shafts = util.select().fromTo(4, 2, 4, 4, 3, 4);
        Selection kinetics = util.select().fromTo(4, 1, 4, 4, 3, 4);
        // The circle is 3 blocks around the middle of the gin; the plate's surface is at y = 1.
        Vec3 center = new Vec3(4.5, 1, 4.5);
        double radius = HorseGinBlockEntity.RADIUS;
        // 8 RPM turn the shaft 2.4 degrees a tick, 12 RPM 3.6.
        double slow = 8 * 0.3;
        double fast = 12 * 0.3;
        ItemStack lead = new ItemStack(Items.LEAD);
        AtomicInteger id = new AtomicInteger(-1);

        scene.idle(5);
        scene.world().showSection(gin, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(shafts, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(ginPos))
            .text("The Horse Gin is a generator that an animal turns by walking round it, long before any engine. Its shaft comes out of the top and the bottom.");
        scene.idle(120);

        // Harnessing.
        ElementLink<EntityElement> horse = horse(scene, new Vec3(7.5, 1, 4.5), 0, false, id);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(ginPos), Pointing.DOWN, 50).rightClick()
            .withItem(lead);
        scene.idle(15);
        ginData(scene, ginPos, id, false, ItemStack.EMPTY);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(ginPos))
            .text("Lead an adult land animal to the gin and use the Lead on it. The animal's own leash is swapped for a rope to the gin, and the Lead comes back when you take it off. Babies, hostile mobs, swimmers, fliers and sitting pets are refused, and a gin holds one animal.");
        scene.idle(140);

        // Walking.
        double deg = 0;
        scene.world().setKineticSpeed(kinetics, 8);
        scene.effects().rotationSpeedIndicator(ginPos.above());
        ginData(scene, ginPos, id, true, ItemStack.EMPTY);
        Vec3 ringStart = new Vec3(center.x + radius, 1.04, center.z);
        Vec3 previous = ringStart;
        for (int i = 1; i <= 24; i++) {
            double rad = Math.toRadians(-15.0 * i);
            Vec3 next = new Vec3(center.x + radius * Math.cos(rad), 1.04, center.z + radius * Math.sin(rad));
            scene.overlay().showLine(PonderPalette.GREEN, previous, next, 150);
            previous = next;
        }
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(ginPos))
            .text("The animal is steered round a circle of 3 blocks around the gin. While it keeps walking within 1.5 blocks of that circle, the gin turns at 8 RPM.");
        deg = walkCircle(scene, horse, center, radius, deg, slow, 150);

        // Size classes.
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(ginPos))
            .text("The animal's size sets the stress capacity per RPM: 16 su for small ones (chickens, rabbits, wolves, cats), 64 for medium (pigs, sheep) and 128 for large (cows, horses). A Horse gives 128 x 8 RPM = 1,024 su.");
        deg = walkCircle(scene, horse, center, radius, deg, slow, 160);

        // Saddle and armour.
        scene.overlay().showControls(util.vector().topOf(ginPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.SADDLE));
        horseGear(scene, horse, true, ItemStack.EMPTY);
        ginData(scene, ginPos, id, true, new ItemStack(Items.SADDLE));
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(ginPos))
            .text("Use a Saddle or Horse Armor on the gin to put it in the harness slot. Saddle and Leather Horse Armor add 25%% (1,280 su for a Horse), Iron adds 50%% (1,536 su). Using another harness item swaps it, and sneaking with an empty hand takes it out.");
        deg = walkCircle(scene, horse, center, radius, deg, slow, 170);

        scene.overlay().showControls(util.vector().topOf(ginPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.GOLDEN_HORSE_ARMOR));
        horseGear(scene, horse, true, new ItemStack(Items.GOLDEN_HORSE_ARMOR));
        ginData(scene, ginPos, id, true, new ItemStack(Items.GOLDEN_HORSE_ARMOR));
        scene.world().setKineticSpeed(kinetics, 12);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(ginPos))
            .text("Golden Horse Armor adds 50%% and also speeds the gin up to 12 RPM: 192 su per RPM, 2,304 su for a Horse.");
        deg = walkCircle(scene, horse, center, radius, deg, fast, 170);

        scene.overlay().showControls(util.vector().topOf(ginPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.DIAMOND_HORSE_ARMOR));
        horseGear(scene, horse, true, new ItemStack(Items.DIAMOND_HORSE_ARMOR));
        ginData(scene, ginPos, id, true, new ItemStack(Items.DIAMOND_HORSE_ARMOR));
        scene.world().setKineticSpeed(kinetics, 8);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(ginPos))
            .text("Diamond Horse Armor doubles the capacity at 8 RPM: 256 su per RPM, 2,048 su for a Horse, the biggest boost to the capacity.");
        deg = walkCircle(scene, horse, center, radius, deg, slow, 170);

        // Stopping.
        ginData(scene, ginPos, id, true, new ItemStack(Items.DIAMOND_HORSE_ARMOR));
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(ginPos))
            .text("The gin only turns while the animal walks the circle. If it stands still or wanders off the circle, the gin keeps turning for 1 second and then stops.");
        scene.idle(30);
        scene.world().setKineticSpeed(kinetics, 0);
        ginData(scene, ginPos, id, false, new ItemStack(Items.DIAMOND_HORSE_ARMOR));
        scene.idle(140);

        scene.overlay().showControls(util.vector().topOf(ginPos), Pointing.DOWN, 50).rightClick().whileSneaking();
        scene.idle(15);
        scene.world().modifyEntity(horse, Entity::discard);
        ginData(scene, ginPos, null, false, new ItemStack(Items.DIAMOND_HORSE_ARMOR));
        scene.overlay().showText(160)
            .placeNearTarget()
            .pointAt(util.vector().topOf(ginPos))
            .text("Sneak with an empty hand to take the animal back and get the Lead (sneak again for the harness item). The animal is also let go, and a Lead drops, if it dies, is ridden or leashed, gets more than 8 blocks away or is lost for 30 seconds.");
        scene.idle(170);
        scene.markAsFinished();
    }
}

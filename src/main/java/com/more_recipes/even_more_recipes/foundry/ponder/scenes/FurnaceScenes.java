package com.more_recipes.even_more_recipes.foundry.ponder.scenes;

import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.furnaceBlock;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.furnaceData;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.furnaceSlots;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.furnaceTank;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.furnaceWork;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.pyrometerBand;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.setTank;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.stove;
import static com.more_recipes.even_more_recipes.foundry.ponder.scenes.FoundrySceneKit.tank;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.foundry.FoundryFluids;
import com.more_recipes.even_more_recipes.foundry.firebox.CokeFireboxBlockEntity;
import com.more_recipes.even_more_recipes.foundry.materials.FoundryMaterials;
import com.more_recipes.even_more_recipes.foundry.pyrometer.Pyrometers;
import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvens;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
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
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Foundry update's furnace scenes: Blast Furnace, hot blast (Hot Blast Stove), Coke Firebox, Pyrometer. Structures:
 * {@code tools/ponder/foundry_furnace.py} ({@code assets/createevenmorerecipes/ponder/foundry/<name>.nbt}); text:
 * inline literals numbered by {@code tools/gen_ponder_lang.py}. Ponder runs no server logic, so every machine is
 * scripted by hand: {@link FoundrySceneKit} sets temperatures, slots, tanks and states. The furnace numbers quoted in
 * the text come from {@code BlastFurnaceBlockEntity} (950 + 350 x air / 2 + 250 x blast + 100 x hot blast, 1600 ticks
 * a Coke), the Stove's and Firebox's constants and the {@code blast_smelting} recipes.
 */
public final class FurnaceScenes {

    private FurnaceScenes() {}

    private static final ResourceLocation FOUNDRY = id("foundry");

    /** Called from {@code FoundryPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("blast_furnace_controller"), id("compressed_blast_furnace_controller"),
                id("blast_furnace_tuyere"), id("blast_furnace_tap"), id("firebricks"), id("compressed_firebricks"),
                id("slag_wool"), id("cast_iron_ingot"))
            .addStoryBoard("foundry/blast_furnace", FurnaceScenes::blastFurnace, FOUNDRY);
        helper.forComponents(id("hot_blast_stove"), id("blast_furnace_tuyere"))
            .addStoryBoard("foundry/hot_blast", FurnaceScenes::hotBlast, FOUNDRY);
        helper.forComponents(id("coke_firebox"), id("hot_blast_stove"))
            .addStoryBoard("foundry/coke_firebox", FurnaceScenes::cokeFirebox, FOUNDRY);
        helper.forComponents(id("pyrometer"))
            .addStoryBoard("foundry/pyrometer", FurnaceScenes::pyrometer, FOUNDRY);
    }

    private static ItemStack coke(int count) {
        return new ItemStack(CokeOvens.COKE.get(), count);
    }

    // ---- Blast Furnace -------------------------------------------------------------------------------------------

    public static void blastFurnace(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("foundry/blast_furnace", "Smelting Cast Iron in the Blast Furnace");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos controllerPos = util.grid().at(4, 2, 3);
        Selection controller = util.select().position(controllerPos);
        Selection tuyere = util.select().position(3, 2, 4);
        Selection tap = util.select().position(5, 2, 4);
        Selection layer1 = util.select().fromTo(3, 1, 3, 5, 1, 5);
        Selection layer2 = util.select().fromTo(3, 2, 3, 5, 2, 5).substract(controller).substract(tuyere).substract(tap);
        Selection layer3 = util.select().fromTo(3, 3, 3, 5, 3, 5);
        Selection layer4 = util.select().fromTo(3, 4, 3, 5, 4, 5);
        Selection bellowsRig = util.select().fromTo(1, 2, 4, 2, 2, 4);
        Selection wool = util.select().fromTo(3, 1, 6, 5, 4, 6);

        scene.idle(5);
        scene.world().showSection(layer1, Direction.DOWN);
        scene.idle(4);
        scene.world().showSection(layer2, Direction.DOWN);
        scene.idle(4);
        scene.world().showSection(layer3, Direction.DOWN);
        scene.idle(4);
        scene.world().showSection(layer4, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(4, 4, 4)))
            .text("A Blast Furnace is a hollow box of Firebricks, 3 wide, 3 deep and 4 tall, around an empty 1x1x2 centre. It makes Cast Iron, the tier between Bronze and Steel.");
        scene.idle(120);

        scene.world().showSection(controller, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(controllerPos, Direction.NORTH))
            .text("The Controller takes the middle of one face, on the second layer. It forms the furnace by itself once the box is complete, and its door glows while a Coke burns.");
        scene.idle(110);

        scene.world().showSection(tuyere, Direction.EAST);
        scene.idle(5);
        scene.world().showSection(tap, Direction.WEST);
        scene.idle(10);
        furnaceBlock(scene, controllerPos, true, false);
        furnaceData(scene, controllerPos, true, 20, 20, 0, 0, 0, 0, 0);
        scene.effects().indicateSuccess(controllerPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(3, 2, 4), Direction.WEST))
            .text("Any face block that is not on an edge or corner can be a Tuyere or a Tap instead of a Firebrick, in any number. A Tuyere takes air in. A Tap lets items and molten metal out.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().blockSurface(controllerPos, Direction.NORTH), Pointing.DOWN, 40).rightClick()
            .withItem(coke(8));
        scene.idle(15);
        furnaceSlots(scene, controllerPos, coke(8), ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY);
        furnaceBlock(scene, controllerPos, true, true);
        furnaceData(scene, controllerPos, true, 950, 950, 1600, 0, 0, 0, 0);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(controllerPos, Direction.NORTH))
            .text("Coke goes into the fuel slot, by hand, hopper, funnel or Mechanical Arm. One Coke burns for 1600 ticks. With no air the furnace tops out at 950°C (Hot): too cold to smelt iron.");
        scene.idle(130);

        scene.world().showSection(bellowsRig, Direction.EAST);
        scene.idle(10);
        scene.world().setKineticSpeed(bellowsRig, 256);
        scene.effects().rotationSpeedIndicator(util.grid().at(2, 2, 4));
        furnaceData(scene, controllerPos, true, 1125, 1125, 1400, 1, 0, 0, 0);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(util.grid().at(2, 2, 4), Direction.NORTH))
            .text("A Bellows at full speed (256 RPM) blowing into a Tuyere adds up to 175°C: 1125°C, Blasting. Two Bellows on two Tuyeres add up to 350°C. Cast Iron needs 1100°C.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().blockSurface(controllerPos, Direction.NORTH), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.IRON_INGOT, 3));
        scene.idle(25);
        scene.overlay().showControls(util.vector().blockSurface(controllerPos, Direction.NORTH), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.CALCITE));
        scene.idle(10);
        furnaceSlots(scene, controllerPos, coke(7), new ItemStack(Items.IRON_INGOT, 3), coke(1), new ItemStack(Items.CALCITE),
            ItemStack.EMPTY, ItemStack.EMPTY);
        furnaceWork(scene, controllerPos, 3, 200, 400, 1100);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(controllerPos, Direction.NORTH))
            .text("Three Iron Ingots, a Coke and a flux (Calcite or Limestone) fill the three input slots. At 1100°C or more they smelt into three Cast Iron Ingots in 400 ticks, and half of the time a Slag.");
        scene.idle(140);

        furnaceSlots(scene, controllerPos, coke(7), ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY,
            FoundryMaterials.CAST_IRON_INGOT.toStack(3), OreProcessing.SLAG.toStack());
        furnaceWork(scene, controllerPos, 1, 0, 0, 0);
        scene.effects().indicateSuccess(controllerPos);
        scene.idle(10);
        scene.overlay().showControls(util.vector().blockSurface(controllerPos, Direction.NORTH), Pointing.DOWN, 50)
            .withItem(FoundryMaterials.CAST_IRON_INGOT.toStack(3));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(controllerPos, Direction.NORTH))
            .text("The results wait in four output slots. An empty hand takes them, or a funnel, a Mechanical Arm or the Tap's item side. A comparator reads how full they are.");
        scene.idle(130);

        scene.world().showSection(wool, Direction.NORTH);
        furnaceData(scene, controllerPos, true, 1125, 1125, 2000, 1, 0, 0, 36);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(4, 3, 6), Direction.NORTH))
            .text("Slag Wool touching the outside of the shell insulates it: each block saves 3%% of the fuel, up to 45%%. These twelve save 36%%, so a Coke lasts about 125 seconds instead of 80.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(4, 4, 4)))
            .text("The Compressed Blast Furnace is the same machine in a 5x5x6 box of Compressed Firebricks, with its Controller on the second layer too. It works twice as fast, runs up to 4 recipes at once and holds 16,000 mB of molten metal.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Hot blast -----------------------------------------------------------------------------------------------

    public static void hotBlast(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("foundry/hot_blast", "Hot Blast and Molten Cast Iron");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos controllerPos = util.grid().at(4, 2, 3);
        BlockPos stovePos = util.grid().at(4, 2, 6);
        BlockPos stoveTankPos = util.grid().at(6, 2, 6);
        BlockPos tapTankPos = util.grid().at(7, 2, 4);
        Selection furnace = util.select().fromTo(3, 1, 3, 5, 4, 5);
        Selection westRig = util.select().fromTo(1, 2, 4, 2, 2, 4);
        Selection tapFeed = util.select().fromTo(6, 1, 4, 7, 2, 4);
        Selection stoveBlock = util.select().position(stovePos);
        Selection stoveRig = util.select().fromTo(4, 2, 7, 4, 2, 8);
        Selection stoveFeed = util.select().fromTo(5, 1, 6, 6, 2, 6);

        scene.idle(5);
        scene.world().showSection(furnace, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(westRig, Direction.EAST);
        scene.idle(8);
        furnaceBlock(scene, controllerPos, true, true);
        furnaceSlots(scene, controllerPos, coke(7), ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY);
        scene.world().setKineticSpeed(westRig, 256);
        furnaceData(scene, controllerPos, true, 1125, 1125, 1400, 1, 0, 0, 0);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(controllerPos, Direction.NORTH))
            .text("A Bellows alone lifts this furnace to 1125°C, Blasting. Molten Cast Iron needs White-hot, 1400°C, and that takes a hot blast.");
        scene.idle(130);

        scene.world().showSection(stoveBlock, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(stoveRig, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(stoveFeed, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(stovePos, Direction.EAST))
            .text("The Hot Blast Stove blows hot air out of its round front, here into the back Tuyere. It burns only while a Bellows pushes air into it from a side or the back.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(stovePos), Pointing.DOWN, 40).rightClick()
            .withItem(coke(4));
        scene.idle(15);
        scene.world().setKineticSpeed(stoveRig, 256);
        stove(scene, stovePos, true, 1200, 0, 1);
        furnaceData(scene, controllerPos, true, 1375, 1375, 1300, 1, 1, 0, 0);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(stovePos, Direction.EAST))
            .text("On Coke or Coke Oven Gas the Stove blows a warm blast: 250°C more, so 1375°C. That is still Blasting, just short of White-hot.");
        scene.idle(140);

        tank(scene, stoveTankPos, new FluidStack(IndustryFluids.FUEL_GAS.source().get(), 2000));
        scene.idle(10);
        stove(scene, stovePos, true, 1200, 1, 1);
        furnaceData(scene, controllerPos, true, 1475, 1475, 1200, 1, 1, 1, 0);
        scene.effects().indicateSuccess(util.grid().at(4, 2, 5));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(stoveTankPos, Direction.NORTH))
            .text("Fuel Gas from a Distillation Column makes it a hot blast: 100°C more again, so 1475°C, White-hot. A second Bellows on a second Tuyere does it too. 1650°C is the most a furnace reaches.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().blockSurface(controllerPos, Direction.NORTH), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.IRON_INGOT, 3));
        scene.idle(30);
        furnaceSlots(scene, controllerPos, coke(7), new ItemStack(Items.IRON_INGOT, 3), coke(1), new ItemStack(Items.CALCITE),
            ItemStack.EMPTY, ItemStack.EMPTY);
        furnaceWork(scene, controllerPos, 3, 200, 400, 1400);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(controllerPos, Direction.NORTH))
            .text("The furnace always runs the hottest recipe it can reach. At White-hot the same Iron Ingots, Coke and flux give 270 mB of Molten Cast Iron instead of ingots.");
        scene.idle(140);

        furnaceSlots(scene, controllerPos, coke(7), ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY);
        furnaceWork(scene, controllerPos, 1, 0, 0, 0);
        furnaceTank(scene, controllerPos, new FluidStack(FoundryFluids.MOLTEN_CAST_IRON.source().get(), 270));
        scene.world().showSection(tapFeed, Direction.WEST);
        scene.idle(10);
        setTank(scene, tapTankPos, new FluidStack(FoundryFluids.MOLTEN_CAST_IRON.source().get(), 270));
        furnaceTank(scene, controllerPos, FluidStack.EMPTY);
        scene.effects().indicateSuccess(util.grid().at(5, 2, 4));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(5, 2, 4), Direction.NORTH))
            .text("Molten metal leaves only through a Tap: a pipe with a Mechanical Pump drains it into a tank. The furnace holds 2,000 mB and stalls when its tank is full.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Coke Firebox --------------------------------------------------------------------------------------------

    public static void cokeFirebox(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("foundry/coke_firebox", "Heating a Basin with the Coke Firebox");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos fireboxPos = util.grid().at(3, 1, 3);
        BlockPos basinPos = util.grid().at(3, 2, 3);
        BlockPos mixerPos = util.grid().at(3, 4, 3);
        BlockPos stovePos = util.grid().at(4, 1, 3);
        BlockPos tankPos = util.grid().at(4, 1, 1);
        Selection firebox = util.select().position(fireboxPos);
        Selection basin = util.select().position(basinPos);
        Selection mixerRig = util.select().fromTo(3, 4, 3, 4, 4, 3);
        Selection stoveRig = util.select().fromTo(4, 1, 3, 6, 1, 3);
        Selection stoveKinetics = util.select().fromTo(5, 1, 3, 6, 1, 3);
        Selection feed = util.select().fromTo(4, 1, 1, 4, 1, 2);

        scene.idle(5);
        scene.world().showSection(firebox, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(basin, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().blockSurface(fireboxPos, Direction.NORTH), Pointing.DOWN, 40).rightClick()
            .withItem(coke(8));
        scene.idle(15);
        scene.world().modifyBlockEntity(fireboxPos, CokeFireboxBlockEntity.class, be -> be.itemHandler().insertItem(0, coke(8), false));
        scene.world().modifyBlock(fireboxPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.KINDLED), false);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(fireboxPos, Direction.NORTH))
            .text("The Coke Firebox heats the Basin or boiler on top of it. Feed it Coke by hand, hopper, funnel or Mechanical Arm and it gives Kindled heat, enough for Heated recipes.");
        scene.idle(130);

        scene.world().showSection(mixerRig, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(mixerRig, 32);
        scene.world().createItemOnBeltLike(basinPos, Direction.UP, new ItemStack(Items.IRON_INGOT));
        scene.world().createItemOnBeltLike(basinPos, Direction.UP, new ItemStack(Items.COPPER_INGOT));
        scene.world().modifyBlockEntity(mixerPos, MechanicalMixerBlockEntity.class, MechanicalMixerBlockEntity::startProcessingBasin);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(basinPos, Direction.NORTH))
            .text("A Heated mix such as Bronze, from Iron and Copper, starts at once. One Coke is 2400 ticks of work (a Block of Coke is nine), and it only burns while the Basin is waiting for heat.");
        scene.idle(140);

        scene.world().createItemOnBeltLike(basinPos, Direction.UP, new ItemStack(Items.COAL, 4));
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(basinPos, Direction.NORTH))
            .text("A Superheated mix, such as Steel from 2 Iron Ingots and 4 Coal, needs more. On plain Coke the Firebox stays Kindled, the Basin waits and no Coke is burnt.");
        scene.idle(140);

        scene.world().showSection(stoveRig, Direction.WEST);
        scene.idle(5);
        scene.world().showSection(feed, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(stoveKinetics, 256);
        stove(scene, stovePos, true, 1200, 0, 1);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(stovePos, Direction.NORTH))
            .text("A Hot Blast Stove blowing into the Firebox changes nothing while it burns Coke or Coke Oven Gas: a warm blast is not enough.");
        scene.idle(130);

        tank(scene, tankPos, new FluidStack(IndustryFluids.FUEL_GAS.source().get(), 2000));
        scene.idle(10);
        stove(scene, stovePos, true, 1200, 1, 1);
        scene.world().modifyBlock(fireboxPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.SEETHING), false);
        scene.effects().indicateSuccess(fireboxPos);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(fireboxPos, Direction.NORTH))
            .text("Fuel Gas makes a hot blast, and only that turns the Firebox Seething: Superheated, while the blast is at least half strength. It then burns 8 times faster, one Coke per 300 ticks.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Pyrometer -----------------------------------------------------------------------------------------------

    public static void pyrometer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("foundry/pyrometer", "Reading Temperatures with the Pyrometer");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos controllerPos = util.grid().at(4, 2, 3);
        BlockPos pyrometerPos = util.grid().at(2, 3, 4);
        BlockPos comparatorPos = util.grid().at(1, 3, 4);
        BlockPos lampPos = util.grid().at(0, 3, 4);
        Selection furnace = util.select().fromTo(3, 1, 3, 5, 4, 5);
        Selection pyrometer = util.select().position(pyrometerPos);
        Selection redstone = util.select().fromTo(0, 2, 4, 1, 3, 4);

        scene.idle(5);
        scene.world().showSection(furnace, Direction.DOWN);
        scene.idle(10);
        furnaceBlock(scene, controllerPos, true, false);
        furnaceData(scene, controllerPos, true, 20, 20, 0, 0, 0, 0, 0);
        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(3, 3, 4), Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .withItem(Pyrometers.PYROMETER_ITEM.toStack());
        scene.idle(15);
        scene.world().showSection(pyrometer, Direction.EAST);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pyrometerPos, Direction.NORTH))
            .text("The Pyrometer is a dial plate for the machine behind it: a Tuyere or Tap or the Controller of a Blast Furnace, a Hot Blast Stove or a Bessemer Converter. It pops off if that machine goes away.");
        scene.idle(130);

        scene.world().showSection(redstone, Direction.EAST);
        scene.idle(10);
        furnaceBlock(scene, controllerPos, true, true);
        furnaceData(scene, controllerPos, true, 400, 1125, 1500, 1, 0, 0, 0);
        pyrometerBand(scene, pyrometerPos, 1);
        scene.world().modifyBlock(comparatorPos, state -> state.setValue(ComparatorBlock.POWERED, true), false);
        scene.world().modifyBlock(lampPos, state -> state.setValue(RedstoneLampBlock.LIT, true), false);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pyrometerPos, Direction.NORTH))
            .text("The needle sweeps five bands. Cold is below 400°C, then Warm from 400°C.");
        scene.idle(90);

        furnaceData(scene, controllerPos, true, 800, 1125, 1400, 1, 0, 0, 0);
        pyrometerBand(scene, pyrometerPos, 2);
        scene.world().modifyBlock(lampPos, state -> state.setValue(RedstoneLampBlock.LIT, true), false);
        scene.overlay().showText(80)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pyrometerPos, Direction.NORTH))
            .text("Hot from 800°C. From here on a lamp in the plate starts to glow.");
        scene.idle(90);

        furnaceData(scene, controllerPos, true, 1125, 1125, 1300, 1, 0, 0, 0);
        pyrometerBand(scene, pyrometerPos, 3);
        scene.overlay().showText(80)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pyrometerPos, Direction.NORTH))
            .text("Blasting from 1100°C: the heat Cast Iron needs.");
        scene.idle(90);

        furnaceData(scene, controllerPos, true, 1475, 1475, 1200, 1, 1, 1, 0);
        pyrometerBand(scene, pyrometerPos, 4);
        scene.effects().indicateRedstone(comparatorPos);
        scene.overlay().showText(90)
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(pyrometerPos, Direction.NORTH))
            .text("And White-hot from 1400°C, up to the 1700°C a machine can ever reach.");
        scene.idle(100);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(comparatorPos, Direction.NORTH))
            .text("A Comparator reads the plate as a signal from 0 to 15: the temperature times 15, divided by 1700, rounded down. 1125°C gives 9 and 1400°C gives 12.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pyrometerPos, Direction.NORTH))
            .text("Engineer's Goggles show the temperature and its target, and a Display Link prints the temperature, the band or both.");
        scene.idle(140);
        scene.markAsFinished();
    }
}

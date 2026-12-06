package com.more_recipes.even_more_recipes.fabrication.ponder.scenes;

import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.HobberCasterKit.input;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.HobberCasterKit.machineState;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.HobberCasterKit.output;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.HobberCasterKit.setInputFluid;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.HobberCasterKit.tank;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.more_recipes.even_more_recipes.fabrication.caster.DieCasterBlockEntity;
import com.more_recipes.even_more_recipes.fabrication.hobber.GearHobberBlockEntity;
import com.more_recipes.even_more_recipes.fabrication.hobber.GearHobbers;
import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.more_recipes.even_more_recipes.ore_processing.Alloys;
import com.more_recipes.even_more_recipes.ore_processing.OreMetal;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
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
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Fabrication update's Gear Hobber and Die Caster scenes. Structures: {@code tools/ponder/fabrication_hobber_caster.py}
 * (one per scene, {@code assets/createevenmorerecipes/ponder/fabrication/<name>.nbt}); text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. Ponder runs no server logic, so every machine is scripted by hand: contents, the
 * machine state, heat and fluids are set from here. {@link HobberCasterKit} holds the helpers.
 */
public final class HobberCasterScenes {

    private HobberCasterScenes() {}

    /** The tag shared by every Fabrication scene, registered by the Fabrication Ponder scaffolding. */
    private static final ResourceLocation FABRICATION = id("fabrication");

    /** Called from {@code FabricationPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("gear_hobber"))
            .addStoryBoard("fabrication/gear_hobber", HobberCasterScenes::gearHobber,
                AllCreatePonderTags.KINETIC_APPLIANCES, FABRICATION);
        helper.forComponents(id("gear_hobber"), id("iron_hob"), id("bronze_hob"), id("steel_hob"), id("blazesteel_hob"))
            .addStoryBoard("fabrication/hob_wear", HobberCasterScenes::hobWear, FABRICATION);
        helper.forComponents(id("die_caster"))
            .addStoryBoard("fabrication/die_caster", HobberCasterScenes::dieCaster, FABRICATION);
        helper.forComponents(id("die_caster"))
            .addStoryBoard("fabrication/die_casting_parts", HobberCasterScenes::dieCastingParts, FABRICATION);
    }

    // ---- Gear Hobber ---------------------------------------------------------------------------------------------

    public static void gearHobber(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fabrication/gear_hobber", "Cutting Gears with the Gear Hobber");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos hobberPos = util.grid().at(2, 2, 2);
        Selection shaft = util.select().position(2, 1, 2);
        Selection hobber = util.select().position(hobberPos);
        Selection drive = util.select().fromTo(2, 0, 2, 2, 2, 2);

        scene.idle(5);
        scene.world().showSection(shaft, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(hobber, Direction.DOWN);
        scene.world().setKineticSpeed(drive, 32);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(2, 1, 2)))
            .text("The Gear Hobber is turned by a shaft from below, like a Millstone. It cuts gears, cogwheels, gearboxes and casings at a better yield than crafting.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(hobberPos), Pointing.DOWN, 30).rightClick()
            .withItem(GearHobbers.STEEL_HOB.toStack());
        scene.idle(10);
        input(scene, hobberPos, GearHobberBlockEntity.HOB_SLOT, GearHobbers.STEEL_HOB.toStack());
        scene.idle(25);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(hobberPos))
            .text("It cuts nothing without a Hob in its cutter slot. Click with a Hob to fit it. The Hob is not a recipe ingredient and wears down slowly, as the next scene shows.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(hobberPos), Pointing.DOWN, 30).rightClick()
            .withItem(AllBlocks.SHAFT.asStack(4));
        scene.idle(35);
        scene.overlay().showControls(util.vector().topOf(hobberPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.OAK_PLANKS, 9));
        scene.idle(10);
        input(scene, hobberPos, 0, AllBlocks.SHAFT.asStack(4));
        input(scene, hobberPos, 1, new ItemStack(Items.OAK_PLANKS, 9));
        machineState(scene, hobberPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(hobberPos))
            .text("Shafts and planks go in as materials: four Shafts and nine Planks are cut into nine Cogwheels, where crafting would give far fewer.");
        scene.idle(130);

        input(scene, hobberPos, 0, ItemStack.EMPTY);
        input(scene, hobberPos, 1, ItemStack.EMPTY);
        output(scene, hobberPos, 0, AllBlocks.COGWHEEL.asStack(9));
        machineState(scene, hobberPos, State.IDLE);
        scene.effects().indicateSuccess(hobberPos);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(hobberPos), Pointing.DOWN, 30).rightClick();
        scene.idle(10);
        output(scene, hobberPos, 0, ItemStack.EMPTY);
        scene.overlay().showControls(util.vector().topOf(hobberPos), Pointing.DOWN, 50)
            .withItem(AllBlocks.COGWHEEL.asStack(9));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(hobberPos))
            .text("An empty hand takes the parts out. Chutes, funnels and Mechanical Arms can fill and empty it too.");
        scene.idle(120);

        input(scene, hobberPos, 0, AllBlocks.ANDESITE_CASING.asStack(4));
        input(scene, hobberPos, 1, AllBlocks.COGWHEEL.asStack(16));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(hobberPos))
            .text("Some materials fit several recipes. Four Andesite Casings and sixteen Cogwheels make Gearboxes, or Vertical Gearboxes. With nothing set, the first recipe that fits runs.");
        scene.idle(120);

        scene.world().setFilterData(hobber, GearHobberBlockEntity.class, AllItems.VERTICAL_GEARBOX.asStack());
        input(scene, hobberPos, 0, AllBlocks.ANDESITE_CASING.asStack(4));
        input(scene, hobberPos, 1, AllBlocks.COGWHEEL.asStack(16));
        scene.overlay().showFilterSlotInput(util.vector().blockSurface(hobberPos, Direction.UP), Direction.UP, 90);
        scene.idle(10);
        machineState(scene, hobberPos, State.RUNNING);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(hobberPos, Direction.UP))
            .text("The filter slot on top picks the product. Set to a Vertical Gearbox, the same materials are cut into Vertical Gearboxes only.");
        scene.idle(120);
        input(scene, hobberPos, 0, ItemStack.EMPTY);
        input(scene, hobberPos, 1, ItemStack.EMPTY);
        output(scene, hobberPos, 0, AllItems.VERTICAL_GEARBOX.asStack(9));
        machineState(scene, hobberPos, State.IDLE);
        scene.effects().indicateSuccess(hobberPos);
        scene.idle(30);
        scene.markAsFinished();
    }

    public static void hobWear(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fabrication/hob_wear", "Hobs, Wear and Coolant");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos hobberPos = util.grid().at(2, 2, 2);
        BlockPos tankPos = util.grid().at(4, 2, 2);
        Selection shaft = util.select().position(2, 1, 2);
        Selection hobber = util.select().position(hobberPos);
        Selection drive = util.select().fromTo(2, 0, 2, 2, 2, 2);
        Selection feed = util.select().fromTo(3, 1, 2, 4, 2, 2);
        int hobSlot = GearHobberBlockEntity.HOB_SLOT;

        scene.idle(5);
        scene.world().showSection(shaft, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(hobber, Direction.DOWN);
        scene.world().setKineticSpeed(drive, 32);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(hobberPos))
            .text("The cutter slot takes a Hob. A Hob already fitted comes back to your hand when you fit another, and sneaking with an empty hand takes it out.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().topOf(hobberPos), Pointing.DOWN, 25).rightClick()
            .withItem(GearHobbers.IRON_HOB.toStack());
        scene.idle(10);
        input(scene, hobberPos, hobSlot, GearHobbers.IRON_HOB.toStack());
        scene.idle(25);
        scene.overlay().showControls(util.vector().topOf(hobberPos), Pointing.DOWN, 25).rightClick()
            .withItem(GearHobbers.BRONZE_HOB.toStack());
        scene.idle(10);
        input(scene, hobberPos, hobSlot, GearHobbers.BRONZE_HOB.toStack());
        scene.idle(25);
        scene.overlay().showControls(util.vector().topOf(hobberPos), Pointing.DOWN, 25).rightClick()
            .withItem(GearHobbers.STEEL_HOB.toStack());
        scene.idle(10);
        input(scene, hobberPos, hobSlot, GearHobbers.STEEL_HOB.toStack());
        scene.idle(25);
        scene.overlay().showControls(util.vector().topOf(hobberPos), Pointing.DOWN, 25).rightClick()
            .withItem(GearHobbers.BLAZESTEEL_HOB.toStack());
        scene.idle(10);
        input(scene, hobberPos, hobSlot, GearHobbers.BLAZESTEEL_HOB.toStack());
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(hobberPos))
            .text("There are four Hobs: Iron, Bronze, Steel and Blazesteel. Every Hob cuts every recipe. The tier only decides how long it lasts, roughly three times as long as the tier before.");
        scene.idle(140);

        ItemStack worn = GearHobbers.IRON_HOB.toStack();
        worn.setDamageValue(worn.getMaxDamage() / 2);
        input(scene, hobberPos, hobSlot, worn);
        input(scene, hobberPos, 0, AllBlocks.SHAFT.asStack(4));
        input(scene, hobberPos, 1, new ItemStack(Items.OAK_PLANKS, 9));
        machineState(scene, hobberPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(hobberPos))
            .text("Every batch wears the Hob by one use. Unbreaking and Mending work on it, and goggles show how many uses are left.");
        scene.idle(130);

        ItemStack last = GearHobbers.IRON_HOB.toStack();
        last.setDamageValue(last.getMaxDamage() - 1);
        input(scene, hobberPos, hobSlot, last);
        input(scene, hobberPos, 0, AllBlocks.SHAFT.asStack(4));
        input(scene, hobberPos, 1, new ItemStack(Items.OAK_PLANKS, 9));
        scene.idle(60);
        input(scene, hobberPos, hobSlot, ItemStack.EMPTY);
        input(scene, hobberPos, 0, ItemStack.EMPTY);
        input(scene, hobberPos, 1, ItemStack.EMPTY);
        output(scene, hobberPos, 0, AllBlocks.COGWHEEL.asStack(9));
        machineState(scene, hobberPos, State.IDLE);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(hobberPos))
            .text("When the last use is spent the Hob breaks, and the Hobber waits until a new one is fitted. Keep a spare, or take a worn Hob out before it breaks.");
        scene.idle(130);
        output(scene, hobberPos, 0, ItemStack.EMPTY);

        scene.world().showSection(feed, Direction.WEST);
        tank(scene, tankPos, new FluidStack(IndustryFluids.COOLANT.source().get(), 4000));
        input(scene, hobberPos, hobSlot, GearHobbers.STEEL_HOB.toStack());
        setInputFluid(scene, hobberPos, new FluidStack(IndustryFluids.COOLANT.source().get(), 1000));
        scene.idle(20);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(3, 2, 2)))
            .text("Coolant is piped into the Hobber's small tank, or poured in from a bucket or canister. The tank takes nothing else, and nothing can be drained out of it.");
        scene.idle(120);

        input(scene, hobberPos, 0, AllBlocks.SHAFT.asStack(4));
        input(scene, hobberPos, 1, new ItemStack(Items.OAK_PLANKS, 9));
        machineState(scene, hobberPos, State.RUNNING);
        scene.world().setKineticSpeed(drive, 64);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(hobberPos))
            .text("Each batch drinks a drop of Coolant, and while the tank holds any the Hobber cuts at twice the speed. The cutter throws frost instead of sparks.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Die Caster ----------------------------------------------------------------------------------------------

    public static void dieCaster(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fabrication/die_caster", "Casting Parts with the Die Caster");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(2, 1, 2);
        BlockPos casterPos = util.grid().at(2, 2, 2);
        BlockPos tankPos = util.grid().at(4, 2, 2);
        Selection burner = util.select().position(burnerPos);
        Selection caster = util.select().position(casterPos);
        Selection drive = util.select().fromTo(2, 3, 2, 2, 4, 2);
        Selection feed = util.select().fromTo(3, 1, 2, 4, 2, 2);
        FluidStack iron = new FluidStack(OreProcessing.molten(OreMetal.IRON).source().get(), 100);

        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(caster, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(drive, Direction.DOWN);
        scene.world().setKineticSpeed(drive.add(caster), 64);
        machineState(scene, casterPos, State.NEEDS_HEAT);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(casterPos))
            .text("The Die Caster is turned from above and needs Ultra heat from an Extreme Blaze Burner directly below it. A plain superheated burner is not enough, so it just waits.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().blockSurface(burnerPos, Direction.WEST), Pointing.LEFT, 30).rightClick()
            .withItem(AllItems.BLAZE_CAKE.asStack());
        scene.idle(15);
        scene.world().modifyBlock(burnerPos, state -> state.setValue(ExtremeBlazeBurnerBlock.ULTRA, true), false);
        machineState(scene, casterPos, State.IDLE);
        scene.idle(20);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(burnerPos))
            .text("A Blaze Cake in the burner turns its flames purple: Ultra heat. Now the Caster is ready to work.");
        scene.idle(110);

        scene.world().showSection(feed, Direction.WEST);
        tank(scene, tankPos, new FluidStack(OreProcessing.molten(OreMetal.IRON).source().get(), 4000));
        setInputFluid(scene, casterPos, iron);
        scene.idle(20);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(3, 2, 2)))
            .text("Molten metal is piped into the Caster's tank. It takes only fluids that one of its recipes uses.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(casterPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.ANDESITE));
        scene.idle(10);
        input(scene, casterPos, 0, new ItemStack(Items.ANDESITE));
        machineState(scene, casterPos, State.RUNNING);
        scene.idle(25);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(casterPos))
            .text("A drop of Molten Iron and a single Andesite are cast into ten Shafts in one run. Crafting gets four Shafts from an Andesite Alloy and Create's saw gets six.");
        scene.idle(140);

        input(scene, casterPos, 0, ItemStack.EMPTY);
        setInputFluid(scene, casterPos, new FluidStack(OreProcessing.molten(OreMetal.IRON).source().get(), 90));
        output(scene, casterPos, 0, AllBlocks.SHAFT.asStack(10));
        machineState(scene, casterPos, State.IDLE);
        scene.effects().indicateSuccess(casterPos);
        scene.idle(15);
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().topOf(casterPos))
            .text("The finished parts wait in its output buffer for an empty hand, a funnel or a Mechanical Arm.");
        scene.idle(110);
        scene.markAsFinished();
    }

    public static void dieCastingParts(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fabrication/die_casting_parts", "Casting Casings and Hardware");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(2, 1, 2);
        BlockPos casterPos = util.grid().at(2, 2, 2);
        BlockPos tankPos = util.grid().at(4, 2, 2);
        Selection burner = util.select().position(burnerPos);
        Selection caster = util.select().position(casterPos);
        Selection drive = util.select().fromTo(2, 3, 2, 2, 4, 2);
        Selection feed = util.select().fromTo(3, 1, 2, 4, 2, 2);
        FluidStack iron = new FluidStack(OreProcessing.molten(OreMetal.IRON).source().get(), 400);
        FluidStack steel = new FluidStack(Alloys.MOLTEN_STEEL.source().get(), 360);

        scene.world().modifyBlock(burnerPos, state -> state.setValue(ExtremeBlazeBurnerBlock.ULTRA, true), false);
        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(caster, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(drive, Direction.DOWN);
        scene.world().setKineticSpeed(drive.add(caster), 64);
        scene.world().showSection(feed, Direction.WEST);
        tank(scene, tankPos, new FluidStack(OreProcessing.molten(OreMetal.IRON).source().get(), 4000));
        setInputFluid(scene, casterPos, iron);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(casterPos))
            .text("The Die Caster casts far more than Shafts. Molten Iron and Andesite also make Andesite Casings, Funnels and Tunnels, so a filter chooses what comes out.");
        scene.idle(130);

        scene.world().setFilterData(caster, DieCasterBlockEntity.class, AllBlocks.ANDESITE_CASING.asStack());
        scene.overlay().showFilterSlotInput(util.vector().blockSurface(casterPos, Direction.WEST), Direction.WEST, 90);
        scene.idle(10);
        input(scene, casterPos, 0, new ItemStack(Items.ANDESITE, 2));
        machineState(scene, casterPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(casterPos, Direction.WEST))
            .text("The filter slot sits on the side faces, since the top and bottom are taken. With it set to Andesite Casing, molten iron and Andesite are cast into casings with no wood at all.");
        scene.idle(130);
        input(scene, casterPos, 0, ItemStack.EMPTY);
        output(scene, casterPos, 0, AllBlocks.ANDESITE_CASING.asStack(5));
        machineState(scene, casterPos, State.IDLE);
        scene.effects().indicateSuccess(casterPos);
        scene.idle(30);
        output(scene, casterPos, 0, ItemStack.EMPTY);

        scene.world().setFilterData(caster, DieCasterBlockEntity.class, new ItemStack(KineticTier.STEEL_CASING_ITEM.get()));
        setInputFluid(scene, casterPos, steel);
        scene.idle(10);
        input(scene, casterPos, 0, AllItems.ANDESITE_ALLOY.asStack(2));
        machineState(scene, casterPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().topOf(casterPos))
            .text("Steel Casings are cast the same way from Molten Steel and Andesite Alloy, again without any wood.");
        scene.idle(130);
        input(scene, casterPos, 0, ItemStack.EMPTY);
        output(scene, casterPos, 0, new ItemStack(KineticTier.STEEL_CASING_ITEM.get(), 5));
        machineState(scene, casterPos, State.IDLE);
        scene.effects().indicateSuccess(casterPos);
        scene.idle(30);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(casterPos))
            .text("Copper and Brass Casings, Fluid Pipes, Tanks, Valves and Pumps, Item Vaults, Lanterns and even Anvils come from the same machine. Every casting recipe is listed in JEI.");
        scene.idle(140);
        scene.markAsFinished();
    }
}

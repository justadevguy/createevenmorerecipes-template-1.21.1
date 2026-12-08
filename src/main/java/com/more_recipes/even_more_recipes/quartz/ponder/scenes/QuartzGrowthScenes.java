package com.more_recipes.even_more_recipes.quartz.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzGrowthKit.clientData;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzGrowthKit.depotItem;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzGrowthKit.input;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzGrowthKit.machineState;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzGrowthKit.needsHeat;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzGrowthKit.output;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzGrowthKit.setInputFluid;
import static com.more_recipes.even_more_recipes.quartz.ponder.scenes.QuartzGrowthKit.setTank;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.more_recipes.even_more_recipes.foundry.stove.HotBlastStoveBlock;
import com.more_recipes.even_more_recipes.foundry.stove.HotBlastStoveBlockEntity;
import com.more_recipes.even_more_recipes.quartz.BudStage;
import com.more_recipes.even_more_recipes.quartz.Quartz;
import com.more_recipes.even_more_recipes.quartz.QuartzType;
import com.more_recipes.even_more_recipes.quartz.citrine.PhotocellBlockEntity;
import com.more_recipes.even_more_recipes.quartz.citrine.tower.HeliostatBlockEntity;
import com.more_recipes.even_more_recipes.quartz.citrine.tower.SolarReceiverBlockEntity;
import com.more_recipes.even_more_recipes.quartz.ponder.QuartzPonderTags;
import com.more_recipes.even_more_recipes.quartz.smoky.HeatSightGlassBlock;
import com.more_recipes.even_more_recipes.quartz.smoky.ThermocoupleBlockEntity;
import com.more_recipes.even_more_recipes.quartz.tuning.TuningCrystals;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.more_recipes.even_more_recipes.workshop.oil_press.OilPresses;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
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
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Arrays;

/**
 * The Quartz update's growth and heat / light scenes (Q16c): Budding blocks, the Crystal Growth Chamber (base,
 * Compressed, Parallel), Tuning Crystals, the Frost / Verdant fan boosters, the Heat Sight Glass, the Thermocouple, the
 * Photocell, the Solar Concentrator and the Solar Tower. Structures: {@code tools/ponder/quartz_growth.py}
 * ({@code ponder/quartz_growth_*.nbt}); text: inline literals numbered by {@code tools/gen_ponder_lang.py}.
 * <p>
 * Ponder has no server logic, so the scenes set heat, light, temperature, machine state and redstone by hand
 * ({@link QuartzGrowthKit}). Numbers in the text are hand-copied from the code and the guide ({@code quartz.md}):
 * change them together.
 */
public final class QuartzGrowthScenes {

    private QuartzGrowthScenes() {}

    /** Called from {@code QuartzPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation[] budding = Arrays.stream(QuartzType.values()).map(QuartzType::buddingId)
            .toArray(ResourceLocation[]::new);
        helper.forComponents(budding)
            .addStoryBoard("quartz_growth_budding", QuartzGrowthScenes::budding, QuartzPonderTags.QUARTZ);
        helper.forComponents(id("crystal_growth_chamber"))
            .addStoryBoard("quartz_growth_chamber", QuartzGrowthScenes::chamber, QuartzPonderTags.QUARTZ);
        helper.forComponents(id("compressed_crystal_growth_chamber"))
            .addStoryBoard("quartz_growth_compressed", QuartzGrowthScenes::compressed, QuartzPonderTags.QUARTZ);
        helper.forComponents(id("parallel_crystal_growth_chamber"))
            .addStoryBoard("quartz_growth_parallel", QuartzGrowthScenes::parallel, QuartzPonderTags.QUARTZ);
        helper.forComponents(id("rose_tuning_crystal"), id("smoky_tuning_crystal"), id("frost_tuning_crystal"),
                id("verdant_tuning_crystal"), id("onyx_tuning_crystal"), id("prismatic_tuning_crystal"))
            .addStoryBoard("quartz_growth_tuning", QuartzGrowthScenes::tuning, QuartzPonderTags.QUARTZ);
        helper.forComponents(id("frost_quartz_block"), id("verdant_quartz_block"))
            .addStoryBoard("quartz_growth_fan_boosters", QuartzGrowthScenes::fanBoosters, QuartzPonderTags.QUARTZ);
        helper.forComponents(id("heat_sight_glass"))
            .addStoryBoard("quartz_growth_heat_sight_glass", QuartzGrowthScenes::heatSightGlass,
                QuartzPonderTags.QUARTZ);
        helper.forComponents(id("thermocouple"))
            .addStoryBoard("quartz_growth_thermocouple", QuartzGrowthScenes::thermocouple, QuartzPonderTags.QUARTZ);
        helper.forComponents(id("photocell"))
            .addStoryBoard("quartz_growth_photocell", QuartzGrowthScenes::photocell, QuartzPonderTags.QUARTZ);
        helper.forComponents(id("solar_concentrator"))
            .addStoryBoard("quartz_growth_solar_concentrator", QuartzGrowthScenes::solarConcentrator,
                QuartzPonderTags.QUARTZ);
        helper.forComponents(id("solar_receiver"), id("heliostat"))
            .addStoryBoard("quartz_growth_solar_tower", QuartzGrowthScenes::solarTower, QuartzPonderTags.QUARTZ);
    }

    // ---- Budding blocks --------------------------------------------------------------------------------------------

    public static void budding(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_growth_budding", "Growing Crystals on a Budding Block");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos buddingPos = util.grid().at(2, 1, 2);
        BlockPos top = util.grid().at(2, 2, 2);
        BlockPos east = util.grid().at(3, 1, 2);
        BlockPos west = util.grid().at(1, 1, 2);
        BlockPos north = util.grid().at(2, 1, 1);
        Selection block = util.select().position(buddingPos);
        Selection topBud = util.select().position(top);
        Selection sideBuds = util.select().position(east).add(util.select().position(west))
            .add(util.select().position(north));

        scene.idle(5);
        scene.world().showSection(block, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(buddingPos))
            .text("A Budding block is crafted from a Flawless crystal, four Polished crystals and four Quartz Blocks. Every quartz type has one, Smoky is shown here. It drops itself when mined, and pistons cannot push it.");
        scene.idle(130);

        scene.world().showSection(topBud, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(top))
            .text("On a random tick it has a 1 in 5 chance to pick one of its six faces at random. If that face is air or a full block of still water, a Small Bud sprouts there, and the bud is waterlogged in water.");
        scene.idle(140);

        scene.world().showSection(sideBuds, Direction.DOWN);
        scene.idle(20);
        growUp(scene, top, Direction.UP, BudStage.MEDIUM);
        growUp(scene, east, Direction.EAST, BudStage.MEDIUM);
        scene.idle(25);
        growUp(scene, top, Direction.UP, BudStage.LARGE);
        scene.idle(25);
        growUp(scene, top, Direction.UP, BudStage.CLUSTER);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(top))
            .text("When the same face is picked again, its bud grows one size: Small, Medium, Large, then a Cluster. Faces are picked at random, so it takes a while, and every stage glows brighter: light 1, 2, 4 and 5.");
        scene.idle(150);

        scene.overlay().showControls(util.vector().topOf(top), Pointing.DOWN, 40).leftClick()
            .withItem(new ItemStack(Items.IRON_PICKAXE));
        scene.idle(15);
        scene.world().destroyBlock(top);
        scene.world().createItemEntity(util.vector().centerOf(top), Vec3.ZERO,
            new ItemStack(Quartz.infused(QuartzType.SMOKY), 4));
        scene.idle(20);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(top))
            .text("Mine a Cluster with a pickaxe for 4 infused crystals (Fortune adds more), or 2 with anything else. Silk Touch keeps the Cluster itself. Buds drop nothing without Silk Touch.");
        scene.idle(150);

        growUp(scene, top, Direction.UP, BudStage.SMALL);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(top))
            .text("The block is never used up: the empty face can sprout a new Small Bud, so a Budding block is a slow, endless crystal farm.");
        scene.idle(120);
        scene.markAsFinished();
    }

    /** Replaces a bud of Smoky Quartz by the given stage, still pointing the same way. */
    private static void growUp(CreateSceneBuilder scene, BlockPos pos, Direction facing, BudStage stage) {
        scene.world().setBlock(pos, Quartz.bud(QuartzType.SMOKY, stage).get().defaultBlockState()
            .setValue(AmethystClusterBlock.FACING, facing), true);
    }

    // ---- Crystal Growth Chamber -----------------------------------------------------------------------------------

    public static void chamber(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_growth_chamber", "Growing Crystals in the Crystal Growth Chamber");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(2, 1, 2);
        BlockPos chamberPos = util.grid().at(2, 2, 2);
        BlockPos tankPos = util.grid().at(4, 2, 2);
        Selection burner = util.select().position(burnerPos);
        Selection chamber = util.select().position(chamberPos);
        Selection drive = util.select().fromTo(2, 3, 2, 2, 4, 2);
        Selection feed = util.select().fromTo(3, 1, 2, 4, 2, 2);
        FluidStack solution = new FluidStack(Quartz.QUARTZ_SOLUTION.source().get(), 1000);

        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(chamber, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(drive, Direction.DOWN);
        scene.world().setKineticSpeed(drive.add(chamber), 16);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(chamberPos))
            .text("The Crystal Growth Chamber is turned by a shaft on its top, at 16 RPM or more and 4 stress units per RPM. It sits on a heater, here a Blaze Burner, and reads the heat of the block right below it.");
        scene.idle(140);

        scene.world().showSection(feed, Direction.WEST);
        setTank(scene, tankPos, new FluidStack(Quartz.QUARTZ_SOLUTION.source().get(), 4000));
        setInputFluid(scene, chamberPos, solution);
        scene.idle(20);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(3, 2, 2)))
            .text("Its tank holds 2,000 mB of a growth solution and takes only those fluids. Quartz Solution is mixed from 2 quartz and 1,000 mB of water in a heated Mixer. Pipe it in.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().topOf(chamberPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Quartz.polished(QuartzType.SMOKY)));
        scene.idle(10);
        input(scene, chamberPos, 0, new ItemStack(Quartz.polished(QuartzType.SMOKY)));
        setInputFluid(scene, chamberPos, new FluidStack(Quartz.QUARTZ_SOLUTION.source().get(), 750));
        machineState(scene, chamberPos, State.RUNNING);
        scene.idle(25);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(chamberPos))
            .text("Click with a seed crystal. One Polished crystal and 250 mB of solution grow into 2 Grown crystals in about 10 seconds at 16 RPM, on Heated heat or better. The seed swells inside the glass as it grows.");
        scene.idle(150);

        input(scene, chamberPos, 0, ItemStack.EMPTY);
        output(scene, chamberPos, 0, new ItemStack(Quartz.grown(QuartzType.SMOKY).get(), 2));
        machineState(scene, chamberPos, State.IDLE);
        scene.effects().indicateSuccess(chamberPos);
        scene.idle(15);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(chamberPos))
            .text("The Grown crystals wait in 4 output slots for an empty hand, a funnel or a Mechanical Arm.");
        scene.idle(120);

        output(scene, chamberPos, 0, ItemStack.EMPTY);
        input(scene, chamberPos, 0, new ItemStack(Quartz.grown(QuartzType.SMOKY).get()));
        scene.world().setBlock(burnerPos, CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER.get().defaultBlockState()
            .setValue(BlazeBurnerBlock.FACING, Direction.SOUTH)
            .setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.SEETHING)
            .setValue(ExtremeBlazeBurnerBlock.ULTRA, false), false);
        needsHeat(scene, chamberPos, true);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(chamberPos))
            .text("A Grown crystal grows on into a Flawless one with 500 mB of solution in about 20 seconds, but only on Ultra heat. A Superheated burner is not enough: the chamber waits and uses up nothing.");
        scene.idle(160);

        scene.overlay().showControls(util.vector().blockSurface(burnerPos, Direction.WEST), Pointing.LEFT, 30).rightClick()
            .withItem(AllItems.BLAZE_CAKE.asStack());
        scene.idle(15);
        scene.world().modifyBlock(burnerPos, state -> state.setValue(ExtremeBlazeBurnerBlock.ULTRA, true), false);
        setInputFluid(scene, chamberPos, new FluidStack(Quartz.QUARTZ_SOLUTION.source().get(), 250));
        machineState(scene, chamberPos, State.RUNNING);
        scene.idle(20);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().centerOf(burnerPos))
            .text("Feed an Extreme Blaze Burner a Blaze Cake and its flames turn purple: Ultra heat. Now the chamber grows the Flawless crystal.");
        scene.idle(140);

        input(scene, chamberPos, 0, ItemStack.EMPTY);
        output(scene, chamberPos, 0, new ItemStack(Quartz.flawless(QuartzType.SMOKY).get()));
        machineState(scene, chamberPos, State.IDLE);
        scene.effects().indicateSuccess(chamberPos);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(chamberPos))
            .text("A Flawless crystal is what a Budding block is crafted from. Machine Upgrades, Tuning Crystals and oils work on the chamber like on any Workshop machine, and a Lava Heater or Coke Firebox below burns only while it has work.");
        scene.idle(140);
        scene.markAsFinished();
    }

    public static void compressed(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_growth_compressed", "The Compressed Growth Chamber");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(2, 1, 2);
        BlockPos chamberPos = util.grid().at(2, 2, 2);
        BlockPos tankPos = util.grid().at(4, 2, 2);
        Selection burner = util.select().position(burnerPos);
        Selection chamber = util.select().position(chamberPos);
        Selection drive = util.select().fromTo(2, 3, 2, 2, 4, 2);
        Selection feed = util.select().fromTo(3, 1, 2, 4, 2, 2);

        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(chamber, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(drive, Direction.DOWN);
        scene.world().showSection(feed, Direction.WEST);
        scene.world().setKineticSpeed(drive.add(chamber), 16);
        setTank(scene, tankPos, new FluidStack(Quartz.QUARTZ_SOLUTION.source().get(), 8000));
        setInputFluid(scene, chamberPos, new FluidStack(Quartz.QUARTZ_SOLUTION.source().get(), 8000));
        scene.idle(15);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(chamberPos))
            .text("The Compressed Growth Chamber works twice as fast, holds 8,000 mB of solution and has 8 output slots. It costs 8 times the stress, 32 units per RPM, and needs Steel and a Thermal Mechanism to build.");
        scene.idle(150);

        scene.overlay().showControls(util.vector().topOf(chamberPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Quartz.polished(QuartzType.SMOKY), 16));
        scene.idle(10);
        input(scene, chamberPos, 0, new ItemStack(Quartz.polished(QuartzType.SMOKY), 16));
        machineState(scene, chamberPos, State.RUNNING);
        scene.idle(25);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(chamberPos))
            .text("It also runs up to 16 recipes in one cycle: 16 Polished crystals and 4,000 mB of solution become 32 Grown crystals at once. The Flawless step still needs Ultra heat, as in the plain chamber.");
        scene.idle(150);

        input(scene, chamberPos, 0, ItemStack.EMPTY);
        setInputFluid(scene, chamberPos, new FluidStack(Quartz.QUARTZ_SOLUTION.source().get(), 4000));
        output(scene, chamberPos, 0, new ItemStack(Quartz.grown(QuartzType.SMOKY).get(), 32));
        machineState(scene, chamberPos, State.IDLE);
        scene.effects().indicateSuccess(chamberPos);
        scene.idle(30);
        scene.markAsFinished();
    }

    public static void parallel(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_growth_parallel", "The Parallel Growth Chamber");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos left = util.grid().at(1, 2, 2);
        BlockPos middle = util.grid().at(2, 2, 2);
        BlockPos right = util.grid().at(3, 2, 2);
        Selection burners = util.select().fromTo(1, 1, 2, 3, 1, 2);
        Selection row = util.select().fromTo(1, 2, 2, 3, 2, 2);
        Selection drive = util.select().fromTo(2, 3, 2, 2, 4, 2);

        scene.idle(5);
        scene.world().showSection(burners, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(row, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(drive, Direction.DOWN);
        scene.world().setKineticSpeed(drive.add(row), 16);
        scene.idle(15);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(middle))
            .text("The Parallel Growth Chamber is three chambers in a row. Placing the middle one adds a lane on each side, and only the middle one takes the shaft. It costs 12 stress units per RPM, three times one chamber.");
        scene.idle(150);

        setInputFluid(scene, left, new FluidStack(Quartz.QUARTZ_SOLUTION.source().get(), 2000));
        setInputFluid(scene, middle, new FluidStack(Quartz.QUARTZ_SOLUTION.source().get(), 2000));
        setInputFluid(scene, right, new FluidStack(Quartz.QUARTZ_SOLUTION.source().get(), 2000));
        input(scene, left, 0, new ItemStack(Quartz.polished(QuartzType.SMOKY)));
        input(scene, middle, 0, new ItemStack(Quartz.polished(QuartzType.FROST)));
        machineState(scene, left, State.RUNNING);
        machineState(scene, middle, State.RUNNING);
        scene.overlay().showOutline(PonderPalette.GREEN, "row", row, 100);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(left))
            .text("Every lane is a full chamber with its own seed slot, tank, outputs and heater below, so each can grow a different crystal at its own heat. Here the right lane is simply idle.");
        scene.idle(160);

        input(scene, left, 0, ItemStack.EMPTY);
        input(scene, middle, 0, ItemStack.EMPTY);
        output(scene, left, 0, new ItemStack(Quartz.grown(QuartzType.SMOKY).get(), 2));
        output(scene, middle, 0, new ItemStack(Quartz.grown(QuartzType.FROST).get(), 2));
        machineState(scene, left, State.IDLE);
        machineState(scene, middle, State.IDLE);
        scene.effects().indicateSuccess(left);
        scene.effects().indicateSuccess(middle);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(middle))
            .text("Breaking any part of the row breaks all three. Upgrades and Tuning Crystals are fitted to each lane on its own.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Tuning Crystals -------------------------------------------------------------------------------------------

    public static void tuning(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_growth_tuning", "Fitting Tuning Crystals");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos pressPos = util.grid().at(2, 1, 2);
        BlockPos leverPos = util.grid().at(2, 1, 1);
        BlockPos comparatorPos = util.grid().at(2, 1, 3);
        BlockPos lampPos = util.grid().at(2, 1, 4);
        Selection press = util.select().position(pressPos);
        Selection drive = util.select().position(2, 0, 2).add(press);
        Selection oil = util.select().fromTo(3, 1, 2, 4, 1, 2);
        Selection lever = util.select().position(leverPos);
        Selection redstone = util.select().fromTo(2, 1, 3, 2, 1, 4);

        scene.idle(5);
        scene.world().showSection(press, Direction.DOWN);
        scene.world().showSection(oil, Direction.WEST);
        scene.world().setKineticSpeed(drive, 16);
        input(scene, pressPos, 0, new ItemStack(Items.SUNFLOWER, 16));
        machineState(scene, pressPos, State.RUNNING);
        scene.idle(15);

        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .withItem(TuningCrystals.ROSE.toStack());
        scene.idle(10);
        scene.effects().indicateSuccess(pressPos);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pressPos, Direction.WEST))
            .text("Tuning Crystals are fitted by right-clicking a Workshop machine, like Machine Upgrades, but into slots of their own: one, or two on a Compressed machine. They add no speed and no stress, and two of the same crystal are refused.");
        scene.idle(160);

        scene.world().showSection(lever, Direction.DOWN);
        scene.world().showSection(redstone, Direction.NORTH);
        scene.idle(10);
        scene.world().toggleRedstonePower(lever);
        machineState(scene, pressPos, State.PAUSED);
        scene.world().modifyBlock(comparatorPos, state -> state.setValue(ComparatorBlock.POWERED, true), false);
        scene.world().modifyBlock(lampPos, state -> state.setValue(RedstoneLampBlock.LIT, true), false);
        scene.effects().indicateRedstone(leverPos);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(pressPos, Direction.NORTH))
            .text("The Signal crystal, from Rose Quartz: any redstone signal at the machine pauses it. Progress is kept and nothing is used up. A Comparator on the machine reads its progress from 0 to 15.");
        scene.idle(160);
        scene.world().toggleRedstonePower(lever);
        machineState(scene, pressPos, State.RUNNING);
        scene.idle(10);

        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .whileSneaking();
        scene.idle(10);
        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.RIGHT, 40)
            .withItem(TuningCrystals.FROST.toStack());
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pressPos, Direction.WEST))
            .text("Sneak and click with an empty hand to take the last crystal out. The Coolant crystal, from Frost Quartz, makes any oil or grease on the machine last twice as long, and an oiler pays the same oil for double the time.");
        scene.idle(150);

        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .withItem(TuningCrystals.VERDANT.toStack());
        scene.idle(10);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(pressPos))
            .text("The Verdant crystal raises every chance of a bonus output by a quarter, up to 100%%, on organic machines only: the Seed Oil Press, Composter Drum, Honey Extractor, Mechanical Loom, Debarker and Tanning Vat. It never helps a recipe that makes metal.");
        scene.idle(170);

        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("The Heat-Hold crystal, from Smoky Quartz, keeps a heated machine at its last heat for 10 seconds after the heater drops. The Silent crystal, from Black Onyx, mutes its sounds and particles. The Prismatic crystal is Signal, Heat-Hold, Coolant and Silent in one.");
        scene.idle(170);

        scene.world().setBlock(pressPos, OilPresses.COMPRESSED_PRESS.block().get().defaultBlockState(), true);
        scene.world().setKineticSpeed(drive, 32);
        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .withItem(TuningCrystals.ROSE.toStack());
        scene.idle(10);
        scene.effects().indicateSuccess(pressPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("A Compressed machine takes two different crystals at once, for example Signal and Coolant, so a Prismatic crystal can fill both.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Fan boosters ----------------------------------------------------------------------------------------------

    public static void fanBoosters(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_growth_fan_boosters", "Boosting Fans with Frost and Verdant Quartz");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);

        Selection depots = util.select().fromTo(4, 0, 1, 5, 0, 1).add(util.select().fromTo(4, 0, 5, 5, 0, 5));
        Selection growFan = util.select().fromTo(0, 1, 1, 1, 1, 1);
        Selection freezeFan = util.select().fromTo(0, 1, 5, 1, 1, 5);
        Selection saplingSel = util.select().position(3, 1, 1);
        Selection snowSel = util.select().position(3, 1, 5);
        Selection verdantSel = util.select().position(3, 2, 1);
        Selection frostSel = util.select().position(3, 2, 5);
        Selection growDepots = util.select().fromTo(4, 0, 1, 5, 0, 1);
        Selection freezeDepots = util.select().fromTo(4, 0, 5, 5, 0, 5);
        BlockPos growDepot = util.grid().at(4, 0, 1);
        BlockPos freezeDepot = util.grid().at(4, 0, 5);
        Selection growDepotOnly = util.select().position(growDepot);
        Selection freezeDepotOnly = util.select().position(freezeDepot);

        scene.world().showSection(util.select().layer(0).substract(depots), Direction.UP);
        scene.idle(5);
        scene.world().showSection(growFan, Direction.DOWN);
        scene.world().showSection(freezeFan, Direction.DOWN);
        scene.world().setKineticSpeed(growFan, 64);
        scene.world().setKineticSpeed(freezeFan, 64);
        scene.idle(10);
        scene.world().showSection(saplingSel, Direction.DOWN);
        scene.world().showSection(snowSel, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(3, 1, 1))
            .text("A Sapling in an Encased Fan's current makes a Bulk Growing current, and Powder Snow makes a Bulk Freezing one. The block that decides the type is its catalyst.");
        scene.idle(140);

        scene.world().showSection(growDepots, Direction.UP);
        scene.world().showSection(freezeDepots, Direction.UP);
        scene.idle(10);
        depotItem(scene, growDepotOnly, new ItemStack(Items.COBBLESTONE));
        depotItem(scene, freezeDepotOnly, new ItemStack(Items.SNOW_BLOCK));
        scene.idle(20);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(growDepot))
            .text("Items past the catalyst are processed: Cobblestone grows moss and a Snow Block freezes into Ice.");
        scene.idle(120);

        scene.world().showSection(verdantSel, Direction.DOWN);
        scene.world().showSection(frostSel, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showOutline(PonderPalette.GREEN, "verdant", verdantSel, 120);
        scene.overlay().showOutline(PonderPalette.BLUE, "frost", frostSel, 120);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(3, 2, 1))
            .text("A Verdant Quartz Block touching the Sapling boosts Bulk Growing, and a Frost Quartz Block touching the Powder Snow boosts Bulk Freezing. Each adds 1 to that stretch's processing multiplier, so items process twice as fast.");
        scene.idle(150);

        depotItem(scene, growDepotOnly, new ItemStack(Items.MOSSY_COBBLESTONE));
        depotItem(scene, freezeDepotOnly, new ItemStack(Items.ICE));
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(freezeDepot))
            .text("Bulk Growing takes only half of any boost, so Verdant makes it 1.5 times as fast. One booster or several count the same: at most +1 per current. On top of a 2x Fan Extension a booster makes 3x, and nozzle outlets are boosted too.");
        scene.idle(160);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(3, 1, 1))
            .text("Boosters speed up items only: on belts, depots and loose on the ground. Growing plants, growing animals and the freezing of creatures are not changed. Moving a booster takes effect when the current is rebuilt.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Heat Sight Glass ------------------------------------------------------------------------------------------

    public static void heatSightGlass(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_growth_heat_sight_glass", "Reading Heat with the Heat Sight Glass");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(2, 1, 3);
        BlockPos glassPos = util.grid().at(3, 1, 3);
        BlockPos comparatorPos = util.grid().at(4, 1, 3);
        BlockPos lampPos = util.grid().at(5, 1, 3);
        BlockPos basinGlass = util.grid().at(3, 2, 3);
        Selection burner = util.select().position(burnerPos);
        Selection glass = util.select().position(glassPos);
        Selection redstone = util.select().fromTo(4, 1, 3, 5, 1, 3);
        Selection basin = util.select().position(2, 2, 3);
        Selection basinGlassSel = util.select().position(basinGlass);

        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(glass, Direction.WEST);
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(glassPos, Direction.EAST))
            .text("A Heat Sight Glass is a thin smoked-glass window that sticks to a Blaze Burner, to any heater of this mod, or to a Basin. It pops off if what it is stuck to goes away. The flame shows through the glass.");
        scene.idle(150);

        scene.world().showSection(redstone, Direction.WEST);
        scene.idle(10);
        sight(scene, burnerPos, glassPos, comparatorPos, lampPos, HeatLevel.SMOULDERING, 1, true);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(glassPos, Direction.NORTH))
            .text("Smouldering: a faint glow in the window. A Comparator reads the glass as 4, and the glass gives off light 1.");
        scene.idle(120);

        sight(scene, burnerPos, glassPos, comparatorPos, lampPos, HeatLevel.KINDLED, 2, true);
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(glassPos, Direction.NORTH))
            .text("Kindled, Heated: the Comparator reads 8, light 3.");
        scene.idle(110);

        sight(scene, burnerPos, glassPos, comparatorPos, lampPos, HeatLevel.SEETHING, 3, true);
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(glassPos, Direction.NORTH))
            .text("Seething, Superheated: the Comparator reads 12, light 6.");
        scene.idle(110);

        scene.world().setBlock(burnerPos, CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER.get().defaultBlockState()
            .setValue(BlazeBurnerBlock.FACING, Direction.SOUTH)
            .setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.SEETHING)
            .setValue(ExtremeBlazeBurnerBlock.ULTRA, true), false);
        scene.world().modifyBlock(glassPos, state -> state.setValue(HeatSightGlassBlock.HEAT, 4), false);
        scene.effects().indicateRedstone(comparatorPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(glassPos, Direction.NORTH))
            .text("An Extreme Blaze Burner fed a Blaze Cake is Ultra: purple flames, a Comparator reading of 15 and light 9. The glass refreshes every half second.");
        scene.idle(130);

        scene.world().showSection(basin, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(basinGlassSel, Direction.WEST);
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(basinGlass, Direction.EAST))
            .text("On the side of a Basin the glass reads the heater under the Basin, so you can see what a Mixer or a press will get without opening anything.");
        scene.idle(150);
        scene.markAsFinished();
    }

    /** Sets the burner's heat, the glass's reading (0 to 4) and the Comparator / lamp that follow it. */
    private static void sight(CreateSceneBuilder scene, BlockPos burner, BlockPos glass, BlockPos comparator, BlockPos lamp,
                              HeatLevel level, int heat, boolean on) {
        scene.world().modifyBlock(burner, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, level), false);
        scene.world().modifyBlock(glass, state -> state.setValue(HeatSightGlassBlock.HEAT, heat), false);
        scene.world().modifyBlock(comparator, state -> state.setValue(ComparatorBlock.POWERED, on), false);
        scene.world().modifyBlock(lamp, state -> state.setValue(RedstoneLampBlock.LIT, on), false);
    }

    // ---- Thermocouple ----------------------------------------------------------------------------------------------

    public static void thermocouple(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_growth_thermocouple", "Turning Furnace Heat into Rotation");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos stovePos = util.grid().at(2, 1, 3);
        BlockPos couplePos = util.grid().at(3, 1, 3);
        Selection stove = util.select().position(stovePos);
        Selection couple = util.select().position(couplePos);
        Selection line = util.select().fromTo(4, 1, 3, 6, 1, 3);
        Selection spinning = util.select().fromTo(3, 1, 3, 5, 1, 3);

        scene.idle(5);
        scene.world().showSection(stove, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(couple, Direction.WEST);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(couplePos, Direction.NORTH))
            .text("The Thermocouple is pressed against a block with a temperature: a Blast Furnace Controller, Tuyere or Tap, a Hot Blast Stove or a Bessemer Converter. It looks at that block, and its shaft comes out of the opposite face.");
        scene.idle(160);

        scene.world().showSection(line, Direction.WEST);
        scene.idle(10);
        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(couplePos, Direction.EAST))
            .text("While the source is Cold, below 400°C, it gives no rotation at all.");
        scene.idle(120);

        stove(scene, stovePos, 400);
        couple(scene, couplePos, 400, 30);
        scene.world().setKineticSpeed(spinning, 32);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(couplePos, Direction.EAST))
            .text("From Warm on it always turns at 32 RPM, but how much stress it can carry grows with the temperature. At 400°C it gives 30 stress units per RPM.");
        scene.idle(140);

        stove(scene, stovePos, 800);
        couple(scene, couplePos, 800, 60);
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(couplePos, Direction.EAST))
            .text("At 800°C it gives 60 units per RPM.");
        scene.idle(110);

        stove(scene, stovePos, 1200);
        couple(scene, couplePos, 1200, 90);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(couplePos, Direction.EAST))
            .text("A Stove on its own fuel reaches 1200°C: 90 units per RPM, 2,880 stress units in all. The most it can ever give is 128 per RPM, 4,096 units, at the 1700°C top of a furnace.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(couplePos, Direction.NORTH))
            .text("It reads the source once a second. If the source goes away it does not pop off, it just stops giving rotation.");
        scene.idle(140);
        scene.markAsFinished();
    }

    private static void stove(CreateSceneBuilder scene, BlockPos pos, int temperature) {
        scene.world().modifyBlock(pos, state -> state.setValue(HotBlastStoveBlock.LIT, true), false);
        clientData(scene, pos, HotBlastStoveBlockEntity.class, tag -> {
            tag.putBoolean("Burning", true);
            tag.putInt("Temperature", temperature);
        });
    }

    private static void couple(CreateSceneBuilder scene, BlockPos pos, int temperature, int capacity) {
        clientData(scene, pos, ThermocoupleBlockEntity.class, tag -> {
            tag.putInt("Capacity", capacity);
            tag.putInt("Temperature", temperature);
        });
    }

    // ---- Photocell -------------------------------------------------------------------------------------------------

    public static void photocell(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_growth_photocell", "Sensing Light with the Photocell");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos cellPos = util.grid().at(2, 1, 2);
        BlockPos lampPos = util.grid().at(3, 1, 2);
        Selection cell = util.select().position(cellPos);
        Selection lamp = util.select().position(lampPos);

        scene.idle(5);
        scene.world().showSection(cell, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(cellPos))
            .text("The Photocell is a light sensor that can sit on any face. It measures the light in the block in front of its sensor face: the larger of block light and sky light, with the sky darkened at night and in storms.");
        scene.idle(150);

        scene.world().showSection(lamp, Direction.WEST);
        scene.idle(10);
        photo(scene, cellPos, lampPos, 15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(lampPos, Direction.UP))
            .text("It outputs that light level, 0 to 15, as a redstone signal on every side and to Comparators. In bright daylight it puts out 15.");
        scene.idle(140);

        photo(scene, cellPos, lampPos, 6);
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().topOf(cellPos))
            .text("As the evening comes in, the signal falls with the light. It is checked once a second.");
        scene.idle(110);

        scene.overlay().showScrollInput(util.vector().topOf(cellPos), Direction.UP, 80);
        scene.world().modifyBlockEntity(cellPos, PhotocellBlockEntity.class,
            be -> be.getBehaviour(ScrollValueBehaviour.TYPE).setValue(8));
        scene.idle(10);
        photo(scene, cellPos, lampPos, 6, 8);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(cellPos))
            .text("Scroll on the plate to set a threshold from 0 to 15. Below it the output is 0, so with a threshold of 8 the lamp goes dark at a light of 6. At 8 or more it passes the real level through.");
        scene.idle(160);

        photo(scene, cellPos, lampPos, 11);
        scene.overlay().showText(120)
            .placeNearTarget()
            .pointAt(util.vector().topOf(cellPos))
            .text("A light of 11 passes the threshold and gives a signal of 11. Torches and lamps in front of the sensor count as light too.");
        scene.idle(130);
        scene.markAsFinished();
    }

    /** The Photocell reads {@code light} with a threshold of 0 (so it outputs the light itself). */
    private static void photo(CreateSceneBuilder scene, BlockPos cell, BlockPos lamp, int light) {
        photo(scene, cell, lamp, light, 0);
    }

    private static void photo(CreateSceneBuilder scene, BlockPos cell, BlockPos lamp, int light, int threshold) {
        int power = light >= threshold ? light : 0;
        clientData(scene, cell, PhotocellBlockEntity.class, tag -> {
            tag.putInt("Light", light);
            tag.putInt("Power", power);
        });
        scene.world().modifyBlock(lamp, state -> state.setValue(RedstoneLampBlock.LIT, power > 0), false);
    }

    // ---- Solar Concentrator ----------------------------------------------------------------------------------------

    public static void solarConcentrator(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_growth_solar_concentrator", "Heating with Sunlight");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos heaterPos = util.grid().at(2, 1, 2);
        Selection heater = util.select().position(heaterPos);
        Selection basin = util.select().position(2, 2, 2);
        Selection mixer = util.select().fromTo(2, 4, 2, 3, 4, 2);

        scene.idle(5);
        scene.world().showSection(heater, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(basin, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(mixer, Direction.DOWN);
        scene.world().setKineticSpeed(mixer, 32);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(heaterPos))
            .text("The Solar Concentrator is a heater that burns sunlight instead of fuel. Placed under a Basin it gives the Basin heat, like a Blaze Burner, but it starts out cold.");
        scene.idle(140);

        scene.world().modifyBlock(heaterPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.KINDLED), false);
        scene.effects().indicateSuccess(heaterPos);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(heaterPos))
            .text("It is Kindled, which is Heated, while it is day, it is not raining and at least 2 of the 4 blocks beside it have open sky. It is checked every 2 seconds. Heated Mixer and compacting recipes run on it for free.");
        scene.idle(170);

        scene.world().modifyBlock(heaterPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE), false);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(heaterPos))
            .text("At night, in rain, or when walled in so that fewer than 2 sides see the sky, it goes out. Goggles say which. It never gets hotter than Kindled, and an Ultra boiler ignores it.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Solar Tower -----------------------------------------------------------------------------------------------

    public static void solarTower(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("quartz_growth_solar_tower", "Heating with a Solar Tower");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos receiverPos = util.grid().at(4, 3, 4);
        Selection tower = util.select().fromTo(4, 1, 4, 4, 4, 4);
        int[][] ring = {{1, 4}, {7, 4}, {4, 1}, {4, 7}, {2, 2}, {6, 2}, {2, 6}, {6, 6}};

        scene.idle(5);
        scene.world().showSection(tower, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(receiverPos))
            .text("A Solar Receiver is a heater for the Basin or boiler on top of it. It makes heat from mirrors: Heliostats around it that reflect the sun onto it.");
        scene.idle(140);

        for (int i = 0; i < 4; i++) {
            BlockPos pos = util.grid().at(ring[i][0], 1, ring[i][1]);
            scene.world().showSection(util.select().position(pos), Direction.DOWN);
            heliostat(scene, pos, receiverPos);
            scene.idle(6);
        }
        scene.idle(10);
        receiver(scene, receiverPos, 4, HeatLevel.KINDLED);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(receiverPos))
            .text("A Heliostat must be lower than the receiver, within 16 blocks of it horizontally and have open sky above. It links to the nearest receiver by itself. With 4 working Heliostats the receiver is Kindled, Heated.");
        scene.idle(160);

        for (int i = 4; i < 8; i++) {
            BlockPos pos = util.grid().at(ring[i][0], 1, ring[i][1]);
            scene.world().showSection(util.select().position(pos), Direction.DOWN);
            heliostat(scene, pos, receiverPos);
            scene.idle(6);
        }
        scene.idle(10);
        receiver(scene, receiverPos, 8, HeatLevel.SEETHING);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(receiverPos))
            .text("With 8 or more it is Seething, Superheated, which runs Superheated Basin recipes and a hotter boiler. It never reaches Ultra heat.");
        scene.idle(160);

        receiver(scene, receiverPos, 8, HeatLevel.NONE);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(receiverPos))
            .text("It only works by day and when it is not raining, and a Heliostat reports once every 2 seconds. Goggles show the Heliostat count, and a Heliostat shows whether it is working, has no receiver or has a blocked sky.");
        scene.idle(150);
        scene.markAsFinished();
    }

    /** A Heliostat that has found the receiver and is reflecting onto it. */
    private static void heliostat(CreateSceneBuilder scene, BlockPos pos, BlockPos receiver) {
        clientData(scene, pos, HeliostatBlockEntity.class, tag -> {
            tag.putLong("Receiver", receiver.asLong());
            tag.putBoolean("Working", true);
        });
    }

    /** The receiver's heat and the Heliostat count its goggles show. */
    private static void receiver(CreateSceneBuilder scene, BlockPos pos, int heliostats, HeatLevel level) {
        scene.world().modifyBlock(pos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, level), false);
        clientData(scene, pos, SolarReceiverBlockEntity.class, tag -> tag.putInt("Heliostats", heliostats));
    }
}

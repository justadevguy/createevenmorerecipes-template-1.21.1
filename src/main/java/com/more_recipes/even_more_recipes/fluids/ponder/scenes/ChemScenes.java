package com.more_recipes.even_more_recipes.fluids.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.block;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.burnerHeat;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.clientData;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.input;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.inputFluid;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.item;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.machineState;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.output;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.outputFluid;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.putItems;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.putTank;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.tank;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.more_recipes.even_more_recipes.fluids.concrete.FormworkBlockEntity;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlock;
import com.more_recipes.even_more_recipes.fluids.concrete.ConcreteWorks;
import com.more_recipes.even_more_recipes.fluids.glass.GlassTankFurnaceBlock;
import com.more_recipes.even_more_recipes.fluids.glass.GlassTankFurnaceBlockEntity;
import com.more_recipes.even_more_recipes.fluids.polymerizer.PolymerizerBlockEntity;
import com.more_recipes.even_more_recipes.fluids.ponder.ChemPonderTags;
import com.more_recipes.even_more_recipes.fluids.reactor.ReactorBlockEntity;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.cracker.SteamCrackerBlockEntity;
import com.more_recipes.even_more_recipes.fluids.sulfur.SulfurBurnerBlockEntity;
import com.more_recipes.even_more_recipes.fluids.thermal_store.ThermalStoreBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.AllItems;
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
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Fluid Expansion's chemistry machines, part one: Sulfur Burner, Glass Tank Furnace, Concrete Mixer (with the
 * Formwork), Molten Salt Thermal Store, Chemical Reactor, Electrolyzer, Steam Cracker and Polymerizer. Structures:
 * {@code tools/ponder/fluids_chem.py} ({@code assets/createevenmorerecipes/ponder/fluids_chem_<name>.nbt}); text: inline
 * literals numbered by {@code tools/gen_ponder_lang.py}. Ponder runs no server logic, so every machine is scripted by hand
 * through {@link ChemSceneKit}. The numbers quoted in the text come from the block entities, the recipe JSON and
 * {@code guide/systems/fluid-expansion.md}.
 */
public final class ChemScenes {

    private ChemScenes() {}

    private static final ResourceLocation TAG = ChemPonderTags.CHEMISTRY;

    /** Called from {@code ChemPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("sulfur_burner"))
            .addStoryBoard("fluids_chem_sulfur_burner", ChemScenes::sulfurBurner, TAG);
        helper.forComponents(id("glass_tank_furnace"))
            .addStoryBoard("fluids_chem_glass_tank_furnace", ChemScenes::glassTankFurnace, TAG);
        helper.forComponents(id("concrete_mixer"), id("formwork"), id("liquid_concrete_bucket"))
            .addStoryBoard("fluids_chem_concrete_mixer", ChemScenes::concreteMixer, TAG);
        helper.forComponents(id("molten_salt_thermal_store"))
            .addStoryBoard("fluids_chem_thermal_store", ChemScenes::thermalStore, TAG);
        helper.forComponents(id("chemical_reactor"), id("compressed_chemical_reactor"), id("parallel_chemical_reactor"),
                id("routed_chemical_reactor"), id("chemical_mechanism"), id("zeolite_catalyst"))
            .addStoryBoard("fluids_chem_chemical_reactor", ChemScenes::chemicalReactor, TAG);
        helper.forComponents(id("electrolyzer"), id("compressed_electrolyzer"), id("parallel_electrolyzer"),
                id("routed_electrolyzer"), id("copper_electrode"))
            .addStoryBoard("fluids_chem_electrolyzer", ChemScenes::electrolyzer, TAG);
        helper.forComponents(id("steam_cracker"), id("compressed_steam_cracker"))
            .addStoryBoard("fluids_chem_steam_cracker", ChemScenes::steamCracker, TAG);
        helper.forComponents(id("polymerizer"), id("compressed_polymerizer"))
            .addStoryBoard("fluids_chem_polymerizer", ChemScenes::polymerizer, TAG);
    }

    // ---- Sulfur Burner ------------------------------------------------------------------------------------------

    public static void sulfurBurner(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/sulfur_burner", "Burning Sulfur into Sulfur Dioxide");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(3, 1, 3);
        BlockPos basinPos = util.grid().at(3, 2, 3);
        BlockPos sulfurTankPos = util.grid().at(1, 1, 3);
        BlockPos gasTankPos = util.grid().at(5, 1, 3);
        BlockPos oxygenTankPos = util.grid().at(3, 1, 6);
        Selection burner = util.select().position(burnerPos);
        Selection basin = util.select().position(basinPos);
        Selection sulfurRig = util.select().fromTo(1, 1, 3, 2, 1, 3);
        Selection gasRig = util.select().fromTo(4, 1, 3, 5, 1, 3);
        Selection oxygenRig = util.select().fromTo(3, 1, 4, 3, 1, 6);

        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(12);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("The Sulfur Burner burns sulfur into Sulfur Dioxide gas. It needs no fuel and no shaft. It has a 2,000 mB Molten Sulfur tank, a 2,000 mB Oxygen tank, an 8,000 mB gas tank and one slot for sulfur.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(burnerPos), Pointing.DOWN, 40).rightClick()
            .withItem(item("sulfur", 8));
        scene.idle(10);
        scene.world().modifyBlockEntity(burnerPos, SulfurBurnerBlockEntity.class,
            be -> be.fuelInv.setStackInSlot(0, item("sulfur", 7)));
        scene.world().modifyBlockEntity(burnerPos, SulfurBurnerBlockEntity.class,
            be -> be.gasTank.setFluid(fluid("sulfur_dioxide", 400)));
        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        scene.effects().indicateSuccess(burnerPos);
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(burnerPos, Direction.EAST))
            .text("Click it with Sulfur, or pipe in Molten Sulfur. A burn is paid for when it starts, either 1 Sulfur or 100 mB of Molten Sulfur, lasts 40 ticks and makes 400 mB of Sulfur Dioxide.");
        scene.idle(150);

        scene.world().showSection(basin, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(basinPos, Direction.WEST))
            .text("While a burn runs the burner is a Kindled heat source for the block above it, so a Basin or a Heated machine on top of it sees Heated. It is Kindled only: never Seething.");
        scene.idle(140);

        scene.world().showSection(oxygenRig, Direction.NORTH);
        scene.idle(10);
        tank(scene, oxygenTankPos, fluid("oxygen", 2000));
        scene.world().modifyBlockEntity(burnerPos, SulfurBurnerBlockEntity.class,
            be -> be.oxygenTank.setFluid(fluid("oxygen", 1000)));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.SOUTH))
            .text("Oxygen from a pipe is optional. When the tank holds at least 50 mB, each burn uses 50 mB of it and takes 20 ticks instead of 40: twice the Sulfur Dioxide per second.");
        scene.idle(130);

        scene.world().showSection(sulfurRig, Direction.EAST);
        scene.world().showSection(gasRig, Direction.WEST);
        scene.idle(10);
        tank(scene, sulfurTankPos, fluid("molten_sulfur", 2000));
        scene.world().modifyBlockEntity(burnerPos, SulfurBurnerBlockEntity.class,
            be -> be.sulfurTank.setFluid(fluid("molten_sulfur", 1000)));
        scene.world().modifyBlockEntity(burnerPos, SulfurBurnerBlockEntity.class,
            be -> be.gasTank.setFluid(fluid("sulfur_dioxide", 1200)));
        tank(scene, gasTankPos, fluid("sulfur_dioxide", 1200));
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(gasTankPos, Direction.NORTH))
            .text("Pipes fill the two fuel tanks and only drain the gas tank. Keep the gas pipes closed: Sulfur Dioxide is toxic. With the gas tank full the burner pauses. Piped into a Chemical Reactor with water and a Zeolite Catalyst it becomes Sulfuric Acid.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Glass Tank Furnace ----------------------------------------------------------------------------------------

    public static void glassTankFurnace(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/glass_tank_furnace", "Melting Glass in the Glass Tank Furnace");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(3, 1, 3);
        BlockPos furnacePos = util.grid().at(3, 2, 3);
        BlockPos tankPos = util.grid().at(5, 2, 3);
        Selection burner = util.select().position(burnerPos);
        Selection furnace = util.select().position(furnacePos);
        Selection outRig = util.select().fromTo(4, 2, 3, 5, 2, 3).add(util.select().position(5, 1, 3));
        ItemStack sand = new ItemStack(Items.SAND, 4);

        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        scene.idle(6);
        scene.world().showSection(furnace, Direction.DOWN);
        scene.idle(12);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(furnacePos, Direction.NORTH))
            .text("The Glass Tank Furnace melts sand and glass into Molten Glass. It has four input slots and one 8,000 mB tank that pipes can only drain. Like a Steel Crucible it reads the heat of the block under it, and it needs no shaft.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().topOf(furnacePos), Pointing.DOWN, 40).rightClick().withItem(sand);
        scene.idle(10);
        scene.world().modifyBlockEntity(furnacePos, GlassTankFurnaceBlockEntity.class, be -> {
            be.inputInv.setStackInSlot(0, sand.copy());
            be.inputInv.setStackInSlot(1, item("soda_ash", 1));
        });
        clientData(scene, furnacePos, GlassTankFurnaceBlockEntity.class, tag -> {
            tag.putBoolean("Active", true);
            tag.putBoolean("NeedsHeat", true);
            tag.putBoolean("Running", false);
            tag.putInt("HeatLevel", HeatLevel.KINDLED.ordinal());
            tag.putInt("RecipeTime", 100);
            tag.putFloat("Progress", 0);
        });
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(furnacePos, Direction.WEST))
            .text("Sand with 1 Soda Ash needs a Superheated burner. On a Kindled one the furnace shows \"Needs more heat\" and waits: nothing is used up.");
        scene.idle(140);

        burnerHeat(scene, burnerPos, HeatLevel.SEETHING);
        scene.world().modifyBlock(furnacePos, state -> state.setValue(GlassTankFurnaceBlock.LIT, true), false);
        clientData(scene, furnacePos, GlassTankFurnaceBlockEntity.class, tag -> {
            tag.putBoolean("NeedsHeat", false);
            tag.putBoolean("Running", true);
            tag.putInt("HeatLevel", HeatLevel.SEETHING.ordinal());
            tag.putFloat("Progress", 50);
        });
        scene.effects().indicateSuccess(burnerPos);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("On a Seething burner, sand and 1 Soda Ash make 250 mB of Molten Glass in 100 ticks. The furnace glows (light 13) while it works.");
        scene.idle(60);
        scene.idle(70);

        scene.world().modifyBlock(furnacePos, state -> state.setValue(GlassTankFurnaceBlock.LIT, false), false);
        scene.world().modifyBlockEntity(furnacePos, GlassTankFurnaceBlockEntity.class, be -> {
            be.inputInv.setStackInSlot(0, ItemStack.EMPTY);
            be.inputInv.setStackInSlot(1, ItemStack.EMPTY);
            be.tank.setFluid(fluid("molten_glass", 250));
        });
        clientData(scene, furnacePos, GlassTankFurnaceBlockEntity.class, tag -> {
            tag.putBoolean("Active", false);
            tag.putBoolean("Running", false);
            tag.putFloat("Progress", 0);
        });
        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(furnacePos, Direction.UP))
            .text("On a Heated (Kindled) burner two other recipes work: sand with 2 Soda Ash takes 140 ticks, and cullet, any glass block, takes only 60 ticks. Each makes 250 mB. A result that does not fit the tank stalls the furnace.");
        scene.idle(150);

        scene.world().showSection(outRig, Direction.WEST);
        scene.idle(10);
        tank(scene, tankPos, fluid("molten_glass", 250));
        scene.world().modifyBlockEntity(furnacePos, GlassTankFurnaceBlockEntity.class, be -> be.tank.setFluid(FluidStack.EMPTY));
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(tankPos, Direction.NORTH))
            .text("Molten Glass leaves by pipe. A Sand Caster turns 250 mB into 1 Glass or 6 Glass Panes, and the Glassworks takes it instead of sand and works twice as fast. A Heat Exchanger or a Molten Salt Thermal Store under it can heat it too.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Concrete Mixer and Formwork -------------------------------------------------------------------------------

    public static void concreteMixer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/concrete_mixer", "Mixing Concrete and Pouring it in a Formwork");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos mixerPos = util.grid().at(3, 1, 3);
        BlockPos waterTankPos = util.grid().at(3, 1, 5);
        BlockPos formworkPos = util.grid().at(7, 1, 3);
        Selection mixerKinetics = util.select().position(3, 0, 3).add(util.select().position(3, 1, 3));
        Selection mixer = util.select().position(mixerPos);
        Selection waterRig = util.select().fromTo(3, 1, 4, 3, 1, 5);
        Selection pipes = util.select().fromTo(4, 1, 3, 6, 1, 3);
        Selection formwork = util.select().position(formworkPos);

        scene.idle(5);
        scene.world().showSection(mixer, Direction.DOWN);
        scene.idle(12);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(mixerPos, Direction.NORTH))
            .text("The Concrete Mixer is a drum turned by a shaft from below: 6 su per RPM. It has four item slots, a 4,000 mB water input tank and an 8,000 mB output tank that pipes can only drain.");
        scene.idle(140);

        scene.world().showSection(waterRig, Direction.NORTH);
        scene.idle(10);
        tank(scene, waterTankPos, fluid("minecraft:water", 4000));
        inputFluid(scene, mixerPos, fluid("minecraft:water", 1000));
        input(scene, mixerPos, 0, item("cement", 1));
        input(scene, mixerPos, 1, new ItemStack(Items.SAND, 2));
        input(scene, mixerPos, 2, new ItemStack(Items.GRAVEL, 2));
        scene.overlay().showControls(util.vector().topOf(mixerPos), Pointing.DOWN, 40).rightClick()
            .withItem(item("cement", 1));
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(mixerPos))
            .text("1 Cement (from a Pottery Kiln: limestone and clay) or Slag Cement, 2 sand, 2 gravel and 1,000 mB of water make 1,000 mB of Liquid Concrete. It takes 200 ticks at 16 RPM and faster when turned faster.");
        scene.idle(150);

        scene.world().setKineticSpeed(mixerKinetics, 16);
        machineState(scene, mixerPos, State.RUNNING);
        scene.effects().rotationSpeedIndicator(mixerPos);
        scene.idle(80);
        scene.world().setKineticSpeed(mixerKinetics, 0);
        input(scene, mixerPos, 0, ItemStack.EMPTY);
        input(scene, mixerPos, 1, ItemStack.EMPTY);
        input(scene, mixerPos, 2, ItemStack.EMPTY);
        inputFluid(scene, mixerPos, FluidStack.EMPTY);
        outputFluid(scene, mixerPos, 0, fluid("liquid_concrete", 1000));
        machineState(scene, mixerPos, State.IDLE);
        scene.effects().indicateSuccess(mixerPos);
        scene.idle(20);

        scene.world().showSection(pipes, Direction.WEST);
        scene.world().showSection(formwork, Direction.WEST);
        scene.idle(10);
        scene.world().modifyBlockEntity(formworkPos, FormworkBlockEntity.class,
            be -> be.tank.setFluid(fluid("liquid_concrete", 250)));
        outputFluid(scene, mixerPos, 0, fluid("liquid_concrete", 750));
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(formworkPos, Direction.NORTH))
            .text("Pipe the Liquid Concrete into a Formwork. It takes exactly 250 mB, nothing drains it back out, and after 600 ticks (30 seconds) it sets into Poured Concrete, light gray by default.");
        scene.idle(150);

        scene.world().setBlock(formworkPos, block("light_gray_poured_concrete").defaultBlockState(), true);
        scene.idle(30);
        scene.world().setBlock(formworkPos, ConcreteWorks.FORMWORK.get().defaultBlockState(), false);
        scene.world().modifyBlockEntity(formworkPos, FormworkBlockEntity.class, be -> {
            be.tank.setFluid(fluid("liquid_concrete", 250));
            be.dyeInv.setStackInSlot(0, new ItemStack(Items.BLUE_DYE));
        });
        scene.overlay().showControls(util.vector().topOf(formworkPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.BLUE_DYE));
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(formworkPos))
            .text("A dye in the Formwork's slot colours the concrete: there is only one Liquid Concrete, and the colour is chosen here. A funnel or arm can load the dye, and an empty hand takes it back.");
        scene.idle(100);
        scene.world().setBlock(formworkPos, block("blue_poured_concrete").defaultBlockState(), true);
        scene.idle(40);

        scene.world().setBlock(formworkPos, ConcreteWorks.FORMWORK.get().defaultBlockState(), false);
        scene.world().modifyBlockEntity(formworkPos, FormworkBlockEntity.class, be -> {
            be.tank.setFluid(fluid("liquid_concrete", 250));
            be.rebarInv.setStackInSlot(0, item("steel_rod", 1));
        });
        scene.overlay().showControls(util.vector().topOf(formworkPos), Pointing.DOWN, 40).rightClick()
            .withItem(item("steel_rod", 1));
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(formworkPos))
            .text("A Steel Rod placed in its second slot first makes Reinforced Concrete instead: the rod is used up, and a dye in the slot is ignored. A Spout or a hand-held bucket can fill it too.");
        scene.idle(100);
        scene.world().setBlock(formworkPos, block("reinforced_concrete").defaultBlockState(), true);
        scene.idle(50);
        scene.markAsFinished();
    }

    // ---- Molten Salt Thermal Store ---------------------------------------------------------------------------------

    public static void thermalStore(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/thermal_store", "Storing Heat in the Molten Salt Thermal Store");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos bottom = util.grid().at(3, 1, 3);
        BlockPos middle = util.grid().at(3, 2, 3);
        BlockPos top = util.grid().at(3, 3, 3);
        BlockPos furnacePos = util.grid().at(3, 4, 3);
        BlockPos receiverPos = util.grid().at(4, 2, 3);
        BlockPos saltTankPos = util.grid().at(1, 1, 3);
        Selection column = util.select().fromTo(3, 1, 3, 3, 3, 3);
        Selection furnace = util.select().position(furnacePos);
        Selection receiver = util.select().position(receiverPos);
        Selection saltRig = util.select().fromTo(1, 1, 3, 2, 1, 3);

        // The column is one multiblock: the scene writes what the joining would (Ponder never joins blocks).
        clientData(scene, bottom, ThermalStoreBlockEntity.class, (tag, reg) -> {
            tag.putInt("Height", 3);
            putTank(tag, reg, "TankContent", 48000, FluidStack.EMPTY);
        });
        for (BlockPos pos : new BlockPos[] {middle, top})
            clientData(scene, pos, ThermalStoreBlockEntity.class, tag -> tag.put("Controller", NbtUtils.writeBlockPos(bottom)));

        scene.idle(5);
        scene.world().showSection(column, Direction.DOWN);
        scene.idle(12);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(middle, Direction.NORTH))
            .text("The Molten Salt Thermal Store is a heat battery. Like a Fluid Tank it joins into a column, up to 8 blocks tall, and each block holds 16,000 mB of Molten Salt, and nothing else.");
        scene.idle(150);

        scene.world().showSection(saltRig, Direction.EAST);
        scene.idle(10);
        tank(scene, saltTankPos, fluid("molten_salt", 4000));
        clientData(scene, bottom, ThermalStoreBlockEntity.class, (tag, reg) -> {
            tag.putInt("Height", 3);
            putTank(tag, reg, "TankContent", 48000, fluid("molten_salt", 24000));
        });
        scene.idle(10);
        scene.overlay().showText(120)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(bottom, Direction.WEST))
            .text("Pipes can fill and drain it from any block, and a comparator reads how full it is. The Steel Crucible makes Molten Salt too.");
        scene.idle(130);

        scene.world().showSection(receiver, Direction.WEST);
        scene.world().modifyBlock(receiverPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.SEETHING), false);
        scene.overlay().showControls(util.vector().topOf(bottom), Pointing.DOWN, 40).rightClick()
            .withItem(item("salt", 4));
        clientData(scene, bottom, ThermalStoreBlockEntity.class, (tag, reg) -> {
            tag.putInt("Height", 3);
            putTank(tag, reg, "TankContent", 48000, fluid("molten_salt", 24250));
            putItems(tag, reg, "SaltInput", 1, item("salt", 3));
            tag.putBoolean("Charging", true);
        });
        scene.effects().indicateSuccess(bottom);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(receiverPos, Direction.NORTH))
            .text("To charge it, put Salt in its input slot by hand, funnel or arm. Every 40 ticks 1 Salt melts into 250 mB, as long as a lit Solar Receiver touches the column or a Seething heat source sits under it.");
        scene.idle(160);

        scene.world().showSection(furnace, Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlock(top, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.SEETHING), false);
        scene.world().modifyBlock(furnacePos, state -> state.setValue(GlassTankFurnaceBlock.LIT, true), false);
        clientData(scene, furnacePos, GlassTankFurnaceBlockEntity.class, (tag, reg) -> {
            tag.putBoolean("Active", true);
            tag.putBoolean("Running", true);
            tag.putInt("HeatLevel", HeatLevel.SEETHING.ordinal());
            tag.putInt("RecipeTime", 60);
            tag.putFloat("Progress", 30);
            putItems(tag, reg, "InputItems", 4, new ItemStack(Items.GLASS, 2));
        });
        clientData(scene, bottom, ThermalStoreBlockEntity.class, (tag, reg) -> {
            tag.putInt("Height", 3);
            putTank(tag, reg, "TankContent", 48000, fluid("molten_salt", 24000));
            tag.putBoolean("Serving", true);
            tag.putBoolean("Charging", false);
        });
        scene.effects().indicateSuccess(top);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(top, Direction.NORTH))
            .text("To discharge it, put a heat user on top: a Steel Crucible, a Glass Tank Furnace or a Basin. Every 20 ticks the store checks it, and when it wants Heated or Superheated the top block turns Seething (light 13) and 10 mB of salt is used per 60 ticks of work.");
        scene.idle(160);

        scene.overlay().showControls(util.vector().topOf(bottom), Pointing.DOWN, 40).rightClick();
        scene.world().modifyBlockEntity(bottom, ThermalStoreBlockEntity.class,
            be -> be.buffer.setStackInSlot(0, item("salt", 1)));
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bottom))
            .text("Every 250 mB used leaves 1 Salt in a 9-slot buffer: an empty hand, funnel or arm collects it, and it is lost if the buffer is full. Charge by day, discharge by night. It never heats boilers.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Chemical Reactor -----------------------------------------------------------------------------------------

    public static void chemicalReactor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/chemical_reactor", "Reacting Fluids in the Chemical Reactor");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(4, 1, 3);
        BlockPos reactorPos = util.grid().at(4, 2, 3);
        BlockPos gasTankPos = util.grid().at(1, 2, 3);
        BlockPos waterTankPos = util.grid().at(4, 2, 1);
        BlockPos outTankPos = util.grid().at(7, 2, 3);
        Selection burner = util.select().position(burnerPos);
        Selection reactor = util.select().position(reactorPos);
        Selection motor = util.select().position(4, 3, 3);
        Selection kinetics = util.select().position(4, 3, 3).add(util.select().position(reactorPos));
        Selection gasRig = util.select().fromTo(1, 1, 3, 3, 2, 3);
        Selection waterRig = util.select().fromTo(4, 2, 1, 4, 2, 2).add(util.select().position(4, 1, 1));
        Selection outRig = util.select().fromTo(5, 2, 3, 7, 2, 3).add(util.select().position(7, 1, 3));
        ItemStack catalyst = item("zeolite_catalyst", 1);

        burnerHeat(scene, burnerPos, HeatLevel.NONE);
        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(reactor, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(motor, Direction.DOWN);
        scene.idle(12);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(reactorPos, Direction.NORTH))
            .text("The Chemical Reactor is the workhorse of the Steel chemistry. It is made with a Chemical Mechanism, a Thermal Mechanism with a Rubber Gasket, Steel Bolt, Glass Pane and Cast Iron Flange. It turns on a shaft in its top face: 16 su per RPM, at least 32 RPM, and a recipe's time is the time at 64 RPM.");
        scene.idle(160);

        scene.world().showSection(gasRig, Direction.EAST);
        scene.world().showSection(waterRig, Direction.SOUTH);
        scene.idle(10);
        tank(scene, gasTankPos, fluid("sulfur_dioxide", 4000));
        tank(scene, waterTankPos, fluid("minecraft:water", 4000));
        scene.world().modifyBlockEntity(reactorPos, ReactorBlockEntity.class, be -> {
            be.inputs[0].setFluid(fluid("sulfur_dioxide", 1000));
            be.inputs[1].setFluid(fluid("minecraft:water", 250));
        });
        clientData(scene, reactorPos, ReactorBlockEntity.class, tag -> {
            tag.putBoolean("Active", true);
            tag.putBoolean("NeedsCatalyst", true);
            tag.putInt("NeedsHeat", 1);
            tag.putInt("RecipeTime", 200);
        });
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(reactorPos, Direction.WEST))
            .text("Pipes fill its three 4,000 mB input tanks: a fluid goes to the tank that already holds it, and only fluids some recipe uses are taken. It also has two item slots, one catalyst slot, two 4,000 mB output tanks and a 9-slot output buffer.");
        scene.idle(160);

        scene.overlay().showControls(util.vector().topOf(reactorPos), Pointing.DOWN, 40).rightClick().withItem(catalyst);
        scene.world().modifyBlockEntity(reactorPos, ReactorBlockEntity.class, be -> be.catalystInv.setStackInSlot(0, catalyst.copy()));
        clientData(scene, reactorPos, ReactorBlockEntity.class, tag -> tag.putBoolean("NeedsCatalyst", false));
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(reactorPos))
            .text("A click with a Zeolite Catalyst fills the catalyst slot. A catalyst is never used up: it loses 1 durability per run and breaks on its 64th. Without it the Reactor says \"Needs its catalyst\" and consumes nothing.");
        scene.idle(160);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("Each recipe also names a heat: Sulfuric Acid is Heated. The burner under the Reactor is out, so it waits. Superheated recipes need a Seething burner and Ultra ones an Extreme Blaze Burner.");
        scene.idle(130);

        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        scene.world().setKineticSpeed(kinetics, 64);
        scene.effects().rotationSpeedIndicator(reactorPos.above());
        clientData(scene, reactorPos, ReactorBlockEntity.class, tag -> {
            tag.putBoolean("Running", true);
            tag.putInt("NeedsHeat", 0);
            tag.putInt("HeatLevel", HeatLevel.KINDLED.ordinal());
            tag.putFloat("Progress", 100);
        });
        scene.effects().indicateSuccess(burnerPos);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(reactorPos, Direction.EAST))
            .text("On a Kindled burner at 64 RPM, 1,000 mB of Sulfur Dioxide and 250 mB of water make 500 mB of Sulfuric Acid in 200 ticks. A run only finishes if every result fits.");
        scene.idle(100);

        scene.world().showSection(outRig, Direction.WEST);
        scene.world().setKineticSpeed(kinetics, 0);
        scene.world().modifyBlockEntity(reactorPos, ReactorBlockEntity.class, be -> {
            be.inputs[0].setFluid(FluidStack.EMPTY);
            be.inputs[1].setFluid(FluidStack.EMPTY);
            be.outputA.setFluid(fluid("sulfuric_acid", 500));
            be.catalystInv.getStackInSlot(0).setDamageValue(1);
        });
        clientData(scene, reactorPos, ReactorBlockEntity.class, tag -> {
            tag.putBoolean("Active", false);
            tag.putBoolean("Running", false);
            tag.putFloat("Progress", 0);
        });
        tank(scene, outTankPos, fluid("sulfuric_acid", 500));
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(outTankPos, Direction.NORTH))
            .text("Pipes only fill the input tanks and only drain the output tanks. Items come out into the buffer: an empty hand takes it. The Compressed Reactor works twice as fast with 8 times the tanks, and the Parallel one is a row of three reactors (a Routed one also takes packages).");
        scene.idle(160);
        scene.markAsFinished();
    }

    // ---- Electrolyzer ------------------------------------------------------------------------------------------------

    public static void electrolyzer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/electrolyzer", "Splitting Fluids in the Electrolyzer");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos electrolyzerPos = util.grid().at(3, 1, 3);
        BlockPos platePos = util.grid().at(3, 2, 3);
        BlockPos inTankPos = util.grid().at(1, 1, 3);
        BlockPos eastTankPos = util.grid().at(5, 1, 3);
        BlockPos northTankPos = util.grid().at(3, 1, 1);
        BlockPos southTankPos = util.grid().at(3, 1, 5);
        Selection machine = util.select().position(electrolyzerPos);
        Selection kinetics = util.select().position(3, 0, 3).add(util.select().position(electrolyzerPos));
        Selection inRig = util.select().fromTo(1, 1, 3, 2, 1, 3);
        Selection outRig = util.select().fromTo(4, 1, 3, 5, 1, 3).add(util.select().fromTo(3, 1, 1, 3, 1, 2))
            .add(util.select().fromTo(3, 1, 4, 3, 1, 5));
        Selection plate = util.select().position(platePos);
        ItemStack electrode = item("copper_electrode", 1);

        scene.idle(5);
        scene.world().showSection(machine, Direction.DOWN);
        scene.idle(12);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(electrolyzerPos, Direction.NORTH))
            .text("The Electrolyzer splits a fluid with electricity. A shaft from below turns it at 32 su per RPM, and it needs at least 64 RPM. It has an 8,000 mB input tank and three 4,000 mB output tanks.");
        scene.idle(150);

        scene.world().showSection(inRig, Direction.EAST);
        scene.idle(10);
        tank(scene, inTankPos, fluid("purified_brine", 4000));
        inputFluid(scene, electrolyzerPos, fluid("purified_brine", 1000));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(electrolyzerPos, Direction.WEST))
            .text("It only runs with a Copper Electrode in its one input slot. With Purified Brine in the tank and no electrode, it does nothing.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(electrolyzerPos), Pointing.DOWN, 40).rightClick().withItem(electrode);
        input(scene, electrolyzerPos, 0, electrode);
        scene.world().setKineticSpeed(kinetics, 64);
        machineState(scene, electrolyzerPos, State.RUNNING);
        scene.effects().rotationSpeedIndicator(electrolyzerPos);
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(electrolyzerPos))
            .text("A click with an electrode fits it. Each run wears it by 1, and it lasts 128 runs. At 64 RPM a run takes 200 ticks: 1,000 mB of Purified Brine split into 500 mB Chlorine, 500 mB Crude Hydrogen and 250 mB Lye.");
        scene.idle(150);

        scene.world().showSection(outRig, Direction.WEST);
        scene.world().setKineticSpeed(kinetics, 0);
        electrode.setDamageValue(1);
        input(scene, electrolyzerPos, 0, electrode);
        inputFluid(scene, electrolyzerPos, FluidStack.EMPTY);
        outputFluid(scene, electrolyzerPos, 0, fluid("chlorine", 500));
        outputFluid(scene, electrolyzerPos, 1, fluid("crude_hydrogen", 500));
        outputFluid(scene, electrolyzerPos, 2, fluid("lye", 250));
        machineState(scene, electrolyzerPos, State.IDLE);
        scene.idle(10);
        tank(scene, eastTankPos, fluid("chlorine", 500));
        tank(scene, northTankPos, fluid("crude_hydrogen", 500));
        tank(scene, southTankPos, fluid("lye", 250));
        scene.effects().indicateSuccess(electrolyzerPos);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(eastTankPos, Direction.NORTH))
            .text("Each result goes to its own output tank, and pipes can only drain those. Distilled Water splits too: 1,000 mB into 1,000 mB Crude Hydrogen and 500 mB Oxygen. Chlorine is toxic, so keep its pipes closed.");
        scene.idle(150);

        scene.world().showSection(plate, Direction.DOWN);
        scene.world().modifyBlock(platePos, state -> state.setValue(ColdPlateBlock.COLD, ColdLevel.CHILLED), false);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(platePos, Direction.NORTH))
            .text("A Cold Plate on any side at Chilled or colder makes the Electrolyzer work 1.5 times as fast.");
        scene.idle(140);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(electrolyzerPos))
            .text("The Compressed Electrolyzer runs twice as fast, 16 runs per cycle, with 8 times the tanks and 256 su per RPM. The Parallel one is a row of three cells at 96 su per RPM, and the Routed one takes electrodes in packages.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Steam Cracker ---------------------------------------------------------------------------------------------

    public static void steamCracker(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/steam_cracker", "Cracking Hydrocarbons in the Steam Cracker");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(3, 1, 3);
        BlockPos crackerPos = util.grid().at(3, 2, 3);
        BlockPos naphthaTankPos = util.grid().at(1, 2, 3);
        BlockPos waterTankPos = util.grid().at(3, 2, 1);
        BlockPos eastTankPos = util.grid().at(5, 2, 3);
        BlockPos southTankPos = util.grid().at(3, 2, 5);
        Selection burner = util.select().position(burnerPos);
        Selection cracker = util.select().position(crackerPos);
        Selection naphthaRig = util.select().fromTo(1, 2, 3, 2, 2, 3).add(util.select().position(1, 1, 3));
        Selection waterRig = util.select().fromTo(3, 2, 1, 3, 2, 2).add(util.select().position(3, 1, 1));
        Selection outRig = util.select().fromTo(4, 2, 3, 5, 2, 3).add(util.select().position(5, 1, 3))
            .add(util.select().fromTo(3, 2, 4, 3, 2, 5)).add(util.select().position(3, 1, 5));

        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(cracker, Direction.DOWN);
        scene.idle(12);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(crackerPos, Direction.NORTH))
            .text("The Steam Cracker breaks heavy hydrocarbons into light ones. It needs no shaft, only the heat of the block under it. It has two 4,000 mB input tanks, four 4,000 mB output tanks and a 9-slot item buffer.");
        scene.idle(160);

        scene.world().showSection(naphthaRig, Direction.EAST);
        scene.world().showSection(waterRig, Direction.SOUTH);
        scene.idle(10);
        tank(scene, naphthaTankPos, fluid("naphtha", 4000));
        tank(scene, waterTankPos, fluid("minecraft:water", 4000));
        scene.world().modifyBlockEntity(crackerPos, SteamCrackerBlockEntity.class, be -> {
            be.core().in[0].setFluid(fluid("naphtha", 1000));
            be.core().in[1].setFluid(fluid("minecraft:water", 200));
        });
        clientData(scene, crackerPos, SteamCrackerBlockEntity.class, tag -> {
            tag.putInt("State", ChemCore.State.NEEDS_HEAT.ordinal());
            tag.putInt("Time", 200);
            tag.putInt("HeatLevel", HeatLevel.KINDLED.ordinal());
        });
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(crackerPos, Direction.WEST))
            .text("Most recipes are Superheated. With 1,000 mB of Naphtha and 200 mB of water in and a Kindled burner below, the Cracker shows that it needs more heat, and nothing is used up.");
        scene.idle(150);

        burnerHeat(scene, burnerPos, HeatLevel.SEETHING);
        clientData(scene, crackerPos, SteamCrackerBlockEntity.class, tag -> {
            tag.putInt("State", ChemCore.State.RUNNING.ordinal());
            tag.putInt("HeatLevel", HeatLevel.SEETHING.ordinal());
            tag.putFloat("Progress", 100);
        });
        scene.effects().indicateSuccess(burnerPos);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("On a Seething burner the run takes 200 ticks. It all happens at once: the inputs are used up at the end, and only if every result fits.");
        scene.idle(100);

        scene.world().showSection(outRig, Direction.WEST);
        scene.world().modifyBlockEntity(crackerPos, SteamCrackerBlockEntity.class, be -> {
            be.core().in[0].setFluid(FluidStack.EMPTY);
            be.core().in[1].setFluid(FluidStack.EMPTY);
            be.core().out[0].setFluid(fluid("ethylene", 400));
            be.core().out[1].setFluid(fluid("propylene", 200));
            be.core().out[2].setFluid(fluid("benzene", 100));
            be.core().out[3].setFluid(fluid("fuel_gas", 100));
        });
        clientData(scene, crackerPos, SteamCrackerBlockEntity.class, tag -> {
            tag.putInt("State", ChemCore.State.IDLE.ordinal());
            tag.putFloat("Progress", 0);
        });
        tank(scene, eastTankPos, fluid("ethylene", 400));
        tank(scene, southTankPos, fluid("propylene", 200));
        scene.effects().indicateSuccess(crackerPos);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(eastTankPos, Direction.NORTH))
            .text("Naphtha makes 400 mB Ethylene, 200 mB Propylene, 100 mB Benzene and 100 mB Fuel Gas, one to each output tank, drained by pipe. Petroleum Gas alone makes 600 mB Ethylene and 200 mB Propylene. Ethylene and Propylene feed the Polymerizer.");
        scene.idle(160);

        scene.world().modifyBlockEntity(crackerPos, SteamCrackerBlockEntity.class, be -> {
            be.core().out[0].setFluid(FluidStack.EMPTY);
            be.core().out[1].setFluid(FluidStack.EMPTY);
            be.core().out[2].setFluid(FluidStack.EMPTY);
            be.core().out[3].setFluid(FluidStack.EMPTY);
            be.core().in[0].setFluid(fluid("bitumen", 1000));
        });
        tank(scene, eastTankPos, FluidStack.EMPTY);
        tank(scene, southTankPos, FluidStack.EMPTY);
        tank(scene, naphthaTankPos, fluid("bitumen", 4000));
        scene.world().setBlock(burnerPos, block("extreme_blaze_burner").defaultBlockState()
            .setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.SEETHING).setValue(ExtremeBlazeBurnerBlock.ULTRA, true), false);
        clientData(scene, crackerPos, SteamCrackerBlockEntity.class, tag -> {
            tag.putInt("State", ChemCore.State.RUNNING.ordinal());
            tag.putInt("Time", 300);
            tag.putFloat("Progress", 150);
        });
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("Bitumen is the Ultra recipe: 1,000 mB make 300 mB Diesel, 200 mB Gasoline and 1 Coke in 300 ticks, but only on an Extreme Blaze Burner. An Ultra heat source also counts as Superheated for every other recipe. The Compressed Steam Cracker works twice as fast with 8 times the tanks and 18 buffer slots.");
        scene.idle(160);
        scene.markAsFinished();
    }

    // ---- Polymerizer -----------------------------------------------------------------------------------------------

    public static void polymerizer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/polymerizer", "Making Plastics in the Polymerizer");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(3, 1, 3);
        BlockPos polymerizerPos = util.grid().at(3, 2, 3);
        BlockPos westTankPos = util.grid().at(1, 2, 3);
        BlockPos northTankPos = util.grid().at(3, 2, 1);
        Selection burner = util.select().position(burnerPos);
        Selection machine = util.select().position(polymerizerPos);
        Selection motor = util.select().position(3, 3, 3);
        Selection kinetics = util.select().position(3, 3, 3).add(util.select().position(polymerizerPos));
        Selection westRig = util.select().fromTo(1, 2, 3, 2, 2, 3).add(util.select().position(1, 1, 3));
        Selection northRig = util.select().fromTo(3, 2, 1, 3, 2, 2).add(util.select().position(3, 1, 1));

        burnerHeat(scene, burnerPos, HeatLevel.NONE);
        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(machine, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(motor, Direction.DOWN);
        scene.idle(12);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(polymerizerPos, Direction.NORTH))
            .text("The Polymerizer links gas molecules into plastics. It turns on a shaft in its top face at 12 su per RPM, and a recipe takes 200 ticks at 64 RPM. It has two 4,000 mB input tanks and a 9-slot item buffer.");
        scene.idle(150);

        scene.world().showSection(westRig, Direction.EAST);
        scene.idle(10);
        tank(scene, westTankPos, fluid("ethylene", 4000));
        scene.world().modifyBlockEntity(polymerizerPos, PolymerizerBlockEntity.class,
            be -> be.core().in[0].setFluid(fluid("ethylene", 1000)));
        scene.world().setKineticSpeed(kinetics, 64);
        scene.effects().rotationSpeedIndicator(polymerizerPos.above());
        clientData(scene, polymerizerPos, PolymerizerBlockEntity.class, tag -> {
            tag.putInt("State", ChemCore.State.RUNNING.ordinal());
            tag.putInt("Time", 200);
            tag.putFloat("Progress", 100);
        });
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(polymerizerPos, Direction.WEST))
            .text("1,000 mB of Ethylene make 4 Polyethylene Pellets. The Pellets then go to an Extruder or a Stamping Press to become Plastic Sheets and other parts.");
        scene.idle(110);

        scene.world().setKineticSpeed(kinetics, 0);
        scene.world().modifyBlockEntity(polymerizerPos, PolymerizerBlockEntity.class, be -> {
            be.core().in[0].setFluid(FluidStack.EMPTY);
            be.core().outputInv.setStackInSlot(0, item("polyethylene_pellets", 4));
        });
        clientData(scene, polymerizerPos, PolymerizerBlockEntity.class, tag -> {
            tag.putInt("State", ChemCore.State.IDLE.ordinal());
            tag.putFloat("Progress", 0);
        });
        scene.effects().indicateSuccess(polymerizerPos);
        scene.overlay().showControls(util.vector().topOf(polymerizerPos), Pointing.DOWN, 40).rightClick();
        scene.idle(60);

        scene.world().showSection(northRig, Direction.SOUTH);
        scene.idle(10);
        tank(scene, northTankPos, fluid("chlorine", 4000));
        scene.world().modifyBlockEntity(polymerizerPos, PolymerizerBlockEntity.class, be -> {
            be.core().in[0].setFluid(fluid("ethylene", 500));
            be.core().in[1].setFluid(fluid("chlorine", 500));
            be.core().outputInv.setStackInSlot(0, ItemStack.EMPTY);
        });
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(polymerizerPos, Direction.NORTH))
            .text("The second tank allows mixtures. 500 mB Ethylene and 500 mB Chlorine make 2 PVC Resin, 1,000 mB Propylene makes 3 Synthetic Rubber Blend, and an empty hand takes the buffer.");
        scene.idle(160);

        scene.world().modifyBlockEntity(polymerizerPos, PolymerizerBlockEntity.class, be -> {
            be.core().in[0].setFluid(fluid("phenol", 250));
            be.core().in[1].setFluid(fluid("formaldehyde", 250));
        });
        clientData(scene, polymerizerPos, PolymerizerBlockEntity.class, tag -> {
            tag.putInt("State", ChemCore.State.NEEDS_HEAT.ordinal());
            tag.putInt("Time", 200);
        });
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("Bakelite Resin needs heat: 250 mB Phenol and 250 mB Formaldehyde make 2, but only over a Heated burner. The cold burner under it here stalls the recipe.");
        scene.idle(130);

        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        scene.world().setKineticSpeed(kinetics, 64);
        clientData(scene, polymerizerPos, PolymerizerBlockEntity.class, tag -> {
            tag.putInt("State", ChemCore.State.RUNNING.ordinal());
            tag.putInt("HeatLevel", HeatLevel.KINDLED.ordinal());
            tag.putFloat("Progress", 80);
        });
        scene.effects().indicateSuccess(burnerPos);
        scene.idle(70);
        scene.world().setKineticSpeed(kinetics, 0);
        scene.world().modifyBlockEntity(polymerizerPos, PolymerizerBlockEntity.class, be -> {
            be.core().in[0].setFluid(FluidStack.EMPTY);
            be.core().in[1].setFluid(FluidStack.EMPTY);
            be.core().outputInv.setStackInSlot(0, item("bakelite_resin", 2));
        });
        clientData(scene, polymerizerPos, PolymerizerBlockEntity.class, tag -> {
            tag.putInt("State", ChemCore.State.IDLE.ordinal());
            tag.putFloat("Progress", 0);
        });
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(polymerizerPos))
            .text("A Cold Plate at Chilled or colder next to it adds 25 percent speed. The Compressed Polymerizer works twice as fast with 8 times the tanks, 18 buffer slots and 96 su per RPM.");
        scene.idle(160);
        scene.markAsFinished();
    }
}

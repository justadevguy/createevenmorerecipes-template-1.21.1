package com.more_recipes.even_more_recipes.fluids.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.block;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.burnerHeat;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.clientData;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.input;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.inputFluid;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.item;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.machineState;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.putItems;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.putTank;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.ChemSceneKit.tank;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.more_recipes.even_more_recipes.fluids.airintake.AirIntakeBlockEntity;
import com.more_recipes.even_more_recipes.fluids.cylinder.GasCylinderBlockEntity;
import com.more_recipes.even_more_recipes.fluids.cylinder.GasCylinders;
import com.more_recipes.even_more_recipes.fluids.horton.HortonSphereBlock;
import com.more_recipes.even_more_recipes.fluids.horton.HortonSphereBlockEntity;
import com.more_recipes.even_more_recipes.fluids.loading.FluidLoadingArmBlock;
import com.more_recipes.even_more_recipes.fluids.loading.FluidLoadingArmBlockEntity;
import com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurnerBlockEntity;
import com.more_recipes.even_more_recipes.fluids.ponder.ChemPonderTags;
import com.more_recipes.even_more_recipes.fluids.railtank.RailTankBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/**
 * The Fluid Expansion's chemistry machines, part two: the gas line (Air Intake, Gas Compressor, Gas Cylinder and Horton
 * Sphere), the Fluid Loading Arm with its Rail Tanks, and the Oxy-Hydrogen Burner. Structures:
 * {@code tools/ponder/fluids_chem.py}; text: inline literals numbered by {@code tools/gen_ponder_lang.py}. Ponder runs no
 * server logic, so contents, speeds and states are scripted by hand through {@link ChemSceneKit}. Things Ponder cannot
 * show: the Horton Sphere never joins by itself (the scene writes the states the joining would), and a train carriage
 * with bogeys is not drawn (the Rail Tanks stand on a plain track).
 */
public final class ChemGasScenes {

    private ChemGasScenes() {}

    private static final ResourceLocation TAG = ChemPonderTags.CHEMISTRY;

    /** Called from {@code ChemPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("air_intake"), id("gas_compressor"), id("compressed_gas_compressor"), id("gas_cylinder"),
                id("compressed_gas_cylinder"), id("horton_sphere"))
            .addStoryBoard("fluids_chem_gas_storage", ChemGasScenes::gasStorage, TAG);
        helper.forComponents(id("fluid_loading_arm"), id("rail_tank"), id("compressed_rail_tank"))
            .addStoryBoard("fluids_chem_loading_arm", ChemGasScenes::loadingArm, TAG);
        helper.forComponents(id("oxy_hydrogen_burner"), id("ceramic_nozzle"))
            .addStoryBoard("fluids_chem_oxy_hydrogen_burner", ChemGasScenes::oxyHydrogenBurner, TAG);
    }

    /** A Gas Cylinder item holding {@code gas}. */
    private static ItemStack cylinder(FluidStack gas) {
        ItemStack stack = new ItemStack(GasCylinders.CYLINDER_ITEM.get());
        stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(gas));
        return stack;
    }

    // ---- Air Intake, Gas Compressor, Gas Cylinder, Horton Sphere -----------------------------------------------------

    public static void gasStorage(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/gas_storage", "Compressing and Storing Gases");
        scene.configureBasePlate(0, 0, 13);
        scene.scaleSceneView(.5f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos intakePos = util.grid().at(3, 1, 2);
        BlockPos compressorPos = util.grid().at(7, 1, 2);
        BlockPos cylinderPos = util.grid().at(9, 1, 4);
        BlockPos sphereOrigin = util.grid().at(10, 1, 1);
        Selection intakeRig = util.select().position(3, 1, 3).add(util.select().position(intakePos));
        Selection intakeKinetics = util.select().position(3, 1, 3).add(util.select().position(intakePos));
        Selection pipesIn = util.select().fromTo(4, 1, 2, 6, 1, 2);
        Selection compressor = util.select().position(compressorPos);
        Selection compressorKinetics = util.select().position(7, 0, 2).add(util.select().position(compressorPos));
        Selection pipesOut = util.select().fromTo(8, 1, 2, 9, 1, 2);
        Selection cylinderRig = util.select().fromTo(9, 1, 3, 9, 1, 4);
        Selection sphere = util.select().fromTo(10, 1, 1, 11, 2, 2);

        scene.idle(5);
        scene.world().showSection(intakeRig, Direction.DOWN);
        scene.idle(12);
        scene.world().setKineticSpeed(intakeKinetics, 64);
        scene.effects().rotationSpeedIndicator(intakePos);
        clientData(scene, intakePos, AirIntakeBlockEntity.class, tag -> tag.putInt("Status", AirIntakeBlockEntity.Status.PUMPING.ordinal()));
        scene.world().modifyBlockEntity(intakePos, AirIntakeBlockEntity.class,
            be -> be.tank.setFluid(fluid("compressed_air", 4000)));
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(intakePos, Direction.NORTH))
            .text("The Air Intake pumps 500 mB of Compressed Air per second at 64 RPM, less when turned slower, for 4 su per RPM. The shaft goes in the back; its 8,000 mB tank is drained by pipes. It needs a 3 by 3 area of open air in front of its grate, or it stops.");
        scene.idle(160);

        scene.world().showSection(pipesIn, Direction.WEST);
        scene.world().showSection(compressor, Direction.DOWN);
        scene.idle(10);
        inputFluid(scene, compressorPos, fluid("compressed_air", 4000));
        input(scene, compressorPos, 0, cylinder(FluidStack.EMPTY));
        scene.world().setKineticSpeed(compressorKinetics, 16);
        machineState(scene, compressorPos, State.RUNNING);
        scene.effects().rotationSpeedIndicator(compressorPos);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(compressorPos, Direction.NORTH))
            .text("The Gas Compressor (8 su per RPM) takes any gas into its input tank. A Gas Cylinder in its slot is filled from the tank, 50 mB per tick at 16 RPM, with no recipe. Recipes turn 4,000 mB of Petroleum Gas into 1,000 mB of LPG and 4,000 mB of Carbon Dioxide into 1 Dry Ice, in 100 ticks.");
        scene.idle(160);

        input(scene, compressorPos, 0, cylinder(fluid("compressed_air", 4000)));
        inputFluid(scene, compressorPos, FluidStack.EMPTY);
        scene.world().setKineticSpeed(compressorKinetics, 0);
        machineState(scene, compressorPos, State.IDLE);
        scene.effects().indicateSuccess(compressorPos);
        scene.idle(10);
        scene.overlay().showText(130)
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(compressorPos))
            .text("A full cylinder can no longer be inserted, so a hopper or arm can take it out.");
        scene.idle(140);
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().topOf(compressorPos))
            .text("The Compressed Gas Compressor has 8 times the tanks and works twice as fast, cylinders included, for 64 su per RPM.");
        scene.idle(110);

        scene.world().showSection(pipesOut, Direction.WEST);
        scene.world().showSection(cylinderRig, Direction.NORTH);
        scene.idle(10);
        scene.world().modifyBlockEntity(cylinderPos, GasCylinderBlockEntity.class,
            be -> be.tank().setFluid(fluid("compressed_air", 2000)));
        scene.overlay().showControls(util.vector().topOf(cylinderPos), Pointing.DOWN, 40).rightClick()
            .withItem(cylinder(fluid("compressed_air", 4000)));
        scene.idle(10);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(cylinderPos, Direction.EAST))
            .text("A Gas Cylinder holds 4,000 mB of a gas and nothing else: LPG is oily, not a gas, so it is refused. Sneak-click to place it: the block takes and gives gas from every side, and keeps its contents when broken. It also plugs into the Oxy-Hydrogen Burner and Gas Lamps. The Compressed Cylinder holds 32,000 mB.");
        scene.idle(170);

        scene.world().showSection(sphere, Direction.WEST);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(sphereOrigin, Direction.NORTH))
            .text("For bulk gas, Horton Sphere blocks join into one tank: from 2 by 2 up to 3 by 3 wide, and up to 3 blocks high.");
        scene.idle(60);
        // Ponder never joins blocks by itself: write the states and data that the joining would (2 wide, 2 high).
        for (int dy = 0; dy < 2; dy++) {
            for (int dx = 0; dx < 2; dx++) {
                for (int dz = 0; dz < 2; dz++) {
                    BlockPos pos = sphereOrigin.offset(dx, dy, dz);
                    Direction facing = dx == 1 && dz == 0 ? Direction.NORTH : dx == 1 ? Direction.EAST
                        : dz == 1 ? Direction.SOUTH : Direction.WEST;
                    HortonSphereBlock.Part part = dy == 0 ? HortonSphereBlock.Part.BOTTOM : HortonSphereBlock.Part.TOP;
                    scene.world().modifyBlock(pos, state -> state.setValue(HortonSphereBlock.PART, part)
                        .setValue(HortonSphereBlock.COLUMN, HortonSphereBlock.Column.CORNER)
                        .setValue(HortonSphereBlock.FACING, facing), false);
                    if (dx == 0 && dy == 0 && dz == 0)
                        clientData(scene, pos, HortonSphereBlockEntity.class, (tag, reg) -> {
                            tag.putInt("Width", 2);
                            tag.putInt("Height", 2);
                            putTank(tag, reg, "TankContent", 8 * 64000, fluid("compressed_air", 256000));
                        });
                    else
                        clientData(scene, pos, HortonSphereBlockEntity.class,
                            tag -> tag.put("Controller", NbtUtils.writeBlockPos(sphereOrigin)));
                }
            }
        }
        scene.effects().indicateSuccess(sphereOrigin);
        scene.idle(15);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(sphereOrigin.offset(1, 1, 0), Direction.NORTH))
            .text("Every block adds 64,000 mB, so this 2 by 2 by 2 sphere holds 512,000 mB. Any block takes and gives gas, a second gas or any liquid is refused, and a comparator reads the fill. A wrench on its top or bottom face splits it again.");
        scene.idle(170);
        scene.markAsFinished();
    }

    // ---- Fluid Loading Arm and Rail Tank --------------------------------------------------------------------------------

    public static void loadingArm(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/loading_arm", "Loading and Unloading Train Tanks");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos armBottom = util.grid().at(4, 1, 5);
        BlockPos armTop = util.grid().at(4, 2, 5);
        BlockPos railA = util.grid().at(3, 1, 3);
        BlockPos railB = util.grid().at(4, 1, 3);
        BlockPos railC = util.grid().at(5, 1, 3);
        BlockPos sourcePos = util.grid().at(7, 1, 5);
        Selection tanks = util.select().fromTo(3, 1, 3, 5, 1, 3);
        Selection arm = util.select().fromTo(4, 1, 5, 4, 2, 5);
        Selection supply = util.select().fromTo(5, 1, 5, 7, 1, 5);

        scene.idle(5);
        scene.world().showSection(tanks, Direction.DOWN);
        scene.idle(12);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(railB, Direction.NORTH))
            .text("A Rail Tank is a tank car for a Create train: one block with 64,000 mB, or 512,000 mB for the Compressed one. Mounted on a train carriage it is the carriage's fluid storage, and it keeps its fluid when broken and placed again. Ponder cannot show the bogeys, so only the tanks stand on the track here.");
        scene.idle(160);

        scene.world().showSection(arm, Direction.DOWN);
        scene.world().showSection(supply, Direction.WEST);
        scene.idle(10);
        tank(scene, sourcePos, fluid("crude_oil", 8000));
        clientData(scene, armBottom, FluidLoadingArmBlockEntity.class, (tag, reg) -> putTank(tag, reg, "Tank", 8000, fluid("crude_oil", 8000)));
        scene.idle(10);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(armTop, Direction.EAST))
            .text("The Fluid Loading Arm stands beside the track, facing it. It holds 8,000 mB of any fluid, fed by pipes on every side of its base. Every 10 ticks it looks for a stopped carriage 1 to 3 blocks in front of it, 1 block either side, and moves up to 1,000 mB.");
        scene.idle(170);

        clientData(scene, armBottom, FluidLoadingArmBlockEntity.class, tag -> tag.putBoolean("Working", true));
        scene.effects().indicateSuccess(armTop);
        for (int pulse = 1; pulse <= 5; pulse++) {
            final int moved = pulse * 1000;
            scene.idle(14);
            tank(scene, sourcePos, fluid("crude_oil", 8000 - moved));
            final int railAmount = moved;
            scene.world().modifyBlockEntity(railA, RailTankBlockEntity.class, be -> be.tank().setFluid(fluid("crude_oil", railAmount)));
            clientData(scene, armBottom, FluidLoadingArmBlockEntity.class, (tag, reg) -> {
                putTank(tag, reg, "Tank", 8000, fluid("crude_oil", 8000 - railAmount));
                tag.putInt("LastMoved", 1000);
            });
        }
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(armBottom, Direction.WEST))
            .text("In LOAD mode it fills the carriage from its tank, 1,000 mB per pulse, exactly as much as fits. A fluid the carriage cannot take, or a carriage that is moving, is left alone.");
        scene.idle(160);
        clientData(scene, armBottom, FluidLoadingArmBlockEntity.class, tag -> tag.putBoolean("Working", false));

        scene.overlay().showControls(util.vector().topOf(armTop), Pointing.DOWN, 40).rightClick()
            .withItem(AllItems.WRENCH.asStack());
        scene.world().modifyBlock(armBottom, state -> state.setValue(FluidLoadingArmBlock.MODE, FluidLoadingArmBlock.Mode.UNLOAD), false);
        scene.world().modifyBlock(armTop, state -> state.setValue(FluidLoadingArmBlock.MODE, FluidLoadingArmBlock.Mode.UNLOAD), false);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(armTop))
            .text("A wrench flips the mode to UNLOAD on both parts. Now it pulls from the carriage into its own tank, asking for the fluid its tank holds, or for whatever the carriage offers first when it is empty. A different fluid is refused.");
        scene.idle(160);

        clientData(scene, armBottom, FluidLoadingArmBlockEntity.class, tag -> tag.putBoolean("Working", true));
        for (int pulse = 1; pulse <= 5; pulse++) {
            final int left = 5000 - pulse * 1000;
            scene.idle(14);
            scene.world().modifyBlockEntity(railA, RailTankBlockEntity.class, be -> be.tank().setFluid(fluid("crude_oil", left)));
            clientData(scene, armBottom, FluidLoadingArmBlockEntity.class, (tag, reg) -> {
                putTank(tag, reg, "Tank", 8000, fluid("crude_oil", 3000 + (5000 - left)));
                tag.putInt("LastMoved", 1000);
            });
            tank(scene, sourcePos, fluid("crude_oil", 3000 + (5000 - left)));
        }
        clientData(scene, armBottom, FluidLoadingArmBlockEntity.class, tag -> tag.putBoolean("Working", false));
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(sourcePos, Direction.NORTH))
            .text("The tank then drains by pipe. A comparator reads the arm's tank fill from either part, goggles show the mode and the last amount moved, and a sneaking wrench click takes the whole arm down. Its contents are not kept.");
        scene.idle(160);
        scene.markAsFinished();
    }

    // ---- Oxy-Hydrogen Burner ----------------------------------------------------------------------------------------------

    public static void oxyHydrogenBurner(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/oxy_hydrogen_burner", "Ultra Heat from the Oxy-Hydrogen Burner");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(3, 1, 3);
        BlockPos basinPos = util.grid().at(3, 2, 3);
        BlockPos hydrogenTankPos = util.grid().at(3, 1, 1);
        BlockPos oxygenTankPos = util.grid().at(3, 1, 5);
        BlockPos depotA = util.grid().at(4, 0, 3);
        BlockPos depotB = util.grid().at(5, 0, 3);
        Selection burner = util.select().position(burnerPos);
        Selection basin = util.select().position(basinPos);
        Selection hydrogenRig = util.select().fromTo(3, 1, 1, 3, 1, 2);
        Selection oxygenRig = util.select().fromTo(3, 1, 4, 3, 1, 5);
        Selection fan = util.select().fromTo(0, 1, 3, 1, 1, 3);
        Selection fanKinetics = util.select().fromTo(0, 1, 3, 1, 1, 3);
        Selection depots = util.select().fromTo(4, 0, 3, 5, 0, 3);
        ItemStack hydrogenCylinder = cylinder(fluid("dry_hydrogen", 4000));
        ItemStack nozzle = item("ceramic_nozzle", 1);

        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(12);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("The Oxy-Hydrogen Burner is the Steel tier's Ultra heat source. It burns Dry Hydrogen with Liquid Oxygen. It has two 4,000 mB fill-only tanks, two slots for Gas Cylinders or Steel Canisters, and two slots for Ceramic Nozzles.");
        scene.idle(160);

        scene.world().showSection(hydrogenRig, Direction.SOUTH);
        scene.world().showSection(oxygenRig, Direction.NORTH);
        scene.idle(10);
        tank(scene, hydrogenTankPos, fluid("dry_hydrogen", 4000));
        tank(scene, oxygenTankPos, fluid("liquid_oxygen", 4000));
        clientData(scene, burnerPos, OxyBurnerBlockEntity.class, (tag, reg) -> {
            putTank(tag, reg, "Hydrogen", 4000, fluid("dry_hydrogen", 2000));
            putTank(tag, reg, "Oxygen", 4000, fluid("liquid_oxygen", 2000));
        });
        scene.overlay().showControls(util.vector().topOf(burnerPos), Pointing.DOWN, 40).rightClick().withItem(hydrogenCylinder);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(burnerPos, Direction.WEST))
            .text("Pipe the two fluids in, or click a filled cylinder into a slot: it refills the matching tank at 100 mB every 10 ticks. An empty hand takes the last cylinder or nozzle back. Pipes and hoppers can only put things in.");
        scene.idle(160);

        scene.overlay().showControls(util.vector().topOf(burnerPos), Pointing.DOWN, 40).rightClick().withItem(nozzle);
        clientData(scene, burnerPos, OxyBurnerBlockEntity.class, (tag, reg) -> putItems(tag, reg, "Nozzles", 2, nozzle, nozzle));
        scene.world().modifyBlock(burnerPos, state -> state
            .setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.SEETHING).setValue(ExtremeBlazeBurnerBlock.ULTRA, true), false);
        scene.effects().indicateSuccess(burnerPos);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.EAST))
            .text("It lights only with both nozzles in, fuel in both tanks and no redstone signal. A burn of 40 mB Dry Hydrogen and 5 mB Liquid Oxygen is paid when it starts and lasts 20 ticks, with a blue flame and light 13.");
        scene.idle(160);

        scene.world().showSection(basin, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(basinPos, Direction.WEST))
            .text("Lit, it counts as Seething and Ultra: a Basin above it, an Autoclave, a Pressure Forge, a Distillation Column or a Steam Cracker next to it all see Ultra heat, the same as from an Extreme Blaze Burner.");
        scene.idle(160);

        scene.world().showSection(fan, Direction.EAST);
        scene.world().showSection(depots, Direction.WEST);
        scene.idle(10);
        scene.world().modifyBlockEntityNBT(util.select().position(depotA), DepotBlockEntity.class,
            nbt -> nbt.put("HeldItem", new TransportedItemStack(item("blazesteel_blend", 1))
                .serializeNBT(scene.world().getHolderLookupProvider())));
        scene.world().setKineticSpeed(fanKinetics, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(1, 1, 3));
        scene.idle(60);
        scene.world().modifyBlockEntityNBT(util.select().position(depotA), DepotBlockEntity.class,
            nbt -> nbt.remove("HeldItem"));
        scene.world().modifyBlockEntityNBT(util.select().position(depotB), DepotBlockEntity.class,
            nbt -> nbt.put("HeldItem", new TransportedItemStack(item("blazesteel_ingot", 4))
                .serializeNBT(scene.world().getHolderLookupProvider())));
        scene.effects().indicateSuccess(depotB);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(depotB, Direction.UP))
            .text("It is also a Bulk Fluxing catalyst: an Encased Fan blowing through it turns a Blazesteel Blend into 4 Blazesteel Ingots. Fluxing needs Ultra heat, and this is the one fuel-fed way to get it.");
        scene.idle(160);

        clientData(scene, burnerPos, OxyBurnerBlockEntity.class, tag -> tag.putBoolean("Powered", true));
        scene.world().modifyBlock(burnerPos, state -> state
            .setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE).setValue(ExtremeBlazeBurnerBlock.ULTRA, false), false);
        scene.effects().indicateRedstone(burnerPos);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("A redstone signal puts it out, and it also goes out when a nozzle is missing or a tank runs dry. Each nozzle wears 1 of its 64 durability per 100 lit ticks and breaks when worn out, so keep spares.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.EAST))
            .text("Unlike the Extreme Blaze Burner it gives no heat to boilers: it is for machines and Bulk Fluxing only.");
        scene.idle(140);
        scene.markAsFinished();
    }
}

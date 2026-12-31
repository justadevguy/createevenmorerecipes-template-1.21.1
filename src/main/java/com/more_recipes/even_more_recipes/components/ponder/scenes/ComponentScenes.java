package com.more_recipes.even_more_recipes.components.ponder.scenes;

import static com.more_recipes.even_more_recipes.bitsbobs.ponder.scenes.BitsSceneKit.input;
import static com.more_recipes.even_more_recipes.bitsbobs.ponder.scenes.BitsSceneKit.machineState;
import static com.more_recipes.even_more_recipes.bitsbobs.ponder.scenes.BitsSceneKit.output;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.bitsbobs.BitsMachineBlockEntity;
import com.more_recipes.even_more_recipes.components.Components;
import com.more_recipes.even_more_recipes.components.gadgets.ComponentGadgets;
import com.more_recipes.even_more_recipes.components.ponder.ComponentsPonderTags;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgrades;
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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/**
 * The Small Items (components) scenes. Structures: {@code tools/ponder/components.py}; text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py} (every {@code .text(...)} sits in its scene method). Ponder runs no server logic, so the
 * machines are scripted by hand (contents, filter and state) and the other machines are shown by swapping the block.
 */
public final class ComponentScenes {

    private ComponentScenes() {}

    private static ItemStack part(String id, int count) {
        return new ItemStack(Components.ITEMS.get(id).get(), count);
    }

    private static ItemStack mod(String id, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", id)), count);
    }

    private static net.minecraft.world.level.block.state.BlockState machine(String id) {
        return Components.MACHINES.get(id).block().get().defaultBlockState();
    }

    /** Called from {@code ComponentsPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("component_assembler"), id("precision_assembler"), id("vacuum_sealer"), id("photonics_bench"),
                id("compressed_component_assembler"), id("compressed_precision_assembler"), id("compressed_vacuum_sealer"),
                id("compressed_photonics_bench"))
            .addStoryBoard("components/component_machines", ComponentScenes::componentMachines,
                AllCreatePonderTags.KINETIC_APPLIANCES, ComponentsPonderTags.COMPONENTS);
        helper.forComponents(id("multimeter"), id("infrared_thermometer"), id("pressure_probe"), id("laser_rangefinder"),
                id("gyro_compass"))
            .addStoryBoard("components/handheld_readers", ComponentScenes::handheldReaders, ComponentsPonderTags.COMPONENTS);
        helper.forComponents(id("servo_kit"), id("precision_servo_kit"), id("governor_kit"), id("precision_governor_kit"))
            .addStoryBoard("components/servo_governor_kits", ComponentScenes::servoGovernorKits, ComponentsPonderTags.COMPONENTS);
    }

    public static void componentMachines(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("components/component_machines", "Making Components");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos pos = util.grid().at(2, 2, 2);
        Selection shaft = util.select().position(2, 1, 2);
        Selection machine = util.select().position(pos);
        Selection drive = util.select().fromTo(2, 0, 2, 2, 2, 2);
        Vec3 top = util.vector().topOf(pos);

        scene.idle(5);
        scene.world().showSection(shaft, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(machine, Direction.DOWN);
        scene.world().setKineticSpeed(drive, 16);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(2, 1, 2)))
            .text("Four machines make the small parts of electronics, here the Component Assembler. Each is turned by a shaft from below and has 4 input slots and 4 output slots, so a recipe takes up to four different inputs.");
        scene.idle(140);

        scene.overlay().showControls(top, Pointing.DOWN, 30).rightClick().withItem(mod("carbon_black", 1));
        scene.idle(10);
        input(scene, pos, 0, mod("carbon_black", 1));
        input(scene, pos, 1, new ItemStack(Items.CLAY_BALL));
        input(scene, pos, 2, mod("copper_wire", 2));
        scene.overlay().showFilterSlotInput(top, Direction.UP, 70);
        scene.idle(10);
        scene.world().setFilterData(machine, BitsMachineBlockEntity.class, part("resistor", 1));
        machineState(scene, pos, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(top)
            .text("The filter on top picks the part. With a Resistor in it, 1 Carbon Black, 1 Clay Ball and 2 Copper Wire make 8 Resistors in 40 ticks at 16 RPM. It also makes capacitors, coils, magnets, fuses, bare PCBs and simple mechanical parts.");
        scene.idle(140);
        for (int slot = 0; slot < 3; slot++)
            input(scene, pos, slot, ItemStack.EMPTY);
        output(scene, pos, 0, part("resistor", 8));
        machineState(scene, pos, State.IDLE);
        scene.effects().indicateSuccess(pos);
        scene.idle(20);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(top)
            .text("Components are machine-only: nothing else makes them and nothing turns them back into metal. They are required in new recipes only, such as the machines, handheld readers and kits of this update. Stress is 6 units per RPM.");
        scene.idle(150);

        output(scene, pos, 0, ItemStack.EMPTY);
        scene.world().setBlock(pos, machine("precision_assembler"), true);
        scene.world().setKineticSpeed(drive, 16);
        input(scene, pos, 0, part("bare_pcb", 1));
        input(scene, pos, 1, part("resistor", 4));
        input(scene, pos, 2, part("transistor", 2));
        machineState(scene, pos, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(top)
            .text("The Precision Assembler (10 stress units per RPM, built with a Thermal Mechanism) makes the active parts, then the drive parts built from them: diodes, transistors, LEDs, relays, Circuit Boards, planetary gear sets and servo and stepper motors. It also makes the industrial-grade and sensor parts.");
        scene.idle(140);
        for (int slot = 0; slot < 3; slot++)
            input(scene, pos, slot, ItemStack.EMPTY);
        output(scene, pos, 0, part("circuit_board", 1));
        machineState(scene, pos, State.IDLE);
        scene.effects().indicateSuccess(pos);
        scene.idle(30);

        output(scene, pos, 0, ItemStack.EMPTY);
        scene.world().setBlock(pos, machine("vacuum_sealer"), true);
        scene.world().setKineticSpeed(drive, 16);
        input(scene, pos, 0, part("diaphragm", 1));
        machineState(scene, pos, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(top)
            .text("The Vacuum Sealer (8 stress units per RPM, built with a Thermal Mechanism) seals the fluid and heat parts: check valves, diaphragms, nozzle tips, impellers, filter elements, heating elements and pressure sensors.");
        scene.idle(140);
        input(scene, pos, 0, ItemStack.EMPTY);
        machineState(scene, pos, State.IDLE);
        scene.idle(10);

        scene.world().setBlock(pos, machine("photonics_bench"), true);
        scene.world().setKineticSpeed(drive, 16);
        machineState(scene, pos, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(top)
            .text("The Photonics Bench (12 stress units per RPM) is the Titanium machine: it needs titanium plates, a Thermal Mechanism, a Microchip, a Logic Chip and an Optic Lens to build. It makes mirrors, photodiodes, laser diodes, beam splitters and fibre optic strands, and the precision-grade parts.");
        scene.idle(140);
        machineState(scene, pos, State.IDLE);

        scene.world().setBlock(pos, machine("compressed_component_assembler"), true);
        scene.world().setKineticSpeed(drive, 32);
        input(scene, pos, 0, mod("carbon_black", 16));
        input(scene, pos, 1, new ItemStack(Items.CLAY_BALL, 16));
        input(scene, pos, 2, mod("copper_wire", 32));
        machineState(scene, pos, State.RUNNING);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(top)
            .text("Each machine has a Compressed twin, built from the base machine, 2 Titanium Sheet Blocks, 4 Circuit Boards, a Thermal Mechanism and a Servo Motor. It makes the same recipes at twice the speed, up to 16 runs per cycle, with 12 output slots, for 8 times the stress: 48 units per RPM for the Compressed Component Assembler.");
        scene.idle(150);
        for (int slot = 0; slot < 3; slot++)
            input(scene, pos, slot, ItemStack.EMPTY);
        for (int slot = 0; slot < 4; slot++)
            output(scene, pos, slot, part("resistor", 64));
        machineState(scene, pos, State.IDLE);
        scene.effects().indicateSuccess(pos);
        scene.idle(30);
        scene.markAsFinished();
    }

    public static void handheldReaders(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("components/handheld_readers", "Handheld Readers");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos pos = util.grid().at(2, 1, 2);
        Selection machine = util.select().position(pos);
        Selection drive = util.select().position(2, 0, 2).add(machine);
        Vec3 face = util.vector().blockSurface(pos, Direction.WEST);

        scene.idle(5);
        scene.world().showSection(machine, Direction.DOWN);
        scene.world().setKineticSpeed(drive, 16);
        scene.idle(15);

        scene.overlay().showControls(face, Pointing.RIGHT, 40).rightClick().withItem(ComponentGadgets.MULTIMETER.toStack());
        scene.idle(10);
        scene.effects().indicateSuccess(pos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(face)
            .text("The Multimeter reads any block you right-click without goggles: its speed, the stress it adds or provides, how loaded its network is, fluids, burner heat and redstone signal. The answer arrives in chat, to you alone.");
        scene.idle(140);

        scene.overlay().showControls(face, Pointing.RIGHT, 40).rightClick().withItem(ComponentGadgets.INFRARED_THERMOMETER.toStack());
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pos))
            .text("The Infrared Thermometer reads a temperature in degrees C: a Foundry furnace's real temperature and its target, a Blaze Burner's heat and cold sources. The Pressure Probe reads a tank's fluid and fill, or a pipe's pressure.");
        scene.idle(140);

        scene.overlay().showControls(face, Pointing.RIGHT, 40).rightClick().withItem(ComponentGadgets.LASER_RANGEFINDER.toStack());
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(face)
            .text("The Laser Rangefinder gives the distance to a block. Sneak-click a block to mark it, and later readings also give the distance from the mark.");
        scene.idle(140);

        scene.overlay().showControls(face, Pointing.RIGHT, 40).rightClick().withItem(ComponentGadgets.GYRO_COMPASS.toStack());
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(pos))
            .text("The Gyro Compass gives your heading, pitch and height above the sea. On a block of a Sable sub-level it gives that ship's heading, tilt and speed; without Sable it shows the world heading.");
        scene.idle(140);
        scene.markAsFinished();
    }

    public static void servoGovernorKits(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("components/servo_governor_kits", "Servo and Governor Kits");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos pos = util.grid().at(2, 1, 2);
        Selection machine = util.select().position(pos);
        Selection drive = util.select().position(2, 0, 2).add(machine);
        Vec3 face = util.vector().blockSurface(pos, Direction.WEST);

        scene.idle(5);
        scene.world().showSection(machine, Direction.DOWN);
        scene.world().setKineticSpeed(drive, 16);
        scene.idle(15);

        scene.overlay().showControls(face, Pointing.RIGHT, 40).rightClick().withItem(MachineUpgrades.SERVO_KIT.toStack());
        scene.idle(10);
        scene.effects().indicateSuccess(pos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(face)
            .text("Both kits are fitted like every upgrade, by right-clicking a Workshop machine. The Servo Kit lowers the machine's minimum RPM to half, for 15%% more stress. The Precision Servo Kit lowers it to a quarter, for 10%% more.");
        scene.idle(140);

        scene.overlay().showControls(face, Pointing.RIGHT, 40).rightClick().withItem(MachineUpgrades.GOVERNOR_KIT.toStack());
        scene.idle(10);
        machineState(scene, pos, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(pos))
            .text("The Governor Kit caps the speed a machine makes progress at: 64 RPM however fast the shaft turns, for 35%% less stress. The Precision Governor Kit caps it at 128 RPM for half the stress.");
        scene.idle(140);

        machineState(scene, pos, State.IDLE);
        scene.overlay().showText(130)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(face)
            .text("Each kind of upgrade has its own slot, so a Servo Kit and a Governor Kit fit together on a Compressed machine. Sneak and click with an empty hand to take the last upgrade back out.");
        scene.idle(140);
        scene.markAsFinished();
    }
}

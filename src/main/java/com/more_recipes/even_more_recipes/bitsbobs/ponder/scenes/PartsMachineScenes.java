package com.more_recipes.even_more_recipes.bitsbobs.ponder.scenes;

import static com.more_recipes.even_more_recipes.bitsbobs.ponder.scenes.BitsSceneKit.input;
import static com.more_recipes.even_more_recipes.bitsbobs.ponder.scenes.BitsSceneKit.machineState;
import static com.more_recipes.even_more_recipes.bitsbobs.ponder.scenes.BitsSceneKit.output;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.bitsbobs.BitsBobs;
import com.more_recipes.even_more_recipes.bitsbobs.BitsMachineBlockEntity;
import com.more_recipes.even_more_recipes.bitsbobs.ponder.BitsBobsPonderTags;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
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
import net.minecraft.world.phys.Vec3;

/**
 * The Bits & Bobs part machines and machine upgrades. Structures: {@code tools/ponder/bitsbobs.py}
 * ({@code ponder/bitsbobs/parts_machines.nbt}, {@code machine_upgrades.nbt}); text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. Ponder runs no server logic, so the machines are scripted by hand (contents, filter
 * and state set from here); the other machines are shown by swapping the block, as the Coil Winder scene does for its
 * Compressed twin.
 */
public final class PartsMachineScenes {

    private PartsMachineScenes() {}

    private static ItemStack part(String id, int count) {
        return new ItemStack(BitsBobs.PARTS.get(id).get(), count);
    }

    private static net.minecraft.world.level.block.state.BlockState machine(String id) {
        return BitsBobs.MACHINES.get(id).block().get().defaultBlockState();
    }

    /** Called from {@code BitsBobsPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("washer_punch"), id("cold_header"), id("thread_roller"), id("wire_former"),
                id("gear_shaper"), id("ring_roller"), id("bearing_assembler"), id("micro_moulder"), id("kitting_bench"),
                id("plating_barrel"), id("riveting_station"),
                id("compressed_washer_punch"), id("compressed_cold_header"), id("compressed_thread_roller"),
                id("compressed_wire_former"), id("compressed_gear_shaper"), id("compressed_ring_roller"),
                id("compressed_bearing_assembler"))
            .addStoryBoard("bitsbobs/parts_machines", PartsMachineScenes::partsMachines,
                AllCreatePonderTags.KINETIC_APPLIANCES, BitsBobsPonderTags.BITS_BOBS);
        helper.forComponents(id("roller_bearing_kit"), id("worm_gearset"), id("seal_kit"))
            .addStoryBoard("bitsbobs/machine_upgrades", PartsMachineScenes::machineUpgrades, BitsBobsPonderTags.BITS_BOBS);
    }

    public static void partsMachines(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("bitsbobs/parts_machines", "Making Small Parts");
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
            .text("Seven machines make small metal parts: Washer Punch, Cold Header, Thread Roller, Wire Former, Gear Shaper, Ring Roller and Bearing Assembler, shown here as a Cold Header. Each is turned by a shaft from below and has 2 input slots and 6 output slots.");
        scene.idle(140);
        scene.overlay().showText(130)
            .placeNearTarget()
            .pointAt(top)
            .text("Stress units per RPM: Washer Punch 4, Cold Header 8, Thread Roller 8, Wire Former 6, Gear Shaper 12, Ring Roller 10, Bearing Assembler 12. Recipe times are counted at 16 RPM.");
        scene.idle(140);

        scene.overlay().showControls(top, Pointing.DOWN, 30).rightClick().withItem(new ItemStack(Items.IRON_INGOT));
        scene.idle(10);
        input(scene, pos, 0, new ItemStack(Items.IRON_INGOT));
        scene.overlay().showFilterSlotInput(top, Direction.UP, 70);
        scene.idle(10);
        scene.overlay().showControls(top, Pointing.DOWN, 30).rightClick().withItem(part("iron_screw", 1));
        scene.idle(10);
        scene.world().setFilterData(machine, BitsMachineBlockEntity.class, part("iron_screw", 1));
        machineState(scene, pos, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(top)
            .text("One ingot can make several kinds of part, so the filter on top picks the part. With an Iron Screw in it, an Iron Ingot is cold headed into 21 Iron Screws in 60 ticks. With no filter, the first matching recipe by id runs.");
        scene.idle(140);

        input(scene, pos, 0, ItemStack.EMPTY);
        output(scene, pos, 0, part("iron_screw", 21));
        machineState(scene, pos, State.IDLE);
        scene.effects().indicateSuccess(pos);
        scene.idle(20);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(top)
            .text("These parts are machine-only: nothing else makes them, and nothing turns them back into metal. Every part comes in eight metals: iron, brass, bronze, cast iron, steel, stainless steel, titanium and carbon steel.");
        scene.idle(150);

        // Kitting Bench: packs.
        output(scene, pos, 0, ItemStack.EMPTY);
        scene.world().setBlock(pos, machine("kitting_bench"), true);
        scene.world().setKineticSpeed(drive, 16);
        input(scene, pos, 0, part("iron_washer", 4));
        input(scene, pos, 1, part("iron_screw", 4));
        input(scene, pos, 2, part("iron_hex_nut", 4));
        machineState(scene, pos, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(top)
            .text("The Kitting Bench (4 stress units per RPM) packs parts into Fastener, Bearing, Seal and Drive Packs, in a standard and a Heavy version of each. The Micro Moulder (6) moulds the soft parts: O-Rings, Grommets, Nylon Washers and Cable Ties.");
        scene.idle(140);
        for (int slot = 0; slot < 3; slot++)
            input(scene, pos, slot, ItemStack.EMPTY);
        output(scene, pos, 0, new ItemStack(BitsBobs.PACKS.get("fastener_pack").get()));
        machineState(scene, pos, State.IDLE);
        scene.effects().indicateSuccess(pos);
        scene.idle(30);

        // Plating Barrel.
        output(scene, pos, 0, ItemStack.EMPTY);
        scene.world().setBlock(pos, machine("plating_barrel"), true);
        scene.world().setKineticSpeed(drive, 16);
        input(scene, pos, 0, part("steel_ferrule", 8));
        input(scene, pos, 1, new ItemStack(AllItems.ZINC_NUGGET.get()));
        machineState(scene, pos, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(top)
            .text("The Plating Barrel (6 stress units per RPM) makes plated parts: 8 parts and 1 Zinc Nugget give 8 plated parts. A plated Ferrule or Collar right-clicked on a pipe or tank armours it against corrosion.");
        scene.idle(140);
        ItemStack plated = part("steel_ferrule", 8);
        plated.set(BitsBobs.PLATED.get(), true);
        input(scene, pos, 0, ItemStack.EMPTY);
        input(scene, pos, 1, ItemStack.EMPTY);
        output(scene, pos, 0, plated);
        machineState(scene, pos, State.IDLE);
        scene.effects().indicateSuccess(pos);
        scene.idle(30);

        // Riveting Station.
        output(scene, pos, 0, ItemStack.EMPTY);
        scene.world().setBlock(pos, machine("riveting_station"), true);
        scene.world().setKineticSpeed(drive, 16);
        input(scene, pos, 0, new ItemStack(CreateEvenMoreRecipes.STEEL_SHEET.get(), 4));
        input(scene, pos, 1, part("steel_blind_rivet", 8));
        machineState(scene, pos, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(top)
            .text("The Riveting Station (8 stress units per RPM) builds parts into components: 4 Steel Plates and 8 Steel Blind Rivets make 4 Riveted Tank Plates. It also makes Reinforced Frames.");
        scene.idle(140);
        input(scene, pos, 0, ItemStack.EMPTY);
        input(scene, pos, 1, ItemStack.EMPTY);
        output(scene, pos, 0, new ItemStack(BitsBobs.RIVETED.get("riveted_tank_plate").get(), 4));
        machineState(scene, pos, State.IDLE);
        scene.effects().indicateSuccess(pos);
        scene.idle(30);

        // Compressed twin.
        output(scene, pos, 0, ItemStack.EMPTY);
        scene.world().setBlock(pos, machine("compressed_cold_header"), true);
        scene.world().setKineticSpeed(drive, 32);
        input(scene, pos, 0, new ItemStack(Items.IRON_INGOT, 16));
        machineState(scene, pos, State.RUNNING);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(top)
            .text("The seven part machines have Compressed twins that make the same recipes at twice the speed, up to 16 runs per cycle, with 12 output slots. They need 8 times the stress: 64 units per RPM for the Compressed Cold Header.");
        scene.idle(150);
        input(scene, pos, 0, ItemStack.EMPTY);
        for (int slot = 0; slot < 5; slot++)
            output(scene, pos, slot, part("iron_screw", 64));
        output(scene, pos, 5, part("iron_screw", 16));
        machineState(scene, pos, State.IDLE);
        scene.effects().indicateSuccess(pos);
        scene.idle(30);
        scene.markAsFinished();
    }

    public static void machineUpgrades(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("bitsbobs/machine_upgrades", "Bits & Bobs Machine Upgrades");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos pos = util.grid().at(2, 1, 2);
        Selection machine = util.select().position(pos);
        Selection drive = util.select().position(2, 0, 2).add(machine);

        scene.idle(5);
        scene.world().showSection(machine, Direction.DOWN);
        scene.world().setKineticSpeed(drive, 16);
        scene.idle(15);

        scene.overlay().showControls(util.vector().blockSurface(pos, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .withItem(BitsBobs.ROLLER_BEARING_KIT.toStack());
        scene.idle(10);
        scene.effects().indicateSuccess(pos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(pos, Direction.WEST))
            .text("Three more upgrades are fitted like every upgrade, by right-clicking a Workshop machine, here a Cold Header. The Roller Bearing Kit is a bearing upgrade: 40%% less stress, so the machine's 8 units per RPM become 4.8.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().blockSurface(pos, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .withItem(BitsBobs.WORM_GEARSET.toStack());
        scene.idle(10);
        machineState(scene, pos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(pos))
            .text("The Worm Gearset is a gearset upgrade: the machine works 1.75 times as fast for only 5%% more stress.");
        scene.idle(130);

        machineState(scene, pos, State.IDLE);
        scene.overlay().showControls(util.vector().blockSurface(pos, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .withItem(BitsBobs.SEAL_KIT.toStack());
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(pos))
            .text("The Seal Kit is a new kind of upgrade: a machine with it draws no stress at all while it has nothing to do, and works normally as soon as it has a recipe.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(pos, Direction.WEST))
            .text("A machine holds one upgrade, a Compressed machine two of different kinds. Sneak and click with an empty hand to take the last one back out.");
        scene.idle(140);
        scene.markAsFinished();
    }
}

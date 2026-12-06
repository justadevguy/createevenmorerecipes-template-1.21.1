package com.more_recipes.even_more_recipes.hardware.ponder.scenes;

import static com.more_recipes.even_more_recipes.hardware.ponder.scenes.HardwareSceneKit.input;
import static com.more_recipes.even_more_recipes.hardware.ponder.scenes.HardwareSceneKit.machineState;
import static com.more_recipes.even_more_recipes.hardware.ponder.scenes.HardwareSceneKit.output;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.hardware.Hardware;
import com.more_recipes.even_more_recipes.hardware.coil.CoilWinders;
import com.more_recipes.even_more_recipes.hardware.ponder.HardwarePonderTags;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammers;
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

/**
 * The Hardware update's Coil Winder scene. Structure: {@code tools/ponder/hardware_coil.py}
 * ({@code ponder/hardware/coil_winder.nbt}); text: inline literals numbered by {@code tools/gen_ponder_lang.py}.
 * Ponder runs no server logic, so the machine is scripted by hand (contents and state set from here).
 */
public final class CoilWinderScenes {

    private CoilWinderScenes() {}

    /** Called from {@code HardwarePonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("coil_winder"), id("compressed_coil_winder"), id("parallel_coil_winder"),
            id("routed_coil_winder"))
            .addStoryBoard("hardware/coil_winder", CoilWinderScenes::coilWinder,
                AllCreatePonderTags.KINETIC_APPLIANCES, HardwarePonderTags.HARDWARE);
    }

    public static void coilWinder(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("hardware/coil_winder", "Winding Wire and Springs");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos winderPos = util.grid().at(2, 2, 2);
        BlockPos depotPos = util.grid().at(4, 2, 2);
        Selection shaft = util.select().position(2, 1, 2);
        Selection winder = util.select().position(winderPos);
        Selection drive = util.select().fromTo(2, 0, 2, 2, 2, 2);
        Selection feedFunnel = util.select().position(1, 2, 2);
        Selection outFunnel = util.select().fromTo(3, 1, 2, 4, 2, 2);

        scene.idle(5);
        scene.world().showSection(shaft, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(winder, Direction.DOWN);
        scene.world().setKineticSpeed(drive, 16);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(2, 1, 2)))
            .text("The Coil Winder is turned by a shaft from below and needs 8 stress units per RPM. It winds wire and springs, with no tank, Hob or filter to set up. Recipe times are counted at 16 RPM.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(winderPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.COPPER_INGOT));
        scene.idle(10);
        input(scene, winderPos, 0, new ItemStack(Items.COPPER_INGOT));
        machineState(scene, winderPos, State.RUNNING);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(winderPos))
            .text("One Copper Ingot is wound into 8 Copper Wire in 80 ticks at 16 RPM, twice what the Trip Hammer gets from a Copper Sheet. Gold Wire works the same way.");
        scene.idle(120);

        input(scene, winderPos, 0, ItemStack.EMPTY);
        output(scene, winderPos, 0, Hardware.COPPER_WIRE.toStack(8));
        machineState(scene, winderPos, State.IDLE);
        scene.effects().indicateSuccess(winderPos);
        scene.idle(20);

        scene.overlay().showControls(util.vector().topOf(winderPos), Pointing.DOWN, 30).rightClick()
            .withItem(TripHammers.IRON_ROD.toStack(2));
        scene.idle(10);
        output(scene, winderPos, 0, ItemStack.EMPTY);
        input(scene, winderPos, 0, TripHammers.IRON_ROD.toStack(2));
        machineState(scene, winderPos, State.RUNNING);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(winderPos))
            .text("Springs come from rods and wire: two Iron Rods make 4 Iron Springs in 100 ticks. Steel Springs are wound from Steel Wire.");
        scene.idle(120);

        input(scene, winderPos, 0, ItemStack.EMPTY);
        output(scene, winderPos, 0, Hardware.IRON_SPRING.toStack(4));
        machineState(scene, winderPos, State.IDLE);
        scene.effects().indicateSuccess(winderPos);
        scene.idle(30);

        scene.world().showSection(feedFunnel, Direction.EAST);
        scene.world().showSection(outFunnel, Direction.WEST);
        scene.idle(15);
        output(scene, winderPos, 0, ItemStack.EMPTY);
        scene.world().flapFunnel(util.grid().at(3, 2, 2), true);
        scene.world().createItemOnBeltLike(depotPos, Direction.WEST, Hardware.IRON_SPRING.toStack(4));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(3, 2, 2), Direction.UP))
            .text("An extracting funnel takes the finished wire and springs out of the 6 output slots, and an inserting funnel, a chute or an arm fills the 4 input slots. Production Ports work too.");
        scene.idle(130);

        scene.world().setBlock(winderPos, CoilWinders.COMPRESSED_COIL_WINDER.block().get().defaultBlockState(), true);
        scene.world().setKineticSpeed(drive, 32);
        input(scene, winderPos, 0, new ItemStack(Items.COPPER_INGOT, 16));
        machineState(scene, winderPos, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(winderPos))
            .text("The Compressed Coil Winder winds twice as fast and runs up to 16 recipes in one cycle: 16 Copper Ingots become 128 Copper Wire in one go. It needs 64 stress units per RPM.");
        scene.idle(140);
        input(scene, winderPos, 0, ItemStack.EMPTY);
        output(scene, winderPos, 0, Hardware.COPPER_WIRE.toStack(64));
        output(scene, winderPos, 1, Hardware.COPPER_WIRE.toStack(64));
        machineState(scene, winderPos, State.IDLE);
        scene.effects().indicateSuccess(winderPos);
        scene.idle(30);
        scene.markAsFinished();
    }
}

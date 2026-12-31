package com.more_recipes.even_more_recipes.hardware.ponder.scenes;

import static com.more_recipes.even_more_recipes.hardware.ponder.scenes.HardwareSceneKit.input;
import static com.more_recipes.even_more_recipes.hardware.ponder.scenes.HardwareSceneKit.machineState;
import static com.more_recipes.even_more_recipes.hardware.ponder.scenes.HardwareSceneKit.output;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.hardware.ponder.HardwarePonderTags;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgrades;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.more_recipes.even_more_recipes.workshop.oil_press.OilPresses;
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
import net.minecraft.world.phys.AABB;

/**
 * The Hardware update's Machine Upgrades scene. Structure: {@code tools/ponder/hardware_upgrades.py}
 * ({@code ponder/hardware/machine_upgrades.nbt}); text: inline literals numbered by {@code tools/gen_ponder_lang.py}.
 * An upgrade has no model of its own on the machine, so the scene shows the fitting with controls and outlines and
 * leaves the machine's state alone (fitting runs server logic that Ponder does not have).
 */
public final class UpgradeScenes {

    private UpgradeScenes() {}

    /** Called from {@code HardwarePonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("bronze_bearing_kit"), id("steel_bearing_kit"), id("steel_gearset"),
                id("hardened_gearset"), id("fortified_steel_bearing_kit"), id("fortified_steel_gearset"), id("carbon_steel_bearing_kit"), id("carbon_steel_gearset"), id("cryosteel_bearing_kit"), id("cryosteel_gearset"),
                id("superconducting_gearset"), id("spring_loader"), id("advanced_spring_loader"), id("cryo_spring_loader"))
            .addStoryBoard("hardware/machine_upgrades", UpgradeScenes::machineUpgrades, HardwarePonderTags.HARDWARE);
    }

    public static void machineUpgrades(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("hardware/machine_upgrades", "Fitting Machine Upgrades");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos pressPos = util.grid().at(2, 1, 2);
        Selection press = util.select().position(pressPos);
        Selection drive = util.select().position(2, 0, 2).add(press);
        Selection oil = util.select().fromTo(3, 1, 2, 4, 1, 2);
        Selection chest = util.select().position(2, 1, 3);
        Selection barrel = util.select().position(2, 1, 1);

        scene.idle(5);
        scene.world().showSection(press, Direction.DOWN);
        scene.world().showSection(oil, Direction.WEST);
        scene.world().setKineticSpeed(drive, 16);
        scene.idle(15);

        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .withItem(MachineUpgrades.BRONZE_BEARING_KIT.toStack());
        scene.idle(10);
        scene.effects().indicateSuccess(pressPos);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pressPos, Direction.WEST))
            .text("Machine Upgrades are fitted by right-clicking any Workshop machine, here a Seed Oil Press. They are kept inside the machine, dropped when it breaks, and never add output.");
        scene.idle(120);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(pressPos))
            .text("Bearing Kits lower the machine's stress: the Bronze Bearing Kit by 15%%, the Steel Bearing Kit by 30%%, the Fortified Steel Bearing Kit by 38%% and the Carbon Steel Bearing Kit by 52%%. The press's 4 stress units per RPM become 3.4, 2.8, 2.5 or 1.9.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .withItem(MachineUpgrades.STEEL_GEARSET.toStack());
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(pressPos, Direction.WEST))
            .text("A machine holds one upgrade. A second click is refused with a message above the hotbar.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .whileSneaking();
        scene.idle(10);
        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.RIGHT, 40)
            .withItem(MachineUpgrades.BRONZE_BEARING_KIT.toStack());
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pressPos, Direction.WEST))
            .text("Sneak and click with an empty hand to take the last upgrade back out.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .withItem(MachineUpgrades.HARDENED_GEARSET.toStack());
        scene.idle(10);
        machineState(scene, pressPos, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(pressPos))
            .text("Gearsets make the machine work faster at the same RPM: the Steel Gearset by 50%%, the Hardened Gearset by 100%%, the Fortified Steel Gearset by 125%% and the Carbon Steel Gearset by 175%%. The first two cost 25%% more stress, the Fortified one 20%%, the Carbon Steel one 10%%, and none of them changes what is made.");
        scene.idle(140);
        machineState(scene, pressPos, State.IDLE);

        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.SOUTH), Pointing.DOWN, 40).rightClick()
            .withItem(MachineUpgrades.SPRING_LOADER.toStack());
        scene.idle(10);
        scene.world().showSection(chest, Direction.DOWN);
        output(scene, pressPos, 0, new ItemStack(Items.GREEN_DYE, 6));
        scene.idle(20);
        output(scene, pressPos, 0, ItemStack.EMPTY);
        scene.effects().indicateSuccess(util.grid().at(2, 1, 3));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pressPos, Direction.SOUTH))
            .text("A Spring Loader works on the face you click. Every 8 ticks it pushes up to 16 finished items from the machine's output into the chest, barrel or other inventory on that face.");
        scene.idle(140);

        scene.world().showSection(barrel, Direction.DOWN);
        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.SOUTH), Pointing.DOWN, 40).rightClick()
            .withItem(MachineUpgrades.ADVANCED_SPRING_LOADER.toStack());
        scene.idle(10);
        input(scene, pressPos, 0, new ItemStack(Items.SUNFLOWER, 16));
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.GREEN, "pull", new AABB(util.grid().at(2, 1, 1)), 60);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(2, 1, 1), Direction.SOUTH))
            .text("The Advanced Spring Loader pushes up to 64 items per pulse and also pulls up to 16 items per pulse from the inventory on the opposite face into the machine's input, but only what the machine itself accepts.");
        scene.idle(150);

        scene.world().setBlock(pressPos, OilPresses.COMPRESSED_PRESS.block().get().defaultBlockState(), true);
        scene.world().setKineticSpeed(drive, 32);
        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .withItem(MachineUpgrades.STEEL_BEARING_KIT.toStack());
        scene.idle(10);
        scene.effects().indicateSuccess(pressPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("A Compressed machine holds two upgrades of different kinds (bearing kit, gearset or loader), for example a Steel Bearing Kit with a Hardened Gearset. Two of one kind are refused.");
        scene.idle(140);
        scene.markAsFinished();
    }
}

package com.more_recipes.even_more_recipes.hardware.ponder.scenes;

import static com.more_recipes.even_more_recipes.hardware.ponder.scenes.HardwareSceneKit.damaged;
import static com.more_recipes.even_more_recipes.hardware.ponder.scenes.HardwareSceneKit.put;
import static com.more_recipes.even_more_recipes.hardware.ponder.scenes.HardwareSceneKit.stroke;
import static com.more_recipes.even_more_recipes.hardware.ponder.scenes.HardwareSceneKit.supply;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fabrication.hobber.GearHobbers;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPresses;
import com.more_recipes.even_more_recipes.hardware.Hardware;
import com.more_recipes.even_more_recipes.hardware.ponder.HardwarePonderTags;
import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;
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
import com.more_recipes.even_more_recipes.workshop.sifter.GeneratedMeshes;

/**
 * The Hardware update's repair scene (Dies, Hobs and Meshes at the Trip Anvil). Structure:
 * {@code tools/ponder/hardware_repairs.py} ({@code ponder/hardware/repairs.nbt}); text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. The Trip Hammer's strokes are started by hand, as in the Workshop's own scene.
 * The repair table in the text is {@code HardwareRepairs} (and {@code guide/systems/hardware.md}).
 */
public final class RepairScenes {

    private RepairScenes() {}

    /** Called from {@code HardwarePonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("plate_die"), id("frame_die"), id("shell_die"), id("rail_die"),
                id("iron_hob"), id("bronze_hob"), id("steel_hob"), id("blazesteel_hob"),
                id("string_mesh"), id("netting_mesh"), id("iron_mesh"), id("bronze_mesh"), id("steel_mesh"),
                id("blazesteel_mesh"), id("titanium_mesh"), id("cryosteel_mesh"), id("coarse_mesh"), id("fine_mesh"), id("magnetic_mesh"), id("silk_mesh"))
            .addStoryBoard("hardware/repairs", RepairScenes::repairs, HardwarePonderTags.HARDWARE);
        GeneratedMeshes.ITEMS.forEach(mesh -> helper.forComponents(mesh.getId())
            .addStoryBoard("hardware/repairs", RepairScenes::repairs, HardwarePonderTags.HARDWARE));
    }

    public static void repairs(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("hardware/repairs", "Repairing Dies, Hobs and Meshes");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos hammerPos = util.grid().at(2, 3, 2);
        BlockPos anvilPos = util.grid().at(2, 1, 2);
        Selection anvil = util.select().position(anvilPos);
        Selection hammer = util.select().position(hammerPos);
        Selection kinetics = util.select().position(2, 3, 3).add(hammer);
        Selection support = util.select().fromTo(2, 1, 3, 2, 3, 3);

        scene.idle(10);
        scene.world().showSection(anvil, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(support, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(hammer, Direction.DOWN);
        scene.world().setKineticSpeed(kinetics, 64);
        scene.idle(15);

        put(scene, anvilPos, damaged(StampingPresses.PLATE_DIE.get(), 230));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(anvilPos))
            .text("Dies, Hobs and Meshes wear out as they are used, and a Trip Hammer repairs them. Lay the worn tool on a Trip Anvil two blocks under the hammer.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().blockSurface(hammerPos, Direction.WEST), Pointing.LEFT, 40).rightClick()
            .withItem(StampingPresses.IRON_OFFCUTS.toStack(4));
        scene.idle(10);
        supply(scene, hammerPos, StampingPresses.IRON_OFFCUTS.toStack(4));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(hammerPos, Direction.WEST))
            .text("Put the tool's repair part in the hammer's supply slot: a Die takes Iron Offcuts. Funnels, chutes and arms can fill the slot too.");
        scene.idle(120);

        // Four strikes: 230 -> 166 -> 102 -> 38 -> 0 wear (a fresh Die has 256 uses, a strike gives back 64).
        int[] wear = {166, 102, 38, 0};
        for (int i = 0; i < wear.length; i++) {
            stroke(scene, hammerPos);
            scene.idle(15);
            put(scene, anvilPos, damaged(StampingPresses.PLATE_DIE.get(), wear[i]));
            supply(scene, hammerPos, i == wear.length - 1 ? ItemStack.EMPTY : StampingPresses.IRON_OFFCUTS.toStack(3 - i));
            if (i == 0)
                scene.overlay().showText(110)
                    .attachKeyFrame()
                    .placeNearTarget()
                    .colored(PonderPalette.GREEN)
                    .pointAt(util.vector().topOf(anvilPos))
                    .text("Every strike uses up one part and restores a quarter of the tool's maximum durability. A fresh Die has 256 uses, so each strike gives back 64.");
            scene.idle(i == 0 ? 100 : 30);
        }
        scene.effects().indicateSuccess(anvilPos);
        scene.idle(30);

        put(scene, anvilPos, damaged(GearHobbers.STEEL_HOB.get(), 1500));
        supply(scene, hammerPos, Hardware.STEEL_BOLTS.toStack(4));
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(anvilPos))
            .text("Each tool takes its own part. Dies and the Iron Hob take Iron Offcuts. The Bronze Hob and the Bronze Mesh take Bronze Rivets, the Steel Hob takes Steel Bolts, and the Blazesteel Hob and Mesh take Blazesteel Rods.");
        scene.idle(150);

        put(scene, anvilPos, damaged(Sifters.STRING_MESH.get(), 30));
        supply(scene, hammerPos, new ItemStack(Items.STRING, 4));
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(anvilPos))
            .text("The other Meshes: the String Mesh takes String, the Netting Mesh takes Netting, the Iron Mesh takes Iron Nails and the Steel Mesh takes Steel Wire.");
        scene.idle(150);
        put(scene, anvilPos, ItemStack.EMPTY);
        supply(scene, hammerPos, ItemStack.EMPTY);
        scene.markAsFinished();
    }
}

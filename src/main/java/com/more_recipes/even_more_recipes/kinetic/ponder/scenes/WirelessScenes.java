package com.more_recipes.even_more_recipes.kinetic.ponder.scenes;

import com.more_recipes.even_more_recipes.kinetic.wireless.KineticReceiverBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.wireless.KineticTransmitterBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.wireless.KineticWireless;
import com.more_recipes.even_more_recipes.kinetic.wireless.KineticWirelessBlock;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/** The Kinetic Transmitter and Receiver. */
public class WirelessScenes {

    /** A frequency slot on the deck of a wireless block along X: 3/16 (first) or 13/16 (second) along the casing. */
    private static Vec3 slot(BlockPos pos, boolean first) {
        return new Vec3(pos.getX() + (first ? 3 : 13) / 16f, pos.getY() + 12.05 / 16f, pos.getZ() + .5);
    }

    private static void setFrequency(CreateSceneBuilder scene, Selection block, Class<? extends BlockEntity> type,
                                     ItemStack first, ItemStack last) {
        scene.world().modifyBlockEntityNBT(block, type, nbt -> {
            nbt.put("FrequencyFirst", first.saveOptional(scene.world().getHolderLookupProvider()));
            nbt.put("FrequencyLast", last.saveOptional(scene.world().getHolderLookupProvider()));
        });
    }

    public static void wireless(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("kinetic_wireless", "Sending Rotation through the Air with Kinetic Transmitters");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos transmitterPos = util.grid().at(1, 1, 1);
        BlockPos receiverPos = util.grid().at(6, 1, 7);
        BlockPos gaugePos = util.grid().at(2, 1, 1);
        Selection transmitter = util.select().position(transmitterPos);
        Selection receiver = util.select().position(receiverPos);
        Selection lineT = util.select().fromTo(0, 1, 1, 5, 1, 1);
        Selection lineR = util.select().fromTo(5, 1, 7, 8, 1, 7);
        Selection loads = util.select().fromTo(7, 1, 7, 8, 1, 7);
        Selection gauge = util.select().position(gaugePos);
        BlockPos loopPos = util.grid().at(4, 1, 1);
        Selection loop = util.select().position(loopPos);
        ItemStack iron = new ItemStack(Items.IRON_INGOT);
        ItemStack redstone = new ItemStack(Items.REDSTONE);

        scene.idle(5);
        scene.world().showSection(lineT, Direction.DOWN);
        scene.world().setKineticSpeed(lineT, 32);
        SceneKit.usage(scene, gauge, 0);
        scene.idle(15);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(transmitterPos))
            .text("The Kinetic Transmitter sits on a turning shaft and sends its rotation through the air to Kinetic Receivers.");
        scene.idle(90);

        scene.overlay().showFilterSlotInput(slot(transmitterPos, true), Direction.UP, 70);
        scene.overlay().showFilterSlotInput(slot(transmitterPos, false), Direction.UP, 70);
        scene.overlay().showText(70)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(slot(transmitterPos, true))
            .text("Set a frequency by placing two items on its deck, like a Redstone Link.");
        scene.idle(15);
        scene.overlay().showControls(slot(transmitterPos, true), Pointing.DOWN, 30).withItem(iron);
        scene.idle(7);
        scene.overlay().showControls(slot(transmitterPos, false), Pointing.DOWN, 30).withItem(redstone);
        setFrequency(scene, transmitter, KineticTransmitterBlockEntity.class, iron, redstone);
        scene.idle(70);

        scene.world().showSection(lineR, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(slot(receiverPos, true), Pointing.DOWN, 30).withItem(iron);
        scene.idle(7);
        scene.overlay().showControls(slot(receiverPos, false), Pointing.DOWN, 30).withItem(redstone);
        setFrequency(scene, receiver, KineticReceiverBlockEntity.class, iron, redstone);
        scene.idle(25);

        scene.world().modifyBlock(transmitterPos, state -> state.setValue(KineticWirelessBlock.LINKED, true), false);
        scene.world().modifyBlock(receiverPos, state -> state.setValue(KineticWirelessBlock.LINKED, true), false);
        scene.world().setKineticSpeed(lineR, 32);
        scene.effects().rotationSpeedIndicator(util.grid().at(5, 1, 7));
        scene.effects().indicateSuccess(receiverPos);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(receiverPos))
            .text("A Kinetic Receiver with the same frequency, up to 256 blocks away, turns its shaft at the transmitter's speed and direction. It needs no shafts in between.");
        scene.idle(110);

        scene.world().setBlocks(loads, SceneKit.wheel(), true);
        scene.world().setKineticSpeed(loads, 32);
        SceneKit.usage(scene, gauge, .6f);
        scene.effects().indicateRedstone(gaugePos);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().blockSurface(gaugePos, Direction.NORTH))
            .text("Nothing comes for free. What the machines at the receiver use is counted as load on the transmitter's own network. The receiver offers a share of that network's spare capacity, split evenly between all receivers on the frequency.");
        scene.idle(120);

        scene.overlay().showText(90)
            .placeNearTarget()
            .colored(PonderPalette.SLOW)
            .pointAt(util.vector().topOf(receiverPos))
            .text("Overload the receiver side and only the receiver side overstresses. The transmitter's network keeps its own capacity.");
        scene.idle(100);

        scene.world().setBlock(loopPos, KineticWireless.RECEIVER.get().defaultBlockState()
            .setValue(KineticWirelessBlock.HORIZONTAL_AXIS, Axis.X), true);
        setFrequency(scene, loop, KineticReceiverBlockEntity.class, iron, redstone);
        scene.world().setKineticSpeed(lineT, 32);
        scene.idle(10);
        scene.overlay().showOutline(PonderPalette.RED, "loop", loop, 80);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(loopPos))
            .text("A receiver that would power its own transmitter, directly or through other links, shuts down and reports \"Loop detected\" in its goggle tooltip. No perpetual motion.");
        scene.idle(120);
        scene.markAsFinished();
    }
}

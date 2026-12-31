package com.more_recipes.even_more_recipes.kinetic.ponder.scenes;

import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionEngineBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Scenes of the Kinetic tier's generators: Combustion Engine, Treadwheel and Steel Sails. */
public class PowerScenes {

    public static void combustionEngine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("combustion_engine", "Generating Rotational Force with Combustion Engines");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos enginePos = util.grid().at(2, 1, 1);
        Selection engine = util.select().position(enginePos);
        Selection line = util.select().fromTo(2, 1, 1, 2, 1, 4);
        Selection shafts = util.select().fromTo(2, 1, 2, 2, 1, 4);
        BlockPos leverPos = util.grid().at(3, 1, 1);
        Selection lever = util.select().position(leverPos);
        BlockPos gaugePos = util.grid().at(2, 1, 4);

        scene.idle(5);
        scene.world().showSection(engine, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(shafts, Direction.NORTH);
        scene.idle(10);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(enginePos, Direction.NORTH))
            .text("Combustion Engines are generators that need no boiler. They burn fuel instead.");
        scene.idle(90);

        scene.overlay().showControls(util.vector().topOf(enginePos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.COAL));
        scene.idle(7);
        scene.world().modifyBlock(enginePos, state -> state.setValue(CombustionEngineBlock.LIT, true), false);
        scene.world().setKineticSpeed(line, 32);
        scene.effects().rotationSpeedIndicator(enginePos.south());
        scene.effects().indicateSuccess(gaugePos);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(enginePos))
            .text("Right-click it with any burnable item. Every item burns for a quarter of its furnace time, and the shaft turns at 32 RPM. A bucket of lava lasts 250 seconds.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().topOf(enginePos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.BLAZE_ROD));
        scene.idle(7);
        scene.world().setKineticSpeed(line, 64);
        scene.effects().rotationSpeedIndicator(enginePos.south());
        scene.idle(10);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(enginePos))
            .text("Blaze fuel burns hotter and doubles the speed to 64 RPM. Blaze Rods, Blaze Powder, Blaze Cakes and Molten Blaze are blaze fuel.");
        scene.idle(100);

        scene.world().toggleRedstonePower(lever);
        scene.effects().indicateRedstone(leverPos);
        scene.world().modifyBlock(enginePos, state -> state.setValue(CombustionEngineBlock.LIT, false), false);
        scene.world().setKineticSpeed(line, 0);
        scene.idle(10);
        scene.overlay().showText(70)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(leverPos, Direction.NORTH))
            .text("A redstone signal switches the engine off.");
        scene.idle(80);

        scene.world().toggleRedstonePower(lever);
        scene.world().modifyBlock(enginePos, state -> state.setValue(CombustionEngineBlock.LIT, true), false);
        scene.world().setKineticSpeed(line, 64);
        scene.idle(20);

        BlockState compressed = KineticTier.COMPRESSED_COMBUSTION_ENGINE.get().defaultBlockState()
            .setValue(CombustionEngineBlock.FACING, Direction.NORTH)
            .setValue(CombustionEngineBlock.LIT, true);
        scene.world().setBlock(enginePos, compressed, true);
        scene.world().setKineticSpeed(line, 64);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(enginePos))
            .text("The Compressed Combustion Engine runs at the same speeds with 8 times the stress capacity. It burns fuel 6 times as fast and holds 32 buckets and a 64-item stack.");
        scene.idle(110);
        scene.markAsFinished();
    }

    public static void treadwheel(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("treadwheel", "Generating Rotational Force with Treadwheels");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos wheelPos = util.grid().at(3, 1, 2);
        Selection wheel = util.select().position(wheelPos);
        Selection shafts = util.select().fromTo(0, 1, 2, 2, 1, 2);
        Selection line = util.select().fromTo(0, 1, 2, 3, 1, 2);
        // The walking surface is 15/16 of a block high; walkers face north, the way this wheel is walked.
        Vec3 standing = util.vector().topOf(wheelPos).subtract(0, 1 / 16f, 0);

        scene.idle(5);
        scene.world().showSection(wheel, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(shafts, Direction.EAST);
        scene.idle(15);

        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(wheelPos))
            .text("A Treadwheel turns whenever something walks on it. Animals keep pace on the spot while the drum turns beneath them.");
        scene.idle(90);

        ElementLink<EntityElement> chicken = SceneKit.walker(scene, EntityType.CHICKEN, standing, 180);
        scene.idle(5);
        scene.world().setKineticSpeed(line, 16);
        scene.effects().rotationSpeedIndicator(wheelPos.west());
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(wheelPos))
            .text("Small walkers like Chickens and Rabbits give the wheel 512 su of stress capacity at 16 RPM.");
        SceneKit.keepWalking(scene, chicken, 80);
        scene.world().modifyEntity(chicken, Entity::discard);
        scene.world().setKineticSpeed(line, 0);
        scene.idle(10);

        ElementLink<EntityElement> pig = SceneKit.walker(scene, EntityType.PIG, standing, 180);
        scene.idle(5);
        scene.world().setKineticSpeed(line, 16);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(wheelPos))
            .text("Pigs, Sheep, Villagers and Players are medium: 2,048 su. A player only counts while moving.");
        SceneKit.keepWalking(scene, pig, 80);
        scene.world().modifyEntity(pig, Entity::discard);
        scene.world().setKineticSpeed(line, 0);
        scene.idle(10);

        ElementLink<EntityElement> cow = SceneKit.walker(scene, EntityType.COW, standing, 180);
        scene.idle(5);
        scene.world().setKineticSpeed(line, 16);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(wheelPos))
            .text("Cows and Horses are large and give 4,096 su. The bigger the walker, the more it can drive.");
        SceneKit.keepWalking(scene, cow, 90);
        scene.world().modifyEntity(cow, Entity::discard);
        scene.world().setKineticSpeed(line, 0);
        scene.idle(10);
        scene.markAsFinished();
    }

    public static void steelSails(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("steel_sails", "Building Windmills with Steel Sails");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos bearingPos = util.grid().at(2, 2, 2);
        Selection kinetics = util.select().fromTo(2, 1, 2, 2, 2, 2);
        Selection sails = util.select().layer(3);

        scene.idle(5);
        scene.world().showSection(kinetics, Direction.DOWN);
        scene.idle(10);
        ElementLink<WorldSectionElement> windmill = scene.world().showIndependentSection(sails, Direction.DOWN);
        scene.world().configureCenterOfRotation(windmill, util.vector().centerOf(bearingPos));
        scene.idle(20);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(2, 3, 2)))
            .text("A Windmill Bearing needs Sail blocks on its contraption. By default every 8 Sails give 1 RPM.");
        scene.idle(100);

        scene.world().setKineticSpeed(kinetics, 1);
        scene.world().rotateBearing(bearingPos, 360, 160);
        scene.world().rotateSection(windmill, 0, 360, 0, 160);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.SLOW)
            .pointAt(util.vector().topOf(util.grid().at(3, 3, 2)))
            .text("This windmill has 13 White Sails. 13 divided by 8 is 1 RPM.");
        scene.idle(170);

        scene.world().replaceBlocks(sails, KineticTier.STEEL_SAIL.get().defaultBlockState()
            .setValue(net.minecraft.world.level.block.DirectionalBlock.FACING, Direction.UP), true);
        scene.idle(20);

        scene.world().setKineticSpeed(kinetics, 3);
        scene.world().rotateBearing(bearingPos, 360, 100);
        scene.world().rotateSection(windmill, 0, 360, 0, 100);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(util.grid().at(3, 3, 2)))
            .text("Steel Sails count as 2 Sails each. The same shape now counts 26 and turns at 3 RPM.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().topOf(util.grid().at(1, 3, 2)), Pointing.DOWN, 50)
            .withItem(new ItemStack(KineticTier.STEEL_SAIL_ITEM.get()));
        scene.overlay().showText(80)
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(1, 3, 2)))
            .text("Steel Sails are plain grey metal: they cannot be dyed.");
        scene.idle(90);
        scene.markAsFinished();
    }
}

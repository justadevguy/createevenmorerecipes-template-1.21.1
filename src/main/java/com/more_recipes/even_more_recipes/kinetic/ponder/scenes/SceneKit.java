package com.more_recipes.even_more_recipes.kinetic.ponder.scenes;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlock;
import com.simibubi.create.content.kinetics.gauge.StressGaugeBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;

/**
 * Small helpers shared by the Kinetic tier's scenes. Keep scene text out of here: {@code tools/gen_ponder_lang.py}
 * numbers each scene's {@code .text(...)} calls in source order, so every text call has to sit in the scene method
 * itself.
 */
final class SceneKit {

    private SceneKit() {}

    /** Sets the needle of a Stressometer (0 to 1, the share of capacity in use). */
    static void usage(CreateSceneBuilder scene, Selection stressometer, float value) {
        scene.world().modifyBlockEntityNBT(stressometer, StressGaugeBlockEntity.class, nbt -> nbt.putFloat("Value", value));
    }

    /** A Crushing Wheel along X: how Create's own Stressometer scene adds load to a shaft line. */
    static BlockState wheel() {
        return AllBlocks.CRUSHING_WHEEL.getDefaultState().setValue(CrushingWheelBlock.AXIS, Axis.X);
    }

    /** Puts a flywheel's, spring's or similar charge level (blockstate {@code charge}, 0 to 4) on the block. */
    static void charge(CreateSceneBuilder scene, BlockPos pos, IntegerProperty property, int level) {
        scene.world().modifyBlock(pos, state -> state.setValue(property, level), false);
    }

    /** Writes a Nixie tube chain's text, as Create's Display Link scenes do. */
    static void nixies(CreateSceneBuilder scene, Selection tubes, String text) {
        scene.world().modifyBlockEntityNBT(tubes, com.simibubi.create.content.redstone.nixieTube.NixieTubeBlockEntity.class, nbt -> {
            Component component = Component.literal(text);
            nbt.putString("RawCustomText", component.getString());
            nbt.putString("CustomText", Component.Serializer.toJson(component, scene.world().getHolderLookupProvider()));
        });
    }

    /** An animal (or other mob) standing at {@code pos}, facing {@code yaw} degrees, legs already in motion. */
    static ElementLink<EntityElement> walker(CreateSceneBuilder scene, EntityType<? extends LivingEntity> type, Vec3 pos,
                                             float yaw) {
        return scene.world().createEntity(world -> mob(type, world, pos, yaw));
    }

    private static Entity mob(EntityType<? extends LivingEntity> type, Level world, Vec3 pos, float yaw) {
        LivingEntity entity = type.create(world);
        entity.setPos(pos.x, pos.y, pos.z);
        entity.xo = pos.x;
        entity.yo = pos.y;
        entity.zo = pos.z;
        entity.setYRot(yaw);
        entity.yRotO = yaw;
        entity.yHeadRot = yaw;
        entity.yHeadRotO = yaw;
        entity.yBodyRot = yaw;
        entity.yBodyRotO = yaw;
        entity.walkAnimation.update(-entity.walkAnimation.position(), 1);
        entity.walkAnimation.setSpeed(1);
        return entity;
    }

    /** Keeps a walker's legs moving for {@code ticks} ticks (the entity's own tick would let the animation fade). */
    static void keepWalking(CreateSceneBuilder scene, ElementLink<EntityElement> walker, int ticks) {
        for (int i = 0; i < ticks; i++) {
            scene.world().modifyEntity(walker, entity -> {
                if (entity instanceof LivingEntity living)
                    living.walkAnimation.update(1f, .6f);
            });
            scene.idle(1);
        }
    }
}

package com.more_recipes.even_more_recipes.quartz.ponder.scenes;

import com.more_recipes.even_more_recipes.frontier.storm.StormCollectorBlock;
import com.more_recipes.even_more_recipes.frontier.storm.StormCollectorBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/**
 * Helpers shared by the Quartz device scenes. Keep scene text out of here: {@code tools/gen_ponder_lang.py} numbers each
 * scene's {@code .text(...)} calls in source order, so every text call has to sit in the scene method itself.
 * <p>
 * Ponder runs no server logic: pulses, lamp states, crop ages and a collector's charge are written by hand.
 */
final class QuartzDeviceSceneKit {

    private QuartzDeviceSceneKit() {}

    /** Sets a Storm Collector's charge and the bars of its window (as the real block does: any charge shows one bar). */
    static void collectorCharge(CreateSceneBuilder scene, BlockPos pos, int charge) {
        scene.world().modifyBlockEntity(pos, StormCollectorBlockEntity.class, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            tag.putInt("Charge", charge);
            be.readClient(tag, registries);
        });
        int bars = (charge * 4 + StormCollectorBlockEntity.MAX_CHARGE - 1) / StormCollectorBlockEntity.MAX_CHARGE;
        scene.world().modifyBlock(pos, state -> state.setValue(StormCollectorBlock.CHARGE_LEVEL, bars), false);
    }

    /** A mob standing at {@code pos}, facing {@code yaw} degrees. */
    static ElementLink<EntityElement> mob(CreateSceneBuilder scene, EntityType<? extends LivingEntity> type, Vec3 pos,
                                          float yaw) {
        return scene.world().createEntity(world -> create(type, world, pos, yaw));
    }

    private static Entity create(EntityType<? extends LivingEntity> type, Level world, Vec3 pos, float yaw) {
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
        return entity;
    }

    /** Sets the power of a piece of redstone dust (it keeps its connections). */
    static void dust(CreateSceneBuilder scene, BlockPos pos, int power) {
        scene.world().modifyBlock(pos, state -> state.setValue(RedStoneWireBlock.POWER, Math.max(0, power)), false);
    }

    static void lamp(CreateSceneBuilder scene, BlockPos pos, boolean lit) {
        scene.world().modifyBlock(pos, state -> state.setValue(BlockStateProperties.LIT, lit), false);
    }

    static void redstoneBlock(CreateSceneBuilder scene, BlockPos pos, boolean present) {
        scene.world().setBlock(pos, (present ? Blocks.REDSTONE_BLOCK : Blocks.AIR).defaultBlockState(), false);
    }
}

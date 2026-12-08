package com.more_recipes.even_more_recipes.quartz.ponder.scenes;

import com.more_recipes.even_more_recipes.frontier.storm.StormCollectorBlock;
import com.more_recipes.even_more_recipes.frontier.storm.StormCollectorBlockEntity;
import com.more_recipes.even_more_recipes.quartz.ender.EnderReceptacleBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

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

    // ---- Ender scenes (Q16e) -----------------------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private static final Class<WorkshopMachineBlockEntity<?>> MACHINE =
        (Class<WorkshopMachineBlockEntity<?>>) (Class<?>) WorkshopMachineBlockEntity.class;

    /** What a Workshop machine shows in goggles and drives its particles from (read from its sync packet). */
    static void machineState(CreateSceneBuilder scene, BlockPos pos, State state) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            tag.putInt("State", state.ordinal());
            be.readClient(tag, registries);
        });
    }

    /** Puts a stack in a Workshop machine's input slot (replacing what was there). */
    static void machineInput(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, MACHINE, be -> be.inputInv.setStackInSlot(slot, stack.copy()));
    }

    /** Puts a stack in a slot of an Ender Receptacle (replacing what was there). */
    static void receptacleSlot(CreateSceneBuilder scene, BlockPos pos, int slot, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, EnderReceptacleBlockEntity.class,
            be -> be.inventory().setStackInSlot(slot, stack.copy()));
    }

    /** Puts a stack in the first slot of a chest. */
    static void chestItem(CreateSceneBuilder scene, BlockPos pos, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, ChestBlockEntity.class, be -> be.setItem(0, stack.copy()));
    }

    /** Sets what a Create Fluid Tank holds (empty for none). */
    static void tankFluid(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().setFluid(fluid.copy()));
    }

    /** A frequency slot on the top face of an Ender Relay facing east or west (first slot nearer to the south). */
    static Vec3 relaySlot(BlockPos pos, boolean first) {
        return new Vec3(pos.getX() + .5, pos.getY() + 16.05 / 16, pos.getZ() + (first ? 13 : 3) / 16f);
    }
}

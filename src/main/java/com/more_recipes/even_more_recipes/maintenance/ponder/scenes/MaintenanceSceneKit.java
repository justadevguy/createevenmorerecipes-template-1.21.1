package com.more_recipes.even_more_recipes.maintenance.ponder.scenes;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.Lubricated;
import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffGrade;
import com.more_recipes.even_more_recipes.maintenance.Buffed;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;

import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Helpers shared by the Maintenance scenes. Keep scene text out of here: {@code tools/gen_ponder_lang.py} numbers each
 * scene's {@code .text(...)} calls in source order. Ponder runs no server logic, so buffs are written into the blocks
 * by hand; the client particles and goggles read them.
 */
final class MaintenanceSceneKit {

    /** Far enough that a scene's buff never runs out (the Ponder world's game time is small). */
    private static final long FOREVER = Long.MAX_VALUE / 4;

    private MaintenanceSceneKit() {}

    /** Gives the block entity at {@code pos} {@code grade}, or clears {@code channel} when grade is null. */
    static void buff(CreateSceneBuilder scene, BlockPos pos, BuffChannel channel, @Nullable BuffGrade grade) {
        scene.world().modifyBlockEntity(pos, SmartBlockEntity.class,
            be -> ((Buffed) be).createevenmorerecipes$buffs().set(channel, grade, grade == null ? 0 : FOREVER));
    }

    static void buff(CreateSceneBuilder scene, BlockPos pos, BuffGrade grade) {
        buff(scene, pos, grade.channel(), grade);
    }

    static void lubricate(CreateSceneBuilder scene, BlockPos pos, @Nullable Lubricant lubricant) {
        scene.world().modifyBlockEntity(pos, KineticBlockEntity.class,
            be -> ((Lubricated) (Object) be).createevenmorerecipes$setLubrication(lubricant, lubricant == null ? 0 : FOREVER));
    }

    static void tank(CreateSceneBuilder scene, BlockPos pos, Fluid fluid, int amount) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class, be -> {
            be.getTankInventory().setFluid(FluidStack.EMPTY);
            be.getTankInventory().fill(new FluidStack(fluid, amount), FluidAction.EXECUTE);
        });
    }

    /** Makes a Deployer hold {@code item} and work in Use mode (the sync tag's own keys). */
    static void deployerHolds(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos deployer, Item item) {
        scene.world().modifyBlockEntityNBT(util.select().position(deployer), DeployerBlockEntity.class, nbt -> {
            CompoundTag held = new CompoundTag();
            held.putString("id", BuiltInRegistries.ITEM.getKey(item).toString());
            held.putInt("count", 1);
            nbt.put("HeldItem", held);
            nbt.putString("Mode", "USE");
        });
    }
}

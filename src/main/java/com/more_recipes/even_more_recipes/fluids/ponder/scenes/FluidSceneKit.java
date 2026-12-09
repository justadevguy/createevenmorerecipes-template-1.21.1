package com.more_recipes.even_more_recipes.fluids.ponder.scenes;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationColumnBlockEntity;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

import net.minecraft.core.particles.ParticleTypes;

/**
 * Helpers shared by the Fluid Expansion scenes (Fluid* files). Keep scene text out of here: {@code tools/gen_ponder_lang.py}
 * numbers each scene's {@code .text(...)} calls in source order, so every text call has to sit in the scene method itself.
 * Ponder runs no server logic, so contents and states are set by hand.
 */
final class FluidSceneKit {

    private FluidSceneKit() {}

    static FluidStack mb(ExpansionFluid fluid, int amount) {
        return new FluidStack(fluid.source().get(), amount);
    }

    /** One of our items by registry path (an item that does not exist is a bug in the scene: it throws). */
    static ItemStack stack(String path, int count) {
        var item = BuiltInRegistries.ITEM.get(KineticPonder.id(path));
        if (item == net.minecraft.world.item.Items.AIR)
            throw new IllegalArgumentException("no item " + path);
        return new ItemStack(item, count);
    }

    /** One of our blocks' default state by registry path. */
    static BlockState block(String path) {
        Block block = BuiltInRegistries.BLOCK.get(KineticPonder.id(path));
        if (block == net.minecraft.world.level.block.Blocks.AIR)
            throw new IllegalArgumentException("no block " + path);
        return block.defaultBlockState();
    }

    /** Sets a Create Fluid Tank to exactly this fluid (EMPTY empties it). */
    static void setTank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class, be -> be.getTankInventory().setFluid(fluid.copy()));
    }

    /** Adds fluid to a Create Fluid Tank. */
    static void addTank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().fill(fluid.copy(), FluidAction.EXECUTE));
    }

    /** Puts an item on a depot. */
    static void depotItem(CreateSceneBuilder scene, Selection depot, ItemStack stack) {
        scene.world().modifyBlockEntityNBT(depot, DepotBlockEntity.class,
            nbt -> nbt.put("HeldItem", new TransportedItemStack(stack).serializeNBT(scene.world().getHolderLookupProvider())));
    }

    /** Takes whatever a depot holds. */
    static void clearDepot(CreateSceneBuilder scene, Selection depot) {
        scene.world().modifyBlockEntityNBT(depot, DepotBlockEntity.class, nbt -> nbt.remove("HeldItem"));
    }

    /** Dust of a block's colour falling at a point: rust, drips, ash. */
    static void dust(CreateSceneBuilder scene, Vec3 at, Block colour, float chance, int ticks) {
        scene.effects().emitParticles(at, scene.effects().simpleParticleEmitter(
            new BlockParticleOption(ParticleTypes.FALLING_DUST, colour.defaultBlockState()), new Vec3(0, -0.02, 0)), chance, ticks);
    }

    /** Puffs of a plain particle at a point. */
    static void puff(CreateSceneBuilder scene, Vec3 at, net.minecraft.core.particles.SimpleParticleType particle, float chance, int ticks) {
        scene.effects().emitParticles(at, scene.effects().simpleParticleEmitter(particle, new Vec3(0, 0.03, 0)), chance, ticks);
    }

    /** Fluid into the output tank of the tower level at {@code pos}. */
    static void fillLevel(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, DistillationSegmentBlockEntity.class,
            be -> be.outputTank().setFluid(fluid.copy()));
    }

    /** A column base's saved state: level count and running (clears its input tank, so fill that afterwards). */
    static void towerState(CreateSceneBuilder scene, Selection base, int levels, boolean running) {
        scene.world().modifyBlockEntityNBT(base, DistillationColumnBlockEntity.class, nbt -> {
            nbt.putInt("Levels", levels);
            nbt.putFloat("LevelBonus", 0);
            nbt.putBoolean("Running", running);
        });
    }
}

package com.more_recipes.even_more_recipes.fluids3.ponder.scenes;

import java.util.function.BiConsumer;

import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlock;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Helpers shared by the Fluid Expansion III scenes. Keep scene text out of here: {@code tools/gen_ponder_lang.py} numbers each
 * scene's {@code .text(...)} calls in source order, so every text call has to sit in the scene method itself. Ponder runs no
 * server logic (the scene world is client-side), so a scene sets what a machine would hold and show by hand: tanks and
 * statuses through {@link #clientData} (the block entity's own sync packet, edited and read back), looks that come from the
 * blockstate through {@code modifyBlock}.
 */
public final class Fluids3SceneKit {

    private Fluids3SceneKit() {}

    private static ResourceLocation rl(String id) {
        return id.contains(":") ? ResourceLocation.parse(id) : KineticPonder.id(id);
    }

    /** A fluid by id: {@code "hard_water"} is this mod's, {@code "minecraft:water"} keeps its namespace. */
    public static FluidStack fluid(String id, int amount) {
        if (amount <= 0)
            return FluidStack.EMPTY;
        Fluid fluid = BuiltInRegistries.FLUID.getOptional(rl(id)).orElseThrow(() -> new IllegalStateException("no fluid " + id));
        return new FluidStack(fluid, amount);
    }

    public static ItemStack item(String id, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.getOptional(rl(id)).orElseThrow(() -> new IllegalStateException("no item " + id)), count);
    }

    /** A block's default state by id (a typo fails the scene loudly instead of placing air). */
    public static BlockState block(String id) {
        Block block = BuiltInRegistries.BLOCK.getOptional(rl(id)).orElseThrow(() -> new IllegalStateException("no block " + id));
        return block.defaultBlockState();
    }

    /** Edits a block entity's sync packet and reads it back as the client would; the edit also gets the registries. */
    public static <T extends SyncedBlockEntity> void clientData(CreateSceneBuilder scene, BlockPos pos, Class<T> type,
                                                         BiConsumer<CompoundTag, HolderLookup.Provider> edit) {
        scene.world().modifyBlockEntity(pos, type, be -> {
            var registries = be.getLevel().registryAccess();
            CompoundTag tag = be.writeClient(new CompoundTag(), registries);
            edit.accept(tag, registries);
            be.readClient(tag, registries);
        });
    }

    /** Writes a tank's content under {@code key} in a sync tag. */
    public static void putTank(CompoundTag tag, HolderLookup.Provider registries, String key, int capacity, FluidStack fluid) {
        FluidTank holder = new FluidTank(capacity);
        holder.setFluid(fluid.copy());
        tag.put(key, holder.writeToNBT(registries, new CompoundTag()));
    }

    /** Sets a Create Fluid Tank to exactly this fluid (EMPTY empties it). */
    public static void tank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class, be -> be.getTankInventory().setFluid(fluid.copy()));
    }

    /** Adds fluid to a Create Fluid Tank the way a pipe would. */
    public static void addTank(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, FluidTankBlockEntity.class,
            be -> be.getTankInventory().fill(fluid.copy(), FluidAction.EXECUTE));
    }

    /** A Cold Plate at a cold level with this coolant in its tank. */
    public static void plate(CreateSceneBuilder scene, BlockPos pos, ColdLevel level, FluidStack coolant) {
        scene.world().modifyBlock(pos, state -> state.setValue(ColdPlateBlock.COLD, level), false);
        scene.world().modifyBlockEntity(pos, ColdPlateBlockEntity.class, be -> be.input.setFluid(coolant.copy()));
    }

    /** A particle falling or drifting from a point for a while. */
    public static void particles(CreateSceneBuilder scene, Vec3 at, ParticleOptions particle, Vec3 motion, float perTick, int ticks) {
        scene.effects().emitParticles(at, scene.effects().simpleParticleEmitter(particle, motion), perTick, ticks);
    }
}

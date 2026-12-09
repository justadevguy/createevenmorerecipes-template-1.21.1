package com.more_recipes.even_more_recipes.mixin;

import java.util.Set;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.more_recipes.even_more_recipes.fluids.mechanics.FluidViscosity;
import com.simibubi.create.content.fluids.FluidNetwork;

import net.createmod.catnip.math.BlockFace;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Fluid Expansion viscosity and leaks: scales the transfer speed {@code FluidNetwork.tick} reads (the one
 * {@code int flowSpeed = transferSpeed}) by the carried fluid's viscosity, softened by lit Pipe Heaters on the path,
 * and halves it when the path has a leaking (corrosion stage 2) block. Chains with the Smart Pump's mixin on the
 * same read. The path scan is cached per network ({@link FluidViscosity.Cache}).
 */
@Mixin(value = FluidNetwork.class, remap = false)
public abstract class FluidNetworkViscosityMixin {

    @Shadow
    Level world;
    @Shadow
    FluidStack fluid;
    @Shadow
    Set<BlockPos> visited;
    @Shadow
    BlockFace start;

    @Unique
    private final FluidViscosity.Cache createevenmorerecipes$viscosity = new FluidViscosity.Cache();

    @ModifyExpressionValue(method = "tick", at = @At(value = "FIELD",
        target = "Lcom/simibubi/create/content/fluids/FluidNetwork;transferSpeed:I", opcode = Opcodes.GETFIELD))
    private int createevenmorerecipes$viscousFlow(int speed) {
        return FluidViscosity.scale(speed, world, fluid, visited, start, createevenmorerecipes$viscosity);
    }
}

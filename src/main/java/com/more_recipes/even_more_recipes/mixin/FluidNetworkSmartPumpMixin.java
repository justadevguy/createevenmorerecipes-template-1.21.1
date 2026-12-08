package com.more_recipes.even_more_recipes.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.smart_pump.SmartPumpControl;
import com.simibubi.create.content.fluids.FluidNetwork;

import net.createmod.catnip.math.BlockFace;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Smart Mechanical Pump flow control, where Create actually moves fluid. A FluidNetwork runs from its source
 * ({@code start}) along every pipe in {@code visited} to its targets, moving {@code transferSpeed} mB per tick. Every
 * Smart Pump on that path caps the amount ({@link SmartPumpControl#flowBudget}) and is told what was really filled
 * into the targets ({@link SmartPumpControl#onFluidMoved}), which drives the limiter, metering and the live mB/t.
 * The pumps on a network are cached and rescanned only when the path grows or once a second.
 */
@Mixin(FluidNetwork.class)
public abstract class FluidNetworkSmartPumpMixin {

    @Shadow(remap = false) Level world;
    @Shadow(remap = false) BlockFace start;
    @Shadow(remap = false) Set<BlockPos> visited;

    @Unique private final List<BlockEntity> createevenmorerecipes$pumps = new ArrayList<>();
    @Unique private int createevenmorerecipes$scannedSize = -1;
    @Unique private long createevenmorerecipes$scannedAt = Long.MIN_VALUE;

    @Unique
    private List<BlockEntity> createevenmorerecipes$pumps() {
        long now = world.getGameTime();
        if (visited.size() != createevenmorerecipes$scannedSize || now - createevenmorerecipes$scannedAt >= 20) {
            createevenmorerecipes$scannedSize = visited.size();
            createevenmorerecipes$scannedAt = now;
            createevenmorerecipes$pumps.clear();
            createevenmorerecipes$scan(start.getPos());
            for (BlockPos pos : visited)
                createevenmorerecipes$scan(pos);
        }
        return createevenmorerecipes$pumps;
    }

    @Unique
    private void createevenmorerecipes$scan(BlockPos pos) {
        if (world.isLoaded(pos) && world.getBlockEntity(pos) instanceof SmartPumpControl pump
            && !createevenmorerecipes$pumps.contains(pump))
            createevenmorerecipes$pumps.add((BlockEntity) pump);
    }

    /** {@code int flowSpeed = transferSpeed;}: no more than any Smart Pump on the path still allows this tick. */
    @ModifyExpressionValue(method = "tick",
        at = @At(value = "FIELD", target = "Lcom/simibubi/create/content/fluids/FluidNetwork;transferSpeed:I",
            opcode = org.objectweb.asm.Opcodes.GETFIELD),
        remap = false)
    private int createevenmorerecipes$smartPumpBudget(int speed) {
        if (world == null || world.isClientSide)
            return speed;
        for (BlockEntity be : createevenmorerecipes$pumps())
            if (!be.isRemoved())
                speed = Math.min(speed, Math.max(0, ((SmartPumpControl) be).flowBudget()));
        return speed;
    }

    /** What each target really took (EXECUTE pass only) is credited to every Smart Pump on the path. */
    @WrapOperation(method = "tick",
        at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/fluids/capability/IFluidHandler;fill(Lnet/neoforged/neoforge/fluids/FluidStack;Lnet/neoforged/neoforge/fluids/capability/IFluidHandler$FluidAction;)I"),
        remap = false)
    private int createevenmorerecipes$smartPumpMoved(IFluidHandler target, FluidStack stack,
                                                     IFluidHandler.FluidAction action, Operation<Integer> original) {
        int filled = original.call(target, stack, action);
        if (filled > 0 && action.execute() && world != null && !world.isClientSide)
            for (BlockEntity be : createevenmorerecipes$pumps())
                if (!be.isRemoved())
                    ((SmartPumpControl) be).onFluidMoved(filled);
        return filled;
    }
}

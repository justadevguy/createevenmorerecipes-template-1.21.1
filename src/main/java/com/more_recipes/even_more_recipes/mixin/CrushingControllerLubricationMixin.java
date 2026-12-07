package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;

import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Lubrication: the crushing controller is not kinetic, so it crushes at the best lubricant speed of the wheels next to
 * it (looked up every 20 ticks and cached). Applied to {@code float speed = crushingspeed * 4} in {@code tick} (the
 * second read of {@code crushingspeed}; the first is the {@code == 0} check), which drives the processing step.
 * Covers the Compressed controller, which scales {@code crushingspeed} around {@code super.tick()}.
 */
@Mixin(CrushingWheelControllerBlockEntity.class)
public abstract class CrushingControllerLubricationMixin {

    @Unique
    private float createevenmorerecipes$factor = 1;
    @Unique
    private long createevenmorerecipes$nextCheck = Long.MIN_VALUE;

    @ModifyExpressionValue(method = "tick", at = @At(value = "FIELD", opcode = org.objectweb.asm.Opcodes.GETFIELD,
        target = "Lcom/simibubi/create/content/kinetics/crusher/CrushingWheelControllerBlockEntity;crushingspeed:F",
        ordinal = 1), remap = false)
    private float createevenmorerecipes$lubricate(float crushingSpeed) {
        BlockEntity self = (BlockEntity) (Object) this;
        Level level = self.getLevel();
        if (level == null)
            return crushingSpeed;
        long now = level.getGameTime();
        if (now >= createevenmorerecipes$nextCheck) {
            createevenmorerecipes$nextCheck = now + 20;
            float best = 1;
            for (Direction direction : Direction.values())
                best = Math.max(best, Lubrications.speedFactor(level.getBlockEntity(self.getBlockPos().relative(direction))));
            createevenmorerecipes$factor = best;
        }
        return crushingSpeed * createevenmorerecipes$factor;
    }
}

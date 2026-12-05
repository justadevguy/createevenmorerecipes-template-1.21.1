package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.ContraptionCollider;
import com.simibubi.create.content.contraptions.gantry.GantryContraptionEntity;
import com.simibubi.create.content.kinetics.gantry.GantryShaftBlockEntity;

/**
 * A gantry contraption whose anchor is a Steel Gantry Carriage rides the shaft twice as fast: the shaft's pinion speed
 * (Create caps it under half a block per tick) is doubled. Create checks block collisions once per tick before moving,
 * and its snapping on a hit relies on a move of under half a block, so a steel carriage's move is made in two halves
 * with the collision check repeated in between (on a hit the server disassembles, as Create does).
 */
@Mixin(GantryContraptionEntity.class)
public abstract class GantryContraptionEntitySteelMixin {

    @Unique
    private Contraption createevenmorerecipes$checkedContraption;
    @Unique
    private boolean createevenmorerecipes$steel;

    @Unique
    private boolean createevenmorerecipes$isSteel() {
        Contraption contraption = ((AbstractContraptionEntity) (Object) this).getContraption();
        if (contraption != createevenmorerecipes$checkedContraption) {
            createevenmorerecipes$checkedContraption = contraption;
            createevenmorerecipes$steel = contraption != null && SteelMovers.hasSteelCarriage(contraption);
        }
        return createevenmorerecipes$steel;
    }

    @WrapOperation(method = "checkPinionShaft",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/kinetics/gantry/GantryShaftBlockEntity;getPinionMovementSpeed()F"),
        remap = false)
    private float createevenmorerecipes$steelSpeed(GantryShaftBlockEntity shaft, Operation<Float> original) {
        float speed = original.call(shaft);
        return createevenmorerecipes$isSteel() ? speed * SteelMovers.SPEED_MULTIPLIER : speed;
    }

    @WrapOperation(method = "tickContraption",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/contraptions/gantry/GantryContraptionEntity;move(DDD)V"),
        remap = false)
    private void createevenmorerecipes$steelHalfSteps(GantryContraptionEntity entity, double x, double y, double z,
                                                      Operation<Void> original) {
        if (!createevenmorerecipes$isSteel()) {
            original.call(entity, x, y, z);
            return;
        }
        int steps = SteelMovers.SPEED_MULTIPLIER;
        for (int i = 0; i < steps; i++) {
            if (i > 0 && ContraptionCollider.collideBlocks(entity)) {
                if (!entity.level().isClientSide)
                    entity.disassemble();
                return;
            }
            original.call(entity, x / steps, y / steps, z / steps);
        }
    }
}

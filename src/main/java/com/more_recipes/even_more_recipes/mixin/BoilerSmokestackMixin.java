package com.more_recipes.even_more_recipes.mixin;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.more_recipes.even_more_recipes.infrastructure.smokestack.SmokestackDraft;
import com.simibubi.create.content.fluids.tank.BoilerData;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;

import net.minecraft.world.level.Level;

/**
 * Infrastructure I14: Smokestacks on a heated boiler's top add draft, +1 heat per 4 segments (at most +2), see
 * {@link SmokestackDraft#boilerBonus}. Added after Create sums the heaters under the tank (only when at least one heats
 * it: a stack alone heats nothing), before it decides between passive and active heat. Placing or removing a
 * Smokestack sets {@code needsHeatLevelUpdate}, so this reruns.
 */
@Mixin(value = BoilerData.class, remap = false)
public abstract class BoilerSmokestackMixin {

    @Shadow
    public int activeHeat;

    @Inject(method = "updateTemperature",
        at = @At(value = "FIELD", target = "Lcom/simibubi/create/content/fluids/tank/BoilerData;passiveHeat:Z",
            opcode = Opcodes.GETFIELD, ordinal = 1))
    private void createevenmorerecipes$smokestackDraft(FluidTankBlockEntity controller, CallbackInfoReturnable<Boolean> cir) {
        Level level = controller.getLevel();
        if (activeHeat > 0 && level != null)
            activeHeat += SmokestackDraft.boilerBonus(level, controller.getBlockPos(), controller.getWidth(), controller.getHeight());
    }
}

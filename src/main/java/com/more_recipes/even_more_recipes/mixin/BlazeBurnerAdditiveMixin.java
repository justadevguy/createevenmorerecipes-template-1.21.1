package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffItem;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;

import net.minecraft.world.item.ItemStack;

/**
 * Maintenance Fuel Economy: a fuel additive given to a Blaze Burner as if it were fuel (a Mechanical Arm, a click) is
 * applied as the buff instead. The caller uses up one item when this returns true, as for fuel.
 */
@Mixin(value = BlazeBurnerBlockEntity.class, remap = false)
public abstract class BlazeBurnerAdditiveMixin {

    @Inject(method = "tryUpdateFuel", at = @At("HEAD"), cancellable = true)
    private void createevenmorerecipes$additive(ItemStack stack, boolean forceOverflow, boolean simulate,
                                                CallbackInfoReturnable<Boolean> cir) {
        if (!(stack.getItem() instanceof BuffItem item) || item.grade().channel() != BuffChannel.FUEL)
            return;
        BlazeBurnerBlockEntity self = (BlazeBurnerBlockEntity) (Object) this;
        if (simulate || self.getLevel() == null || self.getLevel().isClientSide)
            cir.setReturnValue(MachineBuffs.canApply(self, item.grade()));
        else
            cir.setReturnValue(MachineBuffs.apply(self, item.grade(), item.grade().ticks()));
    }
}

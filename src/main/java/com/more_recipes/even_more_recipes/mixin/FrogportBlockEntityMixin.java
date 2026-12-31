package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.postal.bell.DeliveryBellBlock;
import com.more_recipes.even_more_recipes.postal.frog.FrogPondBlock;
import com.more_recipes.even_more_recipes.postal.frog.FrogSpeed;
import com.more_recipes.even_more_recipes.postal.frog.PondAware;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;

import net.minecraft.world.item.ItemStack;

/**
 * Frogport throw speed and arrival hook. Create chases the throw / catch animation, which paces how often a frogport moves a
 * package, to 1 at a fixed step per tick on both sides; the step is multiplied by {@link FrogSpeed#multiplier} (Cargo / Tiered
 * frogports and a Frog Pond next to any frogport). The pond answer is cached per frogport ({@link PondAware}): 0 = ask again.
 */
@Mixin(FrogportBlockEntity.class)
public abstract class FrogportBlockEntityMixin implements PondAware {

    @Unique
    private byte createevenmorerecipes$pond;

    @ModifyArg(method = "startAnimation", at = @At(value = "INVOKE",
        target = "Lnet/createmod/catnip/animation/LerpedFloat;chase(DDLnet/createmod/catnip/animation/LerpedFloat$Chaser;)Lnet/createmod/catnip/animation/LerpedFloat;"),
        index = 1, remap = false)
    private double createevenmorerecipes$throwSpeed(double speed) {
        return speed * FrogSpeed.multiplier((FrogportBlockEntity) (Object) this);
    }

    /** A Frogport catching a package (deposit = false, server side) rings the Delivery Bells next to it. */
    @Inject(method = "startAnimation", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$bell(ItemStack box, boolean deposit, CallbackInfo ci) {
        FrogportBlockEntity self = (FrogportBlockEntity) (Object) this;
        if (!deposit && self.getLevel() != null && !self.getLevel().isClientSide() && PackageItem.isPackage(box))
            DeliveryBellBlock.ringAround(self.getLevel(), self.getBlockPos());
    }

    @Override
    public boolean createevenmorerecipes$nearPond() {
        FrogportBlockEntity self = (FrogportBlockEntity) (Object) this;
        if (createevenmorerecipes$pond == 0 && self.getLevel() != null)
            createevenmorerecipes$pond = FrogPondBlock.isNextToPond(self.getLevel(), self.getBlockPos()) ? (byte) 2 : (byte) 1;
        return createevenmorerecipes$pond == 2;
    }

    @Override
    public void createevenmorerecipes$forgetPond() {
        createevenmorerecipes$pond = 0;
    }
}

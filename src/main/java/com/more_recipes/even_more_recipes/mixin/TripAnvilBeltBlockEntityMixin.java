package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripAnvilBelt;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripAnvils;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

/**
 * A Trip Anvil built into a belt segment (see TripAnvils): stored on the segment's block entity, saved and synced as
 * {@code TripAnvil}. Each server tick a segment that is no longer a flat middle segment drops its anvil.
 */
@Mixin(BeltBlockEntity.class)
public abstract class TripAnvilBeltBlockEntityMixin implements TripAnvilBelt {

    @Unique
    private boolean createevenmorerecipes$tripAnvil;

    @Override
    public boolean createevenmorerecipes$hasTripAnvil() {
        return createevenmorerecipes$tripAnvil;
    }

    @Override
    public void createevenmorerecipes$setTripAnvil(boolean anvil) {
        createevenmorerecipes$tripAnvil = anvil;
    }

    @Inject(method = "tick", at = @At("HEAD"), remap = false)
    private void createevenmorerecipes$checkTripAnvil(CallbackInfo ci) {
        if (!createevenmorerecipes$tripAnvil)
            return;
        BeltBlockEntity self = (BeltBlockEntity) (Object) this;
        if (self.getLevel() == null || self.getLevel().isClientSide || TripAnvils.canHoldAnvil(self.getBlockState()))
            return;
        TripAnvils.drop(self.getLevel(), self.getBlockPos());
        self.sendData();
    }

    @Inject(method = "write", at = @At("HEAD"), remap = false)
    private void createevenmorerecipes$writeTripAnvil(CompoundTag compound, HolderLookup.Provider registries,
                                                       boolean clientPacket, CallbackInfo ci) {
        if (createevenmorerecipes$tripAnvil)
            compound.putBoolean("TripAnvil", true);
    }

    @Inject(method = "read", at = @At("HEAD"), remap = false)
    private void createevenmorerecipes$readTripAnvil(CompoundTag compound, HolderLookup.Provider registries,
                                                      boolean clientPacket, CallbackInfo ci) {
        createevenmorerecipes$tripAnvil = compound.getBoolean("TripAnvil");
    }
}

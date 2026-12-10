package com.more_recipes.even_more_recipes.mixin;

import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.Lubricated;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

/**
 * Lubrication: every kinetic block entity stores a lubricant and the game time it lasts until ({@link Lubricated}),
 * saved and sent to the client with the block entity. Goggles show it; the client draws an occasional oil drip.
 * The rules are in {@link Lubrications}; only machines ({@link Lubrications#isMachine}) are ever lubricated.
 */
@Mixin(KineticBlockEntity.class)
public abstract class KineticBlockEntityLubricationMixin implements Lubricated {

    @Unique
    private @Nullable Lubricant createevenmorerecipes$lubricant;
    @Unique
    private long createevenmorerecipes$lubricatedUntil;

    @Override
    public @Nullable Lubricant createevenmorerecipes$getLubricant() {
        return createevenmorerecipes$lubricant;
    }

    @Override
    public long createevenmorerecipes$getLubricatedUntil() {
        return createevenmorerecipes$lubricatedUntil;
    }

    @Override
    public void createevenmorerecipes$setLubrication(@Nullable Lubricant lubricant, long until) {
        createevenmorerecipes$lubricant = lubricant;
        createevenmorerecipes$lubricatedUntil = until;
    }

    @Inject(method = "write", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$writeLubrication(CompoundTag compound, HolderLookup.Provider registries,
                                                        boolean clientPacket, CallbackInfo ci) {
        if (createevenmorerecipes$lubricant == null)
            return;
        compound.putString("CemrLubricant", createevenmorerecipes$lubricant.id());
        compound.putLong("CemrLubricatedUntil", createevenmorerecipes$lubricatedUntil);
    }

    @Inject(method = "read", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$readLubrication(CompoundTag compound, HolderLookup.Provider registries,
                                                       boolean clientPacket, CallbackInfo ci) {
        createevenmorerecipes$lubricant = compound.contains("CemrLubricant")
            ? Lubricant.byId(compound.getString("CemrLubricant")) : null;
        createevenmorerecipes$lubricatedUntil = compound.getLong("CemrLubricatedUntil");
    }

    @ModifyReturnValue(method = "addToGoggleTooltip", at = @At("RETURN"), remap = false)
    private boolean createevenmorerecipes$lubricationGoggles(boolean added, List<Component> tooltip, boolean sneaking) {
        KineticBlockEntity self = (KineticBlockEntity) (Object) this;
        boolean lubricated = Lubrications.addGoggleLines(self, tooltip);
        return MachineBuffs.addGoggleLines(self, tooltip) || lubricated || added;
    }

    @Inject(method = "tick", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$lubricationClientTick(CallbackInfo ci) {
        if (createevenmorerecipes$lubricant != null) {
            KineticBlockEntity self = (KineticBlockEntity) (Object) this;
            if (self.getLevel() != null && self.getLevel().isClientSide)
                Lubrications.clientTick(self);
        }
    }
}

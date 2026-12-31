package com.more_recipes.even_more_recipes.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.maintenance.BuffState;
import com.more_recipes.even_more_recipes.maintenance.Buffed;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

/**
 * Maintenance update: every Create smart block entity can carry buffs ({@link Buffed}). The state is null until the
 * first buff, so an unbuffed block entity pays one null check per tick. Saved as {@code CemrBuffs} and sent to the
 * client with the block entity; server ticks run the scheduled stress / pressure push, client ticks the particles.
 */
@Mixin(value = SmartBlockEntity.class, remap = false)
public abstract class SmartBlockEntityBuffMixin implements Buffed {

    @Unique
    private @Nullable BuffState createevenmorerecipes$buffState;

    @Override
    public @Nullable BuffState createevenmorerecipes$getBuffs() {
        return createevenmorerecipes$buffState;
    }

    @Override
    public BuffState createevenmorerecipes$buffs() {
        if (createevenmorerecipes$buffState == null)
            createevenmorerecipes$buffState = new BuffState();
        return createevenmorerecipes$buffState;
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void createevenmorerecipes$writeBuffs(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket,
                                                  CallbackInfo ci) {
        if (createevenmorerecipes$buffState != null)
            createevenmorerecipes$buffState.write(tag);
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void createevenmorerecipes$readBuffs(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket,
                                                 CallbackInfo ci) {
        if (tag.contains(BuffState.NBT_KEY) || tag.contains(BuffState.EXT_KEY))
            createevenmorerecipes$buffs().read(tag);
        else if (createevenmorerecipes$buffState != null)
            createevenmorerecipes$buffState.read(tag);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void createevenmorerecipes$tickBuffs(CallbackInfo ci) {
        BuffState state = createevenmorerecipes$buffState;
        if (state == null)
            return;
        SmartBlockEntity self = (SmartBlockEntity) (Object) this;
        if (self.getLevel() == null)
            return;
        if (self.getLevel().isClientSide)
            MachineBuffs.clientTick(self, state);
        else
            MachineBuffs.serverTick(self, state);
    }
}

package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.advanced_gauge.AdvancedFactoryGauge;
import com.more_recipes.even_more_recipes.advanced_gauge.AdvancedPanel;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

/**
 * Advanced Factory Gauge panels: a saved flag on Create's panel behaviour, and the limits it raises (inputs, request
 * interval, how far a wrench can move a connected panel). Link range is checked client-side, in
 * FactoryPanelConnectionHandlerMixin.
 */
@Mixin(FactoryPanelBehaviour.class)
public abstract class FactoryPanelBehaviourMixin implements AdvancedPanel {

    @Shadow(remap = false)
    public PanelSlot slot;

    @Unique
    private boolean createevenmorerecipes$advanced;

    @Override
    public boolean createevenmorerecipes$isAdvanced() {
        return createevenmorerecipes$advanced;
    }

    @Override
    public void createevenmorerecipes$setAdvanced(boolean advanced) {
        createevenmorerecipes$advanced = advanced;
    }

    @Inject(method = "write", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$writeAdvanced(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket,
                                                    CallbackInfo ci) {
        createevenmorerecipes$putAdvanced(nbt);
    }

    /** Schematics and blueprints. */
    @Inject(method = "writeSafe", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$writeSafeAdvanced(CompoundTag nbt, HolderLookup.Provider registries, CallbackInfo ci) {
        createevenmorerecipes$putAdvanced(nbt);
    }

    // Create stores each panel under its slot name; inactive panels write nothing, so there is no tag to add to.
    @Unique
    private void createevenmorerecipes$putAdvanced(CompoundTag nbt) {
        String key = CreateLang.asId(slot.name());
        if (createevenmorerecipes$advanced && nbt.contains(key))
            nbt.getCompound(key).putBoolean("Advanced", true);
    }

    @Inject(method = "read", at = @At("RETURN"), remap = false)
    private void createevenmorerecipes$readAdvanced(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket,
                                                   CallbackInfo ci) {
        createevenmorerecipes$advanced = nbt.getCompound(CreateLang.asId(slot.name())).getBoolean("Advanced");
    }

    @ModifyConstant(method = "addConnection", constant = @Constant(intValue = 9), remap = false)
    private int createevenmorerecipes$maxInputs(int max) {
        return createevenmorerecipes$advanced ? AdvancedFactoryGauge.MAX_INPUTS : max;
    }

    @ModifyReturnValue(method = "getConfigRequestIntervalInTicks", at = @At("RETURN"), remap = false)
    private int createevenmorerecipes$requestInterval(int ticks) {
        return createevenmorerecipes$advanced ? Math.min(ticks, AdvancedFactoryGauge.REQUEST_INTERVAL) : ticks;
    }

    /** Create refuses to move a panel more than 24 blocks from what it's connected to (16 + slack). */
    @ModifyConstant(method = "moveTo", constant = @Constant(doubleValue = 24.0), remap = false)
    private double createevenmorerecipes$moveRange(double range) {
        return createevenmorerecipes$advanced ? AdvancedFactoryGauge.RANGE + 8 : range;
    }
}

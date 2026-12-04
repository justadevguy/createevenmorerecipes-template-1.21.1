package com.more_recipes.even_more_recipes.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.advanced_gauge.AdvancedFactoryGauge;
import com.more_recipes.even_more_recipes.advanced_gauge.GaugeTier;
import com.more_recipes.even_more_recipes.advanced_gauge.TieredPanel;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts.CraftingEntry;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

/**
 * Factory gauge tiers: a saved tier on Create's panel behaviour, and the limits it raises (inputs, request interval,
 * how far a wrench can move a connected panel, restocker order size). Parallel tiers also batch requests: one
 * request asks for several crafts' worth of inputs and promises that many outputs. Link range is checked
 * client-side, in FactoryPanelConnectionHandlerMixin.
 */
@Mixin(FactoryPanelBehaviour.class)
public abstract class FactoryPanelBehaviourMixin implements TieredPanel {

    @Shadow(remap = false)
    public PanelSlot slot;
    @Shadow(remap = false)
    private int lastReportedLevelInStorage;
    @Shadow(remap = false)
    private int lastReportedPromises;

    @Unique
    private GaugeTier createevenmorerecipes$tier = GaugeTier.NORMAL;
    /** Crafts the request being built asks for (set after the request timer runs out, see tickRequests). */
    @Unique
    private int createevenmorerecipes$crafts = 1;

    @Override
    public GaugeTier createevenmorerecipes$getTier() {
        return createevenmorerecipes$tier;
    }

    @Override
    public void createevenmorerecipes$setTier(GaugeTier tier) {
        createevenmorerecipes$tier = tier;
    }

    // --- Saving ---

    @Inject(method = "write", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$writeTier(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket,
                                                CallbackInfo ci) {
        createevenmorerecipes$putTier(nbt);
    }

    /** Schematics and blueprints. */
    @Inject(method = "writeSafe", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$writeSafeTier(CompoundTag nbt, HolderLookup.Provider registries, CallbackInfo ci) {
        createevenmorerecipes$putTier(nbt);
    }

    // Create stores each panel under its slot name; inactive panels write nothing, so there is no tag to add to.
    @Unique
    private void createevenmorerecipes$putTier(CompoundTag nbt) {
        String key = CreateLang.asId(slot.name());
        if (createevenmorerecipes$tier.nbtKey != null && nbt.contains(key))
            nbt.getCompound(key).putBoolean(createevenmorerecipes$tier.nbtKey, true);
    }

    @Inject(method = "read", at = @At("RETURN"), remap = false)
    private void createevenmorerecipes$readTier(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket,
                                               CallbackInfo ci) {
        CompoundTag panel = nbt.getCompound(CreateLang.asId(slot.name()));
        createevenmorerecipes$tier = GaugeTier.NORMAL;
        for (GaugeTier tier : GaugeTier.values())
            if (tier.nbtKey != null && panel.getBoolean(tier.nbtKey))
                createevenmorerecipes$tier = tier;
    }

    // --- Limits ---

    @ModifyConstant(method = "addConnection", constant = @Constant(intValue = 9), remap = false)
    private int createevenmorerecipes$maxInputs(int max) {
        return AdvancedFactoryGauge.maxInputs((FactoryPanelBehaviour) (Object) this, max);
    }

    @ModifyReturnValue(method = "getConfigRequestIntervalInTicks", at = @At("RETURN"), remap = false)
    private int createevenmorerecipes$requestInterval(int ticks) {
        return AdvancedFactoryGauge.requestInterval((FactoryPanelBehaviour) (Object) this, ticks);
    }

    /** Create refuses to move a panel more than 24 blocks from what it's connected to (16 + slack). */
    @ModifyConstant(method = "moveTo", constant = @Constant(doubleValue = 24.0), remap = false)
    private double createevenmorerecipes$moveRange(double range) {
        return createevenmorerecipes$tier.isNormal() ? range : createevenmorerecipes$tier.range + 8;
    }

    /** Restocker orders: Create caps one order at 9 stacks of the item. */
    @ModifyConstant(method = "tryRestock", constant = @Constant(intValue = 9), remap = false)
    private int createevenmorerecipes$restockStacks(int stacks) {
        return AdvancedFactoryGauge.restockStacks((FactoryPanelBehaviour) (Object) this, stacks);
    }

    // --- Batch requests: tickRequests, from the point the request timer runs out. ---

    /**
     * Decide the batch size. tickStorageMonitor ran just before (same tick), so the last reported stock and
     * promises are current.
     */
    @Inject(method = "tickRequests", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBehaviour;resetTimer()V", shift = At.Shift.AFTER),
        remap = false)
    private void createevenmorerecipes$batchSize(CallbackInfo ci) {
        createevenmorerecipes$crafts = AdvancedFactoryGauge.craftsFor((FactoryPanelBehaviour) (Object) this,
            lastReportedLevelInStorage, lastReportedPromises);
    }

    /** Each input's amount (Create sums these per item, checks stock against the sum, then requests it). */
    @ModifyExpressionValue(method = "tickRequests", at = @At(value = "FIELD",
        target = "Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelConnection;amount:I"), remap = false)
    private int createevenmorerecipes$batchInputs(int amount) {
        return amount * createevenmorerecipes$crafts;
    }

    /** A Mechanical Crafter arrangement: one craft entry with a count; Create's repackager makes one package per craft. */
    @ModifyExpressionValue(method = "tickRequests", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/stockTicker/PackageOrderWithCrafts;singleRecipe(Ljava/util/List;)Lcom/simibubi/create/content/logistics/stockTicker/PackageOrderWithCrafts;"),
        remap = false)
    private PackageOrderWithCrafts createevenmorerecipes$batchCrafts(PackageOrderWithCrafts order) {
        if (createevenmorerecipes$crafts <= 1)
            return order;
        return new PackageOrderWithCrafts(order.orderedStacks(), List.of(
            new CraftingEntry(order.orderedCrafts().get(0).pattern(), createevenmorerecipes$crafts)));
    }

    /** The promised output. */
    @ModifyExpressionValue(method = "tickRequests", at = @At(value = "FIELD",
        target = "Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBehaviour;recipeOutput:I"), remap = false)
    private int createevenmorerecipes$batchOutput(int output) {
        return output * createevenmorerecipes$crafts;
    }
}

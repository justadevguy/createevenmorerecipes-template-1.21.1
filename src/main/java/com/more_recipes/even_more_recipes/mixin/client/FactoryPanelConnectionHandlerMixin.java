package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.advanced_gauge.AdvancedFactoryGauge;
import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackager;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnectionHandler;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

/**
 * Connecting gauges (checked on the client, before the connection packet is sent). Advanced Factory Gauges reach
 * further and take more inputs. {@code from} is the gauge receiving the input.
 */
@Mixin(FactoryPanelConnectionHandler.class)
public abstract class FactoryPanelConnectionHandlerMixin {

    private static final String GAUGE_TO_GAUGE = "checkForIssues(Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBehaviour;Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBehaviour;)Ljava/lang/String;";
    private static final String LINK_TO_GAUGE = "checkForIssues(Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBehaviour;Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelSupportBehaviour;)Ljava/lang/String;";

    @ModifyConstant(method = GAUGE_TO_GAUGE, constant = @Constant(intValue = 9), remap = false)
    private static int createevenmorerecipes$maxInputs(int max, @Local(argsOnly = true, ordinal = 0) FactoryPanelBehaviour from) {
        return AdvancedFactoryGauge.isAdvanced(from) ? AdvancedFactoryGauge.MAX_INPUTS : max;
    }

    /** Either end being advanced is enough, so an advanced output gauge can pull from distant normal ones. */
    @ModifyConstant(method = GAUGE_TO_GAUGE, constant = @Constant(doubleValue = 16.0), remap = false)
    private static double createevenmorerecipes$gaugeRange(double range, @Local(argsOnly = true, ordinal = 0) FactoryPanelBehaviour from,
                                                          @Local(argsOnly = true, ordinal = 1) FactoryPanelBehaviour to) {
        return AdvancedFactoryGauge.isAdvanced(from) || AdvancedFactoryGauge.isAdvanced(to) ? AdvancedFactoryGauge.RANGE : range;
    }

    /** Stock links, redstone links and display links feeding a gauge. */
    @ModifyConstant(method = LINK_TO_GAUGE, constant = @Constant(doubleValue = 16.0), remap = false)
    private static double createevenmorerecipes$linkRange(double range, @Local(argsOnly = true) FactoryPanelBehaviour from) {
        return AdvancedFactoryGauge.isAdvanced(from) ? AdvancedFactoryGauge.RANGE : range;
    }

    /** Create cancels a half-made connection once the player walks 16 blocks from the first gauge. */
    @ModifyConstant(method = "clientTick", constant = @Constant(doubleValue = 16.0), remap = false)
    private static double createevenmorerecipes$walkRange(double range, @Local FactoryPanelBehaviour at) {
        return AdvancedFactoryGauge.isAdvanced(at) ? AdvancedFactoryGauge.RANGE : range;
    }

    /** A gauge can't be relocated onto the face of a Compressed Packager either. */
    @WrapOperation(method = "clientTick", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"), remap = false)
    private static boolean createevenmorerecipes$compressedPackager(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        return CompressedPackager.isPackager(entry, state, original.call(entry, state));
    }
}

package com.more_recipes.even_more_recipes.mixin.client;

import java.util.EnumMap;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.advanced_gauge.AdvancedFactoryGauge;
import com.more_recipes.even_more_recipes.advanced_gauge.GaugeTier;
import com.more_recipes.even_more_recipes.advanced_gauge.client.GaugeTierPartials;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelModel;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

/** Gauge panels of our tiers are drawn with their recoloured panel models (purple, red, crimson). */
@Mixin(FactoryPanelModel.class)
public abstract class FactoryPanelModelMixin {

    @Unique
    private static final ModelProperty<Map<PanelSlot, GaugeTier>> PANEL_TIERS = new ModelProperty<>();

    @ModifyReturnValue(method = "gatherModelData", at = @At("RETURN"), remap = false)
    private ModelData.Builder createevenmorerecipes$panelTiers(ModelData.Builder builder,
                                                               @Local(argsOnly = true) BlockAndTintGetter world,
                                                               @Local(argsOnly = true) BlockPos pos) {
        Map<PanelSlot, GaugeTier> tiers = new EnumMap<>(PanelSlot.class);
        for (PanelSlot slot : PanelSlot.values()) {
            FactoryPanelBehaviour panel = FactoryPanelBehaviour.at(world, new FactoryPanelPosition(pos, slot));
            GaugeTier tier = AdvancedFactoryGauge.tier(panel);
            if (!tier.isNormal())
                tiers.put(slot, tier);
        }
        return builder.with(PANEL_TIERS, tiers);
    }

    @ModifyVariable(method = "addPanel", at = @At("STORE"), name = "factoryPanel", remap = false)
    private PartialModel createevenmorerecipes$tierPanel(PartialModel partial, @Local(argsOnly = true) PanelSlot slot,
                                                         @Local(argsOnly = true) ModelData data) {
        Map<PanelSlot, GaugeTier> tiers = data.get(PANEL_TIERS);
        GaugeTier tier = tiers == null ? null : tiers.get(slot);
        return tier == null ? partial : GaugeTierPartials.swap(partial, tier);
    }
}

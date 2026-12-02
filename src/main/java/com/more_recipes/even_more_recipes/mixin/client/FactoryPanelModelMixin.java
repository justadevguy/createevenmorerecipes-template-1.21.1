package com.more_recipes.even_more_recipes.mixin.client;

import java.util.EnumSet;
import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.advanced_gauge.AdvancedFactoryGauge;
import com.more_recipes.even_more_recipes.advanced_gauge.client.AdvancedGaugePartials;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelModel;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

/** Advanced gauge panels are drawn with the purple panel models. */
@Mixin(FactoryPanelModel.class)
public abstract class FactoryPanelModelMixin {

    @Unique
    private static final ModelProperty<Set<PanelSlot>> ADVANCED_SLOTS = new ModelProperty<>();

    @ModifyReturnValue(method = "gatherModelData", at = @At("RETURN"), remap = false)
    private ModelData.Builder createevenmorerecipes$advancedSlots(ModelData.Builder builder,
                                                                 @Local(argsOnly = true) BlockAndTintGetter world,
                                                                 @Local(argsOnly = true) BlockPos pos) {
        Set<PanelSlot> slots = EnumSet.noneOf(PanelSlot.class);
        for (PanelSlot slot : PanelSlot.values()) {
            FactoryPanelBehaviour panel = FactoryPanelBehaviour.at(world, new FactoryPanelPosition(pos, slot));
            if (AdvancedFactoryGauge.isAdvanced(panel))
                slots.add(slot);
        }
        return builder.with(ADVANCED_SLOTS, slots);
    }

    @ModifyVariable(method = "addPanel", at = @At("STORE"), name = "factoryPanel", remap = false)
    private PartialModel createevenmorerecipes$advancedPanel(PartialModel partial, @Local(argsOnly = true) PanelSlot slot,
                                                            @Local(argsOnly = true) ModelData data) {
        Set<PanelSlot> advanced = data.get(ADVANCED_SLOTS);
        return advanced != null && advanced.contains(slot) ? AdvancedGaugePartials.swap(partial) : partial;
    }
}

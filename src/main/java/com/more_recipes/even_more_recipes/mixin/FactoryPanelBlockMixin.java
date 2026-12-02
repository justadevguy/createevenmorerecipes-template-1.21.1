package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.advanced_gauge.AdvancedFactoryGauge;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Advanced Factory Gauges on Create's gauge block: accepted wherever Create accepts its gauge item, the panels they
 * add are marked advanced, and a removed advanced panel gives back an Advanced Factory Gauge.
 */
@Mixin(FactoryPanelBlock.class)
public abstract class FactoryPanelBlockMixin {

    // --- Placing: Create adds the panel in one of these three, depending on where the gauge is placed. ---

    /** A new gauge block (its first panel). */
    @WrapMethod(method = "setPlacedBy", remap = false)
    private void createevenmorerecipes$markNewBlock(Level level, BlockPos pos, BlockState state, LivingEntity placer,
                                                   ItemStack stack, Operation<Void> original) {
        AdvancedFactoryGauge.placing(level, pos, stack, () -> original.call(level, pos, state, placer, stack));
    }

    /** Clicking an existing gauge block with a gauge. */
    @WrapMethod(method = "useItemOn", remap = false)
    private ItemInteractionResult createevenmorerecipes$markClicked(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                                                   Player player, InteractionHand hand, BlockHitResult hit,
                                                                   Operation<ItemInteractionResult> original) {
        return AdvancedFactoryGauge.placing(level, pos, stack,
            () -> original.call(stack, state, level, pos, player, hand, hit));
    }

    /** Placing into a free slot of an existing gauge block (Create's canBeReplaced path). */
    @WrapMethod(method = "getStateForPlacement", remap = false)
    private BlockState createevenmorerecipes$markReplaced(BlockPlaceContext context, Operation<BlockState> original) {
        return AdvancedFactoryGauge.placing(context.getLevel(), context.getClickedPos(), context.getItemInHand(),
            () -> original.call(context));
    }

    @WrapOperation(method = {"useItemOn", "canBeReplaced"}, at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"), remap = false)
    private boolean createevenmorerecipes$acceptAdvanced(BlockEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return AdvancedFactoryGauge.isGaugeItem(entry, stack, original.call(entry, stack));
    }

    // --- Removing one panel (sneak-wrench, or breaking one of several): give back the matching item. ---

    @ModifyExpressionValue(method = {"lambda$onSneakWrenched$0", "lambda$tryDestroySubPanelFirst$3"},
        at = @At(value = "INVOKE", target = "Lcom/tterrag/registrate/util/entry/BlockEntry;asStack()Lnet/minecraft/world/item/ItemStack;"),
        remap = false)
    private static ItemStack createevenmorerecipes$removedItem(ItemStack gauge, @Local(argsOnly = true) PanelSlot slot,
                                                              @Local(argsOnly = true) FactoryPanelBlockEntity be) {
        return AdvancedFactoryGauge.itemFor(be.panels.get(slot), gauge);
    }
}

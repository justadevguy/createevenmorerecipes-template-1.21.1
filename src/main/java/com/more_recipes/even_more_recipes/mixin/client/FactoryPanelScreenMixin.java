package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.advanced_gauge.AdvancedFactoryGauge;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelScreen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Inputs 10-18 of an Advanced Factory Gauge. Create lays inputs out in rows of three from a fixed grid baked into
 * the window texture, so inputs past the ninth would land below it. They go in a second copy of the grid drawn to
 * the left of the window instead: same rows, shifted {@link #SHIFT_X} pixels left and three rows up.
 */
@Mixin(FactoryPanelScreen.class)
public abstract class FactoryPanelScreenMixin {

    @Unique
    private static final ResourceLocation GAUGE_TEXTURE = ResourceLocation.fromNamespaceAndPath("create", "textures/gui/factory_gauge.png");
    /** The 3x3 input grid in Create's texture, with its frame. Create's first input sits 12, 5 into it. */
    @Unique
    private static final int GRID_U = 88, GRID_V = 23, GRID_W = 80, GRID_H = 73;
    /** Create's first input is at x + 68; the second grid's first input at x - 72 (grid drawn at x - 84). */
    @Unique
    private static final int SHIFT_X = 140, SHIFT_Y = 60;

    @Shadow(remap = false)
    private FactoryPanelBehaviour behaviour;
    @Shadow(remap = false)
    private boolean restocker;
    @Shadow(remap = false)
    private boolean craftingActive;

    @Unique
    private boolean createevenmorerecipes$extraGrid() {
        return AdvancedFactoryGauge.isAdvanced(behaviour) && !restocker && !craftingActive;
    }

    /** After Create draws the window background (its third texture draw). */
    @Inject(method = "renderWindow", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/foundation/gui/AllGuiTextures;render(Lnet/minecraft/client/gui/GuiGraphics;II)V",
        ordinal = 2, shift = At.Shift.AFTER), remap = false)
    private void createevenmorerecipes$drawExtraGrid(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks,
                                                    CallbackInfo ci, @Local(name = "x") int x, @Local(name = "y") int y) {
        if (createevenmorerecipes$extraGrid())
            graphics.blit(GAUGE_TEXTURE, x + 68 - SHIFT_X - 12, y + GRID_V, GRID_U, GRID_V, GRID_W, GRID_H);
    }

    // Where inputs are drawn, clicked (to disconnect) and scrolled (to change the amount).

    @ModifyVariable(method = "renderInputItem", at = @At("STORE"), name = "inputX", remap = false)
    private int createevenmorerecipes$drawX(int inputX, @Local(argsOnly = true, ordinal = 0) int slot) {
        return slot >= 9 ? inputX - SHIFT_X : inputX;
    }

    @ModifyVariable(method = "renderInputItem", at = @At("STORE"), name = "inputY", remap = false)
    private int createevenmorerecipes$drawY(int inputY, @Local(argsOnly = true, ordinal = 0) int slot) {
        return slot >= 9 ? inputY - SHIFT_Y : inputY;
    }

    @ModifyVariable(method = {"mouseClicked", "mouseScrolled"}, at = @At("STORE"), name = "inputX", remap = false)
    private int createevenmorerecipes$mouseX(int inputX, @Local(name = "i") int i) {
        return i >= 9 ? inputX - SHIFT_X : inputX;
    }

    @ModifyVariable(method = {"mouseClicked", "mouseScrolled"}, at = @At("STORE"), name = "inputY", remap = false)
    private int createevenmorerecipes$mouseY(int inputY, @Local(name = "i") int i) {
        return i >= 9 ? inputY - SHIFT_Y : inputY;
    }
}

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
 * Inputs past the ninth (up to 18 on an Advanced Factory Gauge, 27 on the Parallel tiers). Create lays inputs out
 * in rows of three from a fixed grid baked into the window texture, so inputs past the ninth would land below it.
 * They go in extra copies of the grid drawn to the left of the window instead: inputs 10-18 in a second grid level
 * with Create's, inputs 19-27 in a third one under it.
 */
@Mixin(FactoryPanelScreen.class)
public abstract class FactoryPanelScreenMixin {

    @Unique
    private static final ResourceLocation GAUGE_TEXTURE = ResourceLocation.fromNamespaceAndPath("create", "textures/gui/factory_gauge.png");
    /** The 3x3 input grid in Create's texture, with its frame. Create's first input sits 12, 5 into it. */
    @Unique
    private static final int GRID_U = 88, GRID_V = 23, GRID_W = 80, GRID_H = 73;
    /** Create's first input is at x + 68; the extra grids' first inputs at x - 72 (grids drawn at x - 84). */
    @Unique
    private static final int SHIFT_X = 140;
    /**
     * Create puts input i at row i / 3, 20 pixels apart. The second grid moves rows 3-5 up to rows 0-2; the third
     * moves rows 6-8 to just under the second grid.
     */
    @Unique
    private static final int SHIFT_Y_SECOND = 60, SHIFT_Y_THIRD = 120 - GRID_H;

    @Shadow(remap = false)
    private FactoryPanelBehaviour behaviour;
    @Shadow(remap = false)
    private boolean restocker;
    @Shadow(remap = false)
    private boolean craftingActive;

    /** How many extra grids to draw: 0, 1 (18 inputs) or 2 (27 inputs). */
    @Unique
    private int createevenmorerecipes$extraGrids() {
        if (restocker || craftingActive)
            return 0;
        return (AdvancedFactoryGauge.maxInputs(behaviour, 9) - 1) / 9;
    }

    @Unique
    private static int createevenmorerecipes$shiftX(int slot, int x) {
        return slot >= 9 ? x - SHIFT_X : x;
    }

    @Unique
    private static int createevenmorerecipes$shiftY(int slot, int y) {
        return slot >= 18 ? y - SHIFT_Y_THIRD : slot >= 9 ? y - SHIFT_Y_SECOND : y;
    }

    /** After Create draws the window background (its third texture draw). */
    @Inject(method = "renderWindow", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/foundation/gui/AllGuiTextures;render(Lnet/minecraft/client/gui/GuiGraphics;II)V",
        ordinal = 2, shift = At.Shift.AFTER), remap = false)
    private void createevenmorerecipes$drawExtraGrids(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks,
                                                     CallbackInfo ci, @Local(name = "x") int x, @Local(name = "y") int y) {
        int grids = createevenmorerecipes$extraGrids();
        for (int i = 0; i < grids; i++)
            graphics.blit(GAUGE_TEXTURE, x + 68 - SHIFT_X - 12, y + GRID_V + i * GRID_H, GRID_U, GRID_V, GRID_W, GRID_H);
    }

    // Where inputs are drawn, clicked (to disconnect) and scrolled (to change the amount).

    @ModifyVariable(method = "renderInputItem", at = @At("STORE"), name = "inputX", remap = false)
    private int createevenmorerecipes$drawX(int inputX, @Local(argsOnly = true, ordinal = 0) int slot) {
        return createevenmorerecipes$shiftX(slot, inputX);
    }

    @ModifyVariable(method = "renderInputItem", at = @At("STORE"), name = "inputY", remap = false)
    private int createevenmorerecipes$drawY(int inputY, @Local(argsOnly = true, ordinal = 0) int slot) {
        return createevenmorerecipes$shiftY(slot, inputY);
    }

    @ModifyVariable(method = {"mouseClicked", "mouseScrolled"}, at = @At("STORE"), name = "inputX", remap = false)
    private int createevenmorerecipes$mouseX(int inputX, @Local(name = "i") int i) {
        return createevenmorerecipes$shiftX(i, inputX);
    }

    @ModifyVariable(method = {"mouseClicked", "mouseScrolled"}, at = @At("STORE"), name = "inputY", remap = false)
    private int createevenmorerecipes$mouseY(int inputY, @Local(name = "i") int i) {
        return createevenmorerecipes$shiftY(i, inputY);
    }
}

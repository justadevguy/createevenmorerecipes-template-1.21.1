package com.more_recipes.even_more_recipes.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.supply.FluidStock;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Fluids in the Stock Keeper: amounts in buckets, and clicks and scrolls that move buckets. */
@Mixin(StockKeeperRequestScreen.class)
public abstract class StockKeeperFluidMixin {

    @WrapOperation(method = "renderItemEntry", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/logistics/stockTicker/StockKeeperRequestScreen;drawItemCount(Lnet/minecraft/client/gui/GuiGraphics;II)V"),
        remap = false)
    private void createevenmorerecipes$buckets(StockKeeperRequestScreen screen, GuiGraphics graphics, int count, int shown,
                                               Operation<Void> original, @Local(argsOnly = true) BigItemStack entry) {
        if (!FluidStock.is(entry.stack)) {
            original.call(screen, graphics, count, shown);
            return;
        }
        String text = shown >= BigItemStack.INF ? "+" : FluidStock.format(shown).replace(" ", "");
        var font = net.minecraft.client.Minecraft.getInstance().font;
        graphics.pose().pushPose();
        graphics.pose().translate(19, 11, 0);
        graphics.pose().scale(0.6f, 0.6f, 1);
        graphics.drawString(font, text, -font.width(text), 0, 0xFFFFFFFF, true);
        graphics.pose().popPose();
    }

    /** A click moves 1 B, with Ctrl 10 B, with Shift 16 B. */
    @ModifyVariable(method = "mouseClicked", at = @At("STORE"), name = "transfer", remap = false)
    private int createevenmorerecipes$clickBuckets(int transfer, @Local BigItemStack entry) {
        if (!FluidStock.is(entry.stack))
            return transfer;
        return Screen.hasShiftDown() ? 16000 : Screen.hasControlDown() ? 10000 : 1000;
    }

    /** A scroll notch moves 1 B, with Ctrl 10 B. */
    @ModifyVariable(method = "mouseScrolled", at = @At("STORE"), name = "transfer", remap = false)
    private int createevenmorerecipes$scrollBuckets(int transfer, @Local BigItemStack entry) {
        return FluidStock.is(entry.stack) ? transfer * 1000 : transfer;
    }
}

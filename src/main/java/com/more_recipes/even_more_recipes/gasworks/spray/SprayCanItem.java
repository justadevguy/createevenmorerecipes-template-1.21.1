package com.more_recipes.even_more_recipes.gasworks.spray;

import com.more_recipes.even_more_recipes.fluids.cylinder.GasCylinderItem;
import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.fluids2.painter.PaintTargets;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/** A can of paint under pressure: 32 blocks per filling, recolouring what the Spray Painter can. */
public class SprayCanItem extends Item {

    static final int SPRAYS = 32;

    public SprayCanItem(Properties properties) {
        super(properties);
    }

    static boolean isEmptyCan(ItemStack can) {
        return GasCylinderItem.contents(can).isEmpty();
    }

    static void load(ItemStack can, FluidStack paint) {
        can.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(paint.copyWithAmount(SPRAYS)));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack can = context.getItemInHand();
        SimpleFluidContent content = GasCylinderItem.contents(can);
        if (content.isEmpty())
            return InteractionResult.PASS;
        var state = level.getBlockState(context.getClickedPos());
        String kind = PaintTargets.kindOf(content.getFluid());
        var target = kind == null ? null : PaintTargets.resultFor(state.getBlock(), kind);
        if (target == null)
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            PaintTargets.replace(level, context.getClickedPos(), state, target);
            FluidStack left = content.copy();
            left.shrink(1);
            if (left.isEmpty())
                can.remove(Canisters.FLUID_CONTENT.get());
            else
                can.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(left));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !isEmptyCan(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13f * GasCylinderItem.contents(stack).getAmount() / SPRAYS);
    }
}

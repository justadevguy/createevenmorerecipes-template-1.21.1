package com.more_recipes.even_more_recipes.gasworks.acetylene;

import java.util.List;

import com.more_recipes.even_more_recipes.canister.Canisters;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

/**
 * A hand item that holds Acetylene (the torches and the helmet lamp). Filled by Create's Spout, or by right-clicking a
 * tank that holds Acetylene.
 */
public class AcetyleneToolItem extends Item {

    public static final int CAPACITY = 1000;
    private static final int BAR_COLOR = 0xFFE070;

    public AcetyleneToolItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static boolean isAcetylene(FluidStack stack) {
        return !stack.isEmpty() && stack.is(Acetylene.gas());
    }

    public static FluidStack contents(ItemStack stack) {
        return stack.getOrDefault(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY).copy();
    }

    /** The item fluid handler: Acetylene only. */
    public static class Handler extends FluidHandlerItemStack {
        public Handler(ItemStack container) {
            super(Canisters.FLUID_CONTENT, container, CAPACITY);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return isAcetylene(stack);
        }

        @Override
        public boolean canFillFluidType(FluidStack fluid) {
            return isAcetylene(fluid);
        }
    }

    /** Takes {@code mb} out of the item; false (nothing taken) if it holds less. Creative always succeeds. */
    protected static boolean spend(ItemStack stack, boolean creative, int mb) {
        if (creative)
            return true;
        FluidStack held = contents(stack);
        if (held.getAmount() < mb)
            return false;
        held.shrink(mb);
        stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(held));
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return refill(context.getLevel(), context.getClickedPos(), context.getClickedFace(), context.getItemInHand());
    }

    protected static InteractionResult refill(Level level, BlockPos pos, Direction face, ItemStack stack) {
        FluidStack held = contents(stack);
        int space = CAPACITY - held.getAmount();
        if (space <= 0)
            return InteractionResult.PASS;
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, face);
        if (handler == null)
            return InteractionResult.PASS;
        FluidStack wanted = new FluidStack(Acetylene.gas(), space);
        if (handler.drain(wanted, IFluidHandler.FluidAction.SIMULATE).isEmpty())
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        FluidStack taken = handler.drain(wanted, IFluidHandler.FluidAction.EXECUTE);
        if (taken.isEmpty())
            return InteractionResult.PASS;
        stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(taken.copyWithAmount(held.getAmount() + taken.getAmount())));
        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.6f, 1.4f);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !contents(stack).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.min(13, Math.round(13f * contents(stack).getAmount() / CAPACITY));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("createevenmorerecipes.gasworks.acetylene_held", contents(stack).getAmount(), CAPACITY)
            .withStyle(ChatFormatting.GRAY));
    }
}

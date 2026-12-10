package com.more_recipes.even_more_recipes.oilworks.fuel;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.canister.Canisters;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

/**
 * The Jerrycan: holds {@value #CAPACITY} mB of one fuel from the fluid tag {@code createevenmorerecipes:jerrycan_fuels}
 * (the {@link Canisters#FLUID_CONTENT} component, exposed as an item fluid handler, so Create's Spout and Basin and
 * every tank that fills items work with it). Right-click a block with a fluid handler to give up to
 * {@value #TRANSFER} mB to it; sneak-click to take up to {@value #TRANSFER} mB from it. A Combustion Engine's item slot
 * takes a Jerrycan holding a fuel and drains it as fuel.
 */
public class JerrycanItem extends Item {

    public static final int CAPACITY = 2000;
    /** mB moved by one click on a block. */
    public static final int TRANSFER = 500;
    public static final TagKey<Fluid> FUELS =
        TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "jerrycan_fuels"));
    private static final int BAR_COLOR = 0xE0A020;

    public JerrycanItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    // ---- Contents -----------------------------------------------------------------------------------------------

    public static FluidStack contents(ItemStack stack) {
        return stack.getOrDefault(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY).copy();
    }

    public static boolean canCarry(FluidStack stack) {
        return !stack.isEmpty() && stack.is(FUELS);
    }

    /** Takes up to {@code mb} out of the can in place (no capability needed); returns what was taken. */
    public static FluidStack drain(ItemStack can, int mb) {
        FluidStack held = contents(can);
        int taken = Math.min(mb, held.getAmount());
        if (taken <= 0)
            return FluidStack.EMPTY;
        FluidStack out = held.copyWithAmount(taken);
        if (taken >= held.getAmount())
            can.remove(Canisters.FLUID_CONTENT.get());
        else
            can.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(held.copyWithAmount(held.getAmount() - taken)));
        return out;
    }

    /** The item fluid handler: fuels only, one fluid at a time. */
    public static class Handler extends FluidHandlerItemStack {
        public Handler(ItemStack container) {
            super(Canisters.FLUID_CONTENT, container, CAPACITY);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return canCarry(stack);
        }

        @Override
        public boolean canFillFluidType(FluidStack fluid) {
            return canCarry(fluid);
        }
    }

    // ---- Use ----------------------------------------------------------------------------------------------------

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        IFluidHandler block = level.getCapability(Capabilities.FluidHandler.BLOCK, context.getClickedPos(), context.getClickedFace());
        IFluidHandlerItem can = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (block == null || can == null)
            return InteractionResult.PASS;
        boolean take = player != null && player.isShiftKeyDown();
        IFluidHandler from = take ? block : can;
        IFluidHandler to = take ? can : block;
        if (FluidUtil.tryFluidTransfer(to, from, TRANSFER, false).isEmpty())
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        FluidStack moved = FluidUtil.tryFluidTransfer(to, from, TRANSFER, true);
        if (moved.isEmpty())
            return InteractionResult.PASS;
        level.playSound(null, context.getClickedPos(), take ? SoundEvents.BUCKET_FILL : SoundEvents.BUCKET_EMPTY,
            SoundSource.BLOCKS, 0.8f, 1.0f);
        return InteractionResult.CONSUME;
    }

    // ---- Display ------------------------------------------------------------------------------------------------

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
        FluidStack held = contents(stack);
        String cap = String.format("%,d", CAPACITY);
        if (held.isEmpty())
            tooltip.add(Component.translatable("createevenmorerecipes.jerrycan.empty", cap).withStyle(ChatFormatting.GRAY));
        else
            tooltip.add(Component.translatable("createevenmorerecipes.jerrycan.contents", held.getHoverName(),
                String.format("%,d", held.getAmount()), cap).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("createevenmorerecipes.jerrycan.usage", TRANSFER).withStyle(ChatFormatting.DARK_GRAY));
    }
}

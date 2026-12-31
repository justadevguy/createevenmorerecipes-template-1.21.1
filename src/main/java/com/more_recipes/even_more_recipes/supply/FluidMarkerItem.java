package com.more_recipes.even_more_recipes.supply;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/**
 * Names a fluid for a Factory Gauge or Dispensing Tap. Right-click a tank to copy its fluid, or hold a filled
 * container in the other hand and right-click; sneak + right-click in the air clears it.
 */
public class FluidMarkerItem extends Item {

    public FluidMarkerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, context.getClickedPos(),
            context.getClickedFace());
        Player player = context.getPlayer();
        if (handler == null || player == null)
            return InteractionResult.PASS;
        for (int tank = 0; tank < handler.getTanks(); tank++) {
            FluidStack fluid = handler.getFluidInTank(tank);
            if (fluid.isEmpty())
                continue;
            if (!level.isClientSide)
                mark(player, stack, fluid);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND
            : InteractionHand.MAIN_HAND);
        FluidStack fluid = FluidUtil.getFluidContained(other).orElse(FluidStack.EMPTY);
        if (!fluid.isEmpty()) {
            if (!level.isClientSide)
                mark(player, stack, fluid);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (player.isSecondaryUseActive() && !FluidStock.fluid(stack).isEmpty()) {
            if (!level.isClientSide) {
                stack.remove(SupplyChain.FLUID.get());
                stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    private static void mark(Player player, ItemStack stack, FluidStack fluid) {
        stack.set(SupplyChain.FLUID.get(), SimpleFluidContent.copyOf(fluid.copyWithAmount(1)));
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.fluid_marker.set",
            fluid.getHoverName()), true);
    }

    @Override
    public Component getName(ItemStack stack) {
        FluidStack fluid = FluidStock.fluid(stack);
        return fluid.isEmpty() ? super.getName(stack)
            : Component.translatable("createevenmorerecipes.fluid_marker.name", super.getName(stack), fluid.getHoverName());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes.fluid_marker").withStyle(ChatFormatting.GRAY));
    }
}

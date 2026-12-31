package com.more_recipes.even_more_recipes.pyro;

import java.util.List;

import com.more_recipes.even_more_recipes.canister.Canisters;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
 * The Oil Lighter: always lights, costs {@link #COST_MB} mB of Lamp Oil per light and holds {@link #CAPACITY}. It is an ordinary
 * item fluid container (the {@link Canisters#FLUID_CONTENT} component), so Create's Spout fills it; right-clicking a tank or drum
 * holding Lamp Oil (when there is nothing to light) refills it.
 */
public class OilLighterItem extends Item {

    public static final int CAPACITY = 250;
    public static final int COST_MB = 5;
    private static final int BAR_COLOR = 0xF0E8A0;

    public OilLighterItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    private static boolean isLampOil(FluidStack stack) {
        return !stack.isEmpty() && BuiltInRegistries.FLUID.getKey(stack.getFluid())
            .equals(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "lamp_oil"));
    }

    public static FluidStack contents(ItemStack stack) {
        return stack.getOrDefault(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY).copy();
    }

    /** The item fluid handler: Lamp Oil only. */
    public static class Handler extends FluidHandlerItemStack {
        public Handler(ItemStack container) {
            super(Canisters.FLUID_CONTENT, container, CAPACITY);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return isLampOil(stack);
        }

        @Override
        public boolean canFillFluidType(FluidStack fluid) {
            return isLampOil(fluid);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        ItemStack stack = context.getItemInHand();
        FluidStack held = contents(stack);
        boolean creative = player != null && player.getAbilities().instabuild;

        if (!held.isEmpty() || creative) {
            if ((creative || held.getAmount() >= COST_MB) && Ignition.canLight(level, pos, face, player)) {
                if (level.isClientSide)
                    return InteractionResult.SUCCESS;
                if (Ignition.light(level, pos, face, player, 1.5f) && !creative) {
                    held.shrink(COST_MB);
                    stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(held));
                }
                return InteractionResult.CONSUME;
            }
        }
        return refill(level, pos, face, stack, held);
    }

    private static InteractionResult refill(Level level, BlockPos pos, Direction face, ItemStack stack, FluidStack held) {
        int space = CAPACITY - held.getAmount();
        if (space <= 0)
            return InteractionResult.PASS;
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, face);
        if (handler == null)
            return InteractionResult.PASS;
        FluidStack probe = handler.drain(space, IFluidHandler.FluidAction.SIMULATE);
        if (!isLampOil(probe))
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        FluidStack taken = handler.drain(probe, IFluidHandler.FluidAction.EXECUTE);
        if (taken.isEmpty())
            return InteractionResult.PASS;
        stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(taken.copyWithAmount(held.getAmount() + taken.getAmount())));
        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.6f, 1.2f);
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
        FluidStack held = contents(stack);
        tooltip.add(Component.translatable(held.isEmpty() ? "createevenmorerecipes.pyro.lighter_empty" : "createevenmorerecipes.pyro.lighter_fuel",
            held.getAmount(), CAPACITY).withStyle(ChatFormatting.GRAY));
    }
}

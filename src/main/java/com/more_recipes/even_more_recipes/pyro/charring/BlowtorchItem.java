package com.more_recipes.even_more_recipes.pyro.charring;

import java.util.List;

import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.fluids.turbine.GasTurbineBlockEntity;
import com.more_recipes.even_more_recipes.pyro.Ignition;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

/**
 * The Blowtorch: a hand tool on a fuel gas (any fluid the Gas Turbine burns). Right-click lights what the ignition tools light
 * ({@link #LIGHT_COST} mB), chars a log or planks block on the spot ({@link #CHAR_COST} mB, same result as Bulk Charring), and sets a
 * mob you hit alight (4 s, {@link #HIT_COST} mB). Held as an item fluid container ({@link Canisters#FLUID_CONTENT}); Create's Spout
 * fills it and right-clicking a tank refills it.
 */
public class BlowtorchItem extends Item {

    public static final int CAPACITY = 500;
    public static final int LIGHT_COST = 5;
    public static final int CHAR_COST = 10;
    public static final int HIT_COST = 5;
    private static final int BAR_COLOR = 0x6FB6FF;

    public BlowtorchItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static FluidStack contents(ItemStack stack) {
        return stack.getOrDefault(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY).copy();
    }

    /** The item fluid handler: fuel gases only. */
    public static class Handler extends FluidHandlerItemStack {
        public Handler(ItemStack container) {
            super(Canisters.FLUID_CONTENT, container, CAPACITY);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return GasTurbineBlockEntity.isFuelGas(stack);
        }

        @Override
        public boolean canFillFluidType(FluidStack fluid) {
            return GasTurbineBlockEntity.isFuelGas(fluid);
        }
    }

    private static void spend(ItemStack stack, FluidStack held, int mb) {
        held.shrink(mb);
        stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(held));
    }

    /** The charred block for a log or planks block, keeping a log's axis; null for anything else. */
    private static BlockState charred(BlockState state) {
        if (state.is(BlockTags.LOGS) && state.hasProperty(RotatedPillarBlock.AXIS))
            return PyroCharring.CHARRED_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
        if (state.is(BlockTags.PLANKS))
            return PyroCharring.CHARRED_PLANKS.get().defaultBlockState();
        return null;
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

        BlockState target = charred(level.getBlockState(pos));
        if (target != null && (creative || held.getAmount() >= CHAR_COST)) {
            if (level.isClientSide)
                return InteractionResult.SUCCESS;
            level.setBlock(pos, target, 11);
            level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.7f, 1.3f);
            if (!creative)
                spend(stack, held, CHAR_COST);
            return InteractionResult.CONSUME;
        }
        if ((creative || held.getAmount() >= LIGHT_COST) && Ignition.canLight(level, pos, face, player)) {
            if (level.isClientSide)
                return InteractionResult.SUCCESS;
            if (Ignition.light(level, pos, face, player, 1.2f) && !creative)
                spend(stack, held, LIGHT_COST);
            return InteractionResult.CONSUME;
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
        if (!GasTurbineBlockEntity.isFuelGas(probe) || (!held.isEmpty() && !FluidStack.isSameFluidSameComponents(held, probe)))
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        FluidStack taken = handler.drain(probe, IFluidHandler.FluidAction.EXECUTE);
        if (taken.isEmpty())
            return InteractionResult.PASS;
        stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(taken.copyWithAmount(held.getAmount() + taken.getAmount())));
        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.6f, 1.4f);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        FluidStack held = contents(stack);
        boolean creative = attacker instanceof Player p && p.getAbilities().instabuild;
        if ((creative || held.getAmount() >= HIT_COST) && !target.fireImmune()) {
            target.setRemainingFireTicks(80);
            if (!creative)
                spend(stack, held, HIT_COST);
        }
        return super.hurtEnemy(stack, target, attacker);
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
        tooltip.add(Component.translatable(held.isEmpty() ? "createevenmorerecipes.pyro.blowtorch_empty" : "createevenmorerecipes.pyro.blowtorch_fuel",
            held.getAmount(), CAPACITY).withStyle(ChatFormatting.GRAY));
    }
}

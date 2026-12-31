package com.more_recipes.even_more_recipes.frontier2.gear;

import java.util.List;

import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.fluids2.drinks.FluidDrinkItem;
import com.more_recipes.even_more_recipes.fluids2.drinks.Fluids2Drinks;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

/**
 * The Waterskin: a leather flask holding {@link #CAPACITY} mB of a drink (the {@link Canisters#FLUID_CONTENT} component, exposed
 * as an item fluid handler so the Spout, Item Drain, Basin and Beverage Tap fill and empty it). Right-click a Water source to fill
 * an empty skin, right-click in the air to drink one {@link #SIP} mB sip: Water puts you out, Milk clears effects, Honey cures
 * Poison, and any drink of the {@code drinks} fluid tag does what its bottle does.
 */
public class WaterskinItem extends Item {

    public static final int CAPACITY = 1000;
    /** One drink: the same as a bottle ({@link Fluids2Drinks#SERVING}). */
    public static final int SIP = Fluids2Drinks.SERVING;
    public static final int USE_TICKS = 32;
    private static final int BAR_COLOR = 0x4A90D9;
    private static final ResourceLocation MILK = ResourceLocation.withDefaultNamespace("milk");
    private static final ResourceLocation HONEY = ResourceLocation.fromNamespaceAndPath("create", "honey");

    public WaterskinItem(Properties properties) {
        super(properties);
    }

    public static FluidStack contents(ItemStack stack) {
        return stack.getOrDefault(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY).copy();
    }

    private static void setContents(ItemStack stack, FluidStack fluid) {
        if (fluid.isEmpty())
            stack.remove(Canisters.FLUID_CONTENT.get());
        else
            stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(fluid));
    }

    /** What a skin takes: Water, Milk, Create Honey and every drink of the {@code drinks} fluid tag. */
    public static boolean canCarry(FluidStack stack) {
        if (stack.isEmpty())
            return false;
        if (stack.getFluid().isSame(Fluids.WATER) || stack.getFluid().is(Fluids2Drinks.DRINKS))
            return true;
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(stack.getFluid());
        return MILK.equals(id) || HONEY.equals(id);
    }

    /** The item fluid handler: drinks only, one fluid at a time. */
    public static class SkinHandler extends FluidHandlerItemStack {
        public SkinHandler(ItemStack container) {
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

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        FluidStack held = contents(stack);
        if (held.isEmpty()) {
            BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
            if (hit.getType() == HitResult.Type.BLOCK && level.mayInteract(player, hit.getBlockPos())) {
                BlockPos pos = hit.getBlockPos();
                BlockState state = level.getBlockState(pos);
                if (state.getFluidState().getType() == Fluids.WATER && state.getBlock() instanceof BucketPickup pickup) {
                    if (!level.isClientSide) {
                        if (pickup.pickupBlock(player, level, pos, state).isEmpty())
                            return InteractionResultHolder.pass(stack);
                        setContents(stack, new FluidStack(Fluids.WATER, CAPACITY));
                        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 1.0f, 1.0f);
                    }
                    return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
                }
            }
            return InteractionResultHolder.pass(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return USE_TICKS;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        FluidStack held = contents(stack);
        if (held.isEmpty() || level.isClientSide)
            return stack;
        boolean creative = entity instanceof Player player && player.getAbilities().instabuild;
        drink(held, entity);
        if (!creative) {
            held.shrink(SIP);
            setContents(stack, held);
        }
        level.playSound(null, entity.blockPosition(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8f, 1.0f);
        return stack;
    }

    /** One sip of {@code fluid}. */
    public static void drink(FluidStack fluid, LivingEntity entity) {
        Fluids2Drinks.Drink drink = Fluids2Drinks.byFluid(fluid.getFluid());
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid.getFluid());
        if (drink != null) {
            FluidDrinkItem.applyEffects(drink, entity);
            if (entity instanceof Player player)
                player.getFoodData().eat(drink.nutrition(), drink.saturation());
        } else if (MILK.equals(id)) {
            entity.removeAllEffects();
        } else if (HONEY.equals(id)) {
            entity.removeEffect(MobEffects.POISON);
            if (entity instanceof Player player)
                player.getFoodData().eat(2, 0.3f);
        } else {
            entity.clearFire();
        }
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
        if (held.isEmpty())
            tooltip.add(Component.translatable("createevenmorerecipes.waterskin.empty", CAPACITY).withStyle(ChatFormatting.GRAY));
        else
            tooltip.add(Component.translatable("createevenmorerecipes.waterskin.contents", held.getHoverName(), held.getAmount(), CAPACITY)
                .withStyle(ChatFormatting.GRAY));
    }
}

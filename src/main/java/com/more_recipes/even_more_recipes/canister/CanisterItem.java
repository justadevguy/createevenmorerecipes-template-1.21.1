package com.more_recipes.even_more_recipes.canister;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/**
 * A handheld fluid container holding {@link #capacity} mB of one fluid.
 * <ul>
 * <li>Clicking a block with a fluid handler (tank, basin, ...) moves everything that fits in one go. Right-click empties
 * the canister into the block (or fills it if the canister is empty, or if nothing can be emptied because the block is
 * full or holds another fluid); sneak + right-click fills it from the block.
 * This runs in {@link #onItemUseFirst}, before the block's own click handling, because Create's tanks would otherwise
 * empty an item only 1000 mB per click. A Deployer holding a canister does the same.</li>
 * <li>In the world it works like a bucket: right-click a source block scoops one bucket, sneak + right-click places
 * one bucket (through the fluid's own {@link BucketItem}, so vaporising and waterlogging behave as usual).</li>
 * </ul>
 */
public class CanisterItem extends Item {
    private static final int BAR_COLOR = 0x3FA9F5;

    public final int capacity;

    public CanisterItem(int capacity, Properties properties) {
        super(properties);
        this.capacity = capacity;
    }

    public static FluidStack contents(ItemStack stack) {
        return stack.getOrDefault(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY).copy();
    }

    // Blocks with a fluid handler: bulk transfer.

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        IFluidHandler block = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, context.getClickedFace());
        IFluidHandlerItem item = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (block == null || item == null)
            return InteractionResult.PASS;

        Player player = context.getPlayer();
        boolean sneak = player != null && player.isSecondaryUseActive();
        boolean fill = sneak || item.getFluidInTank(0).isEmpty();
        // A plain right-click that can't empty anything (the block is full or holds another fluid) fills instead.
        if (!fill && FluidUtil.tryFluidTransfer(block, item, Integer.MAX_VALUE, false).isEmpty())
            fill = true;
        IFluidHandler from = fill ? block : item;
        IFluidHandler to = fill ? item : block;

        // Nothing would move: let the block handle the click as usual.
        if (FluidUtil.tryFluidTransfer(to, from, Integer.MAX_VALUE, false).isEmpty())
            return InteractionResult.PASS;

        if (!level.isClientSide) {
            FluidStack moved = FluidUtil.tryFluidTransfer(to, from, Integer.MAX_VALUE, true);
            if (!moved.isEmpty())
                playSound(level, pos, moved.getFluid(), fill);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // The world: scoop or place one bucket.

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        IFluidHandlerItem handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (handler == null)
            return InteractionResultHolder.pass(stack);

        boolean place = player.isSecondaryUseActive();
        BlockHitResult hit = getPlayerPOVHitResult(level, player, place ? ClipContext.Fluid.NONE : ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK)
            return InteractionResultHolder.pass(stack);

        BlockPos pos = hit.getBlockPos();
        Direction face = hit.getDirection();
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos.relative(face), face, stack))
            return InteractionResultHolder.fail(stack);

        boolean done = place ? place(level, player, hit, handler) : scoop(level, player, pos, handler);
        if (!done)
            return InteractionResultHolder.fail(stack);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static boolean scoop(Level level, Player player, BlockPos pos, IFluidHandlerItem handler) {
        BlockState state = level.getBlockState(pos);
        FluidState fluidState = level.getFluidState(pos);
        if (!fluidState.isSource() || !(state.getBlock() instanceof BucketPickup pickup))
            return false;
        // Check there is room for this fluid before taking it out of the world.
        FluidStack probe = new FluidStack(fluidState.getType(), Canisters.BUCKET);
        if (handler.fill(probe, FluidAction.SIMULATE) != Canisters.BUCKET)
            return false;

        ItemStack bucket = pickup.pickupBlock(player, level, pos, state);
        if (bucket.isEmpty())
            return false;
        handler.fill(FluidUtil.getFluidContained(bucket).orElse(probe), FluidAction.EXECUTE);
        player.playSound(sound(probe.getFluid(), true), 1f, 1f);
        level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
        return true;
    }

    private static boolean place(Level level, Player player, BlockHitResult hit, IFluidHandlerItem handler) {
        FluidStack stored = handler.getFluidInTank(0);
        if (stored.getAmount() < Canisters.BUCKET || !(stored.getFluid().getBucket() instanceof BucketItem bucket))
            return false;

        // Like BucketItem: fill a waterloggable block in place, otherwise place in front of the clicked face.
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        BlockPos target = state.getBlock() instanceof LiquidBlockContainer container
            && container.canPlaceLiquid(player, level, pos, state, bucket.content) ? pos : pos.relative(hit.getDirection());

        if (!bucket.emptyContents(player, level, target, hit, new ItemStack(bucket)))
            return false;
        handler.drain(Canisters.BUCKET, FluidAction.EXECUTE);
        return true;
    }

    private static SoundEvent sound(Fluid fluid, boolean fill) {
        SoundEvent sound = fluid.getFluidType().getSound(fill ? SoundActions.BUCKET_FILL : SoundActions.BUCKET_EMPTY);
        return sound != null ? sound
            : fill ? net.minecraft.sounds.SoundEvents.BUCKET_FILL : net.minecraft.sounds.SoundEvents.BUCKET_EMPTY;
    }

    private static void playSound(Level level, BlockPos pos, Fluid fluid, boolean fill) {
        level.playSound(null, pos, sound(fluid, fill), SoundSource.BLOCKS, 1f, 1f);
    }

    // Display: name with the fluid, fill bar and contents tooltip.

    /** "Steel Canister (Lava)" when filled, so Stock Tickers list (and their search finds) canisters by fluid. */
    @Override
    public Component getName(ItemStack stack) {
        FluidStack fluid = contents(stack);
        if (fluid.isEmpty())
            return super.getName(stack);
        return Component.translatable("createevenmorerecipes.canister.filled_name", super.getName(stack), fluid.getHoverName());
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !contents(stack).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.min(13, Math.round(13f * contents(stack).getAmount() / capacity));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        FluidStack fluid = contents(stack);
        String key = "tooltip." + CreateEvenMoreRecipes.MODID + ".canister.";
        tooltip.add((fluid.isEmpty()
            ? Component.translatable(key + "empty", mb(capacity))
            : Component.translatable(key + "contents", fluid.getHoverName(), mb(fluid.getAmount()), mb(capacity)))
            .withStyle(ChatFormatting.GRAY));
    }

    private static String mb(int amount) {
        return String.format("%,d", amount);
    }
}

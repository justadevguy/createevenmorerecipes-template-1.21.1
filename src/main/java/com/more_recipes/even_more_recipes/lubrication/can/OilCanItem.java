package com.more_recipes.even_more_recipes.lubrication.can;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

/**
 * An Oil Can: holds one lubricant fluid (the {@link Canisters#FLUID_CONTENT} component, exposed as an item fluid
 * handler). Right-click a machine to oil it for {@link #APPLY_TICKS}; the Steel Oil Can ({@code area}) oils every
 * machine in the 3x3x3 cube around the clicked block. Right-click a tank or drum holding a lubricant to refill it.
 */
public class OilCanItem extends Item {

    /** Lubrication one application grants: 5 minutes. */
    public static final int APPLY_TICKS = 6000;
    private static final int BAR_COLOR = 0xD8A32B;

    public final int capacity;
    public final boolean area;

    public OilCanItem(Properties properties, int capacity, boolean area) {
        super(properties);
        this.capacity = capacity;
        this.area = area;
    }

    // ---- Contents -----------------------------------------------------------------------------------------------

    public static FluidStack contents(ItemStack stack) {
        return stack.getOrDefault(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY).copy();
    }

    private static void setContents(ItemStack stack, FluidStack fluid) {
        if (fluid.isEmpty())
            stack.remove(Canisters.FLUID_CONTENT.get());
        else
            stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(fluid));
    }

    /** The item fluid handler: lubricants only, one fluid at a time. */
    public static class CanHandler extends FluidHandlerItemStack {
        public CanHandler(ItemStack container, int capacity) {
            super(Canisters.FLUID_CONTENT, container, capacity);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return Lubricant.isLubricant(stack);
        }

        @Override
        public boolean canFillFluidType(FluidStack fluid) {
            return Lubricant.isLubricant(fluid);
        }
    }

    // ---- Use ----------------------------------------------------------------------------------------------------

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        FluidStack held = contents(stack);
        boolean creative = player != null && player.getAbilities().instabuild;

        if (Lubricant.isLubricant(held) && Lubrications.machineAt(level, pos) != null)
            return oil(level, pos, player, stack, held, creative);

        return refill(level, pos, context.getClickedFace(), stack, held);
    }

    private InteractionResult oil(Level level, BlockPos pos, @Nullable Player player, ItemStack stack, FluidStack held,
                                  boolean creative) {
        Lubricant lub = Lubricant.forFluid(held);
        List<BlockEntity> machines = machines(level, pos);
        if (level.isClientSide) {
            for (BlockEntity machine : machines)
                if (Lubrications.canApply(machine, lub))
                    return InteractionResult.SUCCESS;
            return InteractionResult.FAIL;
        }
        int amount = held.getAmount();
        int oiled = 0;
        BlockPos last = pos;
        for (BlockEntity machine : machines) {
            if (amount <= 0)
                break;
            if (!Lubrications.canApply(machine, lub))
                continue;
            int cost = Mth_ceil(OilCanItem.APPLY_TICKS, lub.ticksPerMb()) * Lubrications.costMultiplier(machine);
            int ticks = APPLY_TICKS;
            int paid = cost;
            if (!creative && amount < cost) {
                ticks = (int) ((long) amount * lub.ticksPerMb() / Lubrications.costMultiplier(machine));
                paid = amount;
            }
            if (ticks <= 0 || !Lubrications.apply(machine, lub, ticks))
                continue;
            if (!creative)
                amount -= paid;
            oiled++;
            last = machine.getBlockPos();
            if (level instanceof ServerLevel server)
                server.sendParticles(ParticleTypes.DRIPPING_HONEY, last.getX() + 0.5, last.getY() + 0.9,
                    last.getZ() + 0.5, 6, 0.3, 0.2, 0.3, 0);
        }
        if (oiled == 0) {
            if (player != null)
                player.displayClientMessage(Component.translatable("createevenmorerecipes.oil_can.refused"), true);
            return InteractionResult.FAIL;
        }
        if (!creative) {
            held.setAmount(amount);
            setContents(stack, held);
        }
        level.playSound(null, pos, SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, 0.8f, 1.2f);
        level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.6f, 1.0f);
        if (player != null)
            player.displayClientMessage(Component.translatable("createevenmorerecipes.oil_can.oiled", oiled,
                lub.displayName()), true);
        return InteractionResult.CONSUME;
    }

    private static int Mth_ceil(int ticks, int ticksPerMb) {
        return (ticks + ticksPerMb - 1) / ticksPerMb;
    }

    /** The machines to oil: the clicked one, or for the area can every machine in the 3x3x3 cube (clicked first). */
    private List<BlockEntity> machines(Level level, BlockPos pos) {
        Set<BlockEntity> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        List<BlockEntity> result = new java.util.ArrayList<>();
        BlockEntity first = Lubrications.machineAt(level, pos);
        if (first != null && seen.add(first))
            result.add(first);
        if (!area)
            return result;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            BlockEntity machine = Lubrications.machineAt(level, p);
            if (machine != null && seen.add(machine))
                result.add(machine);
        }
        return result;
    }

    private InteractionResult refill(Level level, BlockPos pos, Direction face, ItemStack stack, FluidStack held) {
        int space = capacity - held.getAmount();
        if (space <= 0)
            return InteractionResult.PASS;
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, face);
        if (handler == null)
            return InteractionResult.PASS;
        FluidStack drained = FluidStack.EMPTY;
        if (!held.isEmpty()) {
            drained = handler.drain(held.copyWithAmount(space), IFluidHandler.FluidAction.SIMULATE);
        } else {
            for (Lubricant lubricant : Lubricant.FLUIDS) {
                FluidStack probe = new FluidStack(lubricant.fluid().get(), space);
                drained = handler.drain(probe, IFluidHandler.FluidAction.SIMULATE);
                if (!drained.isEmpty() && drained.getFluid().isSame(probe.getFluid()))
                    break;
                drained = FluidStack.EMPTY;
            }
        }
        if (drained.isEmpty() || !Lubricant.isLubricant(drained)
            || (!held.isEmpty() && !FluidStack.isSameFluidSameComponents(held, drained)))
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        FluidStack taken = handler.drain(drained, IFluidHandler.FluidAction.EXECUTE);
        if (taken.isEmpty())
            return InteractionResult.PASS;
        FluidStack result = taken.copy();
        result.setAmount(held.getAmount() + taken.getAmount());
        setContents(stack, result);
        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.8f, 1.0f);
        return InteractionResult.CONSUME;
    }

    // ---- Display ------------------------------------------------------------------------------------------------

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
        super.appendHoverText(stack, context, tooltip, flag);
        FluidStack held = contents(stack);
        String cap = String.format("%,d", capacity);
        if (held.isEmpty()) {
            tooltip.add(Component.translatable("createevenmorerecipes.oil_can.empty", cap).withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("createevenmorerecipes.oil_can.contents", held.getHoverName(),
                String.format("%,d", held.getAmount()), cap).withStyle(ChatFormatting.GRAY));
            Lubricant lub = Lubricant.forFluid(held);
            if (lub != null)
                tooltip.add(Component.translatable("createevenmorerecipes.oil_can.speed",
                    Lubrications.formatFactor(lub.speed())).withStyle(ChatFormatting.GOLD));
        }
        tooltip.add(Component.translatable(area ? "createevenmorerecipes.oil_can.usage_area"
            : "createevenmorerecipes.oil_can.usage").withStyle(ChatFormatting.DARK_GRAY));
    }
}

package com.more_recipes.even_more_recipes.maintenance;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.lubrication.Lubrications;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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

/**
 * A Maintenance buff item (packs, pads and mounts, additives, charges, reagents): right-click a block that takes its
 * channel (a player, or a Deployer in Use mode) to buff it for {@link BuffGrade#ticks()}. Uses one item; refused (and
 * kept) by the stacking rules. A HIGH-priority click listener in {@link Maintenance} runs this before a machine's own
 * {@code useItemOn}.
 */
public class BuffItem extends Item {

    private final BuffGrade grade;

    public BuffItem(Properties properties, BuffGrade grade) {
        super(properties);
        this.grade = grade;
    }

    public BuffGrade grade() {
        return grade;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return applyTo(context.getLevel(), context.getClickedPos(), context.getItemInHand(), context.getPlayer());
    }

    /** Applies one of {@code stack} to the block at {@code pos}; PASS when the block does not take this channel. */
    public InteractionResult applyTo(Level level, BlockPos pos, ItemStack stack, @Nullable Player player) {
        BlockEntity be = MachineBuffs.targetAt(level, pos, grade.channel());
        if (be == null)
            return InteractionResult.PASS;
        MachineBuffs.Refusal refusal = MachineBuffs.check(be, grade);
        if (refusal != null) {
            if (player != null && !level.isClientSide)
                player.displayClientMessage(Component.translatable("createevenmorerecipes.maintenance.refused."
                    + refusal.name().toLowerCase(java.util.Locale.ROOT)), true);
            return InteractionResult.FAIL;
        }
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!MachineBuffs.apply(be, grade, grade.ticks()))
            return InteractionResult.FAIL;
        level.playSound(null, pos, sound(), SoundSource.BLOCKS, 0.8f, 1.1f);
        if (player == null || !player.getAbilities().instabuild)
            stack.shrink(1);
        if (player instanceof ServerPlayer serverPlayer)
            awardAdvancements(serverPlayer, be);
        return InteractionResult.CONSUME;
    }

    private net.minecraft.sounds.SoundEvent sound() {
        return switch (grade.channel()) {
            case COOLING -> SoundEvents.GLASS_PLACE;
            case DAMPING -> SoundEvents.WOOL_PLACE;
            case FUEL -> SoundEvents.FIRECHARGE_USE;
            case OVERDRIVE -> SoundEvents.BEACON_POWER_SELECT;
            default -> SoundEvents.BREWING_STAND_BREW;
        };
    }

    /** Fully Serviced and Overclocked, for the player whose buff got the machine there. */
    public static void awardAdvancements(ServerPlayer player, BlockEntity be) {
        if (MachineBuffs.servicedCount(be) >= MachineBuffs.SERVICED_CHANNELS)
            MaintenanceAdvancements.FULLY_SERVICED.get().trigger(player);
        if (MachineBuffs.uncappedSpeed(be) >= MachineBuffs.MAX_CAP && MachineBuffs.cap(be) >= MachineBuffs.MAX_CAP)
            MaintenanceAdvancements.OVERCLOCKED.get().trigger(player);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("createevenmorerecipes.maintenance.item_tooltip",
            Component.translatable(grade.channel().langKey()), MachineBuffs.effect(null, grade),
            MachineBuffs.time(grade.ticks())).withStyle(grade.channel().color()));
        if (grade.capBonus() > 0)
            tooltip.add(Component.translatable("createevenmorerecipes.maintenance.cap_tooltip",
                Lubrications.formatFactor(grade.capBonus())).withStyle(ChatFormatting.GRAY));
        if (grade.channel() == BuffChannel.OVERDRIVE)
            tooltip.add(Component.translatable("createevenmorerecipes.maintenance.overdrive_tooltip",
                MachineBuffs.time(BuffGrades.OVERDRIVE_COOLDOWN)).withStyle(ChatFormatting.GRAY));
    }
}

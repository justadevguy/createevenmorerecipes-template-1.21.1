package com.more_recipes.even_more_recipes.lubrication;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * A grease: right-click a machine (a player, or a Deployer in Use mode) to lubricate it for the grade's
 * {@link Lubricant#greaseTicks()}. Uses one item; refused (and kept) while a faster lubricant is on the machine.
 */
public class GreaseItem extends Item {

    private final String lubricantId;

    public GreaseItem(Properties properties, String lubricantId) {
        super(properties);
        this.lubricantId = lubricantId;
    }

    public Lubricant lubricant() {
        return Lubricant.byId(lubricantId);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockEntity be = Lubrications.machineAt(level, context.getClickedPos());
        if (be == null)
            return InteractionResult.PASS;
        Lubricant lubricant = lubricant();
        if (!Lubrications.canApply(be, lubricant))
            return InteractionResult.FAIL;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!Lubrications.apply(be, lubricant, lubricant.greaseTicks()))
            return InteractionResult.FAIL;
        level.playSound(null, context.getClickedPos(), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, 0.8f, 1.2f);
        if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild)
            context.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Lubricant lubricant = lubricant();
        tooltip.add(Component.translatable("createevenmorerecipes.lubrication.grease_tooltip",
            Lubrications.formatFactor(lubricant.speed()), lubricant.greaseTicks() / 1200).withStyle(ChatFormatting.GOLD));
    }
}

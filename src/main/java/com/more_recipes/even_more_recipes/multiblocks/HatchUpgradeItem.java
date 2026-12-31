package com.more_recipes.even_more_recipes.multiblocks;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Right-click any placed Grand Multiblock hatch or Kinetic Port to upgrade its {@link HatchTier}
 * in place without breaking or rebuilding the multiblock shell.
 */
public class HatchUpgradeItem extends Item {

    public final HatchTier targetTier;

    public HatchUpgradeItem(Properties properties, HatchTier targetTier) {
        super(properties);
        this.targetTier = targetTier;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!state.hasProperty(MultiblockHatchBlock.TIER))
            return InteractionResult.PASS;
        if (!(state.getBlock() instanceof MultiblockHatchBlock) && !(state.getBlock() instanceof KineticPortBlock))
            return InteractionResult.PASS;

        HatchTier current = state.getValue(MultiblockHatchBlock.TIER);
        Player player = context.getPlayer();
        if (!current.canUpgradeTo(targetTier)) {
            if (!level.isClientSide && player != null) {
                player.displayClientMessage(
                    Component.literal("Hatch is already " + current.displayName + " tier or higher.")
                        .withStyle(ChatFormatting.YELLOW), true);
            }
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, state.setValue(MultiblockHatchBlock.TIER, targetTier));
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof MultiblockHatchBlockEntity h)
                h.notifyControllerDirty();
            else if (be instanceof KineticPortBlockEntity k)
                k.notifyControllerDirty();
            if (player != null && !player.getAbilities().instabuild)
                context.getItemInHand().shrink(1);
            level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5f, 1.25f);
            if (player != null) {
                player.displayClientMessage(
                    Component.literal("Upgraded hatch to " + targetTier.displayName + " (" + targetTier.multiplier + "x)!")
                        .withStyle(ChatFormatting.GREEN), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}

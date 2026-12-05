package com.more_recipes.even_more_recipes.workshop.honey;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;

/**
 * The (empty) Apiary Frame: used on a beehive or bee nest it slots into the hive, one frame per hive
 * ({@link ApiaryFrames}). Deployers can do the same through {@link #useOn}.
 */
public class ApiaryFrameItem extends Item {

    public ApiaryFrameItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level.getBlockEntity(context.getClickedPos()) instanceof BeehiveBlockEntity hive))
            return InteractionResult.PASS;
        // The client can't see a hive's frame (attachments aren't synced), so it just swings; the server decides.
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        Player player = context.getPlayer();
        if (ApiaryFrames.hasFrame(hive)) {
            if (player != null)
                player.displayClientMessage(Component.translatable("createevenmorerecipes.honey.frame_present"), true);
            return InteractionResult.PASS;
        }
        ApiaryFrames.setFrame(hive, true);
        if (player == null || !player.hasInfiniteMaterials())
            context.getItemInHand().shrink(1);
        level.playSound(null, context.getClickedPos(), SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 1, 1);
        return InteractionResult.SUCCESS;
    }
}

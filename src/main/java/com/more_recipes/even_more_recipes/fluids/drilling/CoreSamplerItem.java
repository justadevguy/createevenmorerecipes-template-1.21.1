package com.more_recipes.even_more_recipes.fluids.drilling;

import com.more_recipes.even_more_recipes.fluids.crude.OilDeposit;
import com.more_recipes.even_more_recipes.fluids.crude.OilDeposits;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;

/** Takes a core from the ground: reports the chunk's shallow oil, deep reservoir, depths and pressure. */
public class CoreSamplerItem extends Item {

    public static final String KEY = "createevenmorerecipes.fluids.core_sampler.";
    public static final int USES = 64;
    private static final int COOLDOWN = 40;

    public CoreSamplerItem(Properties properties) {
        super(properties.durability(USES));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null)
            return InteractionResult.PASS;
        if (!(context.getLevel() instanceof ServerLevel level))
            return InteractionResult.SUCCESS;
        // The clicked block, not the player: a chunk position, so it stays right on a Sable sub-level.
        ChunkPos pos = new ChunkPos(context.getClickedPos());
        LevelChunk chunk = level.getChunk(pos.x, pos.z);
        OilDeposit shallow = OilDeposits.get(level, chunk);
        DeepReservoir deep = DeepReservoirs.get(level, chunk);
        int shallowDepth = DeepReservoirs.shallowDepth(level.getSeed(), pos);

        if (shallow.exists())
            player.sendSystemMessage(Component.translatable(KEY + (shallow.sour() ? "shallow_sour" : "shallow_sweet"),
                shallowDepth, shallow.remainingMb() / 1000, shallow.capacityBuckets()).withStyle(ChatFormatting.GREEN));
        else
            player.sendSystemMessage(Component.translatable(KEY + "shallow_none").withStyle(ChatFormatting.GRAY));
        if (deep.exists())
            player.sendSystemMessage(Component.translatable(KEY + (deep.sour() ? "deep_sour" : "deep_sweet"), deep.depth(),
                deep.currentBar(), deep.remainingMb() / 1000, deep.capacityBuckets()).withStyle(ChatFormatting.GOLD));
        else
            player.sendSystemMessage(Component.translatable(KEY + "deep_none").withStyle(ChatFormatting.GRAY));
        if (deep.drilled() > 0)
            player.sendSystemMessage(Component.translatable(KEY + "drilled", deep.drilled()).withStyle(ChatFormatting.AQUA));
        if (deep.cased() > 0)
            player.sendSystemMessage(Component.translatable(KEY + (deep.perforated() ? "cased_perforated" : "cased"), deep.cased())
                .withStyle(ChatFormatting.AQUA));

        context.getItemInHand().hurtAndBreak(1, player, context.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
            ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        player.getCooldowns().addCooldown(this, COOLDOWN);
        return InteractionResult.CONSUME;
    }
}

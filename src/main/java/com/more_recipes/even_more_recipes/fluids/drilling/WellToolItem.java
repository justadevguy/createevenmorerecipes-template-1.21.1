package com.more_recipes.even_more_recipes.fluids.drilling;

import com.more_recipes.even_more_recipes.fluids.crude.WellheadBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Single-use well tools, used on a Wellhead or on what stands on it: the Perforating Gun shoots holes through the casing at
 * the deep reservoir, the Capping Stack stops a gusher.
 */
public class WellToolItem extends Item {

    public enum Tool { PERFORATING_GUN, CAPPING_STACK }

    public static final String KEY = "createevenmorerecipes.fluids.well_tool.";

    private final Tool tool;

    public WellToolItem(Properties properties, Tool tool) {
        super(properties);
        this.tool = tool;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!(level.getBlockEntity(pos) instanceof WellheadBlockEntity))
            pos = pos.below();
        if (!(level.getBlockEntity(pos) instanceof WellheadBlockEntity well))
            return InteractionResult.PASS;
        Player player = context.getPlayer();
        if (!(level instanceof ServerLevel server) || player == null)
            return InteractionResult.sidedSuccess(level.isClientSide);
        ChunkPos chunkPos = well.depositChunk();
        LevelChunk chunk = server.getChunk(chunkPos.x, chunkPos.z);
        DeepReservoir deep = DeepReservoirs.get(server, chunk);
        String result;
        SoundEvent sound;
        if (tool == Tool.CAPPING_STACK) {
            result = deep.gushing() ? "capped" : "not_gushing";
            sound = SoundEvents.ANVIL_LAND;
            if (deep.gushing()) {
                DeepReservoirs.set(chunk, deep.withGushing(false));
                well.reportGushing(false);
            }
        } else {
            result = !deep.exists() ? "no_reservoir" : deep.gushing() ? "gushing" : deep.drilled() < deep.depth() ? "not_drilled"
                : deep.cased() < deep.depth() ? "not_cased" : deep.perforated() ? "already" : "perforated";
            sound = SoundEvents.GENERIC_EXPLODE.value();
            if (result.equals("perforated"))
                DeepReservoirs.set(chunk, deep.withPerforated());
        }
        boolean used = result.equals("capped") || result.equals("perforated");
        player.displayClientMessage(Component.translatable(KEY + result).withStyle(used ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        if (used) {
            server.playSound(null, pos, sound, SoundSource.BLOCKS, 0.6f, 0.8f);
            context.getItemInHand().consume(1, player);
        }
        return InteractionResult.CONSUME;
    }
}

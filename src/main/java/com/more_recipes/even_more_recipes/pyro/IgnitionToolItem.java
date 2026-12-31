package com.more_recipes.even_more_recipes.pyro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * The two durability ignition tools. The Flint Striker lights {@link #STRIKER_CHANCE_PERCENT} percent of the strikes (a miss costs
 * nothing); the Tinderbox always lights but burns one piece of tinder ({@code #createevenmorerecipes:tinder}) from the
 * player's inventory per light. Both take 1 durability per light. The Oil Lighter is {@link OilLighterItem}.
 */
public class IgnitionToolItem extends Item {

    public static final int STRIKER_DURABILITY = 64;
    public static final int TINDERBOX_DURABILITY = 256;
    public static final int STRIKER_CHANCE_PERCENT = 60;

    public enum Kind { STRIKER, TINDERBOX }

    private final Kind kind;

    public IgnitionToolItem(Properties properties, Kind kind) {
        super(properties.durability(kind == Kind.STRIKER ? STRIKER_DURABILITY : TINDERBOX_DURABILITY));
        this.kind = kind;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        if (player == null || !Ignition.canLight(level, pos, context.getClickedFace(), player))
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        ItemStack tool = context.getItemInHand();

        if (kind == Kind.STRIKER) {
            if (level.random.nextInt(100) >= STRIKER_CHANCE_PERCENT) {
                level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.4f, 1.6f);
                ((ServerLevel) level).sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 4, 0.2,
                    0.1, 0.2, 0.05);
                return InteractionResult.CONSUME;
            }
        } else if (!takeTinder(player)) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.pyro.no_tinder"), true);
            return InteractionResult.CONSUME;
        }
        if (Ignition.light(level, pos, context.getClickedFace(), player, level.random.nextFloat() * 0.4f + 0.8f))
            tool.hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
        return InteractionResult.CONSUME;
    }

    /** Takes one tinder from the inventory (creative players need none); false when there is none. */
    private static boolean takeTinder(Player player) {
        if (player.getAbilities().instabuild)
            return true;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(Pyro.TINDER)) {
                stack.shrink(1);
                return true;
            }
        }
        return false;
    }
}

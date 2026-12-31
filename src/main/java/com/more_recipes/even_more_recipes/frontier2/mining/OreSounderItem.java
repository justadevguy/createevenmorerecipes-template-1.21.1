package com.more_recipes.even_more_recipes.frontier2.mining;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;

/**
 * The Ore Sounder: a tuned rod that rings against nearby ore. Using it counts the {@code c:ores} blocks in a cube of
 * {@link #RADIUS} blocks around the player and reports how rich the rock is and which way most of it lies. One scan is
 * {@code (2 * RADIUS + 1)^3} block reads (4913) on the server, once per {@link #COOLDOWN} ticks, and it wears the rod; it never
 * loads a chunk (an unloaded cube reports nothing) and gives no items, so it cannot make metal. The thresholds are quoted in
 * {@code tools/frontier2/gen_f2_mining.py}.
 */
public class OreSounderItem extends Item {

    public static final int RADIUS = 8;
    public static final int COOLDOWN = 100;
    public static final int DURABILITY = 64;
    /** Upper bounds (inclusive) of trace, sparse and moderate; above the last is rich. */
    public static final int TRACE_MAX = 3;
    public static final int SPARSE_MAX = 12;
    public static final int MODERATE_MAX = 30;

    public OreSounderItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this))
            return InteractionResultHolder.pass(stack);
        if (level.isClientSide)
            return InteractionResultHolder.sidedSuccess(stack, true);
        BlockPos centre = player.blockPosition();
        BlockPos min = centre.offset(-RADIUS, -RADIUS, -RADIUS);
        BlockPos max = centre.offset(RADIUS, RADIUS, RADIUS);
        if (!level.hasChunksAt(min, max)) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.frontier2.sounder.unloaded"), true);
            return InteractionResultHolder.fail(stack);
        }
        int count = 0;
        double sx = 0, sy = 0, sz = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = -RADIUS; x <= RADIUS; x++)
            for (int y = -RADIUS; y <= RADIUS; y++)
                for (int z = -RADIUS; z <= RADIUS; z++) {
                    pos.set(centre.getX() + x, centre.getY() + y, centre.getZ() + z);
                    if (level.getBlockState(pos).is(Tags.Blocks.ORES)) {
                        count++;
                        sx += x;
                        sy += y;
                        sz += z;
                    }
                }
        String density = count == 0 ? "none" : count <= TRACE_MAX ? "trace" : count <= SPARSE_MAX ? "sparse"
            : count <= MODERATE_MAX ? "moderate" : "rich";
        Component message;
        if (count == 0) {
            message = Component.translatable("createevenmorerecipes.frontier2.sounder.none", RADIUS);
        } else {
            Direction toward = Direction.getNearest(sx, sy, sz);
            message = Component.translatable("createevenmorerecipes.frontier2.sounder.read",
                Component.translatable("createevenmorerecipes.frontier2.sounder." + density), count,
                Component.translatable("createevenmorerecipes.frontier2.sounder.dir." + toward.getName()));
        }
        player.displayClientMessage(message, true);
        level.playSound(null, centre, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 0.6f + 0.1f * Math.min(count, 8) / 2);
        player.getCooldowns().addCooldown(this, COOLDOWN);
        stack.hurtAndBreak(1, player, net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));
        return InteractionResultHolder.sidedSuccess(stack, false);
    }
}

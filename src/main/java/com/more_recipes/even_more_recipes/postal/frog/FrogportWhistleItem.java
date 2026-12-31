package com.more_recipes.even_more_recipes.postal.frog;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.joml.Vector3f;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/**
 * Frogport Whistle. Use in the air: lists the frogports within {@link #SCAN_RADIUS} blocks (address, distance, reach; nearest
 * {@link #MAX_LINES} first) and puffs green sparks over each, for the user only. Use on a frogport: draws its reach as a ring of
 * dust and names it. Sneak-use on a Relay Frogport, then on a second one: pairs them (both ways, up to
 * {@link RelayFrogportBlockEntity#PAIR_RANGE} blocks apart); the first click is kept in the whistle. The scan reads the
 * already-loaded chunks around the player once per use ({@link #COOLDOWN} ticks apart); frogports on a Sable sub-level sit in
 * far plot chunks and are not listed, but rings and pairing work on them.
 */
public class FrogportWhistleItem extends Item {

    public static final int SCAN_RADIUS = 32;
    public static final int MAX_LINES = 8;
    public static final int COOLDOWN = 20;
    private static final String KEY = "createevenmorerecipes.postal.whistle.";
    private static final DustParticleOptions RING = new DustParticleOptions(new Vector3f(0.45F, 0.9F, 0.3F), 1.5F);

    public FrogportWhistleItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server && player instanceof ServerPlayer serverPlayer)
            scan(server, serverPlayer);
        player.getCooldowns().addCooldown(this, COOLDOWN);
        level.playSound(player, player.blockPosition(), SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.PLAYERS, 0.8F, 1.4F);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private static void scan(ServerLevel level, ServerPlayer player) {
        Vec3 eye = player.position();
        ChunkPos centre = player.chunkPosition();
        int chunks = (SCAN_RADIUS >> 4) + 1;
        double maxSqr = (double) SCAN_RADIUS * SCAN_RADIUS;
        List<FrogportBlockEntity> found = new ArrayList<>();
        for (int dx = -chunks; dx <= chunks; dx++)
            for (int dz = -chunks; dz <= chunks; dz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(centre.x + dx, centre.z + dz);
                if (chunk == null)
                    continue;
                for (BlockEntity be : chunk.getBlockEntities().values())
                    if (be instanceof FrogportBlockEntity port && SableCompat.distanceSqr(level, eye, Vec3.atCenterOf(be.getBlockPos())) <= maxSqr)
                        found.add(port);
            }
        if (found.isEmpty()) {
            player.displayClientMessage(Component.translatable(KEY + "none", SCAN_RADIUS), true);
            return;
        }
        found.sort(Comparator.comparingDouble(p -> SableCompat.distanceSqr(level, eye, Vec3.atCenterOf(p.getBlockPos()))));
        player.sendSystemMessage(Component.translatable(KEY + "header", found.size(), SCAN_RADIUS).withStyle(ChatFormatting.GOLD));
        for (int i = 0; i < Math.min(MAX_LINES, found.size()); i++) {
            FrogportBlockEntity port = found.get(i);
            BlockPos pos = port.getBlockPos();
            String address = port.getFilterString();
            int distance = (int) Math.round(Math.sqrt(SableCompat.distanceSqr(level, eye, Vec3.atCenterOf(pos))));
            player.sendSystemMessage(Component.translatable(KEY + "line",
                address == null || address.isBlank() ? Component.translatable(KEY + "no_address") : Component.literal(address),
                distance, FrogSpeed.reach(port)).withStyle(ChatFormatting.GRAY));
            Vec3 top = SableCompat.toGlobal(level, pos, Vec3.atCenterOf(pos).add(0, 0.9, 0));
            level.sendParticles(player, ParticleTypes.HAPPY_VILLAGER, true, top.x, top.y, top.z, 8, 0.25, 0.3, 0.25, 0);
        }
        if (found.size() > MAX_LINES)
            player.sendSystemMessage(Component.translatable(KEY + "more", found.size() - MAX_LINES).withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack whistle, UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (player == null || !(level.getBlockEntity(pos) instanceof FrogportBlockEntity port))
            return InteractionResult.PASS;
        if (level.isClientSide())
            return InteractionResult.SUCCESS;
        if (player.isShiftKeyDown() && port instanceof RelayFrogportBlockEntity relay)
            link(whistle, level, player, relay);
        else if (level instanceof ServerLevel server && player instanceof ServerPlayer serverPlayer)
            ring(server, serverPlayer, port);
        return InteractionResult.SUCCESS;
    }

    private static void ring(ServerLevel level, ServerPlayer player, FrogportBlockEntity port) {
        int reach = FrogSpeed.reach(port);
        BlockPos pos = port.getBlockPos();
        Vec3 centre = Vec3.atCenterOf(pos);
        int points = Math.min(400, Math.max(32, reach * 6));
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points;
            Vec3 p = SableCompat.toGlobal(level, pos, centre.add(Math.cos(a) * reach, 0, Math.sin(a) * reach));
            level.sendParticles(player, RING, true, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        String address = port.getFilterString();
        player.displayClientMessage(Component.translatable(KEY + "ring",
            address == null || address.isBlank() ? Component.translatable(KEY + "no_address") : Component.literal(address), reach), true);
        level.playSound(null, pos, SoundEvents.FROG_AMBIENT, SoundSource.BLOCKS, 0.6F, 1.0F);
    }

    private static void link(ItemStack whistle, Level level, Player player, RelayFrogportBlockEntity relay) {
        GlobalPos here = GlobalPos.of(level.dimension(), relay.getBlockPos());
        GlobalPos first = whistle.get(PostalFrogs.WHISTLE_LINK.get());
        if (first == null || first.equals(here)) {
            whistle.set(PostalFrogs.WHISTLE_LINK.get(), here);
            player.displayClientMessage(Component.translatable(KEY + "link_start"), true);
            return;
        }
        whistle.remove(PostalFrogs.WHISTLE_LINK.get());
        if (!first.dimension().equals(level.dimension()) || !level.isLoaded(first.pos())
            || !(level.getBlockEntity(first.pos()) instanceof RelayFrogportBlockEntity other)) {
            player.displayClientMessage(Component.translatable(KEY + "link_gone"), true);
            return;
        }
        if (!FrogSpeed.within(level, first.pos(), relay.getBlockPos(), RelayFrogportBlockEntity.PAIR_RANGE)) {
            player.displayClientMessage(Component.translatable(KEY + "link_far", RelayFrogportBlockEntity.PAIR_RANGE), true);
            return;
        }
        unpairOld(level, relay);
        unpairOld(level, other);
        relay.setPartner(other.getBlockPos());
        other.setPartner(relay.getBlockPos());
        player.displayClientMessage(Component.translatable(KEY + "linked").withStyle(ChatFormatting.GREEN), true);
        level.playSound(null, relay.getBlockPos(), SoundEvents.FROG_LONG_JUMP, SoundSource.BLOCKS, 0.8F, 1.0F);
    }

    /** The relay's previous partner forgets it, so a relay is never half of two pairs. */
    private static void unpairOld(Level level, RelayFrogportBlockEntity relay) {
        BlockPos old = relay.partner();
        if (old != null && level.isLoaded(old) && level.getBlockEntity(old) instanceof RelayFrogportBlockEntity previous
            && relay.getBlockPos().equals(previous.partner()))
            previous.setPartner(null);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        GlobalPos first = stack.get(PostalFrogs.WHISTLE_LINK.get());
        if (first != null)
            tooltip.add(Component.translatable(KEY + "pending", first.pos().getX(), first.pos().getY(), first.pos().getZ())
                .withStyle(ChatFormatting.AQUA));
    }
}

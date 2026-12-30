package com.more_recipes.even_more_recipes.dread;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerConfig;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/** Turns vanilla trial spawners and ominous vaults purple near a player, and back. */
public final class DreadSwap {

    /** A player with the omen turns spawners this close (the vanilla detection range). */
    private static final double SPAWNER_RANGE = 14;
    private static final double VAULT_RANGE = 8;
    private static final double VAULT_LEAVE_RANGE = 10;

    private DreadSwap() {}

    /** Looks at the block entities of the chunks around the player only: no block scanning. */
    static void around(ServerPlayer player) {
        boolean omen = player.hasEffect(Dread.OMEN);
        boolean key = holdsKey(player);
        if ((!omen && !key) || player.isSpectator())
            return;
        ServerLevel level = player.serverLevel();
        ChunkPos center = player.chunkPosition();
        List<BlockPos> spawners = new ArrayList<>();
        List<BlockPos> vaults = new ArrayList<>();
        for (int x = -1; x <= 1; x++)
            for (int z = -1; z <= 1; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(center.x + x, center.z + z);
                if (chunk == null)
                    continue;
                for (Map.Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
                    if (omen && entry.getValue() instanceof TrialSpawnerBlockEntity && near(level, player, entry.getKey(), SPAWNER_RANGE))
                        spawners.add(entry.getKey().immutable());
                    else if (key && entry.getValue() instanceof VaultBlockEntity && near(level, player, entry.getKey(), VAULT_RANGE))
                        vaults.add(entry.getKey().immutable());
                }
            }
        int omenLevel = omen ? player.getEffect(Dread.OMEN).getAmplifier() : 0;
        spawners.forEach(pos -> corruptSpawner(level, pos, omenLevel));
        vaults.forEach(pos -> corruptVault(level, pos));
    }

    private static boolean near(Level level, Player player, BlockPos pos, double range) {
        return SableCompat.distanceSqr(level, player.position(), Vec3.atCenterOf(pos)) <= range * range;
    }

    private static boolean holdsKey(Player player) {
        return player.getMainHandItem().is(Dread.key()) || player.getOffhandItem().is(Dread.key());
    }

    /** Swaps a vanilla trial spawner for a Dread one built from its ominous config. Not while it is busy paying out. */
    public static boolean corruptSpawner(ServerLevel level, BlockPos pos) {
        return corruptSpawner(level, pos, 0);
    }

    public static boolean corruptSpawner(ServerLevel level, BlockPos pos, int omen) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.TRIAL_SPAWNER) || !(level.getBlockEntity(pos) instanceof TrialSpawnerBlockEntity spawner))
            return false;
        TrialSpawnerState phase = state.getValue(TrialSpawnerBlock.STATE);
        if (phase == TrialSpawnerState.WAITING_FOR_REWARD_EJECTION || phase == TrialSpawnerState.EJECTING_REWARD)
            return false;
        TrialSpawnerConfig config = DreadWaves.harden(spawner.getTrialSpawner().getOminousConfig(), omen);
        if (config.spawnPotentialsDefinition().isEmpty())
            return false;
        CompoundTag original = spawner.saveWithoutMetadata(level.registryAccess());
        Tag hardened = TrialSpawnerConfig.CODEC.encodeStart(NbtOps.INSTANCE, config).getOrThrow();
        CompoundTag data = new CompoundTag();
        data.put("normal_config", hardened);
        data.put("ominous_config", hardened.copy());
        data.putInt("required_player_range", spawner.getTrialSpawner().getRequiredPlayerRange());
        data.putInt("target_cooldown_length", spawner.getTrialSpawner().getTargetCooldownLength());

        level.setBlockAndUpdate(pos, Dread.SPAWNER.get().defaultBlockState()
            .setValue(TrialSpawnerBlock.OMINOUS, true)
            .setValue(TrialSpawnerBlock.STATE, TrialSpawnerState.WAITING_FOR_PLAYERS));
        BlockEntity dread = level.getBlockEntity(pos);
        dread.loadWithComponents(data, level.registryAccess());
        original.putInt("dread_level", omen);
        dread.setData(Dread.ORIGINAL, original);
        dread.setChanged();
        level.levelEvent(3020, pos, 1);
        level.playSound(null, pos, SoundEvents.TRIAL_SPAWNER_OMINOUS_ACTIVATE, SoundSource.BLOCKS, 1.0F, 0.6F);
        return true;
    }

    /** After the cooldown: back to the replaced vanilla spawner. A spawner placed by a structure has no original and stays. */
    public static void restoreSpawner(ServerLevel level, BlockPos pos) {
        BlockEntity dread = level.getBlockEntity(pos);
        // Only a swap stores more than the mobs' spawn counter; a structure's spawner keeps its own config and starts a new count.
        if (dread == null || !dread.hasData(Dread.ORIGINAL)
            || dread.getData(Dread.ORIGINAL).getAllKeys().stream().allMatch(key -> key.startsWith("dread_"))) {
            if (dread != null)
                dread.removeData(Dread.ORIGINAL);
            level.setBlockAndUpdate(pos, level.getBlockState(pos).setValue(TrialSpawnerBlock.OMINOUS, true));
            return;
        }
        CompoundTag original = dread.getData(Dread.ORIGINAL);
        level.setBlockAndUpdate(pos, Blocks.TRIAL_SPAWNER.defaultBlockState()
            .setValue(TrialSpawnerBlock.STATE, TrialSpawnerState.WAITING_FOR_PLAYERS));
        level.getBlockEntity(pos).loadWithComponents(original, level.registryAccess());
    }

    /** Swaps an ominous vault for the Dread vault, keeping who already looted the Dread one. */
    public static boolean corruptVault(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.VAULT) || !state.getValue(VaultBlock.OMINOUS) || !idle(state)
            || !(level.getBlockEntity(pos) instanceof VaultBlockEntity vault))
            return false;
        CompoundTag original = vault.saveWithoutMetadata(level.registryAccess());
        CompoundTag memory = vault.hasData(Dread.VAULT_MEMORY) ? vault.getData(Dread.VAULT_MEMORY) : new CompoundTag();
        level.setBlockAndUpdate(pos, Dread.VAULT.get().defaultBlockState().setValue(VaultBlock.FACING, state.getValue(VaultBlock.FACING)));
        BlockEntity dread = level.getBlockEntity(pos);
        if (!memory.isEmpty()) {
            CompoundTag data = dread.saveWithoutMetadata(level.registryAccess());
            data.put("server_data", memory.copy());
            dread.loadWithComponents(data, level.registryAccess());
        }
        dread.setData(Dread.ORIGINAL, original);
        dread.setChanged();
        level.levelEvent(3020, pos, 1);
        return true;
    }

    /** Back to the vanilla vault when no key holder is near. */
    public static void restoreVaultIfIdle(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        BlockEntity dread = level.getBlockEntity(pos);
        if (dread == null || !dread.hasData(Dread.ORIGINAL) || !idle(state))
            return;
        for (ServerPlayer player : level.players())
            if (!player.isSpectator() && holdsKey(player) && near(level, player, pos, VAULT_LEAVE_RANGE))
                return;
        CompoundTag original = dread.getData(Dread.ORIGINAL);
        CompoundTag looted = dread.saveWithoutMetadata(level.registryAccess()).getCompound("server_data");
        level.setBlockAndUpdate(pos, Blocks.VAULT.defaultBlockState()
            .setValue(VaultBlock.FACING, state.getValue(VaultBlock.FACING)).setValue(VaultBlock.OMINOUS, true));
        BlockEntity vanilla = level.getBlockEntity(pos);
        vanilla.loadWithComponents(original, level.registryAccess());
        vanilla.setData(Dread.VAULT_MEMORY, looted);
        vanilla.setChanged();
    }

    /** Not unlocking or paying out. */
    private static boolean idle(BlockState state) {
        VaultState phase = state.getValue(VaultBlock.STATE);
        return phase == VaultState.INACTIVE || phase == VaultState.ACTIVE;
    }
}

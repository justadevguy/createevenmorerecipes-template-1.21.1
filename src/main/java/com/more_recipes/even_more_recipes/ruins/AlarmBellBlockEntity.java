package com.more_recipes.even_more_recipes.ruins;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Rings while a survival player is within REACH: two of its soldiers arrive, at most ALIVE at a time and BUDGET in all; an
 * emptied bell is quiet for half an hour. The structure generator stores the soldiers in "mobs".
 */
public class AlarmBellBlockEntity extends SmartBlockEntity {
    private static final int REACH = 16, ALIVE = 4, BUDGET = 8, PAUSE = 300, REFILL = 36000, STEP = 20;
    private final List<String> mobs = new ArrayList<>();
    private final List<UUID> alive = new ArrayList<>();
    private int called;
    private long nextRing, refillAt;

    public AlarmBellBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public List<String> mobs() {
        return mobs;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || server.getGameTime() % STEP != 0 || mobs.isEmpty()
            || server.getDifficulty() == Difficulty.PEACEFUL)
            return;
        long now = server.getGameTime();
        if (called >= BUDGET) {
            if (now < refillAt)
                return;
            called = 0;
            setChanged();
        }
        if (now < nextRing || Ruins.nearestSurvivor(server, worldPosition, 0, REACH) == null)
            return;
        alive.removeIf(id -> {
            Entity mob = server.getEntity(id);
            return mob == null || !mob.isAlive();
        });
        if (alive.size() >= ALIVE)
            return;
        for (int i = 0; i < 2; i++)
            spawn(server);
        nextRing = now + PAUSE;
        if (called >= BUDGET)
            refillAt = now + REFILL;
        server.playSound(null, worldPosition, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 4.0F, 0.6F);
        setChanged();
    }

    private void spawn(ServerLevel server) {
        EntityType<?> type = EntityType.byString(mobs.get(server.getRandom().nextInt(mobs.size()))).orElse(null);
        if (type == null)
            return;
        for (int attempt = 0; attempt < 20; attempt++) {
            BlockPos at = worldPosition.offset(server.getRandom().nextInt(13) - 6, server.getRandom().nextInt(3) - 1,
                server.getRandom().nextInt(13) - 6);
            if (server.getBlockState(at.below()).getCollisionShape(server, at.below()).isEmpty()
                || !server.getFluidState(at).isEmpty()
                || !server.noCollision(type.getSpawnAABB(at.getX() + 0.5, at.getY(), at.getZ() + 0.5)))
                continue;
            if (type.spawn(server, at, MobSpawnType.EVENT) instanceof Mob mob) {
                mob.setPersistenceRequired();
                alive.add(mob.getUUID());
                called++;
                server.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY() + 1, mob.getZ(), 12, 0.4, 0.6, 0.4, 0.02);
            }
            return;
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (clientPacket)
            return;
        ListTag list = new ListTag();
        mobs.forEach(id -> list.add(StringTag.valueOf(id)));
        tag.put("mobs", list);
        ListTag ids = new ListTag();
        alive.forEach(id -> ids.add(NbtUtils.createUUID(id)));
        tag.put("alive", ids);
        tag.putInt("called", called);
        tag.putLong("next_ring", nextRing);
        tag.putLong("refill_at", refillAt);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (clientPacket)
            return;
        mobs.clear();
        tag.getList("mobs", Tag.TAG_STRING).forEach(id -> mobs.add(id.getAsString()));
        alive.clear();
        tag.getList("alive", Tag.TAG_INT_ARRAY).forEach(id -> alive.add(NbtUtils.loadUUID(id)));
        called = tag.getInt("called");
        nextRing = tag.getLong("next_ring");
        refillAt = tag.getLong("refill_at");
    }
}

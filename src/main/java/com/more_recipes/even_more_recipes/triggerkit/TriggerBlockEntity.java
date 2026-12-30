package com.more_recipes.even_more_recipes.triggerkit;

import net.minecraft.world.entity.LivingEntity;
import com.more_recipes.even_more_recipes.acts.Act;
import com.more_recipes.even_more_recipes.acts.Acts;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.mobkit.MobAttacks;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The timers, the called mobs and the shell of a trigger block; what it does is its {@link TriggerSpec}. */
public class TriggerBlockEntity extends SmartBlockEntity {
    private static final int STEP = 10;
    private final List<String> mobs = new ArrayList<>();
    private final List<UUID> alive = new ArrayList<>();
    private int called;
    private long pendingAt, readyAt, offAt, refillAt;
    private boolean powered;
    private int worn;
    private LivingEntity toucher;
    private Vec3 shell;

    public TriggerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public List<String> mobs() {
        return mobs;
    }

    private TriggerSpec spec() {
        return ((TriggerBlock) getBlockState().getBlock()).spec;
    }

    private Vec3 centre(ServerLevel server) {
        return SableCompat.toGlobal(server, worldPosition, Vec3.atCenterOf(worldPosition));
    }

    private List<ServerPlayer> players(ServerLevel server, double reach) {
        Vec3 centre = centre(server);
        return server.players().stream().filter(p -> !p.isCreative() && !p.isSpectator() && p.isAlive()
            && SableCompat.distanceSqr(server, p.position(), centre) <= reach * reach).toList();
    }

    /** Someone the block notices stepped on or into it. */
    public void touched(LivingEntity by) {
        if (!(level instanceof ServerLevel server) || pendingAt > 0 || server.getGameTime() < readyAt)
            return;
        toucher = by;
        activate(by instanceof Player player ? player : null);
    }

    /** Whoever "who" says: players, hostile mobs or both, within reach. */
    private List<LivingEntity> noticed(ServerLevel server, double reach) {
        List<LivingEntity> found = new ArrayList<>();
        if (!spec().who().equals("enemy"))
            found.addAll(players(server, reach));
        if (!spec().who().equals("player"))
            found.addAll(Acts.hostiles(server, centre(server), reach));
        return found;
    }

    private Acts.Ctx ctx(ServerLevel server, @Nullable Player by) {
        List<LivingEntity> targets = new ArrayList<>();
        if (toucher != null && (spec().when() == TriggerSpec.When.TOUCH || !(toucher instanceof Player))) {
            targets.add(toucher); // what stepped in gets it; a ("near", ...) action makes it a burst
        } else {
            targets.addAll(noticed(server, spec().reach()));
            if (by instanceof ServerPlayer player && !targets.contains(player))
                targets.add(player);
        }
        return new Acts.Ctx(server, centre(server), worldPosition, null, targets);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        TriggerSpec spec = spec();
        long now = server.getGameTime();
        if (spec.when() == TriggerSpec.When.REDSTONE && now % 2 == 0) {
            boolean signal = server.hasNeighborSignal(worldPosition);
            if (signal != powered) {
                powered = signal;
                setChanged();
                if (signal)
                    activate(null);
            }
        }
        if (offAt > 0 && now >= offAt) {
            offAt = 0;
            server.setBlockAndUpdate(worldPosition, getBlockState().setValue(TriggerBlock.ON, false));
        }
        if (pendingAt > 0 && spec.wears() > 0 && now % 20 == 0) {
            worn += Acts.hostiles(server, centre(server), 3).size();
            if (spec.call() != null)
                call(server, spec.call());
            if (worn >= spec.wears()) {
                Acts.run(ctx(server, null), spec.wrong());
                server.destroyBlock(worldPosition, false);
                return;
            }
            setChanged();
        }
        if (pendingAt > 0) {
            if (shell != null && (pendingAt - now) % 5 == 0)
                MobAttacks.ring(server, shell, spec.shellRadius());
            if (now >= pendingAt) {
                pendingAt = 0;
                setChanged();
                fire(server, null);
            }
        } else if (spec.when() == TriggerSpec.When.NEAR && now % STEP == 0 && server.getDifficulty() != Difficulty.PEACEFUL
            && !noticed(server, spec.near()).isEmpty()) {
            activate(null);
        }
    }

    /** Sets it off: at once, or after its delay. */
    public void activate(@Nullable Player by) {
        if (!(level instanceof ServerLevel server))
            return;
        TriggerSpec spec = spec();
        long now = server.getGameTime();
        if (pendingAt > 0 || now < readyAt || getBlockState().getValue(TriggerBlock.ON))
            return;
        if (spec.delay() <= 0 || spec.when() == TriggerSpec.When.BREAK) {
            fire(server, by);
            return;
        }
        if (spec.shellRadius() > 0) {
            List<ServerPlayer> seen = players(server, spec.reach());
            if (seen.isEmpty())
                return;
            shell = seen.get(server.getRandom().nextInt(seen.size())).position();
        }
        pendingAt = now + spec.delay();
        setChanged();
        Acts.run(ctx(server, by), spec.warn());
    }

    private void fire(ServerLevel server, @Nullable Player by) {
        TriggerSpec spec = spec();
        BlockState state = getBlockState();
        readyAt = server.getGameTime() + spec.cooldown();
        setChanged();
        Acts.Ctx ctx = ctx(server, by);
        if (spec.sequence() && state.getValue(TriggerBlock.ORDER) != set(server).stream().filter(TriggerBlockEntity::on).count() + 1) {
            for (TriggerBlockEntity other : set(server))
                server.setBlockAndUpdate(other.worldPosition, other.getBlockState().setValue(TriggerBlock.ON, false));
            Acts.run(ctx, spec.wrong());
            return;
        }
        if (shell != null) {
            MobAttacks.land(server, shell, spec.shellRadius(), (float) spec.shellDamage(),
                server.damageSources().explosion(null, null), SoundSource.BLOCKS);
            shell = null;
        }
        boolean complete = false;
        if (spec.stays()) {
            server.setBlockAndUpdate(worldPosition, state.setValue(TriggerBlock.ON, true));
            if (spec.resets() > 0)
                offAt = server.getGameTime() + spec.resets();
            if (spec.group() > 0)
                complete = set(server).stream().allMatch(TriggerBlockEntity::on);
        }
        if (spec.call() != null && spec.wears() <= 0)
            call(server, spec.call());
        // "done" first: "do" may replace this block
        if (complete)
            Acts.run(ctx, spec.done());
        Acts.run(ctx, spec.does());
        worn = 0;
        toucher = null;
    }

    private static boolean on(TriggerBlockEntity be) {
        return be.getBlockState().getValue(TriggerBlock.ON);
    }

    /** The blocks of the same id within the group's reach, this one too. */
    private List<TriggerBlockEntity> set(ServerLevel server) {
        int reach = spec().group();
        List<TriggerBlockEntity> found = new ArrayList<>();
        for (BlockPos at : BlockPos.betweenClosed(worldPosition.offset(-reach, -4, -reach), worldPosition.offset(reach, 4, reach)))
            if (server.getBlockState(at).is(getBlockState().getBlock()) && server.getBlockEntity(at) instanceof TriggerBlockEntity be)
                found.add(be);
        return found;
    }

    private void call(ServerLevel server, TriggerSpec.Call call) {
        List<String> ids = mobs.isEmpty() ? call.mobs() : mobs;
        long now = server.getGameTime();
        if (called >= call.budget()) {
            if (now < refillAt)
                return;
            called = 0;
        }
        alive.removeIf(id -> {
            Entity mob = server.getEntity(id);
            return mob == null || !mob.isAlive();
        });
        for (int i = 0; i < call.each() && alive.size() < call.alive() && called < call.budget() && !ids.isEmpty(); i++)
            spawn(server, ids.get(server.getRandom().nextInt(ids.size())));
        if (called >= call.budget())
            refillAt = now + call.refill();
    }

    private void spawn(ServerLevel server, String id) {
        EntityType<?> type = EntityType.byString(id).orElse(null);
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
        tag.putLong("ready_at", readyAt);
        tag.putLong("off_at", offAt);
        tag.putLong("refill_at", refillAt);
        tag.putBoolean("powered", powered);
        tag.putLong("pending_at", pendingAt);
        tag.putInt("worn", worn);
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
        readyAt = tag.getLong("ready_at");
        offAt = tag.getLong("off_at");
        refillAt = tag.getLong("refill_at");
        powered = tag.getBoolean("powered");
        pendingAt = tag.getLong("pending_at");
        worn = tag.getInt("worn");
    }
}

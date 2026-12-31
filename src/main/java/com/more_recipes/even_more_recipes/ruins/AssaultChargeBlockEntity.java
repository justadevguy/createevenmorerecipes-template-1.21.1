package com.more_recipes.even_more_recipes.ruins;

import java.util.List;
import java.util.UUID;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The factory assault: machines come in waves, without pause at the end of the list, until the fuse runs out. Hold them off
 * the charge: each one within 3 blocks of it wears it down, and a charge worn to nothing is lost. A charge that blows pays out.
 */
public class AssaultChargeBlockEntity extends SiegeHornBlockEntity {
    private static final int FUSE = 3000;
    private int fuse = FUSE, integrity = 100 * 20;

    public AssaultChargeBlockEntity(BlockPos pos, BlockState state) {
        super(Ruins.CHARGE_ENTITY.get(), pos, state);
    }

    @Override
    public void strike(Player player) {
        boolean quiet = wave() == 0;
        super.strike(player);
        if (quiet && wave() > 0) {
            fuse = FUSE;
            integrity = 100 * 20;
            setChanged();
        }
    }

    @Override
    protected boolean cycles() {
        return true;
    }

    @Override
    protected boolean holdOut(ServerLevel server, List<ServerPlayer> near) {
        Vec3 centre = SableCompat.toGlobal(server, worldPosition, Vec3.atCenterOf(worldPosition));
        for (UUID id : alive) {
            Entity mob = server.getEntity(id);
            if (mob != null && SableCompat.distanceSqr(server, mob.position(), centre) <= 3.5 * 3.5)
                integrity -= 10;
        }
        fuse -= 10;
        bar(Component.translatable("createevenmorerecipes.assault_charge.bar", Math.max(0, integrity / 20), Math.max(0, fuse / 20)),
            (float) fuse / FUSE);
        setChanged();
        if (integrity <= 0) {
            near.forEach(p -> p.displayClientMessage(Component.translatable("createevenmorerecipes.assault_charge.lost"), false));
            end(server);
        } else if (fuse <= 0) {
            server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, centre.x, centre.y, centre.z, 3, 1.5, 0.5, 1.5, 0);
            server.playSound(null, worldPosition, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 4.0F, 0.6F);
            win(server, near);
        } else {
            return false;
        }
        server.removeBlock(worldPosition, false);
        return true;
    }

    /** Half of them march on the charge and leave the players be. */
    @Override
    protected void watch(ServerLevel server, Entity entity, List<ServerPlayer> near) {
        if (entity instanceof Mob mob && (entity.getUUID().getLeastSignificantBits() & 1) == 0) {
            Vec3 centre = SableCompat.toGlobal(server, worldPosition, Vec3.atCenterOf(worldPosition));
            mob.setTarget(null);
            if (mob.getNavigation().isDone())
                mob.getNavigation().moveTo(centre.x, centre.y, centre.z, 1.0);
            return;
        }
        super.watch(server, entity, near);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("fuse", fuse);
        tag.putInt("integrity", integrity);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("fuse")) {
            fuse = tag.getInt("fuse");
            integrity = tag.getInt("integrity");
        }
    }
}

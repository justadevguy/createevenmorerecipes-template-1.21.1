package com.more_recipes.even_more_recipes.ruins;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The War Drum's waves turned on the player's own base: attackers arrive on open ground 18-26 blocks out and march on the horn.
 * Nothing they do breaks a block. Each player may call one siege per 30 minutes.
 */
public class SiegeHornBlockEntity extends WarDrumBlockEntity {
    private static final String TAG = "cemr_siege", READY = "cemr_siege_ready";
    private static final long REST = 36000;
    private static final String M = "createevenmorerecipes:";

    public SiegeHornBlockEntity(BlockPos pos, BlockState state) {
        super(Ruins.HORN_ENTITY.get(), pos, state);
    }

    protected SiegeHornBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private int tier() {
        return getBlockState().getBlock() instanceof WarHornBlock horn ? horn.tier : 0;
    }

    private static List<List<String>> wavesOf(int tier) {
        String pillager = "minecraft:pillager", vindicator = "minecraft:vindicator", hound = M + "war_hound",
            grenadier = M + "legion_grenadier", marksman = M + "legion_marksman", hookman = M + "legion_hookman",
            bearer = M + "standard_bearer", sapper = M + "sapper", bulwark = M + "bulwark", artificer = M + "field_artificer";
        return switch (tier) {
            case 0 -> List.of(List.of(pillager, pillager, pillager), List.of(hound, hound, hound, vindicator),
                List.of(hookman, grenadier, vindicator, pillager));
            case 1 -> List.of(List.of(hound, hound, pillager, pillager, pillager), List.of(grenadier, grenadier, marksman, bearer, vindicator),
                List.of(hookman, hookman, sapper, sapper, bulwark), List.of(marksman, marksman, bulwark, artificer, bearer, hound, hound));
            case 3 -> List.of(List.of(marksman, marksman, M + "sentry_turret", M + "repair_drone"),
                List.of(M + "flame_strider", M + "mine_layer", M + "aegis_drone"), List.of(M + "colossus"));
            case 4 -> List.of(List.of(M + "burrower", M + "burrower", pillager, pillager, pillager),
                List.of(M + "flame_strider", grenadier, grenadier, M + "repair_drone"),
                List.of(M + "mine_layer", M + "sentry_turret", vindicator, vindicator, M + "aegis_drone"));
            case 5 -> List.of(List.of(M + "legion_tunneler", M + "legion_tunneler", pillager, pillager),
                List.of(M + "drill_crawler", M + "drill_crawler", M + "legion_gas_trooper", M + "legion_powder_sapper"),
                List.of(M + "legion_lurker", M + "legion_lurker", M + "legion_tunneler", M + "legion_gas_trooper", bulwark),
                List.of(M + "legion_foreman", M + "drill_crawler", M + "legion_powder_sapper", M + "legion_tunneler"));
            default -> List.of(List.of(hound, hound, hound, grenadier, grenadier, pillager, pillager),
                List.of(marksman, marksman, bulwark, bulwark, bearer, sapper), List.of(hookman, hookman, hookman, artificer, sapper, sapper),
                List.of(M + "siege_walker", grenadier, grenadier), List.of(M + "iron_marshal", bearer, bulwark, marksman));
        };
    }

    @Override
    public void strike(Player player) {
        if (!(level instanceof ServerLevel server))
            return;
        CompoundTag saved = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        long rest = saved.getLong(READY) - server.getGameTime();
        if (wave() == 0 && rest > 0 && !player.getAbilities().instabuild) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.war_horn.spent", rest / 1200 + 1), true);
            return;
        }
        boolean fighting = wave() > 0;
        if (!fighting && tier() == 5 && SableCompat.toGlobal(server, worldPosition, Vec3.atCenterOf(worldPosition)).y > 32) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.deep_charge.shallow"), true);
            return;
        }
        if (!fighting) {
            waves.clear();
            waves.addAll(wavesOf(tier()));
            reward = M + "ruins/siege/" + new String[] { "skirmish", "siege", "great", "colossus", "assault", "deep" }[tier()];
        }
        super.strike(player);
        if (!fighting && wave() > 0) {
            saved.putLong(READY, server.getGameTime() + REST);
            player.getPersistentData().put(Player.PERSISTED_NBT_TAG, saved);
        }
    }

    @Override
    protected int reach() {
        return 56;
    }

    @Override
    protected boolean champion() {
        return false;
    }

    /** Every chunk an attacker can stand in, or one not yet loaded would count as dead. */
    @Override
    protected boolean ready(ServerLevel server) {
        ChunkPos centre = new ChunkPos(worldPosition);
        for (int x = -2; x <= 2; x++)
            for (int z = -2; z <= 2; z++)
                if (!server.areEntitiesLoaded(ChunkPos.asLong(centre.x + x, centre.z + z)))
                    return false;
        return true;
    }

    @Override
    protected void joined(ServerLevel server, Mob mob) {
        mob.getPersistentData().putLong(TAG, worldPosition.asLong());
        AttributeInstance follow = mob.getAttribute(Attributes.FOLLOW_RANGE);
        if (follow != null)
            follow.setBaseValue(64);
    }

    @Override
    protected void watch(ServerLevel server, Entity entity, List<ServerPlayer> near) {
        Vec3 centre = SableCompat.toGlobal(server, worldPosition, Vec3.atCenterOf(worldPosition));
        if (SableCompat.distanceSqr(server, entity.position(), centre) > 40 * 40) {
            BlockPos back = spot(server, entity.getType());
            entity.teleportTo(back.getX() + 0.5, back.getY(), back.getZ() + 0.5);
        }
        if (!(entity instanceof Mob mob) || (mob.getTarget() != null && mob.getTarget().isAlive()))
            return;
        for (ServerPlayer player : near) {
            if (!player.getAbilities().invulnerable) {
                mob.setTarget(player);
                return;
            }
        }
        if (mob.getNavigation().isDone())
            mob.getNavigation().moveTo(centre.x, centre.y, centre.z, 1.0);
    }

    @Override
    protected BlockPos spot(ServerLevel server, EntityType<?> type) {
        RandomSource random = server.getRandom();
        Vec3 centre = SableCompat.toGlobal(server, worldPosition, Vec3.atCenterOf(worldPosition));
        BlockPos middle = BlockPos.containing(centre);
        for (int attempt = 0; attempt < 80; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2, out = attempt < 60 ? 18 + random.nextDouble() * 8 : 6 + random.nextDouble() * 6;
            int x = middle.getX() + (int) Math.round(Math.cos(angle) * out);
            int z = middle.getZ() + (int) Math.round(Math.sin(angle) * out);
            for (int dy = 12; dy >= -12; dy--) {
                BlockPos at = new BlockPos(x, middle.getY() + dy, z);
                if (!server.getBlockState(at.below()).getCollisionShape(server, at.below()).isEmpty()
                    && server.getFluidState(at).isEmpty()
                    && server.noCollision(type.getSpawnAABB(at.getX() + 0.5, at.getY(), at.getZ() + 0.5)))
                    return at;
            }
        }
        return middle.above();
    }

    /** Whatever was called in during the fight (hounds, grenadiers) leaves with it. */
    @Override
    protected void over(ServerLevel server) {
        Vec3 centre = SableCompat.toGlobal(server, worldPosition, Vec3.atCenterOf(worldPosition));
        long here = worldPosition.asLong();
        server.getEntitiesOfClass(Mob.class, AABB.ofSize(centre, 128, 64, 128),
                mob -> mob.getPersistentData().contains(TAG) && mob.getPersistentData().getLong(TAG) == here)
            .forEach(Entity::discard);
    }

    /** Besiegers leave farmland alone. */
    public static void trample(BlockEvent.FarmlandTrampleEvent event) {
        if (event.getEntity().getPersistentData().contains(TAG))
            event.setCanceled(true);
    }
}

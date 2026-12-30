package com.more_recipes.even_more_recipes.eventkit;

import com.more_recipes.even_more_recipes.acts.Act;
import com.more_recipes.even_more_recipes.acts.Acts;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.ruins.WarDrumBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/** A war drum whose waves, goal and prizes come from its table line. */
public class EventBlockEntity extends WarDrumBlockEntity {
    private int round, held, health, pacts; // pacts: a bit for each one sworn
    private boolean champion;

    public EventBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public EventSpec spec() {
        return ((EventBlock) getBlockState().getBlock()).spec;
    }

    int pactFor(ItemStack stack) {
        List<EventSpec.Pact> list = spec().pacts();
        for (int i = 0; i < list.size(); i++)
            if (wave() == 0 && (pacts & 1 << i) == 0
                && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(list.get(i).item()))
                return i;
        return -1;
    }

    void swear(int pact, ItemStack stack, Player player) {
        Component name = stack.getHoverName();
        if (!player.getAbilities().instabuild)
            stack.shrink(1);
        pacts |= 1 << pact;
        player.displayClientMessage(Component.translatable("createevenmorerecipes.event.pact", name), false);
        setChanged();
    }

    @Override
    public void strike(Player player) {
        if (wave() == 0) {
            EventSpec spec = spec();
            waves.clear();
            for (List<EventSpec.Squad> squads : spec.waves()) {
                List<String> one = new ArrayList<>();
                for (EventSpec.Squad squad : squads)
                    for (int i = 0; i < squad.count(); i++)
                        one.add(squad.entity());
                waves.add(one);
            }
            reward = spec.reward();
            key = spec.key();
            perPlayer = spec.perPlayer();
            round = held = 0;
            health = spec.defend();
        }
        boolean idle = wave() == 0;
        super.strike(player);
        if (idle && wave() > 0 && level instanceof ServerLevel server)
            run(server, spec().start());
    }

    private void run(ServerLevel server, List<Act> acts) {
        if (!acts.isEmpty())
            Acts.run(new Acts.Ctx(server, centre(server), worldPosition, null, nearby(server)), acts);
    }

    private Vec3 centre(ServerLevel server) {
        return SableCompat.toGlobal(server, worldPosition, Vec3.atCenterOf(worldPosition));
    }

    @Override
    protected int reach() {
        return spec().reach();
    }

    @Override
    protected int pause() {
        return spec().pause();
    }

    @Override
    protected long cooldown() {
        return spec().rest();
    }

    @Override
    protected boolean cycles() {
        return spec().endless() || spec().hold() > 0;
    }

    @Override
    protected boolean champion() {
        return false; // table events give advancements by a "win" action
    }

    @Override
    protected void began(ServerLevel server, int number) {
        EventSpec spec = spec();
        round++;
        champion = spec.champion().every() > 0 && round % spec.champion().every() == 0;
        // extra players, and every full turn of an endless event, add to the wave
        double more = spec.scale() * Math.max(0, nearby(server).size() - 1)
            + (spec.endless() ? 0.25 * ((round - 1) / spec.waves().size()) : 0);
        int extra = (int) Math.round(more * alive.size());
        List<EventSpec.Squad> squads = spec.waves().get(number - 1);
        for (int i = 0; i < extra; i++) {
            EntityType<?> type = EntityType.byString(squads.get(i % squads.size()).entity()).orElse(null);
            if (type != null && type.spawn(server, spot(server, type), net.minecraft.world.entity.MobSpawnType.EVENT) instanceof Mob mob) {
                mob.setPersistenceRequired();
                joined(server, mob);
                alive.add(mob.getUUID());
            }
        }
        if (spec.endless()) {
            bar(Component.translatable("createevenmorerecipes.event.round", round), 1);
            int done = round - 1;
            if (spec.every() > 0 && done > 0 && done % spec.every() == 0)
                for (ServerPlayer player : nearby(server))
                    give(server, player, spec.milestone(), 1);
        }
        for (int i = 0; i < spec.pacts().size(); i++)
            if ((pacts & 1 << i) != 0)
                run(server, spec.pacts().get(i).does());
        run(server, spec.wave());
    }

    @Override
    protected void joined(ServerLevel server, Mob mob) {
        EventSpec spec = spec();
        AttributeInstance follow = mob.getAttribute(Attributes.FOLLOW_RANGE);
        if (follow != null)
            follow.setBaseValue(Math.max(follow.getBaseValue(), spec.reach()));
        double hp = 0, hit = 0;
        for (int i = 0; i < spec.pacts().size(); i++)
            if ((pacts & 1 << i) != 0) {
                hp += spec.pacts().get(i).health();
                hit += spec.pacts().get(i).damage();
            }
        List<String> affixes = new ArrayList<>(spec.affixes());
        int count = spec.affixEvery() > 0 ? Math.min(3, round / spec.affixEvery()) : 0;
        boolean boss = champion;
        champion = false;
        if (boss) {
            hp += spec.champion().health() - 1;
            hit += spec.champion().damage() - 1;
            count = affixes.size();
            mob.setGlowingTag(true);
        }
        boost(mob, Attributes.MAX_HEALTH, "event_health", hp);
        boost(mob, Attributes.ATTACK_DAMAGE, "event_damage", hit);
        mob.setHealth(mob.getMaxHealth());
        RandomSource random = mob.getRandom();
        for (int i = 0; i < count && !affixes.isEmpty(); i++) {
            String id = affixes.remove(random.nextInt(affixes.size()));
            BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(id))
                .ifPresent(effect -> mob.addEffect(new MobEffectInstance(effect, -1, 0)));
        }
    }

    private static void boost(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> what,
                              String name, double share) {
        AttributeInstance instance = mob.getAttribute(what);
        if (instance != null && share != 0)
            instance.addOrUpdateTransientModifier(new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", name), share,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    @Override
    protected boolean holdOut(ServerLevel server, List<ServerPlayer> near) {
        EventSpec spec = spec();
        Vec3 centre = centre(server);
        if (spec.defend() > 0) {
            int hits = 0;
            for (var id : alive) {
                Entity mob = server.getEntity(id);
                if (mob != null && SableCompat.distanceSqr(server, mob.position(), centre) < 3 * 3)
                    hits++;
            }
            if (hits > 0) {
                health -= hits;
                server.sendParticles(ParticleTypes.CRIT, centre.x, centre.y + 0.6, centre.z, 4 * hits, 0.4, 0.3, 0.4, 0.1);
                setChanged();
            }
            if (health <= 0) {
                end(server);
                return true;
            }
            if (hits > 0)
                for (ServerPlayer player : near)
                    player.displayClientMessage(Component.translatable("createevenmorerecipes.event.health", health, spec.defend()), true);
        }
        if (spec.hold() > 0) {
            held += 10; // the drum looks twice a second
            bar(Component.translatable("createevenmorerecipes.event.hold", Math.max(0, spec.hold() - held) / 20),
                Math.max(0, 1 - (float) held / spec.hold()));
            if (held >= spec.hold()) {
                for (var id : alive) {
                    Entity mob = server.getEntity(id);
                    if (mob != null)
                        mob.discard();
                }
                alive.clear();
                win(server, near);
                return true;
            }
        }
        return false;
    }

    @Override
    protected void watch(ServerLevel server, Entity entity, List<ServerPlayer> near) {
        Vec3 centre = centre(server);
        if (SableCompat.distanceSqr(server, entity.position(), centre) > 40 * 40) {
            BlockPos back = spot(server, entity.getType());
            entity.teleportTo(back.getX() + 0.5, back.getY(), back.getZ() + 0.5);
        }
        if (!(entity instanceof Mob mob))
            return;
        boolean defend = spec().defend() > 0;
        if (mob.getTarget() == null || !mob.getTarget().isAlive()
            || defend && SableCompat.distanceSqr(server, mob.getTarget().position(), mob.position()) > 6 * 6) {
            mob.setTarget(null);
            if (!defend)
                near.stream().filter(p -> !p.getAbilities().invulnerable).findAny().ifPresent(mob::setTarget);
            if (mob.getTarget() == null && (defend || mob.getNavigation().isDone()))
                mob.getNavigation().moveTo(centre.x, centre.y, centre.z, 1.0);
        }
    }

    @Override
    protected BlockPos spot(ServerLevel server, EntityType<?> type) {
        EventSpec spec = spec();
        RandomSource random = server.getRandom();
        BlockPos middle = BlockPos.containing(centre(server));
        for (int attempt = 0; attempt < 60; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double out = attempt < 40 ? spec.spawnMin() + random.nextDouble() * (spec.spawnMax() - spec.spawnMin())
                : 3 + random.nextDouble() * 4;
            int x = middle.getX() + (int) Math.round(Math.cos(angle) * out);
            int z = middle.getZ() + (int) Math.round(Math.sin(angle) * out);
            for (int dy = 4; dy >= -6; dy--) {
                BlockPos at = new BlockPos(x, middle.getY() + dy, z);
                if (!server.getBlockState(at.below()).getCollisionShape(server, at.below()).isEmpty()
                    && server.getFluidState(at).isEmpty()
                    && server.noCollision(type.getSpawnAABB(at.getX() + 0.5, at.getY(), at.getZ() + 0.5)))
                    return at;
            }
        }
        return middle.above();
    }

    private void give(ServerLevel server, ServerPlayer player, String table, int rolls) {
        for (int i = 0; i < rolls; i++)
            roll(server, table).forEach(stack -> {
                if (!player.getInventory().add(stack))
                    Block.popResource(server, player.blockPosition(), stack);
            });
    }

    private List<ItemStack> roll(ServerLevel server, String table) {
        LootTable loot = server.getServer().reloadableRegistries()
            .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(table)));
        return loot.getRandomItems(new LootParams.Builder(server).withParameter(LootContextParams.ORIGIN,
            Vec3.atCenterOf(worldPosition)).create(LootContextParamSets.CHEST));
    }

    @Override
    protected void win(ServerLevel server, List<ServerPlayer> near) {
        EventSpec spec = spec();
        int extra = 0;
        for (int i = 0; i < spec.pacts().size(); i++)
            if ((pacts & 1 << i) != 0)
                extra += spec.pacts().get(i).rolls();
        run(server, spec.win());
        super.win(server, near); // one roll of the reward
        if (spec.perPlayer())
            for (ServerPlayer player : near)
                give(server, player, spec.reward(), extra);
        else
            for (int i = 0; i < extra; i++)
                roll(server, spec.reward()).forEach(stack -> Block.popResource(server, worldPosition.above(), stack));
        pacts = 0;
    }

    @Override
    protected void end(ServerLevel server) {
        if (wave() > 0) {
            run(server, spec().lose());
            if (spec().endless())
                for (ServerPlayer player : server.players())
                    if (SableCompat.distanceSqr(server, player.position(), centre(server)) < 64 * 64)
                        player.displayClientMessage(Component.translatable("createevenmorerecipes.event.over", round - 1), false);
            pacts = 0;
        }
        super.end(server);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("round", round);
        tag.putInt("held", held);
        tag.putInt("health", health);
        tag.putInt("pacts", pacts);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        round = tag.getInt("round");
        held = tag.getInt("held");
        health = tag.getInt("health");
        pacts = tag.getInt("pacts");
    }
}

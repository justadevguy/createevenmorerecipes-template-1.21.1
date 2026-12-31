package com.more_recipes.even_more_recipes.eventkit;

import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Direction;
import com.more_recipes.even_more_recipes.acts.Act;
import com.more_recipes.even_more_recipes.acts.Acts;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.ruins.WarDrumBlockEntity;
import java.util.UUID;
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
    private final List<UUID> wards = new ArrayList<>();
    private Direction heading = Direction.NORTH;
    private BlockPos leadAt = BlockPos.ZERO; // where the first ward was last seen
    private double best; // the least distance to the goal so far
    private int stuck;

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
            heading = player.getDirection();
            wards.clear();
            leadAt = worldPosition;
            best = spec.wards().escort();
            stuck = 0;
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
        return spec().endless() || spec().hold() > 0 || spec().wards().escort() > 0;
    }

    @Override
    protected boolean champion() {
        return false; // table events give advancements by a "win" action
    }

    @Override
    protected void began(ServerLevel server, int number) {
        EventSpec spec = spec();
        round++;
        if (round == 1)
            gather(server);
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
                    if (!spec.once())
                        give(server, player, spec.milestone(), 1);
                    else if (firstTime(player, done))
                        give(server, player, spec.milestone(), 1 + pactRolls());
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
        if (spec.wards().count() > 0 && guardWards(server, near))
            return true;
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
        Entity lead = lead(server);
        Vec3 centre = lead != null && spec().wards().escort() > 0 ? lead.position() : centre(server);
        if (SableCompat.distanceSqr(server, entity.position(), centre) > 40 * 40) {
            BlockPos back = spot(server, entity.getType());
            entity.teleportTo(back.getX() + 0.5, back.getY(), back.getZ() + 0.5);
        }
        if (!(entity instanceof Mob mob))
            return;
        boolean defend = spec().defend() > 0;
        // half of each wave goes for the wards, the rest for the players
        if (lead instanceof LivingEntity && (mob.getId() & 1) == 0) {
            List<Entity> all = wards.stream().map(server::getEntity).filter(e -> e != null && e.isAlive()).toList();
            if (!all.isEmpty() && all.get(Math.floorMod(mob.getId() / 2, all.size())) instanceof LivingEntity ward) {
                mob.setTarget(ward);
                if (mob.distanceToSqr(ward) > 8 * 8 && mob.getNavigation().isDone())
                    mob.getNavigation().moveTo(ward, 1.0);
                return;
            }
        }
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
        // an escort's waves close on the walkers, not on the block
        BlockPos middle = spec.wards().escort() > 0 && lead(server) != null ? leadAt : BlockPos.containing(centre(server));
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

    /** True once per player, block and milestone round: kept in the data that survives death. */
    private boolean firstTime(ServerPlayer player, int done) {
        CompoundTag data = player.getPersistentData();
        CompoundTag saved = data.getCompound(Player.PERSISTED_NBT_TAG);
        String claim = "cemr_milestone/" + spec().id() + "/" + done;
        if (saved.getBoolean(claim))
            return false;
        saved.putBoolean(claim, true);
        data.put(Player.PERSISTED_NBT_TAG, saved);
        return true;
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

    private Entity lead(ServerLevel server) {
        for (UUID id : wards) {
            Entity ward = server.getEntity(id);
            if (ward != null && ward.isAlive())
                return ward;
        }
        return null;
    }

    private void gather(ServerLevel server) {
        EventSpec.Wards spec = spec().wards();
        EntityType<?> type = spec.count() > 0 ? EntityType.byString(spec.entity()).orElse(null) : null;
        for (int i = 0; type != null && i < spec.count(); i++) {
            if (!(type.spawn(server, super.spot(server, type), net.minecraft.world.entity.MobSpawnType.EVENT) instanceof Mob ward))
                continue;
            ward.setPersistenceRequired();
            ward.setGlowingTag(true);
            boost(ward, Attributes.MAX_HEALTH, "event_ward", spec.health() - 1);
            boost(ward, Attributes.FOLLOW_RANGE, "event_ward", 3);
            ward.setHealth(ward.getMaxHealth());
            if (spec.escort() == 0)
                ward.setNoAi(true); // they stand and wait to be freed
            if (ward instanceof WanderingTrader trader) {
                trader.getOffers().clear(); // no shop to farm
                trader.setDespawnDelay(48000);
            }
            wards.add(ward.getUUID());
        }
    }

    /** True when the fight ended here: every ward died, or the escort arrived. */
    private boolean guardWards(ServerLevel server, List<ServerPlayer> near) {
        EventSpec.Wards spec = spec().wards();
        for (UUID id : List.copyOf(wards)) {
            Entity ward = server.getEntity(id);
            // missing only counts as dead where the entities are loaded
            if (ward != null ? !ward.isAlive() : server.areEntitiesLoaded(ChunkPos.asLong(leadAt)))
                wards.remove(id);
        }
        if (wards.isEmpty()) {
            for (ServerPlayer player : near)
                player.displayClientMessage(Component.translatable("createevenmorerecipes.event.wards_lost"), false);
            end(server);
            return true;
        }
        setChanged();
        if (spec.escort() == 0) {
            say(near, Component.translatable("createevenmorerecipes.event.wards", wards.size(), spec.count()));
            return false;
        }
        Entity lead = lead(server);
        if (lead == null)
            return false;
        leadAt = lead.blockPosition();
        Vec3 goal = centre(server).relative(heading, spec.escort());
        double left = flat(lead.position(), goal);
        // the walkers halt with a raider at their side, so the fight cannot be run past
        boolean threatened = alive.stream().map(server::getEntity).anyMatch(m -> m != null && m.distanceToSqr(lead) < 6 * 6);
        boolean together = true;
        for (UUID id : wards)
            if (server.getEntity(id) instanceof Mob ward)
                together &= walk(server, ward, goal, near, threatened);
        if (together) {
            for (UUID id : alive) {
                Entity mob = server.getEntity(id);
                if (mob != null)
                    mob.discard();
            }
            alive.clear();
            win(server, near);
            setChanged();
            return true;
        }
        bar(Component.translatable("createevenmorerecipes.event.escort", (int) left), (float) Math.max(0, 1 - left / spec.escort()));
        boolean escorted = near.stream().anyMatch(p -> p.distanceToSqr(lead) < 12 * 12);
        if (!escorted)
            say(near, Component.translatable("createevenmorerecipes.event.escort_wait"));
        if (!escorted || threatened || left < best - 1) {
            best = Math.min(best, left);
            stuck = 0;
        } else if ((stuck += 10) >= 200) { // caught on something: carry everyone a few steps on
            stuck = 0;
            Vec3 on = step(server, lead.position(), goal, 4);
            for (UUID id : wards) {
                Entity ward = server.getEntity(id);
                if (ward != null)
                    ward.teleportTo(on.x, on.y, on.z);
            }
        }
        return false;
    }

    /** Moves one ward on while a player is close; true when it has arrived. */
    private boolean walk(ServerLevel server, Mob ward, Vec3 goal, List<ServerPlayer> near, boolean halt) {
        ward.goalSelector.removeAllGoals(g -> true); // nothing else may steer it
        ward.targetSelector.removeAllGoals(g -> true);
        if (flat(ward.position(), goal) <= 3) {
            ward.getNavigation().stop();
            return true;
        }
        if (!halt && near.stream().anyMatch(p -> p.distanceToSqr(ward) < 12 * 12)) {
            Vec3 next = step(server, ward.position(), goal, 8);
            ward.getNavigation().moveTo(next.x, next.y, next.z, 0.3);
        } else {
            ward.getNavigation().stop();
        }
        return false;
    }

    private static Vec3 step(ServerLevel server, Vec3 from, Vec3 goal, double length) {
        Vec3 way = new Vec3(goal.x - from.x, 0, goal.z - from.z);
        Vec3 to = way.length() <= length ? goal : from.add(way.normalize().scale(length));
        BlockPos at = BlockPos.containing(to.x, from.y, to.z);
        return new Vec3(to.x, server.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ()), to.z);
    }

    private static double flat(Vec3 a, Vec3 b) {
        return Math.hypot(a.x - b.x, a.z - b.z);
    }

    private static void say(List<ServerPlayer> near, Component text) {
        for (ServerPlayer player : near)
            player.displayClientMessage(text, true);
    }

    @Override
    protected List<ServerPlayer> nearby(ServerLevel server) {
        Entity lead = spec().wards().escort() > 0 ? lead(server) : null;
        if (lead == null)
            return super.nearby(server);
        return server.getPlayers(p -> p.isAlive() && !p.isSpectator() && p.distanceToSqr(lead) <= reach() * reach());
    }

    @Override
    protected void over(ServerLevel server) {
        for (UUID id : wards) {
            Entity ward = server.getEntity(id);
            if (ward != null)
                ward.discard();
        }
        wards.clear();
    }

    /** The extra reward rolls of the pacts sworn. */
    private int pactRolls() {
        int extra = 0;
        for (int i = 0; i < spec().pacts().size(); i++)
            if ((pacts & 1 << i) != 0)
                extra += spec().pacts().get(i).rolls();
        return extra;
    }

    @Override
    protected void win(ServerLevel server, List<ServerPlayer> near) {
        EventSpec spec = spec();
        int extra = pactRolls();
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
            if (spec().endless() && round > spec().waves().size())
                readyAt = server.getGameTime() + cooldown(); // a full round was held: it rests like a won fight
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
        ListTag list = new ListTag();
        wards.forEach(id -> list.add(NbtUtils.createUUID(id)));
        tag.put("wards", list);
        tag.putInt("heading", heading.get2DDataValue());
        tag.putLong("leadAt", leadAt.asLong());
        tag.putDouble("best", best);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        round = tag.getInt("round");
        held = tag.getInt("held");
        health = tag.getInt("health");
        pacts = tag.getInt("pacts");
        wards.clear();
        tag.getList("wards", Tag.TAG_INT_ARRAY).forEach(id -> wards.add(NbtUtils.loadUUID(id)));
        heading = Direction.from2DDataValue(tag.getInt("heading"));
        leadAt = BlockPos.of(tag.getLong("leadAt"));
        best = tag.getDouble("best");
    }
}

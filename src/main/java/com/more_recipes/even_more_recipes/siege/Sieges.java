package com.more_recipes.even_more_recipes.siege;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.util.data.Ledger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.bus.api.IEventBus;

/**
 * Village sieges: a war horn blown in a village sends its waves in from the edge of it, one side at a time. They never break a
 * block. One siege a village at a time, saved in a {@link Ledger}; it waits while nobody is near and is lost when the villagers
 * are all dead or it has been left for five minutes. See guide/systems/village-siege.md.
 */
public final class Sieges {
    public static final String TAG = "cemr_village_siege";
    private static final int STEP = 20, FIRST_WAIT = 200, GIVE_UP = 6000;
    /** How close a player must be, how far out a wave starts, and how far a besieger may stray. */
    private static final double NEAR = 96, OUT = 30, LEASH = 48, APART = 128;

    /**
     * {@code wave}: the last one sent (0 before the first); {@code next}: the game time the following one comes, 0 while one is
     * being fought; {@code bearing}: the side it comes from, degrees clockwise from north.
     */
    public record Siege(String spec, String dimension, long centre, int wave, long next, int bearing, int size, int villagers,
                        int away) {
        static final Codec<Siege> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("spec").forGetter(Siege::spec),
            Codec.STRING.fieldOf("dimension").forGetter(Siege::dimension),
            Codec.LONG.fieldOf("centre").forGetter(Siege::centre),
            Codec.INT.fieldOf("wave").forGetter(Siege::wave),
            Codec.LONG.fieldOf("next").forGetter(Siege::next),
            Codec.INT.fieldOf("bearing").forGetter(Siege::bearing),
            Codec.INT.fieldOf("size").forGetter(Siege::size),
            Codec.INT.fieldOf("villagers").forGetter(Siege::villagers),
            Codec.INT.fieldOf("away").forGetter(Siege::away)).apply(i, Siege::new));

        public BlockPos pos() {
            return BlockPos.of(centre);
        }

        private Siege with(int wave, long next, int bearing, int size, int away) {
            return new Siege(spec, dimension, centre, wave, next, bearing, size, villagers, away);
        }
    }

    /** A village that was besieged: nothing more until this game time. */
    private record Rest(String dimension, long centre, long until) {
        static final Codec<Rest> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("dimension").forGetter(Rest::dimension),
            Codec.LONG.fieldOf("centre").forGetter(Rest::centre),
            Codec.LONG.fieldOf("until").forGetter(Rest::until)).apply(i, Rest::new));
    }

    public static final Ledger<Siege> LEDGER = Ledger.of("village_sieges", Siege.CODEC);
    private static final Ledger<Rest> RESTS = Ledger.of("village_siege_rests", Rest.CODEC);
    private static final Map<String, ServerBossEvent> BARS = new HashMap<>();
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateEvenMoreRecipes.MODID);
    private static final List<DeferredItem<SiegeHornItem>> HORNS = GeneratedSieges.SIEGES.stream()
        .map(spec -> ITEMS.register(spec.id(), () -> new SiegeHornItem(spec, new Item.Properties().stacksTo(1)))).toList();

    private Sieges() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(Sieges::onTick);
        NeoForge.EVENT_BUS.addListener(Sieges::onJoin);
        NeoForge.EVENT_BUS.addListener(Sieges::onTrample);
    }

    public static List<Item> tabItems() {
        return HORNS.stream().<Item>map(DeferredItem::get).toList();
    }

    public static SiegeSpec spec(String id) {
        return GeneratedSieges.SIEGES.stream().filter(s -> s.id().equals(id)).findFirst().orElse(null);
    }

    private static String dimension(ServerLevel level) {
        return level.dimension().location().toString();
    }

    private static boolean within(ServerLevel level, BlockPos a, Vec3 b, double range) {
        Vec3 at = Vec3.atCenterOf(a);
        return SableCompat.distanceSqr(level, at, new Vec3(b.x, at.y, b.z)) <= range * range;
    }

    /** The siege of the village at this spot, or null. */
    public static Siege at(ServerLevel level, BlockPos pos, double range) {
        String here = dimension(level);
        for (Siege siege : LEDGER.get(level.getServer()).entries().values())
            if (siege.dimension().equals(here) && within(level, siege.pos(), Vec3.atCenterOf(pos), range))
                return siege;
        return null;
    }

    /** Calls a siege on the village the player stands in; says why not when it cannot. */
    public static boolean start(ServerPlayer player, SiegeSpec spec) {
        ServerLevel level = player.serverLevel();
        BlockPos at = player.blockPosition();
        if (level.getDifficulty() == Difficulty.PEACEFUL)
            return refuse(player, "peaceful");
        if (!level.isVillage(at))
            return refuse(player, "no_village");
        BlockPos centre = level.getPoiManager()
            .findClosest(type -> type.is(PoiTypes.MEETING),
                at, 64, PoiManager.Occupancy.ANY)
            .orElse(at);
        if (at(level, centre, APART) != null)
            return refuse(player, "fighting");
        long now = level.getGameTime();
        var rests = RESTS.get(level.getServer());
        for (String key : List.copyOf(rests.entries().keySet())) {
            Rest rest = rests.get(key);
            if (rest.until() <= now)
                rests.remove(key);
            else if (rest.dimension().equals(dimension(level)) && within(level, BlockPos.of(rest.centre()), Vec3.atCenterOf(centre), APART)) {
                player.displayClientMessage(message("resting", (rest.until() - now) / 1200 + 1), true);
                return false;
            }
        }
        rests.put(dimension(level) + "|" + centre.asLong(), new Rest(dimension(level), centre.asLong(), now + spec.restTicks()));
        LEDGER.get(level.getServer()).put(dimension(level) + "|" + centre.asLong(), new Siege(spec.id(), dimension(level),
            centre.asLong(), 0, now + FIRST_WAIT, level.getRandom().nextInt(360), 0, villagers(level, centre), 0));
        level.playSound(null, at, SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 8.0F, 1.0F);
        player.sendSystemMessage(message("started"));
        return true;
    }

    private static boolean refuse(ServerPlayer player, String why) {
        player.displayClientMessage(message(why), true);
        return false;
    }

    private static Component message(String name, Object... with) {
        return Component.translatable("createevenmorerecipes.siege." + name, with);
    }

    private static int villagers(ServerLevel level, BlockPos centre) {
        return level.getEntitiesOfClass(Villager.class, new AABB(centre).inflate(64, 32, 64), Entity::isAlive).size();
    }

    /** What an alarm bell says: which side, and how long until it. */
    public static Component warning(ServerLevel level, Siege siege) {
        Component side = message("side." + (Math.floorMod(siege.bearing() + 22, 360) / 45));
        return siege.next() > 0
            ? message("warn_coming", side, Math.max(0, (siege.next() - level.getGameTime()) / 20))
            : message("warn_fighting", side);
    }

    /** The unit vector of a bearing: 0 is north (-z), 90 east (+x). */
    public static Vec3 toward(int bearing) {
        double a = Math.toRadians(bearing);
        return new Vec3(Math.sin(a), 0, -Math.cos(a));
    }

    private static void onTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % STEP != 0)
            return;
        var book = LEDGER.get(server);
        for (String key : List.copyOf(book.entries().keySet())) {
            Siege siege = book.get(key);
            SiegeSpec spec = spec(siege.spec());
            ServerLevel level = server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(siege.dimension())));
            if (spec == null || level == null) {
                book.remove(key);
                dropBar(key);
                continue;
            }
            step(level, key, siege, spec);
        }
    }

    private static void step(ServerLevel level, String key, Siege siege, SiegeSpec spec) {
        var book = LEDGER.get(level.getServer());
        BlockPos centre = siege.pos();
        List<ServerPlayer> near = level.getPlayers(p -> p.isAlive() && !p.isSpectator() && within(level, centre, p.position(), NEAR));
        ServerBossEvent bar = BARS.computeIfAbsent(key, k -> new ServerBossEvent(Component.empty(), spec.bar(),
            BossEvent.BossBarOverlay.NOTCHED_10));
        bar.getPlayers().stream().filter(p -> !near.contains(p)).toList().forEach(bar::removePlayer);
        near.forEach(bar::addPlayer);
        if (level.getDifficulty() == Difficulty.PEACEFUL || near.isEmpty() && siege.away() >= GIVE_UP) {
            lose(level, key, siege);
            return;
        }
        long now = level.getGameTime();
        if (near.isEmpty()) {
            // the wait for the next wave is held while nobody is there
            book.put(key, siege.with(siege.wave(), siege.next() > 0 ? siege.next() + STEP : 0, siege.bearing(), siege.size(),
                siege.away() + STEP));
            return;
        }
        if (!loaded(level, centre))
            return;
        if (siege.villagers() > 0 && villagers(level, centre) == 0) {
            lose(level, key, siege);
            return;
        }
        List<Mob> mobs = besiegers(level, centre);
        for (Mob mob : mobs)
            march(level, centre, mob);
        int away = 0;
        int total = spec.waves().size();
        Component name = Component.translatable("createevenmorerecipes.siege." + spec.id());
        if (siege.next() == 0) {
            bar.setName(message("bar", name, siege.wave(), total));
            bar.setProgress(siege.size() == 0 ? 0 : Math.min(1, (float) mobs.size() / siege.size()));
            if (mobs.isEmpty()) {
                if (siege.wave() >= total) {
                    win(level, key, siege, near);
                    return;
                }
                siege = siege.with(siege.wave(), now + spec.breakTicks(), level.getRandom().nextInt(360), 0, away);
                for (ServerPlayer player : near)
                    player.sendSystemMessage(message("cleared"));
            } else {
                siege = siege.with(siege.wave(), 0, siege.bearing(), siege.size(), away);
            }
        } else {
            bar.setName(message("bar_coming", name, siege.wave() + 1, total));
            bar.setProgress(Math.max(0, Math.min(1, (float) (siege.next() - now) / spec.breakTicks())));
            if (now >= siege.next()) {
                int size = send(level, centre, spec.waves().get(siege.wave()), siege.bearing());
                level.playSound(null, centre, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 6.0F, 1.0F);
                siege = siege.with(siege.wave() + 1, 0, siege.bearing(), size, away);
            } else {
                siege = siege.with(siege.wave(), siege.next(), siege.bearing(), siege.size(), away);
            }
        }
        book.put(key, siege);
    }

    /** Every chunk a besieger can stand in, or one not yet loaded would count as dead. */
    private static boolean loaded(ServerLevel level, BlockPos centre) {
        ChunkPos middle = new ChunkPos(centre);
        for (int x = -3; x <= 3; x++)
            for (int z = -3; z <= 3; z++)
                if (!level.areEntitiesLoaded(ChunkPos.asLong(middle.x + x, middle.z + z)))
                    return false;
        return true;
    }

    private static List<Mob> besiegers(ServerLevel level, BlockPos centre) {
        long here = centre.asLong();
        return level.getEntitiesOfClass(Mob.class, new AABB(centre).inflate(64), mob -> mob.isAlive()
            && mob.getPersistentData().contains(TAG) && mob.getPersistentData().getLong(TAG) == here);
    }

    private static void march(ServerLevel level, BlockPos centre, Mob mob) {
        if (!within(level, centre, mob.position(), LEASH)) {
            Vec3 way = mob.position().subtract(Vec3.atCenterOf(centre));
            BlockPos back = spot(level, centre, mob.getType(), Math.atan2(way.z, way.x));
            mob.teleportTo(back.getX() + 0.5, back.getY(), back.getZ() + 0.5);
        }
        if ((mob.getTarget() == null || !mob.getTarget().isAlive()) && mob.getNavigation().isDone())
            mob.getNavigation().moveTo(centre.getX() + 0.5, centre.getY(), centre.getZ() + 0.5, 1.0);
    }

    /** Puts a wave on the ground at that side of the village; returns how many came. */
    private static int send(ServerLevel level, BlockPos centre, List<SiegeSpec.Squad> wave, int bearing) {
        Vec3 way = toward(bearing);
        double angle = Math.atan2(way.z, way.x);
        int came = 0;
        for (SiegeSpec.Squad squad : wave) {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(squad.entity()));
            for (int i = 0; i < squad.count(); i++) {
                Entity entity = type.spawn(level, spot(level, centre, type, angle), MobSpawnType.EVENT);
                if (!(entity instanceof Mob mob))
                    continue;
                mob.getPersistentData().putLong(TAG, centre.asLong());
                mob.setPersistenceRequired();
                AttributeInstance follow = mob.getAttribute(Attributes.FOLLOW_RANGE);
                if (follow != null)
                    follow.setBaseValue(48);
                came++;
            }
        }
        return came;
    }

    private static BlockPos spot(ServerLevel level, BlockPos centre, EntityType<?> type, double angle) {
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < 60; attempt++) {
            double a = angle + (random.nextDouble() - 0.5) * (attempt < 30 ? 0.8 : 3.0);
            double out = OUT - attempt / 4 + random.nextDouble() * 6;
            int x = centre.getX() + (int) Math.round(Math.cos(a) * out);
            int z = centre.getZ() + (int) Math.round(Math.sin(a) * out);
            BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            if (Math.abs(at.getY() - centre.getY()) <= 20 && level.getFluidState(at.below()).isEmpty()
                && level.noCollision(type.getSpawnAABB(at.getX() + 0.5, at.getY(), at.getZ() + 0.5)))
                return at;
        }
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, centre);
    }

    private static void dropBar(String key) {
        ServerBossEvent bar = BARS.remove(key);
        if (bar != null)
            bar.removeAllPlayers();
    }

    private static void clear(ServerLevel level, String key, Siege siege) {
        besiegers(level, siege.pos()).forEach(Entity::discard);
        LEDGER.get(level.getServer()).remove(key);
        dropBar(key);
    }

    private static void lose(ServerLevel level, String key, Siege siege) {
        level.getPlayers(p -> within(level, siege.pos(), p.position(), NEAR * 2))
            .forEach(p -> p.sendSystemMessage(message("lost")));
        clear(level, key, siege);
    }

    /** The village's thanks: a chest by the meeting place (its pennant is the advancement) and better prices. */
    private static void win(ServerLevel level, String key, Siege siege, List<ServerPlayer> near) {
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, siege.pos().offset(2, 0, 0));
        for (int i = 0; i < 4 && !level.getBlockState(top).canBeReplaced(); i++)
            top = top.above();
        if (level.getBlockState(top).canBeReplaced()) {
            level.setBlockAndUpdate(top, Blocks.CHEST.defaultBlockState());
            if (level.getBlockEntity(top) instanceof RandomizableContainerBlockEntity chest) {
                ResourceKey<LootTable> loot = ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "siege/" + siege.spec()));
                chest.setLootTable(loot, level.getRandom().nextLong());
            }
        }
        for (ServerPlayer player : near) {
            player.sendSystemMessage(message("won"));
            player.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 12000, 0, false, false, true));
        }
        clear(level, key, siege);
    }

    /** A besieger saved with a chunk, coming back after its siege ended, does not come back. */
    private static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !event.loadedFromDisk()
            || !event.getEntity().getPersistentData().contains(TAG))
            return;
        String key = dimension(level) + "|" + event.getEntity().getPersistentData().getLong(TAG);
        if (LEDGER.get(level.getServer()).get(key) == null)
            event.setCanceled(true);
    }

    /** Besiegers leave farmland alone. */
    private static void onTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (event.getEntity().getPersistentData().contains(TAG))
            event.setCanceled(true);
    }

    /** For game tests. */
    static List<Mob> mobsOf(ServerLevel level, Siege siege) {
        return new ArrayList<>(besiegers(level, siege.pos()));
    }
}

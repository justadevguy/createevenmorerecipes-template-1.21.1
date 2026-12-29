package com.more_recipes.even_more_recipes.court;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.dread.Dread;
import com.more_recipes.even_more_recipes.mobkit.MobKit;
import com.more_recipes.even_more_recipes.mobkit.TableMob;
import com.more_recipes.even_more_recipes.ruins.Ruins;
import com.more_recipes.even_more_recipes.util.data.Ledger;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The Court in village raids (Evoker's Court chat 3). From raid omen IV each wave brings Court raiders and the last one the
 * Herald; a player with the Dread Omen who walks into a village starts the hardest raid. No mixin: a wave is noticed as its
 * vanilla raiders join the level, and the Court joins the same raid on the next tick. See guide/systems/evokers-court.md.
 */
public final class CourtRaids {

    /** Raid omen level (Bad Omen IV) from which the Court comes. */
    public static final int COURT_LEVEL = 4;
    private static final int DREAD_LEVEL_AMPLIFIER = 4; // raid omen V, the vanilla maximum
    private static final double NEAR = 96;

    /** A raid the Court has a part in: whether a Dread Omen began it, and the last wave it has sent into. */
    public record Entry(boolean dread, int wave) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.fieldOf("dread").forGetter(Entry::dread),
            Codec.INT.fieldOf("wave").forGetter(Entry::wave)).apply(i, Entry::new));
    }

    private record Wave(ServerLevel level, Raid raid, BlockPos at, int number) {
    }

    private static final Ledger<Entry> LEDGER = Ledger.of("court_raids", Entry.CODEC);
    private static final Map<String, Wave> PENDING = new LinkedHashMap<>();

    private CourtRaids() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(CourtRaids::onJoin);
        NeoForge.EVENT_BUS.addListener(CourtRaids::onTick);
        NeoForge.EVENT_BUS.addListener(CourtRaids::onPlayerTick);
    }

    private static String key(ServerLevel level, Raid raid) {
        return level.dimension().location() + "|" + raid.getId();
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || event.loadedFromDisk()
            || !(event.getEntity() instanceof Raider raider) || raider instanceof TableMob)
            return;
        Raid raid = raider.getCurrentRaid();
        if (raid != null)
            PENDING.putIfAbsent(key(level, raid) + "|" + raider.getWave(),
                new Wave(level, raid, raider.blockPosition(), raider.getWave()));
    }

    private static void onTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (!PENDING.isEmpty()) {
            List<Wave> waves = List.copyOf(PENDING.values());
            PENDING.clear();
            waves.forEach(wave -> send(server, wave));
        }
        if (server.getTickCount() % 20 == 0)
            watch(server);
    }

    private static void send(MinecraftServer server, Wave wave) {
        String key = key(wave.level(), wave.raid());
        Entry entry = LEDGER.get(server).get(key);
        boolean dread = entry != null && entry.dread();
        if (!dread && wave.raid().getRaidOmenLevel() < COURT_LEVEL || entry != null && entry.wave() >= wave.number())
            return;
        LEDGER.get(server).put(key, new Entry(dread, wave.number()));
        roster(wave.raid(), wave.number(), dread, wave.level().getDifficulty())
            .forEach((id, count) -> join(wave, id, count));
    }

    /** Which of the Court come with a wave. The last wave (the bonus one) brings the Herald. */
    public static Map<String, Integer> roster(Raid raid, int wave, boolean dread, Difficulty difficulty) {
        boolean last = wave >= raid.getNumGroups(difficulty) + (raid.getRaidOmenLevel() > 1 ? 1 : 0);
        Map<String, Integer> out = new LinkedHashMap<>();
        int more = dread ? 1 : 0;
        out.put("hex_acolyte", 1 + more);
        if (wave >= 2 - more) {
            out.put("court_guard", 1 + more);
            out.put("relic_delver", 1 + more);
        }
        if (wave >= 3 - more)
            out.put("lantern_keeper", 1);
        if (wave >= 4 - more)
            out.put("bone_binder", 1);
        if (wave >= 5 - more)
            out.put("mirror_illusionist", 1);
        if (dread && wave >= 4 || last)
            out.put("relic_beast", 1);
        if (last)
            out.put("court_herald", 1);
        return out;
    }

    private static void join(Wave wave, String id, int count) {
        for (int i = 0; i < count; i++) {
            EntityType<?> type = MobKit.MOBS.get(id).get();
            Entity mob = type.create(wave.level());
            if (mob instanceof Raider raider)
                wave.raid().joinRaid(wave.number(), raider, wave.at().below(), false);
        }
    }

    /** Pays out a won raid and forgets a raid that is over. */
    private static void watch(MinecraftServer server) {
        var book = LEDGER.get(server);
        for (String key : List.copyOf(book.entries().keySet())) {
            String[] part = key.split("\\|");
            ServerLevel level = server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(part[0])));
            Raid raid = level == null ? null : level.getRaids().get(Integer.parseInt(part[1]));
            if (raid == null || raid.isLoss() || raid.isStopped()) {
                book.remove(key);
            } else if (raid.isVictory()) {
                thank(level, raid.getCenter(), book.get(key).dread());
                book.remove(key);
            }
        }
    }

    /** The village's thank-you: a chest at its heart, and the advancements for those who were there. */
    public static void thank(ServerLevel level, BlockPos center, boolean dread) {
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, center);
        for (int i = 0; i < 4 && !level.getBlockState(top).canBeReplaced(); i++)
            top = top.above();
        if (level.getBlockState(top).canBeReplaced()) {
            level.setBlockAndUpdate(top, Blocks.CHEST.defaultBlockState());
            if (level.getBlockEntity(top) instanceof RandomizableContainerBlockEntity chest)
                chest.setLootTable(loot(dread ? "court_thanks_dread" : "court_thanks"), level.getRandom().nextLong());
        }
        for (ServerPlayer player : level.players()) {
            if (SableCompat.distanceSqr(level, player.position(), center.getCenter()) > NEAR * NEAR)
                continue;
            player.sendSystemMessage(Component.translatable("createevenmorerecipes.court.thanks"));
            Ruins.award(player, "court/raid_won");
            if (dread)
                Ruins.award(player, "court/dread_raid_won");
        }
    }

    private static ResourceKey<LootTable> loot(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "ruins/chest/" + name));
    }

    /** A Dread Omen carried into a village starts the hardest raid and is spent. */
    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 40 != 0 || player.isSpectator()
            || !player.hasEffect(Dread.OMEN))
            return;
        ServerLevel level = player.serverLevel();
        BlockPos pos = player.blockPosition();
        if (level.getDifficulty() == Difficulty.PEACEFUL || level.getGameRules().getBoolean(GameRules.RULE_DISABLE_RAIDS)
            || !level.dimensionType().hasRaids() || !level.isVillage(pos))
            return;
        start(player);
    }

    /** Starts (or turns) the raid at the player's village into a Dread one. */
    public static boolean start(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        player.addEffect(new MobEffectInstance(MobEffects.RAID_OMEN, 20, DREAD_LEVEL_AMPLIFIER));
        Raid raid = level.getRaids().createOrExtendRaid(player, player.blockPosition());
        player.removeEffect(MobEffects.RAID_OMEN);
        if (raid == null)
            return false;
        var book = LEDGER.get(level.getServer());
        Entry entry = book.get(key(level, raid));
        book.put(key(level, raid), new Entry(true, entry == null ? 0 : entry.wave()));
        player.removeEffect(Dread.OMEN);
        player.sendSystemMessage(Component.translatable("createevenmorerecipes.court.dread_raid"));
        Ruins.award(player, "court/dread_raid");
        return true;
    }
}

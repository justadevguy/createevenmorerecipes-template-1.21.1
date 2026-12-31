package com.more_recipes.even_more_recipes.gametest;

import com.more_recipes.even_more_recipes.eventkit.EventBlockEntity;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.triggerkit.TriggerBlockEntity;
import com.mojang.authlib.GameProfile;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The probe (tools/probe.py): watches something happen in a headless server, so that no throwaway game test is needed. Does
 * nothing unless the run has -Demr.probe. Commands are separated by ";"; see tools/probe.py for them.
 */
@GameTestHolder(CreateEvenMoreRecipes.MODID)
@PrefixGameTestTemplate(false)
public class ProbeGameTests {
    private static final int HALF = 12;

    /** A survival player that is hit like a real one, so that attacks and hurting blocks can be counted. */
    private static final class Dummy extends FakePlayer {
        private final List<String> heard = new ArrayList<>();

        Dummy(ServerLevel level) {
            super(level, new GameProfile(UUID.randomUUID(), "probe"));
        }

        @Override
        public boolean isInvulnerableTo(DamageSource source) {
            return false;
        }

        @Override
        public void displayClientMessage(Component message, boolean bar) {
            heard.add(message.getString());
        }

        /** Takes the next hit in full, then says what it lost and heals. */
        String report() {
            String text = "player lost " + (getMaxHealth() - getHealth()) + " hp";
            if (getTicksFrozen() > 0)
                text += ", frozen " + getTicksFrozen();
            if (getRemainingFireTicks() > 0)
                text += ", burning";
            if (!getActiveEffects().isEmpty())
                text += ", effects " + getActiveEffects().stream().map(e -> e.getEffect().getRegisteredName()
                    + " " + e.getAmplifier()).toList();
            if (!heard.isEmpty())
                text += ", told " + heard;
            heard.clear();
            setHealth(getMaxHealth());
            removeAllEffects();
            setTicksFrozen(0);
            clearFire();
            return text;
        }

        void ready() {
            invulnerableTime = 0;
            try {
                Field spawn = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
                spawn.setAccessible(true);
                spawn.setInt(this, 0);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    /** The command being watched, run once a tick; null between commands. */
    private static Runnable running;

    @GameTest(template = "smoke", batch = "zz_probe", timeoutTicks = 24000)
    public static void probe(GameTestHelper helper) {
        String asked = System.getProperty("emr.probe");
        if (asked == null || asked.isBlank()) {
            helper.succeed();
            return;
        }
        Deque<String> commands = new ArrayDeque<>(List.of(asked.split(";")));
        running = null;
        // one hook for every tick: adding delayed steps from inside a delayed step loses them
        helper.onEachTick(() -> {
            if (running != null)
                running.run();
            else if (!commands.isEmpty())
                next(helper, commands.poll());
            else
                helper.succeed();
        });
    }

    private static void say(String text) {
        CreateEvenMoreRecipes.LOGGER.info("[probe] {}", text);
    }

    private static void next(GameTestHelper helper, String command) {
        String[] words = command.trim().split("\\s+");
        say("== " + command.trim());
        try {
            switch (words[0]) {
                case "trigger" -> trigger(helper, words);
                case "event" -> event(helper, words);
                case "mob" -> mob(helper, words);
                case "hit" -> hit(helper, words);
                case "rooms" -> rooms(helper, words);
                case "guns" -> guns(words[1]);
                default -> say("unknown command " + words[0]);
            }
        } catch (RuntimeException e) {
            CreateEvenMoreRecipes.LOGGER.error("[probe] " + command + " failed", e);
            running = null;
        }
    }

    /** A clear stone floor high above the test, with air above it. */
    private static BlockPos arena(GameTestHelper helper) {
        BlockPos centre = helper.absolutePos(new BlockPos(0, 30, 0));
        for (int x = -3; x <= 3; x++) // flyers leave the test's own chunks and would stop ticking
            for (int z = -3; z <= 3; z++)
                helper.getLevel().setChunkForced((centre.getX() >> 4) + x, (centre.getZ() >> 4) + z, true);
        for (BlockPos at : BlockPos.betweenClosed(centre.offset(-HALF, -1, -HALF), centre.offset(HALF, 4, HALF)))
            helper.getLevel().setBlock(at, (at.getY() < centre.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2);
        helper.getLevel().getEntitiesOfClass(Entity.class, new net.minecraft.world.phys.AABB(centre).inflate(HALF + 4),
            e -> !(e instanceof ServerPlayer)).forEach(Entity::discard);
        return centre;
    }

    private static Dummy player(ServerLevel level, BlockPos at) {
        Dummy player = new Dummy(level);
        player.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        level.addNewPlayer(player);
        player.ready();
        return player;
    }

    private static String around(ServerLevel level, BlockPos centre, Entity except) {
        Map<String, Integer> found = new TreeMap<>();
        level.getEntitiesOfClass(Entity.class, new net.minecraft.world.phys.AABB(centre).inflate(HALF),
            e -> e != except && !(e instanceof ServerPlayer)).forEach(e -> found.merge(e instanceof ItemEntity item
            ? "item " + BuiltInRegistries.ITEM.getKey(item.getItem().getItem())
            : BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(), 1, Integer::sum));
        return found.isEmpty() ? "nothing" : found.toString();
    }

    /** Runs {@code step} every tick until {@code ticks} are over, then {@code done}. */
    private static void watch(int ticks, java.util.function.IntConsumer step, Runnable done) {
        int[] at = {0};
        running = () -> {
            try {
                step.accept(at[0]);
            } catch (RuntimeException e) {
                CreateEvenMoreRecipes.LOGGER.error("[probe] failed", e);
                at[0] = ticks;
            }
            if (++at[0] > ticks) {
                running = null;
                done.run();
            }
        };
    }

    /** trigger <block id> [seconds] [distance]: places it, stands a player by it and sets it off. */
    private static void trigger(GameTestHelper helper, String[] words) {
        ServerLevel level = helper.getLevel();
        BlockPos centre = arena(helper);
        int ticks = (int) (Double.parseDouble(words.length > 2 ? words[2] : "5") * 20);
        int distance = words.length > 3 ? Integer.parseInt(words[3]) : 3;
        BlockState state = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(words[1])).defaultBlockState();
        if (state.isAir()) {
            say("no block " + words[1]);
            return;
        }
        level.setBlockAndUpdate(centre, state);
        Dummy player = player(level, centre.offset(distance, 0, 0));
        level.getBlockState(centre).getBlock().setPlacedBy(level, centre, state, player, player.getMainHandItem());
        watch(ticks, tick -> {
            player.ready();
            if (tick == 5 && level.getBlockEntity(centre) instanceof TriggerBlockEntity be)
                be.activate(player);
            if (tick % 20 == 0 || tick == ticks)
                say("t=" + tick / 20 + "s block " + level.getBlockState(centre) + "; " + player.report() + "; near "
                    + around(level, centre, player));
        }, player::discard);
    }

    /** An events_table.py block struck by a player who then walks with its wards; wave mobs are removed every `fight` s. */
    private static void event(GameTestHelper helper, String[] words) {
        ServerLevel level = helper.getLevel();
        BlockPos centre = arena(helper);
        int ticks = (int) (Double.parseDouble(words.length > 2 ? words[2] : "30") * 20);
        int fight = words.length > 3 ? (int) (Double.parseDouble(words[3]) * 20) : 0;
        for (BlockPos at : BlockPos.betweenClosed(centre.offset(-6, -1, HALF), centre.offset(6, 4, 60)))
            level.setBlock(at, (at.getY() < centre.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2);
        for (int cz = -1; cz <= 5; cz++) // a walker leaves the test's own chunks, which alone tick entities
            for (int cx = -1; cx <= 1; cx++)
                level.setChunkForced((centre.getX() >> 4) + cx, (centre.getZ() >> 4) + cz, true);
        level.setBlockAndUpdate(centre, BuiltInRegistries.BLOCK.get(ResourceLocation.parse(words[1])).defaultBlockState());
        Dummy player = player(level, centre.offset(0, 0, -2));
        watch(ticks, tick -> {
            player.ready();
            if (!(level.getBlockEntity(centre) instanceof EventBlockEntity be)) {
                if (tick == 0)
                    say("no event block " + words[1]);
                return;
            }
            if (tick == 5)
                be.strike(player);
            List<Mob> wards = level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(centre).inflate(60),
                e -> e.hasGlowingTag() && e instanceof net.minecraft.world.entity.npc.AbstractVillager);
            if (!wards.isEmpty())
                player.moveTo(wards.get(0).getX() + 2, wards.get(0).getY(), wards.get(0).getZ());
            if (fight > 0 && tick % fight == fight - 1)
                be.alive().forEach(id -> { if (level.getEntity(id) != null) level.getEntity(id).discard(); });
            if (tick % 20 == 0 || tick == ticks)
                say("t=" + tick / 20 + "s wave " + be.wave() + ", " + be.alive().size() + " raiders; wards "
                    + wards.stream().map(w -> w.blockPosition().subtract(centre).toShortString() + " hp " + (int) w.getHealth()).toList()
                    + "; " + player.report());
        }, player::discard);
    }

    /** mob <entity id> [seconds] [health share] [distance]: the mob goes for a player; what it does to them each second. */
    private static void mob(GameTestHelper helper, String[] words) {
        ServerLevel level = helper.getLevel();
        BlockPos centre = arena(helper);
        int ticks = (int) (Double.parseDouble(words.length > 2 ? words[2] : "20") * 20);
        float share = words.length > 3 ? Float.parseFloat(words[3]) : 1;
        int distance = words.length > 4 ? Integer.parseInt(words[4]) : 6;
        EntityType<?> type = EntityType.byString(words[1]).orElse(null);
        if (type == null || !(type.spawn(level, centre, MobSpawnType.TRIGGERED) instanceof Mob mob)) {
            say("no mob " + words[1]);
            return;
        }
        mob.setHealth(mob.getMaxHealth() * share);
        Dummy player = player(level, centre.offset(distance, 0, 0));
        watch(ticks, tick -> {
            player.ready();
            if (tick % 10 == 0)
                mob.setTarget(player);
            if (tick % 20 == 0 && tick > 0)
                say("t=" + tick / 20 + "s " + player.report() + "; mob at " + (int) Math.sqrt(mob.distanceToSqr(player))
                    + " blocks, hp " + (int) mob.getHealth() + "; others " + around(level, centre, mob));
        }, () -> {
            player.discard();
            level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(centre).inflate(HALF),
                e -> !(e instanceof ServerPlayer)).forEach(Entity::discard);
        });
    }

    /** hit <item id> [entity id]: the player strikes a mob with it until it dies; what each blow did to both. */
    private static void hit(GameTestHelper helper, String[] words) {
        ServerLevel level = helper.getLevel();
        BlockPos centre = arena(helper);
        String id = words.length > 2 ? words[2] : "minecraft:husk";
        EntityType<?> type = EntityType.byString(id).orElse(null);
        var item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(words[1]));
        if (type == null || item == Items.AIR || !(type.spawn(level, centre, MobSpawnType.TRIGGERED) instanceof Mob mob)) {
            say("no item " + words[1] + " or mob " + id);
            return;
        }
        mob.setNoAi(true);
        Dummy player = player(level, centre.offset(2, 0, 0));
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(item));
        player.setHealth(player.getMaxHealth() / 2);
        watch(200, tick -> {
            if (tick % 20 != 0 || !mob.isAlive())
                return;
            float before = player.getHealth();
            mob.invulnerableTime = 0;
            mob.hurt(level.damageSources().playerAttack(player), 6);
            say("blow " + (tick / 20 + 1) + ": mob hp " + mob.getHealth() + ", frozen " + mob.getTicksFrozen()
                + (mob.isOnFire() ? ", burning" : "") + ", effects " + mob.getActiveEffects().stream()
                .map(e -> e.getEffect().getRegisteredName()).toList() + "; player " + before + " -> " + player.getHealth()
                + (player.heard.isEmpty() ? "" : ", told " + player.heard));
            player.heard.clear();
        }, () -> {
            say("afterwards near: " + around(level, centre, mob));
            player.discard();
            mob.discard();
            level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(centre).inflate(HALF)).forEach(Entity::discard);
        });
    }

    /** rooms [chambers] [text]: how many of so many trial chambers hold each of our rooms. */
    private static void rooms(GameTestHelper helper, String[] words) {
        int count = words.length > 1 ? Integer.parseInt(words[1]) : 100;
        String only = words.length > 2 ? words[2] : "";
        ServerLevel level = helper.getLevel();
        Structure chambers = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getOrThrow(BuiltinStructures.TRIAL_CHAMBERS);
        var generator = level.getChunkSource().getGenerator();
        Map<String, Integer> found = new TreeMap<>();
        for (int i = 1; i <= count; i++) {
            StructureStart start = chambers.generate(level.registryAccess(), generator, generator.getBiomeSource(),
                level.getChunkSource().randomState(), level.getStructureManager(), 7919L * i, new ChunkPos(i * 64, 0), 0, level,
                biome -> true);
            var here = new java.util.TreeSet<String>();
            for (StructurePiece piece : start.getPieces()) {
                String element = piece instanceof PoolElementStructurePiece p ? p.getElement().toString() : "";
                int from = element.indexOf(CreateEvenMoreRecipes.MODID + ":trial/");
                if (from >= 0)
                    here.add(element.substring(from + CreateEvenMoreRecipes.MODID.length() + 7).split("[\\]\\[ ,}]")[0]);
            }
            here.stream().filter(room -> room.contains(only)).forEach(room -> found.merge(room, 1, Integer::sum));
        }
        say("chambers with each room, of " + count + ": " + found);
    }

    /** guns <attachment id>: which TaCZ guns accept it. */
    private static void guns(String id) {
        var attachment = AttachmentItemBuilder.create().setId(ResourceLocation.parse(id)).build();
        if (TimelessAPI.getCommonAttachmentIndex(ResourceLocation.parse(id)).isEmpty()) {
            say("no attachment " + id);
            return;
        }
        List<String> yes = new ArrayList<>();
        int all = 0;
        for (var entry : TimelessAPI.getAllCommonGunIndex()) {
            var gun = GunItemBuilder.create().setId(entry.getKey()).build();
            IGun api = IGun.getIGunOrNull(gun);
            if (api == null)
                continue;
            all++;
            if (api.allowAttachment(gun, attachment))
                yes.add(entry.getKey().toString());
        }
        yes.sort(null);
        say(yes.size() + " of " + all + " guns take " + id + ": " + String.join(", ", yes));
    }
}

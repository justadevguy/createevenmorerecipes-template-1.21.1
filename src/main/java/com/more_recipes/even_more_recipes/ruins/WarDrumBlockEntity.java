package com.more_recipes.even_more_recipes.ruins;

import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * A wave arena. The structure writes {@code waves} (a list of lists of mob ids) and {@code reward} (a loot table) into it.
 * A wave starts once the last one is dead; with nobody left in reach for half a minute the fight ends and its mobs leave.
 */
public class WarDrumBlockEntity extends SmartBlockEntity {
    private static final int REACH = 32, LEASH = 48, GIVE_UP = 600, PAUSE = 60, COOLDOWN = 36000, STEP = 10, TIDE_REACH = 10;

    protected final List<List<String>> waves = new ArrayList<>();
    protected final List<UUID> alive = new ArrayList<>();
    protected String reward = "";
    private int wave, delay, absent, size, tide; // tide: layers of the pit that fill as the waves go on
    protected boolean perPlayer;
    private boolean paid;
    protected String key = ""; // an item the drum takes before it starts (the boss wing)
    protected long readyAt;
    private final ServerBossEvent bar =
        new ServerBossEvent(Component.empty(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_6);

    public WarDrumBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** How many waves it holds (0: an empty drum). */
    public int waveCount() {
        return waves.size();
    }

    public List<List<String>> waves() {
        return waves;
    }

    public String reward() {
        return reward;
    }

    /** The wave being fought, 0 when quiet. */
    public int wave() {
        return wave;
    }

    public List<UUID> alive() {
        return alive;
    }

    public void strike(Player player) {
        if (!(level instanceof ServerLevel server))
            return;
        String problem = null;
        Object detail = "";
        if (waves.isEmpty()) {
            problem = "silent";
        } else if (wave > 0) {
            problem = "fighting";
        } else if (server.getDifficulty() == Difficulty.PEACEFUL) {
            problem = "peaceful";
        } else if (server.getGameTime() < readyAt) {
            problem = "resting";
            detail = (readyAt - server.getGameTime()) / 1200 + 1;
        } else if (!key.isEmpty() && !player.getAbilities().instabuild && heldKey(player) == null) {
            problem = "locked";
            detail = keyItem().getDescription();
        }
        if (problem != null) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.war_drum." + problem, detail), true);
            return;
        }
        if (!key.isEmpty() && !player.getAbilities().instabuild) {
            heldKey(player).shrink(1);
            paid = true;
        }
        server.playSound(null, worldPosition, SoundEvents.RAID_HORN.value(), SoundSource.BLOCKS, 3.0F, 1.0F);
        absent = 0;
        startWave(server, 1);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || wave == 0 || server.getGameTime() % STEP != 0)
            return;
        List<ServerPlayer> near = nearby(server);
        bar.getPlayers().stream().filter(p -> !near.contains(p)).toList().forEach(bar::removePlayer);
        near.forEach(bar::addPlayer);
        absent = near.isEmpty() ? absent + STEP : 0;
        if (absent >= GIVE_UP || server.getDifficulty() == Difficulty.PEACEFUL) {
            end(server);
            return;
        }
        if (!ready(server))
            return;
        for (UUID id : List.copyOf(alive)) {
            Entity mob = server.getEntity(id);
            if (mob == null || !mob.isAlive())
                alive.remove(id);
            else
                watch(server, mob, near);
        }
        bar.setProgress(size == 0 ? 0 : (float) alive.size() / size);
        if (holdOut(server, near) || !alive.isEmpty())
            return;
        if (wave >= waves.size() && !cycles()) {
            win(server, near);
        } else if ((delay -= STEP) <= 0) {
            startWave(server, wave % waves.size() + 1);
        }
        setChanged();
    }

    protected List<ServerPlayer> nearby(ServerLevel server) {
        Vec3 centre = SableCompat.toGlobal(server, worldPosition, Vec3.atCenterOf(worldPosition));
        return server.getPlayers(p -> p.isAlive() && !p.isSpectator() && SableCompat.distanceSqr(server, p.position(), centre) <= reach() * reach());
    }

    private Item keyItem() {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(key));
    }

    private ItemStack heldKey(Player player) {
        for (InteractionHand hand : InteractionHand.values())
            if (player.getItemInHand(hand).is(keyItem()))
                return player.getItemInHand(hand);
        return null;
    }

    private void startWave(ServerLevel server, int number) {
        wave = number;
        delay = pause();
        if (tide > 0 && number > 1)
            tide(server, Math.min(number - 1, tide), true);
        alive.clear();
        for (String id : waves.get(number - 1)) {
            EntityType<?> type = EntityType.byString(id).orElse(null);
            if (type == null)
                continue;
            Entity mob = type.spawn(server, spot(server, type), MobSpawnType.EVENT);
            if (mob instanceof Mob living) {
                living.setPersistenceRequired();
                joined(server, living);
                alive.add(mob.getUUID());
                server.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY() + 1, mob.getZ(), 12, 0.4, 0.6, 0.4, 0.02);
            }
        }
        size = alive.size();
        bar.setName(Component.translatable("createevenmorerecipes.war_drum.wave", number, waves.size()));
        bar.setProgress(1);
        began(server, number);
        setChanged();
    }

    /** Fills (or drains) the marked cells of the pit: light blocks from the lever's height up, within a small fixed box. */
    private void tide(ServerLevel server, int layers, boolean flood) {
        Block from = flood ? Blocks.LIGHT : Blocks.WATER;
        BlockState to = (flood ? Blocks.WATER : Blocks.LIGHT).defaultBlockState();
        if (!flood)
            to = to.setValue(LightBlock.LEVEL, 0);
        for (BlockPos at : BlockPos.betweenClosed(worldPosition.offset(-TIDE_REACH, 0, -TIDE_REACH),
                worldPosition.offset(TIDE_REACH, layers - 1, TIDE_REACH)))
            if (server.getBlockState(at).is(from))
                server.setBlock(at, to, Block.UPDATE_CLIENTS);
    }

    /** A free place on the arena floor, 5 to 10 blocks out; above the drum if there is none. */
    protected BlockPos spot(ServerLevel server, EntityType<?> type) {
        RandomSource random = server.getRandom();
        for (int attempt = 0; attempt < 40; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2, out = 5 + random.nextDouble() * 5;
            int x = worldPosition.getX() + (int) Math.round(Math.cos(angle) * out);
            int z = worldPosition.getZ() + (int) Math.round(Math.sin(angle) * out);
            for (int dy = 2; dy >= -3; dy--) {
                BlockPos at = new BlockPos(x, worldPosition.getY() + dy, z);
                if (!server.getBlockState(at.below()).getCollisionShape(server, at.below()).isEmpty()
                    && server.getFluidState(at).isEmpty()
                    && server.noCollision(type.getSpawnAABB(at.getX() + 0.5, at.getY(), at.getZ() + 0.5)))
                    return at;
            }
        }
        return worldPosition.above();
    }

    // What the War Horn (SiegeHornBlockEntity) and the Demolition Charge do differently.
    /** Whether the waves start over until something else ends the fight. */
    /** Ticks between two waves. */
    protected int pause() {
        return PAUSE;
    }

    /** Ticks the drum rests after a win. */
    protected long cooldown() {
        return COOLDOWN;
    }

    protected boolean cycles() {
        return false;
    }

    /** Called every half second of a fight; true ends this step (the fight is over). */
    protected boolean holdOut(ServerLevel server, List<ServerPlayer> near) {
        return false;
    }

    protected void bar(Component name, float progress) {
        bar.setName(name);
        bar.setProgress(progress);
    }

    protected int reach() {
        return REACH;
    }

    protected boolean ready(ServerLevel server) {
        return server.areEntitiesLoaded(ChunkPos.asLong(worldPosition));
    }

    /** A wave has just been called (its mobs are out). */
    protected void began(ServerLevel server, int number) {
    }

    protected void joined(ServerLevel server, Mob mob) {}

    protected void watch(ServerLevel server, Entity mob, List<ServerPlayer> near) {
        if (SableCompat.distanceSqr(server, mob.position(), Vec3.atCenterOf(worldPosition)) > LEASH * LEASH)
            mob.teleportTo(worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5);
    }

    /** Winning counts for the arena advancement. */
    protected boolean champion() {
        return true;
    }

    /** The fight ended, won or not. */
    protected void over(ServerLevel server) {}

    protected void win(ServerLevel server, List<ServerPlayer> near) {
        over(server);
        if (tide > 0)
            tide(server, tide, false);
        wave = 0;
        paid = false;
        readyAt = server.getGameTime() + cooldown();
        bar.removeAllPlayers();
        server.playSound(null, worldPosition, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 1.0F, 1.0F);
        LootTable table = server.getServer().reloadableRegistries()
            .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(reward)));
        AdvancementHolder advancement = server.getServer().getAdvancements().get(ResourceLocation.fromNamespaceAndPath(
            CreateEvenMoreRecipes.MODID, perPlayer ? "war_ruins/gauntlet_champion" : "war_ruins/arena_champion"));
        if (advancement != null && key.isEmpty() && champion()) // the boss wing has its own kill advancement
            near.forEach(player -> player.getAdvancements().award(advancement, "won"));
        LootParams params = new LootParams.Builder(server)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(worldPosition)).create(LootContextParamSets.CHEST);
        if (perPlayer) { // the gauntlet: a roll for each fighter, straight to them
            for (ServerPlayer player : near)
                table.getRandomItems(params).forEach(stack -> {
                    if (!player.getInventory().add(stack))
                        Block.popResource(server, player.blockPosition(), stack);
                });
            return;
        }
        table.getRandomItems(params).forEach(stack -> Block.popResource(server, worldPosition.above(), stack));
    }

    /** Calls the fight off: the mobs of the wave leave. */
    protected void end(ServerLevel server) {
        over(server);
        if (tide > 0 && wave > 0)
            tide(server, tide, false);
        for (UUID id : alive) {
            Entity mob = server.getEntity(id);
            if (mob != null)
                mob.discard();
        }
        alive.clear();
        wave = 0;
        bar.removeAllPlayers();
        if (paid) // an abandoned fight hands the key back
            Block.popResource(server, worldPosition.above(), new ItemStack(keyItem()));
        paid = false;
        setChanged();
    }

    @Override
    public void destroy() {
        if (level instanceof ServerLevel server)
            end(server);
        super.destroy();
    }

    @Override
    public void invalidate() {
        bar.removeAllPlayers();
        super.invalidate();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (clientPacket)
            return;
        ListTag list = new ListTag();
        for (List<String> one : waves) {
            ListTag mobs = new ListTag();
            one.forEach(id -> mobs.add(StringTag.valueOf(id)));
            list.add(mobs);
        }
        tag.put("waves", list);
        tag.putString("reward", reward);
        tag.putBoolean("per_player", perPlayer);
        tag.putInt("tide", tide);
        tag.putString("key", key);
        tag.putBoolean("paid", paid);
        tag.putInt("wave", wave);
        tag.putInt("delay", delay);
        tag.putInt("size", size);
        tag.putLong("ready_at", readyAt);
        ListTag ids = new ListTag();
        alive.forEach(id -> ids.add(NbtUtils.createUUID(id)));
        tag.put("alive", ids);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (clientPacket)
            return;
        waves.clear();
        ListTag list = tag.getList("waves", Tag.TAG_LIST);
        for (int i = 0; i < list.size(); i++) {
            ListTag mobs = list.getList(i);
            List<String> one = new ArrayList<>();
            for (int j = 0; j < mobs.size(); j++)
                one.add(mobs.getString(j));
            waves.add(one);
        }
        reward = tag.getString("reward");
        perPlayer = tag.getBoolean("per_player");
        tide = tag.getInt("tide");
        key = tag.getString("key");
        paid = tag.getBoolean("paid");
        wave = tag.getInt("wave");
        delay = tag.getInt("delay");
        size = tag.getInt("size");
        readyAt = tag.getLong("ready_at");
        alive.clear();
        tag.getList("alive", Tag.TAG_INT_ARRAY).forEach(id -> alive.add(NbtUtils.loadUUID(id)));
    }
}

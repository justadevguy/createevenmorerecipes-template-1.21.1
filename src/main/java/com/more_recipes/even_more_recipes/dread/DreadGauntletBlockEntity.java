package com.more_recipes.even_more_recipes.dread;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.ruins.WarDrumBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * An endless arena: the waves of its layout go round, each round stronger. The score is the rounds cleared; every fifth up to the
 * twentieth pays its milestone once per player. Its mobs drop nothing, so it cannot be farmed.
 */
public class DreadGauntletBlockEntity extends WarDrumBlockEntity {
    static final String NO_DROPS = "cemr_gauntlet";
    private static final int STEP = 5, MILESTONES = 4, REACH = 24;
    private int round, last;

    public DreadGauntletBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The round being fought; 0 while it rests. */
    public int round() {
        return round;
    }

    /** Rounds cleared in the fight that ended last. */
    public int lastScore() {
        return last;
    }

    @Override
    protected boolean cycles() {
        return true;
    }

    @Override
    protected boolean champion() {
        return false;
    }

    @Override
    protected int reach() {
        return REACH;
    }

    @Override
    protected void began(ServerLevel server, int number) {
        if (round > 0)
            cleared(server, round);
        round++;
        bar(Component.translatable("createevenmorerecipes.dread.gauntlet.round", round), 1);
        setChanged();
    }

    @Override
    protected void joined(ServerLevel server, Mob mob) {
        mob.getPersistentData().putBoolean(NO_DROPS, true);
        int omen = 0;
        List<ServerPlayer> near = nearby(server);
        for (ServerPlayer player : near)
            if (player.hasEffect(Dread.OMEN))
                omen = Math.max(omen, player.getEffect(Dread.OMEN).getAmplifier() + 1);
        int now = round + 1;
        boolean champion = now % STEP == 0 && alive.isEmpty();
        int count = Math.min(3, now / 4 + omen + (champion ? 1 : 0));
        if (count > 0) {
            // no splitting or summoning: what they call would not carry the no-drops mark
            List<DreadModifier> pool = new ArrayList<>(List.of(DreadModifier.values()));
            pool.remove(DreadModifier.SPLITTING);
            pool.remove(DreadModifier.SUMMONER);
            int mask = 0;
            for (int i = 0; i < count; i++)
                mask |= pool.remove(mob.getRandom().nextInt(pool.size())).bit();
            if (champion)
                mob.getPersistentData().putInt(DreadFight.TYPE, 1 + mob.getRandom().nextInt(DreadFight.TYPES.length));
            DreadMobs.empower(mob, mask, champion);
        }
        if (!near.isEmpty())
            mob.setTarget(near.get(mob.getRandom().nextInt(near.size())));
    }

    private void cleared(ServerLevel server, int rounds) {
        for (ServerPlayer player : nearby(server)) {
            CompoundTag record = player.getData(DreadSpire.RECORD).copy();
            record.putInt("best", Math.max(record.getInt("best"), rounds));
            int milestone = rounds / STEP;
            if (rounds % STEP == 0 && milestone <= MILESTONES && (record.getInt("paid") & 1 << milestone) == 0) {
                record.putInt("paid", record.getInt("paid") | 1 << milestone);
                pay(server, player);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.dread.gauntlet.milestone", rounds), false);
            }
            player.setData(DreadSpire.RECORD, record);
        }
    }

    private void pay(ServerLevel server, ServerPlayer player) {
        LootTable table = server.getServer().reloadableRegistries()
            .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(reward)));
        LootParams params = new LootParams.Builder(server)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(worldPosition)).create(LootContextParamSets.CHEST);
        table.getRandomItems(params).forEach(stack -> {
            if (!player.getInventory().add(stack))
                Block.popResource(server, player.blockPosition(), stack);
        });
    }

    @Override
    protected void over(ServerLevel server) {
        if (round == 0)
            return;
        last = round - 1;
        round = 0;
        Component line = Component.translatable("createevenmorerecipes.dread.gauntlet.over", last);
        for (ServerPlayer player : server.players())
            if (SableCompat.distanceSqr(server, player.position(), Vec3.atCenterOf(worldPosition)) < 64 * 64)
                player.displayClientMessage(line, false);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("round", round);
        tag.putInt("last", last);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        round = tag.getInt("round");
        last = tag.getInt("last");
    }
}

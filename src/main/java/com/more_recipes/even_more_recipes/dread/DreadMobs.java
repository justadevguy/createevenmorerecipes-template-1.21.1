package com.more_recipes.even_more_recipes.dread;

import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * What makes the mobs of a Dread spawner dangerous: more health and damage, one random modifier each, and one champion per fight with two
 * modifiers, a boss bar and a guaranteed Dread Key.
 */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class DreadMobs {

    static final String MODS = "cemr_dread_mods";
    private static final String CHAMPION = "cemr_dread_champion";
    private static final String SHIELD = "cemr_dread_shield";
    private static final String OMEN_LEVEL = "cemr_dread_omen";
    private static final int SHIELD_HITS = 3;
    private static final double BAR_RANGE = 40;

    /** Loaded champions and their boss bars. */
    private static final Map<Mob, ServerBossEvent> BARS = new HashMap<>();

    private DreadMobs() {}

    @SubscribeEvent
    public static void onSpawn(FinalizeSpawnEvent event) {
        var owner = event.getSpawner();
        if (owner == null || owner.left().isEmpty() || !(owner.left().get() instanceof TrialSpawnerBlockEntity spawner)
            || !spawner.getBlockState().is(Dread.SPAWNER.get()))
            return;
        Mob mob = event.getEntity();
        CompoundTag counter = spawner.getData(Dread.ORIGINAL);
        int number = counter.getInt("dread_spawned") + 1;
        counter.putInt("dread_spawned", number);
        spawner.setData(Dread.ORIGINAL, counter);
        int omen = counter.getInt("dread_level");
        mob.getPersistentData().putInt(OMEN_LEVEL, omen);
        float total = spawner.getTrialSpawner().getOminousConfig().totalMobs();
        boolean champion = number == championNumber(total);
        // one event halfway through the wave, and a second one near its end at Omen III
        if (number == (int) total / 2 || omen >= 2 && number == (int) total - 1)
            DreadEvents.start((ServerLevel) event.getLevel().getLevel(), spawner.getBlockPos(), mob.getRandom().nextInt(3));

        List<DreadModifier> pool = new ArrayList<>(List.of(DreadModifier.values()));
        if (champion)
            pool.remove(DreadModifier.SPLITTING);
        int mask = 0;
        int count = champion ? (omen >= 2 ? 3 : 2) : (omen >= 1 ? 2 : 1);
        for (int i = 0; i < count; i++)
            mask |= pool.remove(mob.getRandom().nextInt(pool.size())).bit();
        if (champion)
            mob.getPersistentData().putInt(DreadFight.TYPE, 1 + mob.getRandom().nextInt(DreadFight.TYPES.length));
        empower(mob, mask, champion);
    }

    static int championNumber(float totalMobs) {
        return Math.max(1, (int) totalMobs / 2 + 1);
    }

    static void empower(Mob mob, int mask, boolean champion) {
        CompoundTag data = mob.getPersistentData();
        data.putInt(MODS, mask);
        boost(mob, Attributes.MAX_HEALTH, "health", champion ? 3.0 : 0.3);
        boost(mob, Attributes.ATTACK_DAMAGE, "damage", champion ? 0.6 : 0.2);
        if (has(mob, DreadModifier.SWIFT))
            boost(mob, Attributes.MOVEMENT_SPEED, "speed", 0.35);
        if (has(mob, DreadModifier.SHIELDED))
            data.putInt(SHIELD, champion ? SHIELD_HITS * 2 : SHIELD_HITS);
        mob.setHealth(mob.getMaxHealth());

        if (champion) {
            data.putBoolean(CHAMPION, true);
            boost(mob, Attributes.SCALE, "scale", 0.25);
        }
        rename(mob);
    }

    /** Takes one random modifier off a Dread mob (the Dread Ward). False if it has none. */
    static boolean ward(Mob mob) {
        List<DreadModifier> on = new ArrayList<>();
        for (DreadModifier modifier : DreadModifier.values())
            if (has(mob, modifier))
                on.add(modifier);
        if (on.isEmpty())
            return false;
        DreadModifier gone = on.get(mob.getRandom().nextInt(on.size()));
        CompoundTag data = mob.getPersistentData();
        data.putInt(MODS, data.getInt(MODS) & ~gone.bit());
        if (gone == DreadModifier.SHIELDED)
            data.putInt(SHIELD, 0);
        AttributeInstance speed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
        if (gone == DreadModifier.SWIFT && speed != null)
            speed.removeModifier(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "dread_speed"));
        rename(mob);
        return true;
    }

    private static void rename(Mob mob) {
        MutableComponent name = Component.empty();
        for (DreadModifier modifier : DreadModifier.values())
            if (has(mob, modifier))
                name.append(modifier.label()).append(" ");
        if (mob.getPersistentData().getBoolean(CHAMPION))
            {
            int type = mob.getPersistentData().getInt(DreadFight.TYPE);
            name.append(Component.translatable("createevenmorerecipes.dread.champion"
                + (type > 0 ? "." + DreadFight.TYPES[type - 1] : ""), mob.getType().getDescription()));
        }
        else
            name.append(mob.getType().getDescription());
        mob.setCustomName(name.withStyle(ChatFormatting.DARK_PURPLE));
    }

    private static void boost(Mob mob, Holder<Attribute> attribute, String name, double multiplier) {
        AttributeInstance instance = mob.getAttribute(attribute);
        if (instance != null)
            instance.addOrReplacePermanentModifier(new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "dread_" + name), multiplier,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    static boolean has(Entity entity, DreadModifier modifier) {
        return (entity.getPersistentData().getInt(MODS) & modifier.bit()) != 0;
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || !has(entity, DreadModifier.SHIELDED)
            || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return;
        CompoundTag data = entity.getPersistentData();
        int left = data.getInt(SHIELD);
        if (left <= 0)
            return;
        data.putInt(SHIELD, left - 1);
        entity.level().playSound(null, entity.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.0F, 1.4F);
        event.setCanceled(true);
    }

    /** Vampiric: heals by half of the damage it deals. */
    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        if (event.getSource().getEntity() instanceof Mob attacker && has(attacker, DreadModifier.VAMPIRIC) && attacker.isAlive())
            attacker.heal(event.getNewDamage() * 0.5F);
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel level))
            return;
        if (mob.getPersistentData().contains(MODS))
            DreadPacts.onDreadKill(level, mob.position(), mob.getPersistentData().getInt(OMEN_LEVEL));
        if (has(mob, DreadModifier.EXPLOSIVE))
            level.explode(mob, mob.getX(), mob.getY(0.5), mob.getZ(), 2.0F, Level.ExplosionInteraction.NONE);
        if (has(mob, DreadModifier.SPLITTING))
            split(level, mob);
    }

    /** Two half-health copies without modifiers. */
    private static void split(ServerLevel level, Mob parent) {
        for (int i = 0; i < 2; i++) {
            if (!(parent.getType().create(level) instanceof Mob copy))
                return;
            copy.moveTo(parent.getX() + (i == 0 ? 0.3 : -0.3), parent.getY(), parent.getZ(), parent.getYRot(), 0);
            EventHooks.finalizeMobSpawn(copy, level, level.getCurrentDifficultyAt(copy.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            boost(copy, Attributes.MAX_HEALTH, "health", -0.5);
            boost(copy, Attributes.SCALE, "scale", -0.3);
            copy.setHealth(copy.getMaxHealth());
            level.addFreshEntity(copy);
        }
    }

    private static void drop(LivingDropsEvent event, ItemStack stack) {
        Entity entity = event.getEntity();
        event.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), stack));
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        Entity entity = event.getEntity();
        if (entity.getPersistentData().getBoolean(CHAMPION))
            drop(event, new ItemStack(Dread.key()));
        if (entity.getPersistentData().getBoolean(CHAMPION) && entity.level() instanceof ServerLevel level)
            level.getServer().reloadableRegistries().getLootTable(Dread.loot("champion_drop"))
                .getRandomItems(new LootParams.Builder(level).create(LootContextParamSets.EMPTY))
                .forEach(stack -> drop(event, stack));
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof Mob mob && mob.getPersistentData().getBoolean(CHAMPION))
            BARS.computeIfAbsent(mob, m -> new ServerBossEvent(m.getDisplayName(), BossEvent.BossBarColor.PURPLE,
                BossEvent.BossBarOverlay.NOTCHED_10));
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        ServerBossEvent bar = BARS.remove(event.getEntity());
        if (bar != null)
            bar.removeAllPlayers();
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (BARS.isEmpty() || !(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 5 != 0)
            return;
        BARS.forEach((mob, bar) -> {
            if (mob.level() != level)
                return;
            bar.setProgress(Mth.clamp(mob.getHealth() / mob.getMaxHealth(), 0, 1));
            for (ServerPlayer player : level.players()) {
                if (mob.isAlive() && SableCompat.distanceSqr(level, player.position(), mob.position()) <= BAR_RANGE * BAR_RANGE)
                    bar.addPlayer(player);
                else
                    bar.removePlayer(player);
            }
        });
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 10 == 0) {
            DreadSwap.around(player);
            DreadPacts.apply(player);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        BARS.clear();
    }
}

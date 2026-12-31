package com.more_recipes.even_more_recipes.mobkit;

import net.minecraft.world.item.Item;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.monster.Vex;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.ruins.FrozenVaults;
import com.more_recipes.even_more_recipes.ruins.RimeBrazierBlock;
import com.more_recipes.even_more_recipes.ruins.RuinEnemy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/**
 * What the "does" entries of the enemy table do. Cooldowns and once-only flags live in the mob's persistent data.
 * {@link #CUSTOM} is the way out for a power the table does not have: register a handler and name it with ("custom", name).
 */
public final class MobPowers {
    /** A hand-written power; called every server tick of a mob that has it. */
    public static final Map<String, java.util.function.BiConsumer<Mob, MobSpec.Power>> CUSTOM = new HashMap<>();
    private static final String KEY = "createevenmorerecipes:";
    private static final int WINDUP = 20;
    private static final int NOVA_WARNING = 40;
    private static final Map<Mob, ServerBossEvent> BARS = new WeakHashMap<>();

    /** An explosion of ours: it spares the side that made it and hits for less than its size says. */
    static final ExplosionDamageCalculator GENTLE = new ExplosionDamageCalculator() {
        @Override
        public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
            return !(entity instanceof RuinEnemy) && !(entity instanceof Raider);
        }

        @Override
        public float getEntityDamageAmount(Explosion explosion, Entity entity) {
            return super.getEntityDamageAmount(explosion, entity) * 0.4F;
        }
    };

    private MobPowers() {
    }

    private static MobSpec specOf(Entity entity) {
        return entity instanceof TableMob ? MobKit.spec(entity.getType()) : null;
    }

    static void onJoin(EntityJoinLevelEvent event) {
        MobSpec spec = specOf(event.getEntity());
        if (spec == null || event.getLevel().isClientSide)
            return;
        Mob mob = (Mob) event.getEntity();
        if (spec.boss() != null)
            mob.setPersistenceRequired();
        MobSpec.Power guard = spec.power("bodyguard");
        if (guard != null)
            mob.goalSelector.addGoal(1, new BodyguardGoal(mob, guard.d(0)));
        if (mob.getPersistentData().getBoolean(KEY + "kitted"))
            return;
        mob.getPersistentData().putBoolean(KEY + "kitted", true);
        if (mob instanceof Zombie zombie)
            zombie.setBaby(false);
        mob.ejectPassengers();
        ItemStack held = spec.holds().isEmpty() ? ItemStack.EMPTY
            : new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(spec.holds())));
        EquipmentSlot slot = held.getItem() instanceof BannerItem ? EquipmentSlot.HEAD : EquipmentSlot.MAINHAND;
        mob.setItemSlot(slot, held);
        mob.setDropChance(slot, 0.0F);
        MobSpec.Power drop = spec.power("paradrop");
        if (drop != null)
            MobAttacks.paradrop(mob, drop.i(0));
        mob.setHealth(mob.getMaxHealth());
    }

    static void onExperience(LivingExperienceDropEvent event) {
        MobSpec spec = specOf(event.getEntity());
        if (spec != null && spec.xp() > 0 && event.getDroppedExperience() > 0)
            event.setDroppedExperience(spec.xp());
    }

    static void onTick(EntityTickEvent.Post event) {
        MobSpec spec = specOf(event.getEntity());
        if (spec == null || event.getEntity().level().isClientSide)
            return;
        Mob mob = (Mob) event.getEntity();
        if (!mob.isAlive())
            return;
        ServerLevel level = (ServerLevel) mob.level();
        if (spec.boss() != null)
            bar(mob, spec).setProgress(mob.getHealth() / mob.getMaxHealth());
        if (mob instanceof MobBases.Vindicators shield && shield.isShieldDown() && count(mob, "shield") <= 0)
            shield.shieldDown(false);
        for (MobSpec.Power power : spec.powers())
            tick(level, mob, power);
    }

    /** A cooldown: counts down by one each call and says what is left. */
    private static int count(Mob mob, String name) {
        CompoundTag data = mob.getPersistentData();
        int left = data.getInt(KEY + name);
        if (left > 0)
            data.putInt(KEY + name, --left);
        return left;
    }

    private static void wait(Mob mob, String name, int ticks) {
        mob.getPersistentData().putInt(KEY + name, ticks);
    }

    /** True the first time only. */
    private static boolean once(Mob mob, String name) {
        if (mob.getPersistentData().getBoolean(KEY + name))
            return false;
        mob.getPersistentData().putBoolean(KEY + name, true);
        return true;
    }

    private static boolean near(Mob mob, Entity other, double range) {
        return SableCompat.distanceSqr(mob.level(), mob.position(), other.position()) <= range * range;
    }

    private static List<ServerPlayer> players(ServerLevel level, Mob mob, double range) {
        return level.players().stream()
            .filter(p -> !p.isCreative() && !p.isSpectator() && p.isAlive() && near(mob, p, range)).toList();
    }

    private static List<Mob> allies(Mob mob, double range) {
        return mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(range),
            other -> other != mob && other.isAlive() && other instanceof Enemy);
    }

    private static void tick(ServerLevel level, Mob mob, MobSpec.Power power) {
        if (mob instanceof ColossusEntity colossus && !colossus.armed(power.kind())
            || mob instanceof BodyEntity body && !body.armed(power.kind()))
            return;
        LivingEntity target = mob.getTarget();
        switch (power.kind()) {
            case "slam" -> { // range, damage, cooldown
                if (count(mob, "slam") <= 0 && target != null && mob.onGround() && near(mob, target, power.d(0))) {
                    wait(mob, "slam", power.i(2));
                    mob.playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.5F, 0.8F);
                    level.sendParticles(ParticleTypes.EXPLOSION, mob.getX(), mob.getY() + 0.2, mob.getZ(), 6, 2.0, 0.1, 2.0, 0);
                    for (ServerPlayer player : players(level, mob, power.d(0)))
                        if (player.hurt(mob.damageSources().mobAttack(mob), (float) power.d(1))) {
                            player.push(0, 0.7, 0);
                            player.hurtMarked = true;
                        }
                }
            }
            case "pull" -> { // range, cooldown
                int windup = mob.getPersistentData().getInt(KEY + "windup");
                if (windup > 0) {
                    level.sendParticles(ParticleTypes.SMALL_GUST, mob.getX(), mob.getY() + 1, mob.getZ(), 1, 0.8, 0.5, 0.8, 0);
                    if (count(mob, "windup") == 0) {
                        mob.playSound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.5F, 0.7F);
                        for (ServerPlayer player : players(level, mob, power.d(0)))
                            if (mob.hasLineOfSight(player)) {
                                Vec3 pull = mob.position().subtract(player.position()).multiply(1, 0, 1).normalize().scale(1.2);
                                player.push(pull.x, 0.35, pull.z);
                                player.hurtMarked = true;
                            }
                    }
                } else if (count(mob, "pull") <= 0 && target != null && near(mob, target, power.d(0)) && !near(mob, target, 4)
                    && mob.hasLineOfSight(target)) {
                    wait(mob, "windup", WINDUP);
                    wait(mob, "pull", power.i(1));
                    mob.playSound(SoundEvents.BREEZE_INHALE, 2.0F, 0.6F);
                }
            }
            case "lob" -> { // "blast" power | "cloud:<effect>" radius, cooldown; a pillager without a crossbow lobs from its goal
                if (!(mob instanceof Pillager && !mob.getMainHandItem().is(Items.CROSSBOW)) && count(mob, "lob") <= 0
                    && target != null && near(mob, target, 14) && !near(mob, target, 4) && mob.hasLineOfSight(target)) {
                    wait(mob, "lob", power.i(2));
                    lob(mob, target, power);
                }
            }
            case "buff" -> { // radius, effect, level: the allies around it, every 5 seconds
                if (count(mob, "buff" + power.s(1)) <= 0) {
                    wait(mob, "buff" + power.s(1), 100);
                    for (Mob ally : allies(mob, power.d(0))) {
                        ally.addEffect(effect(power.s(1), 160, power.i(2)));
                        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, ally.getX(), ally.getY() + 1, ally.getZ(), 4, 0.4, 0.6, 0.4, 0);
                    }
                }
            }
            case "heal" -> { // radius, amount, cooldown
                if (count(mob, "heal") <= 0) {
                    wait(mob, "heal", power.i(2));
                    for (Mob ally : allies(mob, power.d(0)))
                        if (ally.getHealth() < ally.getMaxHealth()) {
                            ally.heal((float) power.d(1));
                            level.sendParticles(ParticleTypes.HEART, ally.getX(), ally.getY() + 2, ally.getZ(), 3, 0.3, 0.3, 0.3, 0);
                        }
                }
            }
            case "rally" -> { // below this share of health, once: the allies get strength and resistance
                if (mob.getHealth() < mob.getMaxHealth() * power.d(0) && once(mob, "rallied")) {
                    mob.playSound(SoundEvents.RAID_HORN.value(), 4.0F, 1.0F);
                    for (Mob ally : allies(mob, 16)) {
                        ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 400));
                        ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 400));
                    }
                }
            }
            case "enrage" -> { // below this share of health: faster and stronger for good
                if (mob.getHealth() < mob.getMaxHealth() * power.d(0) && once(mob, "enraged")) {
                    mob.playSound(SoundEvents.RAVAGER_ROAR, 1.5F, 1.0F);
                    mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MobEffectInstance.INFINITE_DURATION));
                    mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, MobEffectInstance.INFINITE_DURATION));
                }
            }
            case "summon" -> { // entity, how many, cooldown; only while few allies are left
                if (count(mob, "summon") <= 0 && target != null && allies(mob, 16).size() < 4) {
                    wait(mob, "summon", power.i(2));
                    summon(level, mob, power.s(0), power.i(1));
                }
            }
            case "blink" -> { // cooldown: steps behind its target
                if (count(mob, "blink") <= 0 && target != null && !near(mob, target, 5) && near(mob, target, 20)) {
                    wait(mob, "blink", power.i(0));
                    Vec3 behind = target.position().subtract(Vec3.directionFromRotation(0, target.getYRot()).scale(2));
                    if (mob.randomTeleport(behind.x, behind.y, behind.z, true))
                        mob.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.2F);
                }
            }
            case "leap" -> { // cooldown
                if (count(mob, "leap") <= 0 && target != null && mob.onGround() && near(mob, target, 9) && !near(mob, target, 3)) {
                    wait(mob, "leap", power.i(0));
                    Vec3 to = target.position().subtract(mob.position()).multiply(1, 0, 1).normalize().scale(0.9);
                    mob.setDeltaMovement(to.x, 0.5, to.z);
                    mob.hurtMarked = true;
                }
            }
            case "web" -> { // range, cooldown: a cobweb where its target stands
                if (count(mob, "web") <= 0 && target != null && near(mob, target, power.d(0)) && mob.hasLineOfSight(target)) {
                    wait(mob, "web", power.i(1));
                    BlockPos at = target.blockPosition();
                    if (level.getBlockState(at).isAir() && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                        level.setBlockAndUpdate(at, Blocks.COBWEB.defaultBlockState());
                        mob.playSound(SoundEvents.SPIDER_AMBIENT, 1.5F, 0.5F);
                    }
                }
            }
            case "nova" -> nova(level, mob, power, target);
            case "warded" -> { // ally id, radius, share: a thread of light from each ally that keeps the ward up
                if (mob.tickCount % 10 == 0)
                    for (Mob ally : wardens(mob, power))
                        thread(level, ally.getEyePosition(), mob.getEyePosition());
            }
            case "mortar" -> MobAttacks.mortar(level, mob, power);
            case "burrow" -> MobAttacks.burrow(level, mob, power);
            case "mines" -> MobAttacks.mines(level, mob, power);
            case "tunnel" -> MobAttacks.tunnel(level, mob, power);
            case "lurk" -> { // light level: unseen where it is darker than that, until the target is close
                if (mob.tickCount % 5 == 0) {
                    boolean hidden = level.getMaxLocalRawBrightness(mob.blockPosition()) < power.i(0)
                        && (target == null || !near(mob, target, 4.5));
                    if (hidden)
                        mob.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 12, 0, false, false));
                    else
                        mob.removeEffect(MobEffects.INVISIBILITY);
                }
            }
            case "aegis" -> { // radius, share: a thread of light to each war machine it covers
                if (mob.tickCount % 10 == 0)
                    for (Mob ally : level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(power.d(0)),
                            other -> other != mob && other.isAlive() && isMachine(other) && near(mob, other, power.d(0))))
                        thread(level, mob.getEyePosition(), ally.getEyePosition());
            }
            case "beam" -> MobAttacks.beam(level, mob, power);
            case "bombs" -> MobAttacks.bombs(level, mob, power);
            case "strafe" -> MobAttacks.strafe(level, mob, power);
            case "spot" -> MobAttacks.spot(level, mob, power);
            case "jet" -> MobAttacks.jet(level, mob, power);
            case "paradrop" -> MobAttacks.falling(level, mob);
            case "hook" -> MobAttacks.hook(level, mob, power);
            case "turret" -> MobAttacks.turret(level, mob, power);
            case "below" -> { // health share, then another power: it only runs once the mob is that hurt
                if (mob.getHealth() < mob.getMaxHealth() * power.d(0))
                    tick(level, mob, new MobSpec.Power(power.s(1), power.args().subList(2, power.args().size())));
            }
            case "attack" -> MobCombos.tick(level, mob, (AttackSpec) power.args().get(0));
            case "phase" -> { // health share, lang key: a roar and a line, once
                if (mob.getHealth() < mob.getMaxHealth() * power.d(0) && once(mob, power.s(1))) {
                    mob.playSound(SoundEvents.RAVAGER_ROAR, 2.0F, 0.8F);
                    for (ServerPlayer player : players(level, mob, 32))
                        player.displayClientMessage(Component.translatable(power.s(1)), true);
                }
            }
            case "custom" -> CUSTOM.getOrDefault(power.s(0), (m, p) -> { }).accept(mob, power);
            default -> { } // the others answer to damage, death or arrows
        }
    }

    private static List<Mob> wardens(Mob mob, MobSpec.Power power) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(power.s(0)));
        return mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(power.d(1)),
            other -> other != mob && other.isAlive() && other.getType() == type);
    }

    private static void thread(ServerLevel level, Vec3 from, Vec3 to) {
        int points = Math.max(2, (int) (from.distanceTo(to) * 1.5));
        for (int i = 0; i <= points; i++) {
            Vec3 at = from.lerp(to, (double) i / points);
            level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
    }

    /** A wave of cold after a warning: range, damage, cooldown. A lit Rime Brazier shelters from it, and gutters out doing so. */
    private static void nova(ServerLevel level, Mob mob, MobSpec.Power power, LivingEntity target) {
        if (mob.getPersistentData().getInt(KEY + "frost") > 0) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, mob.getX(), mob.getY() + 1.5, mob.getZ(), 6, 1.5, 1.0, 1.5, 0.05);
            if (count(mob, "frost") > 0)
                return;
            mob.playSound(SoundEvents.PLAYER_HURT_FREEZE, 3.0F, 0.5F);
            level.sendParticles(ParticleTypes.SNOWFLAKE, mob.getX(), mob.getY() + 1, mob.getZ(), 200, 4.0, 1.0, 4.0, 0.3);
            for (ServerPlayer player : players(level, mob, power.d(0)))
                if (!shelter(level, player.blockPosition()) && player.hurt(mob.damageSources().freeze(), (float) power.d(1)))
                    chill(player, 5);
        } else if (count(mob, "nova") <= 0 && target != null && near(mob, target, power.d(0))) {
            wait(mob, "nova", power.i(2));
            wait(mob, "frost", NOVA_WARNING);
            mob.playSound(SoundEvents.BREEZE_INHALE, 3.0F, 0.4F);
            for (ServerPlayer player : players(level, mob, power.d(0)))
                player.displayClientMessage(Component.translatable("createevenmorerecipes.rime_nova"), true);
        }
    }

    /** Whether a lit brazier warms this spot; the one that does goes out. */
    private static boolean shelter(ServerLevel level, BlockPos pos) {
        int reach = RimeBrazierBlock.WARMTH;
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-reach, -2, -reach), pos.offset(reach, 2, reach))) {
            BlockState state = level.getBlockState(at);
            if (state.is(FrozenVaults.RIME_BRAZIER.get()) && state.getValue(RimeBrazierBlock.LIT)
                && at.distSqr(pos) <= reach * reach) {
                level.setBlockAndUpdate(at, state.setValue(RimeBrazierBlock.LIT, false));
                level.playSound(null, at, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
                return true;
            }
        }
        return false;
    }

    /** Freezes it solid for that long, as powder snow would; leather armor protects. */
    public static void chill(LivingEntity entity, int seconds) {
        if (entity.canFreeze()) // frost thaws by 2 a tick
            entity.setTicksFrozen(Math.max(entity.getTicksFrozen(), entity.getTicksRequiredToFreeze() + seconds * 40));
    }

    static void lob(Mob mob, LivingEntity target, MobSpec.Power power) {
        String kind = power.s(0);
        String effect = kind.equals("blast") ? "" : kind.substring("cloud:".length());
        MobLob thrown = new MobLob(mob, mob.level(), (float) power.d(1), effect);
        double x = target.getX() - mob.getX();
        double z = target.getZ() - mob.getZ();
        double y = target.getY(0.3) - thrown.getY();
        thrown.shoot(x, y + Math.sqrt(x * x + z * z) * 0.2, z, 0.9F, 6.0F);
        mob.swing(InteractionHand.MAIN_HAND);
        mob.playSound(SoundEvents.TNT_PRIMED, 1.0F, 1.4F);
        mob.level().addFreshEntity(thrown);
    }

    static MobEffectInstance effect(String id, int ticks, int amplifier) {
        return new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(id)).orElseThrow(), ticks, amplifier);
    }

    static void cloud(ServerLevel level, Vec3 pos, Entity owner, String effect, float radius) {
        AreaEffectCloud cloud = new AreaEffectCloud(level, pos.x, pos.y, pos.z);
        if (owner instanceof LivingEntity living)
            cloud.setOwner(living);
        cloud.setRadius(radius);
        cloud.setDuration(80);
        cloud.setWaitTime(10);
        cloud.setRadiusPerTick(-0.01F);
        cloud.addEffect(effect(effect, 80, 0));
        level.addFreshEntity(cloud);
    }

    private static void summon(ServerLevel level, Mob by, String id, int count) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id));
        for (int i = 0; i < count; i++) {
            BlockPos at = by.blockPosition().offset(by.getRandom().nextInt(5) - 2, 0, by.getRandom().nextInt(5) - 2);
            if (type.spawn(level, at, MobSpawnType.MOB_SUMMONED) instanceof Mob helper) {
                helper.setTarget(by.getTarget());
                if (helper instanceof Vex vex) { // called up for a while, not for good
                    vex.setOwner(by);
                    vex.setBoundOrigin(by.blockPosition());
                    vex.setLimitedLife(20 * 45 + by.getRandom().nextInt(100));
                }
                for (String siege : new String[] { "cemr_siege", "cemr_village_siege" })
                    if (by.getPersistentData().contains(siege))
                        helper.getPersistentData().putLong(siege, by.getPersistentData().getLong(siege));
                level.sendParticles(ParticleTypes.POOF, helper.getX(), helper.getY() + 1, helper.getZ(), 8, 0.3, 0.5, 0.3, 0);
            }
        }
    }

    static void onIncomingDamage(LivingIncomingDamageEvent event) {
        MobSpec spec = specOf(event.getEntity());
        if (spec == null)
            return;
        Mob mob = (Mob) event.getEntity();
        DamageSource source = event.getSource();
        if (isMachine(mob) && spec.power("aegis") == null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            aegis(mob, event);
        for (MobSpec.Power power : spec.powers()) {
            if (power.kind().equals("resist")) { // "projectile" | "fire" | "explosion" | "magic", share of the damage kept
                boolean matches = switch (power.s(0)) {
                    case "projectile" -> source.is(DamageTypeTags.IS_PROJECTILE);
                    case "fire" -> source.is(DamageTypeTags.IS_FIRE);
                    case "explosion" -> source.is(DamageTypeTags.IS_EXPLOSION);
                    default -> source.is(DamageTypeTags.WITCH_RESISTANT_TO);
                };
                if (matches)
                    event.setAmount(event.getAmount() * (float) power.d(1));
            } else if (power.kind().equals("warded")) {
                if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !wardens(mob, power).isEmpty()) {
                    event.setAmount(event.getAmount() * (float) power.d(2));
                    mob.playSound(SoundEvents.AMETHYST_BLOCK_HIT, 1.5F, 0.6F);
                }
            } else if (power.kind().equals("front_armor")) { // share kept from the front, share from behind
                Vec3 from = source.getEntity() != null ? source.getEntity().position() : source.getSourcePosition();
                if (from != null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                    Vec3 toSource = from.subtract(mob.position()).multiply(1, 0, 1).normalize();
                    boolean behind = Vec3.directionFromRotation(0, mob.yBodyRot).dot(toSource) < -0.3;
                    event.setAmount(event.getAmount() * (float) power.d(behind ? 1 : 0));
                    mob.playSound(behind ? SoundEvents.IRON_GOLEM_DAMAGE : SoundEvents.ANVIL_PLACE, 0.6F, behind ? 1.0F : 1.8F);
                }
            } else if (power.kind().equals("shield") && mob instanceof MobBases.Vindicators shield) {
                block(shield, source, event);
            } else if (power.kind().equals("thorns") && source.getDirectEntity() instanceof LivingEntity attacker
                && !source.is(DamageTypeTags.AVOIDS_GUARDIAN_THORNS)) {
                attacker.hurt(mob.damageSources().thorns(mob), (float) power.d(0));
            }
        }
    }

    /** Walkers, turrets, drones and burrowers: what an Aegis Drone covers and a drone hovers over. */
    public static boolean isMachine(Entity entity) {
        MobSpec spec = specOf(entity);
        return spec != null && (spec.base().equals("walker") || spec.base().equals("colossus") || spec.base().equals("turret") || spec.base().equals("drone")
            || spec.base().equals("body")
            || spec.power("burrow") != null || spec.power("tunnel") != null);
    }

    /** The strongest Aegis Drone in range takes its share off; they do not stack. */
    private static void aegis(Mob mob, LivingIncomingDamageEvent event) {
        double kept = 1;
        for (Mob other : mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(16), Mob::isAlive)) {
            MobSpec spec = specOf(other);
            MobSpec.Power power = spec == null ? null : spec.power("aegis");
            if (power != null && near(other, mob, power.d(0)))
                kept = Math.min(kept, power.d(1));
        }
        if (kept < 1) {
            event.setAmount(event.getAmount() * (float) kept);
            mob.playSound(SoundEvents.AMETHYST_BLOCK_HIT, 1.5F, 1.4F);
        }
    }

    /** Weapons besides axes that knock a shield down. */
    private static final TagKey<Item> SHIELD_BREAKERS = ItemTags.create(
        ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "shield_breakers"));

    /** Stops what comes from the front; an axe knocks the shield down for 5 seconds. */
    private static void block(MobBases.Vindicators mob, DamageSource source, LivingIncomingDamageEvent event) {
        Vec3 from = source.getSourcePosition();
        if (mob.isShieldDown() || from == null || source.is(DamageTypeTags.BYPASSES_SHIELD))
            return;
        Vec3 toSource = from.subtract(mob.position()).multiply(1, 0, 1).normalize();
        if (Vec3.directionFromRotation(0, mob.yBodyRot).dot(toSource) <= 0.25)
            return;
        if (source.getDirectEntity() instanceof LivingEntity attacker && (attacker.getMainHandItem().is(ItemTags.AXES) || attacker.getMainHandItem().is(SHIELD_BREAKERS))) {
            mob.shieldDown(true);
            wait(mob, "shield", 100);
            mob.playSound(SoundEvents.SHIELD_BREAK, 1.0F, 1.0F);
        } else {
            mob.playSound(SoundEvents.SHIELD_BLOCK, 1.0F, 0.8F);
        }
        if (source.getEntity() instanceof LivingEntity attacker && mob.getTarget() == null)
            mob.setTarget(attacker);
        event.setCanceled(true);
    }

    /** A hit of a table enemy that did damage. */
    static void onDamaged(LivingDamageEvent.Post event) {
        Entity by = event.getSource().getEntity();
        MobSpec spec = by == null ? null : specOf(by);
        if (spec == null)
            return;
        MobSpec.Power frost = spec.power("chill"); // seconds: its shots and wind charges chill as well as its blows
        if (frost != null && !event.getSource().is(DamageTypeTags.IS_FREEZING))
            chill(event.getEntity(), frost.i(0));
        if (event.getSource().getDirectEntity() != by)
            return;
        Mob mob = (Mob) by;
        for (MobSpec.Power power : spec.powers()) {
            if (power.kind().equals("on_hit")) // effect, seconds, level
                event.getEntity().addEffect(effect(power.s(0), power.i(1) * 20, power.i(2)), mob);
            else if (power.kind().equals("lifesteal"))
                mob.heal(event.getNewDamage() * (float) power.d(0));
        }
        if (mob instanceof MobBases.Vindicators shield && spec.power("shield") != null) {
            shield.shieldDown(true); // it has to swing
            wait(mob, "shield", 20);
        }
    }

    static void onDeath(LivingDeathEvent event) {
        MobSpec spec = specOf(event.getEntity());
        if (spec == null || !(event.getEntity().level() instanceof ServerLevel level))
            return;
        Mob mob = (Mob) event.getEntity();
        ServerBossEvent bar = BARS.remove(mob);
        if (bar != null)
            bar.removeAllPlayers();
        for (MobSpec.Power power : spec.powers()) {
            if (power.kind().equals("death_blast"))
                level.explode(mob, null, GENTLE, mob.getX(), mob.getY(0.5), mob.getZ(), (float) power.d(0), false,
                    Level.ExplosionInteraction.NONE);
            else if (power.kind().equals("death_spawn")) // entity, how many
                summon(level, mob, power.s(0), power.i(1));
        }
    }

    /** Arrows of an enemy with ("arrows", effect) burst into a small cloud where they land. */
    static void onArrow(ProjectileImpactEvent event) {
        Projectile arrow = event.getProjectile();
        MobSpec spec = arrow.getOwner() == null ? null : specOf(arrow.getOwner());
        if (spec == null || spec.power("arrows") == null || !(arrow instanceof AbstractArrow)
            || !(arrow.level() instanceof ServerLevel level) || arrow.getPersistentData().getBoolean(KEY + "burst"))
            return;
        if (event.getRayTraceResult() instanceof EntityHitResult hit && hit.getEntity() instanceof RuinEnemy)
            return;
        arrow.getPersistentData().putBoolean(KEY + "burst", true);
        cloud(level, event.getRayTraceResult().getLocation(), arrow.getOwner(), spec.power("arrows").s(0), 2.0F);
    }

    private static ServerBossEvent bar(Mob mob, MobSpec spec) {
        return BARS.computeIfAbsent(mob, m -> new ServerBossEvent(m.getDisplayName(), spec.boss(), BossEvent.BossBarOverlay.NOTCHED_10));
    }

    static void onStartTracking(PlayerEvent.StartTracking event) {
        MobSpec spec = specOf(event.getTarget());
        if (spec != null && spec.boss() != null && event.getEntity() instanceof ServerPlayer player)
            bar((Mob) event.getTarget(), spec).addPlayer(player);
    }

    static void onStopTracking(PlayerEvent.StopTracking event) {
        ServerBossEvent bar = BARS.get(event.getTarget());
        if (bar != null && event.getEntity() instanceof ServerPlayer player)
            bar.removePlayer(player);
    }

    static void onLeave(EntityLeaveLevelEvent event) {
        ServerBossEvent bar = event.getLevel().isClientSide ? null : BARS.remove(event.getEntity());
        if (bar != null)
            bar.removeAllPlayers();
    }
}

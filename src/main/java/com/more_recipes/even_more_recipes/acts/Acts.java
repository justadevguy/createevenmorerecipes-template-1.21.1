package com.more_recipes.even_more_recipes.acts;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.more_recipes.even_more_recipes.siege.Sieges;
import net.minecraft.world.entity.OwnableEntity;
import com.more_recipes.even_more_recipes.court.BoundVex;
import com.more_recipes.even_more_recipes.court.CourtMagic;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ruins.Ruins;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.Comparator;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.monster.Enemy;
import com.more_recipes.even_more_recipes.ownedkit.KitMachine;
import com.more_recipes.even_more_recipes.skywar.SkyWar;
import net.minecraft.world.effect.MobEffects;

/**
 * Runs action lists. Entity actions work on {@code targets}; "heal", "feed", "self_effect" and "lifesteal" on {@code self};
 * the rest happen at {@code at} (a world position) or {@code block} (the block it came from). The list is in tools/tables/acts.py.
 */
public final class Acts {
    private static final int MOST_BLOCKS = 256;
    private static final int MOST_WATER = 4096;

    private Acts() {
    }

    /** Who and where: {@code self} may be null (a block), {@code targets} empty. */
    public record Ctx(ServerLevel level, Vec3 at, BlockPos block, @Nullable LivingEntity self, List<? extends LivingEntity> targets) {
        public Ctx with(List<? extends LivingEntity> others) {
            return new Ctx(level, at, block, self, others);
        }

        /** The context of something an entity does, to {@code targets}. */
        public static Ctx of(LivingEntity self, List<? extends LivingEntity> targets) {
            LivingEntity first = targets.isEmpty() ? self : targets.get(0);
            return new Ctx((ServerLevel) self.level(), first.position(), first.blockPosition(), self, targets);
        }
    }

    public static void run(Ctx ctx, List<Act> acts) {
        for (Act act : acts)
            run(ctx, act);
    }

    private static void run(Ctx ctx, Act act) {
        ServerLevel level = ctx.level();
        LivingEntity self = ctx.self();
        switch (act.kind()) {
            case "damage" -> ctx.targets().forEach(t -> damage(level, t, act.args().size() > 1 ? act.s(1) : "magic", (float) act.d(0), self));
            case "effect" -> ctx.targets().forEach(t -> t.addEffect(effect(act.s(0), act.i(1) * 20, act.i(2)), self));
            case "self_effect" -> {
                if (self != null)
                    self.addEffect(effect(act.s(0), act.i(1) * 20, act.i(2)));
            }
            case "heal" -> {
                if (self != null)
                    self.heal((float) act.d(0));
            }
            case "feed" -> {
                if (self instanceof Player player)
                    player.getFoodData().eat(act.i(0), 0.5F);
            }
            case "fire" -> ctx.targets().forEach(t -> t.igniteForSeconds(act.i(0)));
            case "chill" -> ctx.targets().forEach(t -> chill(t, act.i(0)));
            case "douse" -> ctx.targets().forEach(LivingEntity::clearFire);
            case "knock" -> ctx.targets().forEach(t -> knock(ctx, t, act.s(0), act.d(1)));
            case "cure" -> ctx.targets().forEach(t -> t.removeEffect(effect(act.s(0), 1, 0).getEffect()));
            case "bonus" -> {
                TagKey<EntityType<?>> tag = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse(act.s(0).substring(1)));
                ctx.targets().forEach(t -> {
                    if (t.getType().is(tag))
                        damage(level, t, "magic", (float) act.d(1));
                });
            }
            case "say" -> ctx.targets().forEach(t -> {
                if (t instanceof Player player)
                    player.displayClientMessage(Component.translatable(act.s(0)), true);
            });
            case "advancement" -> ctx.targets().forEach(t -> {
                if (t instanceof ServerPlayer player)
                    Ruins.award(player, act.s(0));
            });
            case "sound" -> level.playSound(null, ctx.at().x, ctx.at().y, ctx.at().z, sound(act.s(0)), SoundSource.HOSTILE,
                act.args().size() > 1 ? (float) act.d(1) : 1.0F, act.args().size() > 2 ? (float) act.d(2) : 1.0F);
            case "particles" -> particles(level, ctx.at().add(0, 0.8, 0), act.s(0), act.i(1), 0.6);
            case "summon" -> summon(ctx, act.s(0), act.i(1));
            case "guard" -> {
                if (self != null)
                    BoundVex.release(level, self, BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(act.s(0))), act.i(1),
                        act.i(2));
            }
            case "fangs" -> {
                if (self != null)
                    CourtMagic.fangs(level, self, act.i(0));
            }
            case "ward" -> {
                if (self != null)
                    CourtMagic.ward(level, self, act.i(0));
            }
            case "dash" -> {
                if (self != null) {
                    Vec3 look = self.getLookAngle().scale(act.d(0));
                    self.push(look.x, Math.max(look.y, 0.2), look.z);
                    self.hurtMarked = true;
                    self.resetFallDistance();
                }
            }
            case "blink" -> {
                if (self != null)
                    blink(self, act.i(0));
            }
            case "near" -> run(ctx.with(hostiles(level, ctx.at(), act.d(0))), act.acts(1));
            case "aim" -> {
                LivingEntity seen = self == null ? null : aimed(level, self, act.d(0));
                if (seen != null)
                    run(new Ctx(level, seen.position(), seen.blockPosition(), self, List.of(seen)), act.acts(1));
            }
            case "flyers" -> run(ctx.with(SkyWar.flyers(level, ctx.at(), act.d(0))), act.acts(1));
            case "burst" -> ctx.targets().stream().findFirst().ifPresent(first ->
                run(new Ctx(level, first.position(), first.blockPosition(), self, List.copyOf(hostiles(level, first.position(), act.d(0)))), act.acts(1)));
            case "ground" -> ctx.targets().forEach(t -> t.addEffect(new MobEffectInstance(SkyWar.GROUNDED, act.i(0) * 20), self));
            case "siege_warning" -> siegeWarning(ctx);
            case "cooldown" -> {
            } // read by ItemHooks
            case "allies" -> {
                TagKey<EntityType<?>> tag = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse(act.s(0).substring(1)));
                level.getEntitiesOfClass(Mob.class, new AABB(ctx.at(), ctx.at()).inflate(act.i(4)), m -> m.getType().is(tag))
                    .forEach(m -> m.addEffect(effect(act.s(1), act.i(2) * 20, act.i(3))));
            }
            case "explode" -> level.explode(self, ctx.at().x, ctx.at().y + 0.5, ctx.at().z, (float) act.d(0),
                Level.ExplosionInteraction.NONE);
            case "cloud" -> cloud(level, ctx.at(), self, act.s(0), (float) act.d(1), act.i(2));
            case "blocks" -> blocks(level, ctx.block(), act.s(0), act.s(1), act.i(2));
            case "drop" -> {
                if (act.args().size() < 3 || level.getRandom().nextDouble() < act.d(2))
                    drop(level, ctx.at(), new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(act.s(0))), act.i(1)));
            }
            case "loot" -> {
                LootTable table = level.getServer().reloadableRegistries()
                    .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(act.s(0))));
                LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, ctx.at())
                    .create(LootContextParamSets.CHEST);
                table.getRandomItems(params).forEach(stack -> drop(level, ctx.at(), stack));
            }
            case "arc" -> ctx.targets().forEach(t -> arc(level, t, act.d(0), (float) act.d(1), act.i(2)));
            case "chance" -> {
                if (level.getRandom().nextDouble() < act.d(0))
                    run(ctx, act.acts(1));
            }
            default -> CreateEvenMoreRecipes.LOGGER.warn("unknown action {}", act.kind());
        }
    }

    private static void siegeWarning(Ctx ctx) {
        ServerLevel level = ctx.level();
        Sieges.Siege siege = Sieges.at(level, ctx.block(), 64);
        if (siege == null)
            return;
        Component text = Sieges.warning(level, siege);
        ctx.targets().forEach(t -> {
            if (t instanceof Player player)
                player.displayClientMessage(text, true);
        });
        level.playSound(null, ctx.block(), sound("minecraft:block.bell.use"), SoundSource.BLOCKS, 3.0F, 1.0F);
        Vec3 way = Sieges.toward(siege.bearing());
        for (double out = 1; out <= 8; out += 0.5) {
            Vec3 at = ctx.at().add(way.scale(out));
            level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.8, at.z, 1, 0.02, 0.02, 0.02, 0);
        }
    }

    /** Lightning jumps from one creature to the nearest hostile ones around it. */
    public static void arc(ServerLevel level, LivingEntity from, double range, float damage, int count) {
        Vec3 start = from.getEyePosition();
        level.getEntitiesOfClass(Mob.class, from.getBoundingBox().inflate(range), m -> m != from && m instanceof Enemy && m.isAlive())
            .stream().sorted(Comparator.comparingDouble(from::distanceToSqr)).limit(count).forEach(mob -> {
                Vec3 line = mob.getEyePosition().subtract(start);
                for (double along = 0.5; along < line.length(); along += 0.5) {
                    Vec3 at = start.add(line.normalize().scale(along));
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 1, 0.05, 0.05, 0.05, 0);
                }
                damage(level, mob, "magic", damage);
            });
    }

    public static List<Mob> hostiles(ServerLevel level, Vec3 at, double radius) {
        return level.getEntitiesOfClass(Mob.class, new AABB(at, at).inflate(radius),
            m -> m instanceof Enemy && m.isAlive() && !BoundVex.isBound(m));
    }

    /** The hostile mob nearest the middle of where they look, in sight. */
    private static LivingEntity aimed(ServerLevel level, LivingEntity self, double range) {
        Vec3 eye = self.getEyePosition(), look = self.getLookAngle();
        return hostiles(level, eye, range).stream()
            .filter(m -> m != self && m.getBoundingBox().inflate(0.4).clip(eye, eye.add(look.scale(range))).isPresent()
                && self.hasLineOfSight(m))
            .min(Comparator.comparingDouble(self::distanceToSqr)).orElse(null);
    }

    private static void blink(LivingEntity self, int blocks) {
        Vec3 look = self.getLookAngle().multiply(1, 0, 1).normalize();
        for (int far = blocks; far > 0; far--) {
            Vec3 to = self.position().add(look.scale(far));
            if (self.level().noCollision(self, self.getBoundingBox().move(look.scale(far)))) {
                self.teleportTo(to.x, to.y, to.z);
                self.resetFallDistance();
                return;
            }
        }
    }

    public static MobEffectInstance effect(String id, int ticks, int amplifier) {
        return new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(id)).orElseThrow(), ticks, amplifier);
    }

    public static SoundEvent sound(String id) {
        return SoundEvent.createVariableRangeEvent(ResourceLocation.parse(id));
    }

    public static void particles(ServerLevel level, Vec3 at, String id, int count, double spread) {
        if (BuiltInRegistries.PARTICLE_TYPE.get(ResourceLocation.parse(id)) instanceof ParticleOptions particle)
            level.sendParticles(particle, at.x, at.y, at.z, count, spread, spread * 0.6, spread, 0.02);
    }

    private static void damage(ServerLevel level, LivingEntity target, String type, float amount) {
        damage(level, target, type, amount, null);
    }

    private static void damage(ServerLevel level, LivingEntity target, String type, float amount, @Nullable LivingEntity owner) {
        target.invulnerableTime = 0;
        // a flyer lit by a searchlight is easier for your turrets to hit hard
        if (owner instanceof KitMachine && target.hasEffect(MobEffects.GLOWING) && target.getType().is(SkyWar.FLYERS))
            amount *= 1.5F;
        target.hurt(switch (type) {
            case "owner" -> level.damageSources().indirectMagic(null,
                owner instanceof OwnableEntity owned && owned.getOwner() != null ? owned.getOwner() : owner);
            case "freeze" -> level.damageSources().freeze();
            case "fire" -> level.damageSources().inFire();
            case "explosion" -> level.damageSources().explosion(null, null);
            default -> level.damageSources().magic();
        }, amount);
    }

    /** Freezes solid for that long, as powder snow would (frost thaws by 2 a tick); leather protects. */
    public static void chill(LivingEntity entity, int seconds) {
        if (entity.canFreeze())
            entity.setTicksFrozen(Math.max(entity.getTicksFrozen(), entity.getTicksRequiredToFreeze() + seconds * 40));
    }

    private static void knock(Ctx ctx, LivingEntity target, String way, double strength) {
        Vec3 from = ctx.self() != null && ctx.self() != target ? ctx.self().position() : ctx.at();
        Vec3 away = target.position().subtract(from).multiply(1, 0, 1).normalize();
        Vec3 push = switch (way) {
            case "up" -> new Vec3(0, strength, 0);
            case "toward" -> away.scale(-strength).add(0, 0.3, 0);
            default -> away.scale(strength).add(0, 0.35, 0);
        };
        target.push(push.x, push.y, push.z);
        target.hurtMarked = true;
    }

    private static void summon(Ctx ctx, String id, int count) {
        ServerLevel level = ctx.level();
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id));
        for (int i = 0; i < count; i++) {
            BlockPos at = BlockPos.containing(ctx.at()).offset(level.getRandom().nextInt(5) - 2, 0, level.getRandom().nextInt(5) - 2);
            while (at.getY() < level.getMaxBuildHeight() && !level.getBlockState(at).getCollisionShape(level, at).isEmpty())
                at = at.above();
            if (type.spawn(level, at, MobSpawnType.MOB_SUMMONED) instanceof Mob mob) {
                if (ctx.self() instanceof Mob by)
                    mob.setTarget(by.getTarget());
                if (mob instanceof Vex vex) { // called up for a while, not for good
                    vex.setBoundOrigin(at);
                    vex.setLimitedLife(20 * 45 + level.getRandom().nextInt(100));
                }
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, mob.getX(), mob.getY() + 1, mob.getZ(), 8,
                    0.3, 0.5, 0.3, 0);
            }
        }
    }

    private static void cloud(ServerLevel level, Vec3 at, @Nullable LivingEntity owner, String id, float radius, int seconds) {
        AreaEffectCloud cloud = new AreaEffectCloud(level, at.x, at.y, at.z);
        if (owner != null)
            cloud.setOwner(owner);
        cloud.setRadius(radius);
        cloud.setDuration(seconds * 20);
        cloud.setWaitTime(10);
        cloud.addEffect(effect(id, 80, 0));
        level.addFreshEntity(cloud);
    }

    private static void drop(ServerLevel level, Vec3 at, ItemStack stack) {
        level.addFreshEntity(new ItemEntity(level, at.x, at.y + 0.5, at.z, stack));
    }

    /**
     * Turns every block that matches {@code from} (id or "#tag") within reach into {@code to}, and those touching them, as the
     * Rime Seals melt. "air" breaks them with their particles. From or to water it is a tide: a whole basin at a time, and
     * draining takes the water out of waterlogged blocks too.
     */
    public static void blocks(ServerLevel level, BlockPos origin, String from, String to, int reach) {
        boolean tag = from.startsWith("#");
        TagKey<Block> key = tag ? BlockTags.create(ResourceLocation.parse(from.substring(1))) : null;
        Block plain = tag ? null : BuiltInRegistries.BLOCK.get(ResourceLocation.parse(from));
        BlockState next = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(to)).defaultBlockState();
        boolean drains = plain == Blocks.WATER;
        int most = drains || next.is(Blocks.WATER) ? MOST_WATER : MOST_BLOCKS;
        Deque<BlockPos> open = new ArrayDeque<>();
        for (BlockPos at : BlockPos.betweenClosed(origin.offset(-reach, -reach, -reach), origin.offset(reach, reach, reach)))
            open.add(at.immutable());
        for (int done = 0; !open.isEmpty() && done < most; ) {
            BlockPos at = open.poll();
            BlockState state = level.getBlockState(at);
            boolean logged = drains && state.hasProperty(BlockStateProperties.WATERLOGGED)
                && state.getValue(BlockStateProperties.WATERLOGGED);
            if (!logged && (tag ? !state.is(key) : !state.is(plain)))
                continue;
            if (logged)
                level.setBlockAndUpdate(at, state.setValue(BlockStateProperties.WATERLOGGED, false));
            else if (drains && next.is(Blocks.AIR))
                level.setBlockAndUpdate(at, next);
            else if (next.is(Blocks.AIR))
                level.destroyBlock(at, false);
            else if (!next.equals(state))
                level.setBlockAndUpdate(at, next);
            else
                continue;
            done++;
            for (Direction side : Direction.values())
                open.add(at.relative(side));
        }
    }
}

package com.more_recipes.even_more_recipes.gear;

import java.util.Comparator;
import java.util.List;
import com.more_recipes.even_more_recipes.acts.Acts;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import com.more_recipes.even_more_recipes.court.BoundVex;
import com.more_recipes.even_more_recipes.court.CourtMagic;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** One thing a sprayed or thrown gear item does to what it reaches: an entity, a block position, or both. */
public interface GearAction {

    default void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {}

    /** Called for each block position reached. */
    default void block(ServerLevel level, @Nullable LivingEntity user, BlockPos pos) {}

    static GearAction damage(float amount) {
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                target.hurt(user instanceof Player player ? level.damageSources().playerAttack(player)
                    : user != null ? level.damageSources().mobAttack(user) : level.damageSources().generic(), amount);
            }
        };
    }

    static GearAction heal(float amount) {
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                target.heal(amount);
            }
        };
    }

    /** Sets entities on fire, and with mob griefing on, the ground now and then. */
    static GearAction burn(int seconds) {
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                target.igniteForSeconds(seconds);
            }

            @Override
            public void block(ServerLevel level, @Nullable LivingEntity user, BlockPos pos) {
                if (level.random.nextInt(4) == 0 && mayChange(level, user, pos) && BaseFireBlock.canBePlacedAt(level, pos, Direction.UP))
                    level.setBlockAndUpdate(pos, BaseFireBlock.getState(level, pos));
            }
        };
    }

    /** Puts out burning entities and fires. */
    static GearAction douse() {
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                target.clearFire();
            }

            @Override
            public void block(ServerLevel level, @Nullable LivingEntity user, BlockPos pos) {
                if (level.getBlockState(pos).getBlock() instanceof BaseFireBlock && mayChange(level, user, pos))
                    level.removeBlock(pos, false);
            }
        };
    }

    /** Lays snow on the ground of this column, up to three layers. */
    static GearAction snow() {
        return new GearAction() {
            @Override
            public void block(ServerLevel level, @Nullable LivingEntity user, BlockPos pos) {
                if (level.dimensionType().ultraWarm())
                    return;
                BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos);
                if (Math.abs(top.getY() - pos.getY()) > 8 || !mayChange(level, user, top))
                    return;
                BlockState state = level.getBlockState(top);
                if (state.is(Blocks.SNOW) && state.getValue(SnowLayerBlock.LAYERS) < 3)
                    level.setBlockAndUpdate(top, state.setValue(SnowLayerBlock.LAYERS, state.getValue(SnowLayerBlock.LAYERS) + 1));
                else if (state.isAir() && Blocks.SNOW.defaultBlockState().canSurvive(level, top))
                    level.setBlockAndUpdate(top, Blocks.SNOW.defaultBlockState());
            }
        };
    }

    /** Turns still water with air above it into ice. */
    static GearAction freeze() {
        return new GearAction() {
            @Override
            public void block(ServerLevel level, @Nullable LivingEntity user, BlockPos pos) {
                BlockState state = level.getBlockState(pos);
                if (!level.dimensionType().ultraWarm() && state.is(Blocks.WATER) && state.getFluidState().isSource()
                    && level.getBlockState(pos.above()).isAir() && mayChange(level, user, pos))
                    level.setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());
            }
        };
    }

    /** Melts snow layers, powder snow and plain or frosted ice; packed and blue ice and snow blocks stay. */
    static GearAction thaw() {
        return new GearAction() {
            @Override
            public void block(ServerLevel level, @Nullable LivingEntity user, BlockPos pos) {
                BlockState state = level.getBlockState(pos);
                boolean ice = state.is(Blocks.ICE) || state.is(Blocks.FROSTED_ICE);
                if (!(ice || state.is(Blocks.SNOW) || state.is(Blocks.POWDER_SNOW)) || !mayChange(level, user, pos))
                    return;
                if (ice && !level.dimensionType().ultraWarm())
                    level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
                else
                    level.removeBlock(pos, false);
            }
        };
    }

    /** Takes the frost off anything freezing. */
    static GearAction warm() {
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                target.setTicksFrozen(0);
            }
        };
    }

    /** Fills the air bar. */
    static GearAction air() {
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                target.setAirSupply(target.getMaxAirSupply());
            }
        };
    }

    /** Freezes what can freeze, as powder snow does: fully frozen for this long, and hurt by it. */
    static GearAction chill(int seconds) {
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                if (target.canFreeze()) // frost thaws by 2 a tick
                    target.setTicksFrozen(Math.max(target.getTicksFrozen(), target.getTicksRequiredToFreeze() + seconds * 40));
            }
        };
    }

    /** Turns a block ({@code from}: an id or "#tag") into another, {@code chance} of the time; blocks holding things are left alone. */
    static GearAction convert(String from, String to, float chance) {
        TagKey<Block> tag = from.startsWith("#") ? TagKey.create(Registries.BLOCK, ResourceLocation.parse(from.substring(1))) : null;
        ResourceLocation block = tag == null ? ResourceLocation.parse(from) : null, result = ResourceLocation.parse(to);
        return new GearAction() {
            @Override
            public void block(ServerLevel level, @Nullable LivingEntity user, BlockPos pos) {
                BlockState state = level.getBlockState(pos);
                if (state.isAir() || !(tag != null ? state.is(tag) : BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(block))
                    || state.hasBlockEntity() || level.random.nextFloat() >= chance || !mayChange(level, user, pos))
                    return;
                BuiltInRegistries.BLOCK.getOptional(result).ifPresent(into -> level.setBlockAndUpdate(pos, into.defaultBlockState()));
            }
        };
    }

    static GearAction effect(String id, int seconds, int amplifier) {
        ResourceLocation key = ResourceLocation.parse(id);
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                BuiltInRegistries.MOB_EFFECT.getHolder(key).ifPresent(effect ->
                    target.addEffect(new MobEffectInstance(effect, seconds * 20, amplifier), user));
            }
        };
    }

    /** Takes an effect off. */
    static GearAction cure(String id) {
        ResourceLocation key = ResourceLocation.parse(id);
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                BuiltInRegistries.MOB_EFFECT.getHolder(key).ifPresent(target::removeEffect);
            }
        };
    }

    /** Pushes entities away from where the spray or throw came from. */
    static GearAction push(double strength) {
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                target.knockback(strength, from.x - target.getX(), from.z - target.getZ());
                target.hurtMarked = true;
            }
        };
    }

    /** Pulls entities towards where it comes from. */
    static GearAction pull(double strength) {
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                target.addDeltaMovement(from.subtract(target.position()).normalize().scale(strength));
                target.hurtMarked = true;
            }
        };
    }

    /** A line of Evoker Fangs out of the ground, the way the user looks. */
    static GearAction fangs(int length) {
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                CourtMagic.fangs(level, target, length);
            }
        };
    }

    /** Throws back every creature within {@code radius} and wraps the one who cast it in a ward. */
    static GearAction ward(int radius) {
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                CourtMagic.ward(level, target, radius);
            }
        };
    }

    /** Lets out bound vexes that fight for the target. */
    static GearAction guards(int count, int seconds) {
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                BoundVex.release(level, target, count, seconds);
            }
        };
    }

    /** Extra damage to the Court, casters and vexes (the entity tag {@code createevenmorerecipes:hexbane}). */
    static GearAction bane(float amount) {
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                if (target.getType().is(CourtMagic.HEXBANE) && !BoundVex.isBound(target))
                    target.hurt(level.damageSources().indirectMagic(user != null ? user : target, user), amount);
            }
        };
    }

    /** Points out hostile mobs that move within {@code radius}, through rock: they glow, a trail leads to them. */
    static GearAction sense(int radius) {
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                if (!(target instanceof ServerPlayer player))
                    return;
                List<Mob> moving = Acts.hostiles(level, player.position(), radius).stream()
                    .filter(m -> m.getNavigation().isInProgress() || m.getDeltaMovement().horizontalDistanceSqr() > 0.002)
                    .sorted(Comparator.comparingDouble(m -> SableCompat.distanceSqr(level, player.position(), m.position())))
                    .toList();
                level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.7F,
                    moving.isEmpty() ? 0.6F : 1.6F);
                if (moving.isEmpty()) {
                    player.displayClientMessage(Component.translatable("createevenmorerecipes.gear.sense.quiet"), true);
                    return;
                }
                Vec3 eye = player.getEyePosition();
                for (int i = 0; i < Math.min(moving.size(), 8); i++) {
                    Mob mob = moving.get(i);
                    mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0), player);
                    Vec3 toward = mob.getEyePosition().subtract(eye).normalize();
                    for (double d = 1.5; i < 4 && d < 5; d += 0.5) {
                        Vec3 at = eye.add(toward.scale(d));
                        level.sendParticles(player, ParticleTypes.END_ROD, true, at.x, at.y - 0.2, at.z, 1, 0, 0, 0, 0);
                    }
                }
                Vec3 nearest = moving.get(0).position();
                String side = Direction.getNearest(nearest.x - player.getX(), 0, nearest.z - player.getZ()).getName();
                player.displayClientMessage(Component.translatable("createevenmorerecipes.gear.sense", moving.size(),
                    (int) Math.sqrt(SableCompat.distanceSqr(level, player.position(), nearest)),
                    Component.translatable("createevenmorerecipes.gear.sense." + side)), true);
            }
        };
    }

    /** Outlines hostile mobs standing in the dark within {@code radius}. */
    static GearAction lamp(int radius) {
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                for (Mob mob : Acts.hostiles(level, target.position(), radius))
                    if (level.getMaxLocalRawBrightness(mob.blockPosition()) < 8)
                        mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false), target);
            }
        };
    }

    /** Extra damage to war machines (the entity tag {@code createevenmorerecipes:war_machines}). */
    static GearAction crush(float amount) {
        TagKey<EntityType<?>> machines = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "war_machines"));
        return new GearAction() {
            @Override
            public void entity(ServerLevel level, @Nullable LivingEntity user, LivingEntity target, Vec3 from) {
                if (target.getType().is(machines)) {
                    target.invulnerableTime = 0;
                    target.hurt(level.damageSources().indirectMagic(user != null ? user : target, user), amount);
                }
            }
        };
    }

    private static boolean mayChange(ServerLevel level, @Nullable LivingEntity user, BlockPos pos) {
        return user instanceof Player player ? player.mayInteract(level, pos) && player.getAbilities().mayBuild
            : level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }
}

package com.more_recipes.even_more_recipes.fluids2;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.ExpansionItems;
import com.more_recipes.even_more_recipes.fluids.ExpansionLiquidBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Effects of the 14 placeable Fluid Expansion II fluids ({@code guide/systems/fluid-expansion-2.md} "Placeable
 * fluids"); {@link ExpansionLiquidBlock} calls in here from its default branches. Other stages put the blocks that a
 * source cures into into {@link #CURING} and {@link #WHITEWASH} from their {@code commonSetup}, so this class never
 * names a block of another stage.
 */
public final class PlacedFluids {
    /** Fluid id -> block a placed source turns into when it has set (Plaster, Cement Block, Epoxy Block). */
    public static final Map<String, Supplier<Block>> CURING = new HashMap<>();
    /** Block -> whitewashed block (a Whitewash source soaks into a neighbour of these). */
    public static final Map<Block, Supplier<Block>> WHITEWASH = new HashMap<>();

    /** Liquid Experience: per fluid block, [window start tick, XP given]; 20 XP per block per hour. */
    private static final Map<GlobalPos, long[]> XP_WINDOWS = new HashMap<>();
    private static final long XP_WINDOW_TICKS = 72_000L;
    private static final long XP_CAP = 20;

    private PlacedFluids() {}

    public static int flammability(String id) {
        return switch (id) {
            case "napalm" -> 100;
            case "greek_fire" -> 120;
            case "soul_oil" -> 30;
            case "synthetic_crude" -> 40;
            default -> 0;
        };
    }

    public static int delay(String id) {
        return switch (id) {
            case "plaster" -> 600;
            case "cement_slurry" -> 1200;
            case "epoxy_resin" -> 800;
            case "whitewash", "nether_brine", "manure_slurry" -> 100;
            case "liquid_helium" -> 100;
            case "napalm" -> 400;
            case "deep_brine" -> 1200;
            default -> 0;
        };
    }

    public static void entityInside(String id, Level level, BlockPos pos, Entity entity) {
        switch (id) {
            case "soul_oil" -> slow(entity, 0);
            case "napalm" -> {
                slow(entity, 1);
                if (!entity.fireImmune()) entity.igniteForSeconds(10);
            }
            case "molasses" -> {
                slow(entity, 2);
                if (entity instanceof LivingEntity living)
                    living.addEffect(new MobEffectInstance(MobEffects.JUMP, 40, -3, false, false, false));
            }
            case "sewage" -> {
                if (entity instanceof LivingEntity living && entity.tickCount % 40 == 0)
                    living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0, false, true, true));
            }
            case "manure_slurry" -> {
                slow(entity, 0);
                if (entity instanceof LivingEntity living && entity.tickCount % 100 == 0)
                    living.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0, false, true, true));
            }
            case "plaster", "cement_slurry" -> slow(entity, 0);
            case "epoxy_resin" -> slow(entity, 1);
            case "liquid_experience" -> xp(level, pos, entity);
            case "greek_fire" -> {
                if (!entity.fireImmune()) entity.igniteForSeconds(30);
            }
            case "acid_wash" -> {
                if (entity instanceof ItemEntity item) {
                    if (BuiltInRegistries.ITEM.getKey(item.getItem().getItem()).getPath().startsWith("corroded_")) item.discard();
                } else if (entity instanceof LivingEntity living && entity.tickCount % 20 == 0) {
                    living.hurt(new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(ExpansionLiquidBlock.ACID)), 3.0F);
                }
            }
            case "hot_spring_water" -> {
                // Fluid Expansion III: a hot spring soothes (Regeneration while you soak) and puts out fire.
                if (entity.isOnFire()) entity.clearFire();
                if (entity instanceof LivingEntity living && entity.tickCount % 40 == 0)
                    living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, false, false, true));
            }
            case "thermal_mud" -> {
                slow(entity, 1);
                if (entity instanceof LivingEntity living && entity.tickCount % 40 == 0)
                    living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, false, false, true));
            }
            case "nether_brine" -> entity.lavaHurt();
            // Fluid Expansion III chat 4: effects of the placeable Earth, Chemistry and Power fluids.
            case "warm_water" -> {
                if (entity.isOnFire()) entity.clearFire();
                if (entity.getTicksFrozen() > 0) entity.setTicksFrozen(0);
            }
            case "chilled_water" -> {
                if (entity.isOnFire()) entity.clearFire();
                // A chill, never the damage: stays one tick short of what powder snow needs.
                if (entity.canFreeze())
                    entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze() - 1, entity.getTicksFrozen() + 2));
            }
            case "scale_slurry", "synthetic_crude" -> slow(entity, 0);
            case "sulfur_water" -> {
                if (entity instanceof LivingEntity living && entity.tickCount % 40 == 0)
                    living.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0, false, true, true));
            }
            case "geothermal_brine" -> {
                if (entity.tickCount % 20 == 0 && !entity.fireImmune()) entity.hurt(level.damageSources().hotFloor(), 1.0F);
            }
            case "charged_electrolyte" -> {
                if (entity instanceof LivingEntity living && entity.tickCount % 40 == 0) {
                    living.hurt(level.damageSources().magic(), 1.0F);
                    living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0, false, false, true));
                }
            }
            case "hydrofluoric_acid", "fluorosulfuric_acid" -> {
                if (entity instanceof LivingEntity living && entity.tickCount % 20 == 0) {
                    living.hurt(new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(ExpansionLiquidBlock.ACID)), id.equals("hydrofluoric_acid") ? 4.0F : 6.0F);
                    living.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0, false, true, true));
                }
            }
            case "liquid_helium" -> {
                if (entity.canFreeze())
                    entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze() + 20, entity.getTicksFrozen() + 4));
            }
            default -> {}
        }
    }

    /** Scheduled tick of a source (the delay came from {@link #delay}); returns true when it handled the id. */
    public static boolean tick(String id, ServerLevel level, BlockPos pos, RandomSource random) {
        switch (id) {
            case "plaster", "cement_slurry", "epoxy_resin" -> {
                Supplier<Block> cured = CURING.get(id);
                if (cured != null) level.setBlockAndUpdate(pos, cured.get().defaultBlockState());
                else level.scheduleTick(pos, level.getBlockState(pos).getBlock(), delay(id));
            }
            case "whitewash" -> {
                for (Direction dir : Direction.values()) {
                    BlockPos rel = pos.relative(dir);
                    Supplier<Block> white = WHITEWASH.get(level.getBlockState(rel).getBlock());
                    if (white != null) {
                        level.setBlockAndUpdate(rel, white.get().defaultBlockState());
                        break;
                    }
                }
                level.scheduleTick(pos, level.getBlockState(pos).getBlock(), delay(id));
            }
            case "nether_brine" -> {
                for (Direction dir : Direction.values()) {
                    BlockPos rel = pos.relative(dir);
                    var fs = level.getFluidState(rel);
                    if (fs.is(FluidTags.WATER) && fs.isSource()) {
                        level.setBlockAndUpdate(rel, ExpansionItems.SALT_CRUST.get().defaultBlockState());
                        level.sendParticles(ParticleTypes.LARGE_SMOKE, rel.getX() + 0.5, rel.getY() + 0.7, rel.getZ() + 0.5,
                            6, 0.3, 0.2, 0.3, 0.01);
                        break;
                    }
                }
                level.scheduleTick(pos, level.getBlockState(pos).getBlock(), delay(id));
            }
            case "manure_slurry" -> {
                // Fertilises the plants beside and above a source like Bone Meal (10% per plant per check).
                for (Direction dir : new Direction[] {Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                    BlockPos rel = pos.relative(dir);
                    BlockState state = level.getBlockState(rel);
                    if (state.getBlock() instanceof BonemealableBlock plant && plant.isValidBonemealTarget(level, rel, state)
                        && random.nextFloat() < 0.1F && plant.isBonemealSuccess(level, random, rel, state))
                        plant.performBonemeal(level, random, rel, state);
                }
                level.scheduleTick(pos, level.getBlockState(pos).getBlock(), delay(id));
            }
            case "deep_brine" -> {
                // Like Brine: a source under open sky in a hot biome dries into Salt Crust; otherwise look again later.
                if (level.canSeeSky(pos.above()) && level.getBiome(pos).value().getBaseTemperature() >= ExpansionLiquidBlock.BRINE_MIN_TEMPERATURE)
                    level.setBlockAndUpdate(pos, ExpansionItems.SALT_CRUST.get().defaultBlockState());
                else
                    level.scheduleTick(pos, level.getBlockState(pos).getBlock(), delay(id));
            }
            case "liquid_helium" -> {
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5,
                    10, 0.3, 0.3, 0.3, 0.02);
            }
            case "napalm" -> {
                // Burns out after a while when it is on fire; otherwise keep waiting.
                if (level.getBlockState(pos.above()).is(Blocks.FIRE)) level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                else level.scheduleTick(pos, level.getBlockState(pos).getBlock(), delay(id));
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private static void slow(Entity entity, int amplifier) {
        if (entity instanceof LivingEntity living)
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, amplifier, false, false, false));
    }

    private static void xp(Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof Player player) || entity.tickCount % 40 != 0) return;
        long now = level.getGameTime();
        if (XP_WINDOWS.size() > 512) XP_WINDOWS.values().removeIf(w -> now - w[0] > XP_WINDOW_TICKS);
        long[] window = XP_WINDOWS.computeIfAbsent(GlobalPos.of(level.dimension(), pos.immutable()), k -> new long[] {now, 0});
        if (now - window[0] > XP_WINDOW_TICKS) {
            window[0] = now;
            window[1] = 0;
        }
        if (window[1] >= XP_CAP) return;
        window[1]++;
        player.giveExperiencePoints(1);
    }

    /** True while the block above is free of this fluid's ignition (used by tests and goggles later). */
    @Nullable
    public static Supplier<Block> curedBlock(String id) {
        return CURING.get(id);
    }
}

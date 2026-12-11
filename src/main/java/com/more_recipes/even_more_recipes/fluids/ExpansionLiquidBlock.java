package com.more_recipes.even_more_recipes.fluids;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.asphalt.Asphalts;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry.InteractionInformation;
import net.neoforged.neoforge.common.NeoForgeMod;

/**
 * The block of a placeable Fluid Expansion fluid. Effects are server side only and cheap: entity effects run from
 * {@link #entityInside}, slow transformations (bitumen sets, nitrogen boils off, concrete cures) from one scheduled
 * block tick that is queued when a source is placed.
 */
public class ExpansionLiquidBlock extends LiquidBlock {
    public static final ResourceKey<DamageType> ACID =
        ResourceKey.create(Registries.DAMAGE_TYPE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "acid"));

    /** Ticks a placed Brine source takes to dry into Salt Crust under a hot open sky (checked again that often). */
    public static final int BRINE_DELAY = 1200;
    /** Base temperature a biome needs for Brine to dry. */
    public static final float BRINE_MIN_TEMPERATURE = 0.95f;

    private final String fluidId;

    public ExpansionLiquidBlock(FlowingFluid fluid, Properties properties, String fluidId) {
        super(fluid, properties);
        this.fluidId = fluidId;
    }

    // ---- fire --------------------------------------------------------------------------------------------------

    @Override
    public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        return fluidId.equals("crude_oil") || com.more_recipes.even_more_recipes.fluids2.PlacedFluids.flammability(fluidId) > 0;
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        return fluidId.equals("crude_oil") ? 60 : com.more_recipes.even_more_recipes.fluids2.PlacedFluids.flammability(fluidId) / 2;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        return fluidId.equals("crude_oil") ? 100 : com.more_recipes.even_more_recipes.fluids2.PlacedFluids.flammability(fluidId);
    }

    // ---- entities ----------------------------------------------------------------------------------------------

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        if (level.isClientSide) return;
        switch (fluidId) {
            case "crude_oil" -> slow(entity, 0);
            case "bitumen" -> {
                slow(entity, 2);
                if (entity instanceof LivingEntity living)
                    living.addEffect(new MobEffectInstance(MobEffects.JUMP, 40, -3, false, false, false));
            }
            case "lye", "sulfuric_acid" -> {
                if (entity instanceof LivingEntity living && entity.tickCount % 20 == 0) {
                    DamageSource source = new DamageSource(level.registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ACID));
                    living.hurt(source, 2.0F);
                }
            }
            case "liquid_nitrogen" -> {
                if (entity.canFreeze())
                    entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze() + 20, entity.getTicksFrozen() + 3));
            }
            case "molten_glass" -> entity.lavaHurt();
            default -> com.more_recipes.even_more_recipes.fluids2.PlacedFluids.entityInside(fluidId, level, pos, entity);
        }
    }

    private static void slow(Entity entity, int amplifier) {
        if (entity instanceof LivingEntity living)
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, amplifier, false, false, false));
    }

    // ---- scheduled transformations -----------------------------------------------------------------------------

    private int delay() {
        return switch (fluidId) {
            case "bitumen" -> 600;
            case "liquid_nitrogen" -> 200;
            case "liquid_concrete" -> 600;
            case "brine" -> BRINE_DELAY;
            default -> com.more_recipes.even_more_recipes.fluids2.PlacedFluids.delay(fluidId);
        };
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        int delay = delay();
        if (delay > 0 && !level.isClientSide && state.getFluidState().isSource())
            level.scheduleTick(pos, this, delay);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getFluidState().isSource()) return;
        switch (fluidId) {
            case "bitumen" -> {
                // A source next to water cools and sets into Asphalt; otherwise keep waiting.
                for (Direction dir : Direction.values()) {
                    if (level.getFluidState(pos.relative(dir)).is(FluidTags.WATER)) {
                        level.setBlockAndUpdate(pos, Asphalts.ASPHALT.get().defaultBlockState());
                        return;
                    }
                }
                level.scheduleTick(pos, this, 200);
            }
            case "brine" -> {
                // F3a: a source under open sky in a hot biome dries into Salt Crust; otherwise look again later.
                if (level.canSeeSky(pos.above()) && level.getBiome(pos).value().getBaseTemperature() >= BRINE_MIN_TEMPERATURE)
                    level.setBlockAndUpdate(pos, ExpansionItems.SALT_CRUST.get().defaultBlockState());
                else
                    level.scheduleTick(pos, this, BRINE_DELAY);
            }
            case "liquid_nitrogen" -> {
                // Boils off: placed nitrogen does not last. (Placeholder for F-stage cryogenics.)
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5,
                    12, 0.3, 0.3, 0.3, 0.02);
            }
            // Placeholder until F11's Poured Concrete.
            case "liquid_concrete" -> level.setBlockAndUpdate(pos, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState());
            default -> com.more_recipes.even_more_recipes.fluids2.PlacedFluids.tick(fluidId, level, pos, random);
        }
    }

    // ---- fluid interactions (registered from FluidExpansion.commonSetup) ---------------------------------------

    static void registerInteractions() {
        ExpansionFluid nitrogen = ExpansionFluids.LIQUID_NITROGEN;
        ExpansionFluid glass = ExpansionFluids.MOLTEN_GLASS;
        // Liquid Nitrogen next to water freezes it to ice, next to a lava source to obsidian.
        FluidInteractionRegistry.addInteraction(nitrogen.type().get(), new InteractionInformation(
            NeoForgeMod.WATER_TYPE.value(), Blocks.ICE.defaultBlockState()));
        FluidInteractionRegistry.addInteraction(nitrogen.type().get(), new InteractionInformation(
            (level, cur, rel, st) -> level.getFluidState(rel).getFluidType() == NeoForgeMod.LAVA_TYPE.value()
                && level.getFluidState(rel).isSource(),
            Blocks.OBSIDIAN.defaultBlockState()));
        // Molten Glass meeting water cools to glass.
        FluidInteractionRegistry.addInteraction(glass.type().get(), new InteractionInformation(
            NeoForgeMod.WATER_TYPE.value(), Blocks.GLASS.defaultBlockState()));
    }
}

package com.more_recipes.even_more_recipes.freezing;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.foundation.recipe.RecipeApplier;

import net.createmod.catnip.theme.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Bulk Freezing. Powder snow (or a powder snow cauldron) in the air current runs freezing recipes on items and
 * chills living things caught in it: they freeze like in powder snow, a little faster, and are slowed.
 */
public class FreezingType implements FanProcessingType {

    /** Extra freeze ticks added each tick on top of vanilla's own change (-2 outside powder snow), so about +1 net. */
    private static final int FREEZE_PER_TICK = 3;

    @Override
    public boolean isValidAt(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(Freezing.CATALYSTS);
    }

    @Override
    public int getPriority() {
        return 530;
    }

    @Override
    public boolean canProcess(ItemStack stack, Level level) {
        return findRecipe(stack, level).isPresent();
    }

    @Override
    @Nullable
    public List<ItemStack> process(ItemStack stack, Level level) {
        return findRecipe(stack, level)
            .map(RecipeHolder::value)
            .map(recipe -> RecipeApplier.applyRecipeOn(level, stack, recipe, true))
            .orElse(null);
    }

    private static Optional<RecipeHolder<FreezingRecipe>> findRecipe(ItemStack stack, Level level) {
        return level.getRecipeManager()
            .getRecipeFor(Freezing.RECIPE_TYPE.get(), new SingleRecipeInput(stack), level);
    }

    @Override
    public void spawnProcessingParticles(Level level, Vec3 pos) {
        if (level.random.nextInt(8) != 0)
            return;
        level.addParticle(ParticleTypes.SNOWFLAKE, pos.x, pos.y + .25f, pos.z, 0, 1 / 16f, 0);
    }

    @Override
    public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
        particleAccess.setColor(Color.mixColors(0xCFEFFF, 0x8FD3F4, random.nextFloat()));
        particleAccess.setAlpha(.6f);
        if (random.nextFloat() < 1 / 32f)
            particleAccess.spawnExtraParticle(ParticleTypes.SNOWFLAKE, .125f);
    }

    /**
     * Freezes living things like powder snow does: the freeze counter climbs (vanilla then does the shivering and, once
     * fully frozen, its own freeze damage every 40 ticks, so we never hurt anything ourselves) and Slowness I is kept up.
     * Creative and spectator players, and anything that can't freeze (leather-clad, snow golems, ...), are left alone.
     */
    @Override
    public void affectEntity(Entity entity, Level level) {
        if (level.isClientSide || !(entity instanceof LivingEntity living))
            return;
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator()))
            return;
        if (!entity.canFreeze())
            return;
        entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze(), entity.getTicksFrozen() + FREEZE_PER_TICK));
        if (entity.tickCount % 10 == 0)
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, true, false));
    }
}

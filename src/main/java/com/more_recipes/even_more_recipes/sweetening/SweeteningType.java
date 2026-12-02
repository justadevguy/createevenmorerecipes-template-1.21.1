package com.more_recipes.even_more_recipes.sweetening;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fan_extension.FanBoost;
import com.more_recipes.even_more_recipes.fan_extension.FanExtensionBlockEntity;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.foundation.recipe.RecipeApplier;

import net.createmod.catnip.theme.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Bulk Sweetening. A sugar cane plant in the air current runs sweetening recipes on items, gives
 * caught mobs and players Speed (Speed II at the Fan Extension's top tier), and feeds animals.
 */
public class SweeteningType implements FanProcessingType {

    /** Ticks a Speed refresh lasts. Refreshed when under a second is left, so it never flickers off. */
    private static final int SPEED_DURATION = 60;
    /** Ticks between feedings of the same animal (the fan affects entities every tick). */
    private static final int FEED_INTERVAL = 40;

    @Override
    public boolean isValidAt(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(Sweetening.CATALYSTS);
    }

    @Override
    public int getPriority() {
        // Create's own types use 100-400. Only matters if a block is a catalyst for two types.
        return 500;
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

    private static Optional<RecipeHolder<SweeteningRecipe>> findRecipe(ItemStack stack, Level level) {
        return level.getRecipeManager()
            .getRecipeFor(Sweetening.RECIPE_TYPE.get(), new SingleRecipeInput(stack), level);
    }

    @Override
    public void spawnProcessingParticles(Level level, Vec3 pos) {
        if (level.random.nextInt(8) != 0)
            return;
        level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.SUGAR)),
            pos.x, pos.y + .25f, pos.z, 0, 1 / 16f, 0);
    }

    @Override
    public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
        // White to pale pink, like sugar dust.
        particleAccess.setColor(Color.mixColors(0xFFFFFF, 0xFFC8DD, random.nextFloat()));
        particleAccess.setAlpha(.6f);
        if (random.nextFloat() < 1 / 32f)
            particleAccess.spawnExtraParticle(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.SUGAR)), .125f);
    }

    @Override
    public void affectEntity(Entity entity, Level level) {
        if (level.isClientSide || !(entity instanceof LivingEntity living))
            return;
        giveSpeed(living);
        if (living.tickCount % FEED_INTERVAL == 0)
            feed(living, (ServerLevel) level);
    }

    /**
     * Speed I, or Speed II when the fan has a Fan Extension at its top tier. FanBoost holds the boost of
     * the air current ticking right now (AirCurrentMixin sets it around AirCurrent.tick, which is what
     * calls affectEntity). Never overrides a stronger or longer Speed effect the entity already has.
     */
    private static void giveSpeed(LivingEntity living) {
        int amplifier = FanBoost.current() >= FanExtensionBlockEntity.MAX_TIER ? 1 : 0;
        MobEffectInstance current = living.getEffect(MobEffects.MOVEMENT_SPEED);
        if (current != null && (current.getAmplifier() > amplifier
            || current.getAmplifier() == amplifier && current.getDuration() > 20))
            return;
        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, SPEED_DURATION, amplifier, true, false, true));
    }

    /** Like hand-feeding: baby animals grow faster; horses heal and (if untamed) get easier to tame. */
    private static void feed(LivingEntity living, ServerLevel level) {
        boolean fed = false;

        if (living instanceof Animal animal && animal.isBaby()) {
            // Same speed-up vanilla gives for each piece of food fed to a baby.
            animal.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-animal.getAge()), true);
            fed = true;
        }

        if (living instanceof AbstractHorse horse) {
            // Vanilla sugar values: heal 1, temper +3.
            if (horse.getHealth() < horse.getMaxHealth()) {
                horse.heal(1);
                fed = true;
            }
            if (!horse.isTamed() && horse.getTemper() < horse.getMaxTemper()) {
                horse.modifyTemper(3);
                fed = true;
            }
        }

        if (fed)
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, living.getX(), living.getY() + living.getBbHeight() * .75,
                living.getZ(), 3, living.getBbWidth() / 2, .25, living.getBbWidth() / 2, 0);
    }
}

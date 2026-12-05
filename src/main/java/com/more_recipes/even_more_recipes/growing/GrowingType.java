package com.more_recipes.even_more_recipes.growing;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fan_extension.FanBoost;
import com.more_recipes.even_more_recipes.mixin.TadpoleAccessor;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.foundation.recipe.RecipeApplier;

import net.createmod.catnip.theme.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Bulk Growing. A sapling in the air current runs growing recipes on items (half the Fan Extension boost,
 * see {@link Growing#boost}) and makes baby animals, villagers and tadpoles grow up faster. Plants and
 * saplings in the current grow faster too (GrowingBlocks, not here).
 */
public class GrowingType implements FanProcessingType {

    @Override
    public boolean isValidAt(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(Growing.CATALYSTS);
    }

    @Override
    public int getPriority() {
        return 510;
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

    private static Optional<RecipeHolder<GrowingRecipe>> findRecipe(ItemStack stack, Level level) {
        return level.getRecipeManager()
            .getRecipeFor(Growing.RECIPE_TYPE.get(), new SingleRecipeInput(stack), level);
    }

    @Override
    public void spawnProcessingParticles(Level level, Vec3 pos) {
        if (level.random.nextInt(8) != 0)
            return;
        level.addParticle(ParticleTypes.HAPPY_VILLAGER, pos.x, pos.y + .25f, pos.z, 0, 1 / 16f, 0);
    }

    @Override
    public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
        // Leafy greens.
        particleAccess.setColor(Color.mixColors(0x5DA02E, 0x9BD35A, random.nextFloat()));
        particleAccess.setAlpha(.6f);
        if (random.nextFloat() < 1 / 32f)
            particleAccess.spawnExtraParticle(
                new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.OAK_LEAVES)), .125f);
        else if (random.nextFloat() < 1 / 64f)
            particleAccess.spawnExtraParticle(ParticleTypes.COMPOSTER, .125f);
    }

    /**
     * Baby animals, villagers and tadpoles age {@link Growing#growthMultiplier} times as fast: the fan calls
     * this every tick, and the entity already ages by 1 itself, so we add the rest.
     */
    @Override
    public void affectEntity(Entity entity, Level level) {
        if (!(level instanceof ServerLevel server))
            return;
        int extra = Growing.growthMultiplier(FanBoost.current()) - 1;
        boolean grewUp = false;

        if (entity instanceof AgeableMob mob && mob.getAge() < 0) {
            int age = mob.getAge();
            int newAge = Math.min(0, age + extra);
            // setAge flips the baby flag at the boundary and calls ageBoundaryReached, like vanilla's own tick.
            mob.setAge(newAge);
            grewUp = newAge == 0;
        } else if (entity instanceof Tadpole tadpole) {
            TadpoleAccessor accessor = (TadpoleAccessor) tadpole;
            int age = accessor.createevenmorerecipes$getAge();
            // setAge turns the tadpole into a frog once it reaches ticksToBeFrog.
            accessor.createevenmorerecipes$setAge(age + extra);
            grewUp = age + extra >= Tadpole.ticksToBeFrog;
        } else {
            return;
        }

        if (grewUp) {
            FanAdvancements.awardNear(server, entity.position(), "fan/grow_up");
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, entity.getX(), entity.getY() + entity.getBbHeight() * .75,
                entity.getZ(), 8, entity.getBbWidth() / 2, .25, entity.getBbWidth() / 2, 0);
        } else if (entity.tickCount % 20 == 0) {
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, entity.getX(), entity.getY() + entity.getBbHeight() * .75,
                entity.getZ(), 2, entity.getBbWidth() / 2, .25, entity.getBbWidth() / 2, 0);
        }
    }
}

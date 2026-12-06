package com.more_recipes.even_more_recipes.frontier.weathering;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.frontier.api.WeatherableItem;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.foundation.recipe.RecipeApplier;

import net.createmod.catnip.theme.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Bulk Weathering. An oxidized copper grate in the air current runs weathering recipes on items (the full Fan Extension
 * boost, like Sweetening and Sanding). A {@link WeatherableItem} is oxidised one stage by the current before any recipe
 * is looked up.
 */
public class WeatheringType implements FanProcessingType {

    @Override
    public boolean isValidAt(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(Weathering.CATALYSTS);
    }

    @Override
    public int getPriority() {
        return 525;
    }

    @Override
    public boolean canProcess(ItemStack stack, Level level) {
        return stack.getItem() instanceof WeatherableItem || findRecipe(stack, level).isPresent();
    }

    @Override
    @Nullable
    public List<ItemStack> process(ItemStack stack, Level level) {
        ItemStack weathered = WeatherableItem.tryWeather(stack);
        if (weathered != null)
            return List.of(weathered);
        return findRecipe(stack, level)
            .map(RecipeHolder::value)
            .map(recipe -> RecipeApplier.applyRecipeOn(level, stack, recipe, true))
            .orElse(null);
    }

    private static Optional<RecipeHolder<WeatheringRecipe>> findRecipe(ItemStack stack, Level level) {
        return level.getRecipeManager()
            .getRecipeFor(Weathering.RECIPE_TYPE.get(), new SingleRecipeInput(stack), level);
    }

    @Override
    public void spawnProcessingParticles(Level level, Vec3 pos) {
        if (level.random.nextInt(8) != 0)
            return;
        level.addParticle(patina(), pos.x, pos.y + .25f, pos.z, 0, 1 / 16f, 0);
    }

    @Override
    public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
        // Teal-green patina.
        particleAccess.setColor(Color.mixColors(0x4FB39A, 0x2E7D6E, random.nextFloat()));
        particleAccess.setAlpha(.6f);
        if (random.nextFloat() < 1 / 32f)
            particleAccess.spawnExtraParticle(patina(), .125f);
    }

    private static BlockParticleOption patina() {
        return new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.OXIDIZED_COPPER.defaultBlockState());
    }

    /** The current puts out burning entities, like Bulk Drying. */
    @Override
    public void affectEntity(Entity entity, Level level) {
        if (level.isClientSide)
            return;
        if (entity.isOnFire())
            entity.clearFire();
    }
}

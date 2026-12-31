package com.more_recipes.even_more_recipes.pyro.charring;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.RecipeApplier;

import net.createmod.catnip.theme.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/**
 * Shared by Bulk Charring and Bulk Roasting: an Encased Fan blowing through a LIT block of a catalyst tag runs the type's recipes on
 * items. A catalyst with a {@code lit} property must be lit (an unlit Fire Pit does nothing). Every lookup is a plain recipe-manager
 * query; nothing is cached or scanned per tick.
 */
public abstract class HeatFanType<R extends StandardProcessingRecipe<SingleRecipeInput>> implements FanProcessingType {

    private final Supplier<RecipeType<R>> recipeType;
    private final TagKey<Block> catalysts;
    private final int priority;
    private final int colourA, colourB;
    private final ParticleOptions particle;

    protected HeatFanType(Supplier<RecipeType<R>> recipeType, TagKey<Block> catalysts, int priority, int colourA, int colourB,
                          ParticleOptions particle) {
        this.recipeType = recipeType;
        this.catalysts = catalysts;
        this.priority = priority;
        this.colourA = colourA;
        this.colourB = colourB;
        this.particle = particle;
    }

    @Override
    public boolean isValidAt(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(catalysts) && (!state.hasProperty(BlockStateProperties.LIT) || state.getValue(BlockStateProperties.LIT));
    }

    @Override
    public int getPriority() {
        return priority;
    }

    @Override
    public boolean canProcess(ItemStack stack, Level level) {
        return find(stack, level).isPresent();
    }

    @Override
    @Nullable
    public List<ItemStack> process(ItemStack stack, Level level) {
        return find(stack, level).map(RecipeHolder::value).map(recipe -> RecipeApplier.applyRecipeOn(level, stack, recipe, true)).orElse(null);
    }

    private Optional<RecipeHolder<R>> find(ItemStack stack, Level level) {
        return level.getRecipeManager().getRecipeFor(recipeType.get(), new SingleRecipeInput(stack), level);
    }

    @Override
    public void spawnProcessingParticles(Level level, Vec3 pos) {
        if (level.random.nextInt(6) == 0)
            level.addParticle(particle, pos.x, pos.y + .25f, pos.z, 0, 1 / 16f, 0);
    }

    @Override
    public void morphAirFlow(AirFlowParticleAccess access, RandomSource random) {
        access.setColor(Color.mixColors(colourA, colourB, random.nextFloat()));
        access.setAlpha(.6f);
        if (random.nextFloat() < 1 / 32f)
            access.spawnExtraParticle(particle, .125f);
    }

    @Override
    public void affectEntity(Entity entity, Level level) {}
}

package com.more_recipes.even_more_recipes.sanding;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.foundation.recipe.RecipeApplier;

import net.createmod.catnip.theme.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Bulk Sanding. A dead bush in the air current runs sanding recipes on items, falling back to Create's
 * sandpaper polishing recipes, and lightly scours living things that are caught in it.
 */
public class SandingType implements FanProcessingType {

    /** Sand blasted at living things: 1 damage a second. */
    public static final ResourceKey<DamageType> DAMAGE_TYPE = ResourceKey.create(Registries.DAMAGE_TYPE,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "sanding"));

    private static final TagKey<Item> ROUGH_GEMS = ItemTags.create(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "rough_gems"));
    private static final TagKey<Item> FLAWLESS_ROUGH_GEMS = ItemTags.create(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "flawless_rough_gems"));

    private static final int DAMAGE_INTERVAL = 20;

    @Override
    public boolean isValidAt(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(Sanding.CATALYSTS);
    }

    @Override
    public int getPriority() {
        return 520;
    }

    @Override
    public boolean canProcess(ItemStack stack, Level level) {
        return findOwn(stack, level).isPresent() || findPolishing(stack, level).isPresent();
    }

    @Override
    @Nullable
    public List<ItemStack> process(ItemStack stack, Level level) {
        Optional<RecipeHolder<SandingRecipe>> own = findOwn(stack, level);
        if (own.isPresent())
            return RecipeApplier.applyRecipeOn(level, stack, own.get().value(), true);

        Optional<RecipeHolder<Recipe<SingleRecipeInput>>> polishing = findPolishing(stack, level);
        if (polishing.isEmpty())
            return null;
        // Remember a polished gem, so the fan processing hook can award fan/sand_gems (process has no position).
        if (stack.is(ROUGH_GEMS) || stack.is(FLAWLESS_ROUGH_GEMS))
            Sanding.markGemSanded();
        return RecipeApplier.applyRecipeOn(level, stack, polishing.get().value(), true);
    }

    private static Optional<RecipeHolder<SandingRecipe>> findOwn(ItemStack stack, Level level) {
        return level.getRecipeManager()
            .getRecipeFor(Sanding.RECIPE_TYPE.get(), new SingleRecipeInput(stack), level);
    }

    private static Optional<RecipeHolder<Recipe<SingleRecipeInput>>> findPolishing(ItemStack stack, Level level) {
        return level.getRecipeManager()
            .getRecipeFor(AllRecipeTypes.SANDPAPER_POLISHING.getType(), new SingleRecipeInput(stack), level);
    }

    @Override
    public void spawnProcessingParticles(Level level, Vec3 pos) {
        if (level.random.nextInt(8) != 0)
            return;
        level.addParticle(sand(), pos.x, pos.y + .25f, pos.z, 0, 1 / 16f, 0);
    }

    @Override
    public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
        particleAccess.setColor(Color.mixColors(0xDBCFA3, 0xC2B280, random.nextFloat()));
        particleAccess.setAlpha(.6f);
        if (random.nextFloat() < 1 / 32f)
            particleAccess.spawnExtraParticle(sand(), .125f);
    }

    private static BlockParticleOption sand() {
        return new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
    }

    /** Light abrasion: 1 damage a second. Creative and spectator players are left alone. */
    @Override
    public void affectEntity(Entity entity, Level level) {
        if (level.isClientSide || !(entity instanceof LivingEntity living))
            return;
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator()))
            return;
        if (entity.tickCount % DAMAGE_INTERVAL != 0)
            return;
        living.hurt(new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
            .getHolderOrThrow(DAMAGE_TYPE)), 1f);
    }
}

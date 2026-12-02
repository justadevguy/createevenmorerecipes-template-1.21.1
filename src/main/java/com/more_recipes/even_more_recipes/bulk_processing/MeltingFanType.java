package com.more_recipes.even_more_recipes.bulk_processing;

import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.damageTypes.CreateDamageSources;

import net.createmod.catnip.theme.Color;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Bulk Melting: a fan blowing through a Superheated Blaze Burner (normal or Extreme). */
public class MeltingFanType extends BulkFanType {

    public MeltingFanType() {
        super(BulkRecipeTypes.MELTING, "fan_processing_catalysts/melting", () -> AllFanProcessingTypes.BLASTING);
    }

    @Override
    protected boolean isHotEnough(BlockState state) {
        return !state.hasProperty(BlazeBurnerBlock.HEAT_LEVEL)
            || state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == HeatLevel.SEETHING;
    }

    /** Above Create's Blasting (100), which a Superheated burner also matches. */
    @Override
    public int getPriority() {
        return 110;
    }

    @Override
    public void spawnProcessingParticles(Level level, Vec3 pos) {
        if (level.random.nextInt(8) != 0)
            return;
        level.addParticle(ParticleTypes.LAVA, pos.x, pos.y + .25f, pos.z, 0, 1 / 16f, 0);
    }

    @Override
    public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
        particleAccess.setColor(Color.mixColors(0xFFAA22, 0xFFF0B0, random.nextFloat()));
        particleAccess.setAlpha(.6f);
        if (random.nextFloat() < 1 / 24f)
            particleAccess.spawnExtraParticle(ParticleTypes.FLAME, .25f);
        if (random.nextFloat() < 1 / 32f)
            particleAccess.spawnExtraParticle(ParticleTypes.LAVA, .25f);
    }

    @Override
    public void affectEntity(Entity entity, Level level) {
        if (level.isClientSide || entity.fireImmune())
            return;
        entity.igniteForSeconds(10);
        entity.hurt(CreateDamageSources.fanLava(level), 6);
    }
}

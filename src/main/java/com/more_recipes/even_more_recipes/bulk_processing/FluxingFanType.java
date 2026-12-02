package com.more_recipes.even_more_recipes.bulk_processing;

import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.simibubi.create.foundation.damageTypes.CreateDamageSources;

import net.createmod.catnip.theme.Color;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Bulk Fluxing: a fan blowing through an Ultra-heated Extreme Blaze Burner. */
public class FluxingFanType extends BulkFanType {

    public FluxingFanType() {
        super(BulkRecipeTypes.FLUXING, "fan_processing_catalysts/fluxing", BulkFanTypes.MELTING);
    }

    @Override
    protected boolean isHotEnough(BlockState state) {
        return !state.hasProperty(ExtremeBlazeBurnerBlock.ULTRA) || ExtremeBlazeBurnerBlock.isUltra(state);
    }

    /** Above Melting (110): an Ultra burner is also Superheated, so it matches Melting too. */
    @Override
    public int getPriority() {
        return 120;
    }

    @Override
    public void spawnProcessingParticles(Level level, Vec3 pos) {
        if (level.random.nextInt(8) != 0)
            return;
        level.addParticle(ParticleTypes.WITCH, pos.x, pos.y + .25f, pos.z, 0, 1 / 16f, 0);
    }

    @Override
    public void morphAirFlow(AirFlowParticleAccess particleAccess, RandomSource random) {
        particleAccess.setColor(Color.mixColors(0x7B2FBE, 0xD08CFF, random.nextFloat()));
        particleAccess.setAlpha(.7f);
        if (random.nextFloat() < 1 / 24f)
            particleAccess.spawnExtraParticle(ParticleTypes.WITCH, .25f);
        if (random.nextFloat() < 1 / 32f)
            particleAccess.spawnExtraParticle(ParticleTypes.REVERSE_PORTAL, .25f);
    }

    @Override
    public void affectEntity(Entity entity, Level level) {
        if (level.isClientSide || entity.fireImmune())
            return;
        entity.igniteForSeconds(15);
        entity.hurt(CreateDamageSources.fanLava(level), 8);
    }
}

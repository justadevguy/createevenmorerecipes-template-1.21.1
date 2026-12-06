package com.more_recipes.even_more_recipes.nozzle.client;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.nozzle.NozzleAirFlowParticleData;
import com.more_recipes.even_more_recipes.nozzle.NozzleBlockEntity;
import com.more_recipes.even_more_recipes.nozzle.NozzleOutlet;
import com.simibubi.create.content.kinetics.fan.AirFlowParticle;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;

/**
 * Create's air-flow particle with a nozzle outlet as its source. Create's own factory only accepts an
 * {@code IAirCurrentSource} block entity at the position, which a nozzle is not.
 */
public class NozzleAirFlowParticle extends AirFlowParticle {
    protected NozzleAirFlowParticle(ClientLevel level, @Nullable IAirCurrentSource source, double x, double y, double z,
                                    SpriteSet sprites) {
        super(level, source, x, y, z, sprites);
    }

    public static class Factory implements ParticleProvider<NozzleAirFlowParticleData> {
        private final SpriteSet sprites;

        public Factory(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(NozzleAirFlowParticleData data, ClientLevel level, double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed) {
            NozzleOutlet outlet = level.getBlockEntity(data.pos()) instanceof NozzleBlockEntity nozzle
                ? nozzle.outlet(data.side()) : null;
            return new NozzleAirFlowParticle(level, outlet, x, y, z, sprites);
        }
    }
}

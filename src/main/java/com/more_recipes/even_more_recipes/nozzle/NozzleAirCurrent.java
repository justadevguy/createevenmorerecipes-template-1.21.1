package com.more_recipes.even_more_recipes.nozzle;

import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A nozzle outlet's air current. It runs Create's own tick (so every mixin on AirCurrent applies), then adds our
 * particle (client only, positioned like Create's): Create's air-flow particle only finds a fan block entity at the source position, and a nozzle isn't one.
 */
public class NozzleAirCurrent extends AirCurrent {
    public final NozzleOutlet outlet;

    public NozzleAirCurrent(NozzleOutlet outlet) {
        super(outlet);
        this.outlet = outlet;
    }

    @Override
    public void tick() {
        super.tick();
        if (direction == null)
            return;
        Level level = outlet.getAirCurrentWorld();
        if (level == null || !level.isClientSide)
            return;
        float offset = pushing ? 0.5f : maxDistance + 0.5f;
        Vec3 pos = VecHelper.getCenterOf(outlet.getAirCurrentPos())
            .add(Vec3.atLowerCornerOf(direction.getNormal()).scale(offset));
        if (level.random.nextFloat() < AllConfigs.client().fanParticleDensity.get())
            level.addParticle(new NozzleAirFlowParticleData(outlet.getAirCurrentPos(), outlet.side),
                pos.x, pos.y, pos.z, 0, 0, 0);
    }
}

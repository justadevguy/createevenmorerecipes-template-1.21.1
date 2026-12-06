package com.more_recipes.even_more_recipes.nozzle;

import com.simibubi.create.content.kinetics.fan.AirCurrent;

/**
 * A nozzle outlet's air current. It runs Create's own tick (so every mixin on AirCurrent applies), then adds our
 * particle: Create's air-flow particle only finds a fan block entity at the source position, and a nozzle isn't one.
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
        // STAGE 2 (particles agent): spawn NozzleAirFlowParticleData on the client here.
    }
}

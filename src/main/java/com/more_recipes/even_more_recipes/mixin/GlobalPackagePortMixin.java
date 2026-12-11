package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.more_recipes.even_more_recipes.network.postbox.CargoPostboxes.CargoPortFlag;
import com.simibubi.create.content.trains.station.GlobalPackagePort;

/** Whether a station's postbox port belongs to a Cargo Postbox (see CargoPostboxes). */
@Mixin(value = GlobalPackagePort.class, remap = false)
public abstract class GlobalPackagePortMixin implements CargoPortFlag {

    @Unique
    private boolean createevenmorerecipes$cargo;

    @Override
    public boolean createevenmorerecipes$isCargo() {
        return createevenmorerecipes$cargo;
    }

    @Override
    public void createevenmorerecipes$setCargo(boolean cargo) {
        createevenmorerecipes$cargo = cargo;
    }
}

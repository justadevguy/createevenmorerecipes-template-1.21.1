package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.more_recipes.even_more_recipes.network.crate.CrateCarrier;
import com.more_recipes.even_more_recipes.network.crate.FreightCarrier;
import com.more_recipes.even_more_recipes.network.postbox.CargoPostboxes;
import com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity;
import com.simibubi.create.content.trains.station.GlobalPackagePort;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.content.trains.station.StationBlockEntity;

/** A postbox attaching to a station marks its port as a cargo port when it is a Cargo Postbox (see CargoPostboxes). */
@Mixin(StationBlockEntity.class)
public abstract class StationBlockEntityMixin {

    @Inject(method = "attachPackagePort", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$markCargoPort(PackagePortBlockEntity port, CallbackInfo ci) {
        GlobalStation station = ((StationBlockEntity) (Object) this).getStation();
        if (station == null)
            return;
        GlobalPackagePort global = station.connectedPorts.get(port.getBlockPos());
        if (global != null) {
            CargoPostboxes.setCargo(global, port instanceof CrateCarrier);
            CargoPostboxes.setFreight(global, port instanceof FreightCarrier);
        }
    }
}

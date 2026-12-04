package com.more_recipes.even_more_recipes.network.postbox;

import com.more_recipes.even_more_recipes.network.NetworkTier;
import com.more_recipes.even_more_recipes.network.crate.CargoCrates;
import com.simibubi.create.content.trains.station.GlobalPackagePort;

import net.minecraft.world.item.ItemStack;

/**
 * Cargo Postbox: a train-station postbox that holds Cargo Crates. Create's station keeps a {@link GlobalPackagePort}
 * per postbox, with an offline buffer that stands in for the postbox while it is unloaded. A train unloading at the
 * station fills that buffer without checking what it holds, so each port also remembers whether it belongs to a
 * Cargo Postbox ({@link CargoPortFlag}, set in StationBlockEntityMixin and saved by GlobalStationMixin) and
 * crates are only unloaded into cargo ports.
 * <p>
 * Create recognises postboxes by block entity type (station target) and item tag (placement preview); both checks
 * are widened for the Cargo Postbox (TrainStationFrogportTargetMixin, PackagePortTargetSelectionHandlerMixin).
 */
public final class CargoPostboxes {

    /** Implemented on Create's GlobalPackagePort by GlobalPackagePortMixin. */
    public interface CargoPortFlag {
        boolean createevenmorerecipes$isCargo();

        void createevenmorerecipes$setCargo(boolean cargo);
    }

    public static boolean isCargo(GlobalPackagePort port) {
        return ((CargoPortFlag) port).createevenmorerecipes$isCargo();
    }

    public static void setCargo(GlobalPackagePort port, boolean cargo) {
        ((CargoPortFlag) port).createevenmorerecipes$setCargo(cargo);
    }

    /** Whether a train may unload {@code box} into this station port. */
    public static boolean accepts(GlobalPackagePort port, ItemStack box) {
        return !CargoCrates.isCrate(box) || isCargo(port);
    }

    public static boolean isCargoPostboxItem(ItemStack stack) {
        return stack.is(NetworkTier.CARGO_POSTBOX_ITEM.get());
    }

    private CargoPostboxes() {}
}

package com.more_recipes.even_more_recipes.util.device;

import com.more_recipes.even_more_recipes.fitting.Fittable;
import com.more_recipes.even_more_recipes.fitting.FittingState;

/** A block entity built on {@link DeviceParts}: {@link SmartDevice} or {@link KineticDevice}. */
public interface Device extends Fittable {
    DeviceParts parts();

    /** Devices with a work cycle take fittings. */
    @Override
    default FittingState fittings() {
        return parts().cycle() == null ? null : parts().fittings;
    }
}

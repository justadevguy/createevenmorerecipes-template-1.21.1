package com.more_recipes.even_more_recipes.network.crate;

/**
 * A {@link CrateCarrier} that also holds freight (Freight Containers and Pallets): the Freight Frogport and Freight
 * Postbox. Cargo ports refuse freight, so a container can only be addressed to a Freight port.
 */
public interface FreightCarrier extends CrateCarrier {
}

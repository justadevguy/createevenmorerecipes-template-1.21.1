package com.more_recipes.even_more_recipes.hardware.client;

import com.more_recipes.even_more_recipes.hardware.coil.client.CoilWinderClient;
import com.more_recipes.even_more_recipes.hardware.kinetic.client.HardwareKineticClient;
import com.more_recipes.even_more_recipes.hardware.nailgun.client.NailGunClient;
import com.more_recipes.even_more_recipes.hardware.upgrade.client.UpgradeClient;
import com.more_recipes.even_more_recipes.hardware.storage.client.StorageClient;
import com.more_recipes.even_more_recipes.hardware.wiring.client.HardwareWiringClient;

import net.neoforged.bus.api.IEventBus;

/** Client side of the Hardware update: each sub-system adds ONE line here (its own client class does the work). */
public final class HardwareClient {

    private HardwareClient() {}

    /** From the client mod constructor: partial models must exist before models load. */
    public static void init(IEventBus modEventBus) {
        CoilWinderClient.init(modEventBus);
        UpgradeClient.init(modEventBus);
        NailGunClient.init(modEventBus);
        StorageClient.init(modEventBus);
        HardwareKineticClient.init(modEventBus);
        HardwareWiringClient.init(modEventBus);
        PartUsageTooltips.init(modEventBus);
    }
}

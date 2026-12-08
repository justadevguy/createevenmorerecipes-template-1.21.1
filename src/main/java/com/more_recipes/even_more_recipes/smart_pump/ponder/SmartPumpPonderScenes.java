package com.more_recipes.even_more_recipes.smart_pump.ponder;

import com.more_recipes.even_more_recipes.smart_pump.ponder.scenes.SmartPumpScenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registers the Smart Mechanical Pump scenes ({@code smart_pump/filtering}, {@code smart_pump/modes}) on all 14 pump
 * items. Called from {@code KineticPonderScenes.register}. Structures: {@code tools/ponder/smart_pump.py}
 * ({@code assets/createevenmorerecipes/ponder/smart_pump_*.nbt}); text is numbered by {@code tools/gen_ponder_lang.py}
 * from {@code scenes/*.java}. The pumps are in the {@code infrastructure} Ponder tag
 * ({@code InfrastructurePonderTags}).
 */
public final class SmartPumpPonderScenes {

    private SmartPumpPonderScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        SmartPumpScenes.register(helper);
    }
}

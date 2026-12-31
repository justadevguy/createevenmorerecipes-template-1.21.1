package com.more_recipes.even_more_recipes.util.screen.client;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;

/** The screens by {@code ScreenHost.screenId()}. */
public final class ClientScreens {

    private static final Map<String, Function<CompoundTag, ControlScreen>> SCREENS = new HashMap<>(Map.of(
        "board", BoardScreen::new));

    private ClientScreens() {}

    public static void open(CompoundTag data) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof ControlScreen screen && screen.shows(data))
            screen.update(data);
        else if (SCREENS.containsKey(data.getString("Screen")))
            mc.setScreen(SCREENS.get(data.getString("Screen")).apply(data));
    }
}

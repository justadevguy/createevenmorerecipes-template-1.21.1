package com.more_recipes.even_more_recipes.util.screen;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** A block entity with a control screen ({@code client/ControlScreen}); {@link ScreenPackets} does the networking and checks. */
public interface ScreenHost {

    /** Which screen {@code client/ClientScreens} opens. */
    String screenId();

    /** Everything the screen shows. */
    void screenData(CompoundTag data);

    boolean mayUse(Player player);

    /** A button, scroll or text field of the screen; {@code player} is in reach and may use the block. */
    void press(ServerPlayer player, int action, int value, String text);
}

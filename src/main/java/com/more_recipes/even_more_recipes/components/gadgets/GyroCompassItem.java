package com.more_recipes.even_more_recipes.components.gadgets;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Gyro Compass: right-click the air for your heading (a compass bearing, 0 = north, 90 = east) and pitch, and the height
 * above the sea. Right-click a block that sits on a Sable sub-level for that sub-level's heading, tilt from level and speed;
 * on a block in the ordinary world it gives the world heading, since nothing is tilted (so it degrades to a plain compass
 * without Sable).
 */
public class GyroCompassItem extends GadgetItem {

    static final String KEY = "createevenmorerecipes.gyro_compass.";
    private static final String[] POINTS = {"north", "northeast", "east", "southeast", "south", "southwest", "west", "northwest"};

    public GyroCompassItem(Properties properties) {
        super(properties);
    }

    /** The player's bearing: yaw 0 faces south, so north is 180. */
    static double bearing(float yaw) {
        return ((yaw + 180) % 360 + 360) % 360;
    }

    static Component point(double bearing) {
        return Component.translatable("createevenmorerecipes.gadget.point." + POINTS[(int) Math.floor((bearing + 22.5) / 45) % 8]);
    }

    @Override
    protected void readAir(ServerPlayer player, ServerLevel level) {
        double bearing = bearing(player.getYRot());
        say(player, Component.translatable(KEY + "heading", Math.round(bearing), point(bearing)).withStyle(ChatFormatting.GOLD));
        say(player, line(KEY + "pitch", Math.round(-player.getXRot()), Math.round(player.getY()) - level.getSeaLevel()));
    }

    @Override
    protected void readBlock(ServerPlayer player, ServerLevel level, BlockPos pos, Direction face, BlockState state) {
        double heading = SableCompat.headingDegrees(level, pos);
        if (heading < 0) {
            readAir(player, level);
            say(player, line(KEY + "not_moving"));
            return;
        }
        say(player, Component.translatable(KEY + "ship_heading", Math.round(heading), point(heading)).withStyle(ChatFormatting.GOLD));
        say(player, line(KEY + "tilt", Math.round(SableCompat.tiltDegrees(level, pos, Direction.UP))));
        say(player, line(KEY + "speed", String.format("%.1f", SableCompat.speedAt(level, pos))));
    }
}

package com.more_recipes.even_more_recipes.millworks.pneumatic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * A stack travelling through a Pneumatic Tube network: a record, not an entity. {@link #route} is the list of
 * directions from the centre of the source endpoint ({@link #origin}) to the centre of the destination endpoint, and
 * {@link #d} is the distance covered along it in blocks: {@code d = k} is the centre of the k-th node of the route.
 * The stack is held (and saved) by the block entity of the node whose block contains its position, that is node
 * {@code floor(d + 0.5)}; the server hands it from one to the next. The speed is fixed at launch (a part may change or hold
 * it, and then re-sends the flight), so a client can draw the flight alone from this record ({@link ClientFlights}).
 */
public final class TubeItem {

    public final long id;
    public final ItemStack stack;
    public final byte[] route;
    public final BlockPos origin;
    /** Blocks per tick. Fixed at launch except where a part changes it ({@code onEnter}) or holds the stack (0). */
    public float speed;
    /** The speed a held stack (speed 0) goes on at when it is released; 0 for a stack that is not held. */
    public float cruise;
    public float d;
    /** Game time of the last move (server only, transient): stops a stack that was handed on from moving twice a tick. */
    long movedAt = Long.MIN_VALUE;
    private BlockPos[] nodes;

    public TubeItem(long id, ItemStack stack, byte[] route, BlockPos origin, float speed, float d) {
        this.id = id;
        this.stack = stack;
        this.route = route;
        this.origin = origin;
        this.speed = speed;
        this.d = d;
    }

    public int length() {
        return route.length;
    }

    /** Index of the node (along the route) whose block contains the stack. */
    public int holderIndex() {
        return Math.min(route.length, (int) Math.floor(d + 0.5f));
    }

    /** Position of the k-th node of the route (0 is the origin). */
    public BlockPos nodePos(int k) {
        if (nodes == null) {
            nodes = new BlockPos[route.length + 1];
            BlockPos cursor = origin;
            nodes[0] = cursor;
            for (int i = 0; i < route.length; i++) {
                cursor = cursor.relative(Direction.from3DDataValue(route[i]));
                nodes[i + 1] = cursor;
            }
        }
        return nodes[Math.min(k, route.length)];
    }

    /** World position of the stack's centre at distance {@code at} along the route. */
    public Vec3 position(float at) {
        if (at >= route.length)
            return Vec3.atCenterOf(nodePos(route.length));
        float clamped = Math.max(0f, at);
        int k = (int) Math.floor(clamped);
        float frac = clamped - k;
        Direction dir = Direction.from3DDataValue(route[k]);
        return Vec3.atCenterOf(nodePos(k)).add(dir.getStepX() * frac, dir.getStepY() * frac, dir.getStepZ() * frac);
    }

    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putLong("Id", id);
        tag.put("Stack", stack.save(registries));
        tag.putByteArray("Route", route);
        tag.putLong("Origin", origin.asLong());
        tag.putFloat("Speed", speed);
        if (cruise > 0)
            tag.putFloat("Cruise", cruise);
        tag.putFloat("D", d);
        return tag;
    }

    public static TubeItem load(CompoundTag tag, HolderLookup.Provider registries) {
        ItemStack stack = ItemStack.parseOptional(registries, tag.getCompound("Stack"));
        if (stack.isEmpty())
            return null;
        byte[] route = tag.getByteArray("Route");
        for (byte b : route)
            if (b < 0 || b > 5)
                return null;
        TubeItem item = new TubeItem(tag.getLong("Id"), stack, route, BlockPos.of(tag.getLong("Origin")),
            tag.getFloat("Speed"), tag.getFloat("D"));
        item.cruise = tag.getFloat("Cruise");
        return item;
    }
}

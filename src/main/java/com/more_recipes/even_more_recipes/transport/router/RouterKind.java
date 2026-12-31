package com.more_recipes.even_more_recipes.transport.router;

import net.minecraft.core.Direction;

/** The five item-routing blocks. They are passive (items are pushed in through their item handler) except the Overflow Funnel. */
public enum RouterKind {
    /** Takes items from any side but below and hands them round-robin to what is below and beside it. */
    CHUTE_SPLITTER("chute_splitter", 1, 16, 4),
    /** Takes items from behind and hands them round-robin to the front, left and right. */
    BELT_SPLITTER("belt_splitter", 1, 16, 4),
    /** Takes items from behind, left and right and hands them to the front. */
    BELT_MERGER("belt_merger", 1, 16, 4),
    /** Nine slots; takes items from every side but the front and gives them to the front. */
    BUFFER("item_buffer_tunnel", 9, 8, 4),
    /** Pulls from the inventory behind it, but only while that one is at least three quarters full. */
    OVERFLOW("overflow_funnel", 1, 32, 8);

    public final String id;
    public final int slots;
    public final int perTransfer;
    public final int period;

    RouterKind(String id, int slots, int perTransfer, int period) {
        this.id = id;
        this.slots = slots;
        this.perTransfer = perTransfer;
        this.period = period;
    }

    /** Do the horizontal output faces carry swinging flap strips (as a Create belt tunnel's)? The Chute Splitter drops items like a chute. */
    public boolean hasFlaps() {
        return this != CHUTE_SPLITTER;
    }

    public boolean directional() {
        return this != CHUTE_SPLITTER;
    }

    /** May items be pushed into the block through {@code side} (the face of the router), given its facing? */
    public boolean acceptsFrom(Direction side, Direction facing) {
        return switch (this) {
            case CHUTE_SPLITTER -> side != Direction.DOWN;
            case BELT_SPLITTER -> side == facing.getOpposite();
            case BELT_MERGER -> side != facing;
            case BUFFER -> side != facing;
            case OVERFLOW -> false;
        };
    }

    /** The faces items leave through, in round-robin order. */
    public Direction[] outputs(Direction facing) {
        return switch (this) {
            case CHUTE_SPLITTER -> new Direction[] {Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
            case BELT_SPLITTER -> new Direction[] {facing, facing.getClockWise(), facing.getCounterClockWise()};
            default -> new Direction[] {facing};
        };
    }
}

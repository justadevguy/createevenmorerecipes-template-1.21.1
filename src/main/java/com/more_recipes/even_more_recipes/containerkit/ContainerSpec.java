package com.more_recipes.even_more_recipes.containerkit;

/** What a container item holds and does: {@code ContainerSpec.of(2).food().eats().collects()}. */
public final class ContainerSpec {

    final int rows;
    boolean food;
    boolean tagged;
    boolean eats;
    boolean collects;
    boolean refills;

    private ContainerSpec(int rows) {
        if (rows < 1 || rows > 6)
            throw new IllegalArgumentException("a container has 1 to 6 rows");
        this.rows = rows;
    }

    public static ContainerSpec of(int rows) {
        return new ContainerSpec(rows);
    }

    /** Only things to eat or drink (anything with food values), and what the item tag adds. */
    public ContainerSpec food() {
        food = true;
        return this;
    }

    /** Only what the item tag {@code createevenmorerecipes:containers/<id>} lists (with {@link #food}: that or food). */
    public ContainerSpec tagged() {
        tagged = true;
        return this;
    }

    /** Using it while hungry eats the most filling food inside; sneak to open it. */
    public ContainerSpec eats() {
        eats = true;
        return this;
    }

    /**
     * Matching items picked up go into it. A container that takes anything only collects what it already holds.
     */
    public ContainerSpec collects() {
        collects = true;
        return this;
    }

    /** A held stack that runs out by use is refilled from it. */
    public ContainerSpec refills() {
        refills = true;
        return this;
    }
}

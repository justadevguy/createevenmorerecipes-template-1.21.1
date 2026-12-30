package com.more_recipes.even_more_recipes.mobkit;

import java.util.List;

/** A model drawn as boxes in a table (tools/tables/boxmodel.py): pixels, x left, y up from the ground, z forward. */
public record BoxSpec(int textureWidth, int textureHeight, List<Cube> cubes) {
    public record Cube(String name, String anim, int u, int v, float x, float y, float z, int w, int h, int d) {
    }
}

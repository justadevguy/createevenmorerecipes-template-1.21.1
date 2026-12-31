package com.more_recipes.even_more_recipes.mobkit;

import java.util.List;

/** A boss body of its own (enemies_table.py "body"): sizes in blocks, the model and the parts that can be broken off. */
public record BodySpec(float width, float height, double fly, String flight, double reach, float shadow, float guarded, BoxSpec model, List<Part> parts) {
    /** at: blocks left, up and forward of the feet. cubes: model boxes hidden once broken. stops: the power it takes along. */
    public record Part(double x, double y, double z, float width, float height, float health, String stops, List<String> cubes,
                       List<String> drops, String say) {
    }
}

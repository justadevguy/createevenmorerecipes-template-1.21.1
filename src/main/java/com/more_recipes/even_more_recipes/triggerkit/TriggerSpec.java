package com.more_recipes.even_more_recipes.triggerkit;

import com.more_recipes.even_more_recipes.acts.Act;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.SoundType;

/** One line of tools/tables/triggers_table.py. Times are in ticks, distances in blocks. */
public record TriggerSpec(String id, When when, String item, double near, double reach, int delay, int cooldown, boolean once,
                          int resets, int group, boolean sequence, int light, List<Act> warn, List<Act> does, List<Act> done,
                          List<Act> wrong, @Nullable Call call, double shellRadius, double shellDamage, boolean consume,
                          SoundType sound, float hardness, float resistance, boolean breakable, double[][] boxes, String who, String collide, double slow, boolean facing, int wears) {
    public enum When { NEAR, USE, REDSTONE, BREAK, STEP, SHOT, TOUCH }

    /** Mobs the block calls: {@code budget} in all, then quiet for {@code refill} ticks. */
    public record Call(List<String> mobs, int each, int alive, int budget, int refill) {
    }

    /** Whether going off leaves it "on". */
    public boolean stays() {
        return once || resets > 0 || group > 0;
    }
}

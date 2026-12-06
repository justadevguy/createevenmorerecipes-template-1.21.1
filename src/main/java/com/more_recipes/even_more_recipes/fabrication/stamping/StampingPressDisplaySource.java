package com.more_recipes.even_more_recipes.fabrication.stamping;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * What a Display Link on a Stamping Press (plain, and the Parallel / Routed ones, which are the same block entity class
 * with more lanes) shows. Show setting:
 * <ul>
 * <li>Everything: status, then the die, the supply slot and the filter;</li>
 * <li>Status: "No die", "Stalled: not turning", "Stamping 2/3" or "Idle"; a multi-lane press adds one line per lane;</li>
 * <li>Tooling: the die (name and uses left), the supply slot and the filter.</li>
 * </ul>
 */
public class StampingPressDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.stamping_press.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof StampingPressBlockEntity press))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        if (mode != 2)
            status(press, lines);
        if (mode != 1) {
            lines.add(die(press));
            lines.add(supply(press));
            lines.add(filter(press));
        }
        return lines;
    }

    private static void status(StampingPressBlockEntity press, List<MutableComponent> lines) {
        int lanes = press.laneCount();
        if (!press.hasDie()) {
            lines.add(Component.translatable(KEY + "no_die"));
            return;
        }
        boolean anyWork = false;
        for (int lane = 0; lane < lanes; lane++)
            anyWork |= press.laneWorking(lane);
        if (press.getSpeed() == 0 && (press.running || anyWork)) {
            lines.add(Component.translatable(KEY + "stalled"));
            return;
        }
        if (lanes == 1) {
            lines.add(lane(press, 0));
            return;
        }
        lines.add(Component.translatable(anyWork ? KEY + "stamping_lanes" : KEY + "idle"));
        for (int lane = 0; lane < lanes; lane++)
            lines.add(Component.translatable(KEY + "lane", lane + 1).append(lane(press, lane)));
    }

    /** One lane's status: "Stamping 2/3" while it has work and the head is moving, else "Idle". */
    private static MutableComponent lane(StampingPressBlockEntity press, int lane) {
        if (press.running && press.laneWorking(lane))
            return Component.translatable(KEY + "stamping", Math.min(press.laneStrikesDone(lane) + 1, press.laneWorkStrikes(lane)),
                press.laneWorkStrikes(lane));
        return Component.translatable(KEY + "idle");
    }

    private static MutableComponent die(StampingPressBlockEntity press) {
        ItemStack die = press.die();
        if (die.isEmpty())
            return Component.translatable(KEY + "die_none");
        return Component.translatable(KEY + "die", die.getHoverName(), die.getMaxDamage() - die.getDamageValue(), die.getMaxDamage());
    }

    private static MutableComponent supply(StampingPressBlockEntity press) {
        ItemStack supply = press.supply();
        return supply.isEmpty() ? Component.translatable(KEY + "supply_empty")
            : Component.translatable(KEY + "supply", supply.getCount(), supply.getHoverName());
    }

    private static MutableComponent filter(StampingPressBlockEntity press) {
        ItemStack filter = press.filter();
        return filter.isEmpty() ? Component.translatable(KEY + "filter_none")
            : Component.translatable(KEY + "filter", filter.getHoverName());
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        if (isFirstLine)
            return;
        builder.addSelectionScrollInput(0, 120, (si, label) -> si
            .forOptions(List.of(Component.translatable(KEY + "mode.all"), Component.translatable(KEY + "mode.status"),
                Component.translatable(KEY + "mode.tooling")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}

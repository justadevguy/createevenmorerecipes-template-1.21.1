package com.more_recipes.even_more_recipes.fluids.scale;

import com.more_recipes.even_more_recipes.fluids.steelb.ChemCore;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemMachine;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationColumnBlockEntity;
import com.more_recipes.even_more_recipes.multiblocks.MultiblockControllerBlockEntity;
import com.more_recipes.even_more_recipes.util.device.Device;
import com.more_recipes.even_more_recipes.util.device.DeviceCycle;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/** What a step of a production line is doing, as the Control Room reads it. */
public enum LineStatus {
    RUNNING(ChatFormatting.GREEN), STARVED(ChatFormatting.GOLD), BLOCKED(ChatFormatting.RED),
    NEEDS(ChatFormatting.LIGHT_PURPLE), PAUSED(ChatFormatting.YELLOW), GONE(ChatFormatting.DARK_GRAY);

    public final ChatFormatting colour;

    LineStatus(ChatFormatting colour) {
        this.colour = colour;
    }

    /** STARVED, BLOCKED, NEEDS and GONE want attention. */
    public boolean problem() {
        return this != RUNNING && this != PAUSED;
    }

    /** Null for a block entity the Control Room cannot read. */
    public static @Nullable LineStatus of(@Nullable BlockEntity be) {
        if (be instanceof WorkshopMachineBlockEntity<?> machine)
            return of(machine.state().name());
        if (be instanceof ChemMachine chem) {
            ChemCore core = chem.core();
            return of(core.state().name());
        }
        if (be instanceof DistillationColumnBlockEntity column)
            return of(column.state().name());
        if (be instanceof MultiblockControllerBlockEntity controller)
            return of(controller.state().name());
        if (be instanceof Device device) {
            DeviceCycle cycle = device.parts().cycle();
            return cycle == null ? null : of(cycle.state().name());
        }
        return null;
    }

    /** The machines' own state enums share these names. */
    private static LineStatus of(String state) {
        return switch (state) {
            case "RUNNING" -> RUNNING;
            case "IDLE" -> STARVED;
            case "STALLED" -> BLOCKED;
            case "PAUSED" -> PAUSED;
            default -> NEEDS;
        };
    }
}

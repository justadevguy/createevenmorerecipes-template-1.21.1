package com.more_recipes.even_more_recipes.workshop.machine;

import com.more_recipes.even_more_recipes.workshop.sifter.SifterBlockEntity;
import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.util.DisplayModes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.utility.FluidFormatter;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * What a Display Link on any {@link WorkshopMachineBlockEntity} (Seed Oil Press, Mechanical Loom, Composter Drum,
 * Kinetic Sifter, Honey Extractor and the Compressed versions) shows. Its Show setting picks one of:
 * <ul>
 * <li>Everything: status, the input items, then the input and output tanks;</li>
 * <li>Status: a single line, "Running 40%", "Stalled: output full", "Too slow (needs 8 RPM)", "Not turning" or "Idle";</li>
 * <li>Contents: the input items and the tanks.</li>
 * </ul>
 * Input items are one line: the first stack (with the other kinds counted), or "empty". Tanks that are empty are skipped,
 * so a machine without fluids shows nothing there.
 */
public class WorkshopMachineDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.workshop_machine.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof WorkshopMachineBlockEntity<?> machine))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        if (mode != 2)
            lines.add(status(machine));
        if (mode != 1) {
            lines.add(inputs(machine));
            if (machine instanceof SifterBlockEntity sifter) {
                lines.add(mesh(sifter));
                lines.add(Component.translatable(KEY + "yield", sifter.siftedPerMinute(), sifter.nuggetsPerMinute()));
            }
            if (machine.inputTank != null && !machine.inputTank.isEmpty())
                lines.add(tank("input_tank", machine.inputTank));
            for (FluidTank output : machine.outputTanks)
                if (!output.isEmpty())
                    lines.add(tank("output_tank", output));
        }
        return lines;
    }

    private static MutableComponent status(WorkshopMachineBlockEntity<?> machine) {
        return switch (machine.state()) {
            case RUNNING -> Component.translatable(KEY + "running", machine.progressPercent());
            case STALLED -> Component.translatable(KEY + "stalled");
            case TOO_SLOW -> Component.translatable(KEY + "too_slow", (int) machine.effectiveRequiredRpm());
            case NO_POWER -> Component.translatable(KEY + "no_power");
            case NEEDS_HEAT -> Component.translatable(KEY + (machine instanceof com.more_recipes.even_more_recipes.fluids.cold.ColdDemander
                || machine instanceof com.more_recipes.even_more_recipes.workshop.machine.kit.KitMachineBlockEntity kit && kit.needsCold() ? "needs_cold" : "needs_heat"));
            case PAUSED -> Component.translatable(KEY + "paused");
            case IDLE -> Component.translatable(KEY + "idle");
        };
    }

    private static MutableComponent inputs(WorkshopMachineBlockEntity<?> machine) {
        MutableComponent line = Component.translatable(KEY + "input").append(" ");
        ItemStack first = ItemStack.EMPTY;
        int kinds = 0;
        for (int slot = 0; slot < machine.inputInv.getSlots(); slot++) {
            ItemStack stack = machine.inputInv.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            if (first.isEmpty())
                first = stack;
            kinds++;
        }
        if (first.isEmpty())
            return line.append(Component.translatable(KEY + "empty"));
        line.append(first.getHoverName()).append(" x" + first.getCount());
        return kinds > 1 ? line.append(Component.translatable(KEY + "more", kinds - 1)) : line;
    }

    /** The Sifter's mesh and how much of it is left, flagged when nearly worn out. */
    private static MutableComponent mesh(SifterBlockEntity sifter) {
        ItemStack mesh = sifter.inputInv.getStackInSlot(SifterBlockEntity.MESH_SLOT);
        if (mesh.isEmpty())
            return Component.translatable(KEY + "no_mesh");
        int left = (mesh.getMaxDamage() - mesh.getDamageValue()) * 100 / Math.max(1, mesh.getMaxDamage());
        return Component.translatable(KEY + (left <= 10 ? "mesh_worn" : "mesh"), left);
    }

    private static MutableComponent tank(String label, FluidTank tank) {
        FluidStack fluid = tank.getFluid();
        return Component.translatable(KEY + label).append(" ").append(fluid.getHoverName())
            .append(" " + FluidFormatter.asString(fluid.getAmount(), false));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        DisplayModes.addModeInput(builder, isFirstLine, KEY, "all", "status", "contents");
    }
}

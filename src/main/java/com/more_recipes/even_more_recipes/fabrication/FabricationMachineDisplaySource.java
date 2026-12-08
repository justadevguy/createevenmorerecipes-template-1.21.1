package com.more_recipes.even_more_recipes.fabrication;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fabrication.caster.DieCasterBlockEntity;
import com.more_recipes.even_more_recipes.fabrication.extruder.ExtruderBlockEntity;
import com.more_recipes.even_more_recipes.fabrication.hobber.GearHobberBlockEntity;
import com.more_recipes.even_more_recipes.fabrication.sand_caster.SandCasterBlockEntity;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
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

/**
 * What a Display Link on the Extruder, Sand Caster, Gear Hobber or Die Caster shows. These sit on the Workshop machine base, but the
 * generic Workshop source would print "Needs Ultra heat" for the Extruder (it needs only a heater) and knows nothing of
 * heat levels, lubricant, Hobs or coolant. Show setting:
 * <ul>
 * <li>Everything: status, then the tooling and contents lines;</li>
 * <li>Status: one line, with each machine's own wording ("Needs a heater below", "No hob", "Needs Ultra heat",
 * "Running 40%", "Stalled: output full", "Too slow (needs 8 RPM)", "Not turning", "Idle");</li>
 * <li>Tooling: heat (Extruder, Die Caster), the lubricant (Extruder), the Hob and coolant (Gear Hobber) or the molten
 * metal tank (Die Caster), then the input items and the filter.</li>
 * </ul>
 */
public class FabricationMachineDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.fabrication_machine.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof WorkshopMachineBlockEntity<?> machine))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        if (mode != 2)
            lines.add(status(machine));
        if (mode != 1)
            tooling(machine, lines);
        return lines;
    }

    private static MutableComponent status(WorkshopMachineBlockEntity<?> machine) {
        if (machine instanceof GearHobberBlockEntity hobber && !hobber.hasHob())
            return Component.translatable(KEY + "no_hob");
        return switch (machine.state()) {
            case RUNNING -> Component.translatable(KEY + "running", machine.progressPercent());
            case STALLED -> Component.translatable(KEY + "stalled");
            case TOO_SLOW -> Component.translatable(KEY + "too_slow", (int) machine.layout().minRpm());
            case NO_POWER -> Component.translatable(KEY + "no_power");
            case NEEDS_HEAT -> Component.translatable(machine instanceof ExtruderBlockEntity || machine instanceof SandCasterBlockEntity ? KEY + "needs_heater" : KEY + "needs_ultra");
            case PAUSED -> Component.translatable(KEY + "paused");
            case IDLE -> Component.translatable(KEY + "idle");
        };
    }

    private static void tooling(WorkshopMachineBlockEntity<?> machine, List<MutableComponent> lines) {
        int inputSlots = machine.inputInv.getSlots();
        ItemStack filter = ItemStack.EMPTY;
        if (machine instanceof ExtruderBlockEntity extruder) {
            lines.add(heat(extruder.heat()));
            FluidStack oil = extruder.lubricantTank().getFluid();
            lines.add(oil.isEmpty() ? Component.translatable(KEY + "lubricant_none")
                : Component.translatable(KEY + "lubricant", oil.getHoverName(), FluidFormatter.asString(oil.getAmount(), false)));
            filter = extruder.filter();
        } else if (machine instanceof GearHobberBlockEntity hobber) {
            ItemStack hob = machine.inputInv.getStackInSlot(GearHobberBlockEntity.HOB_SLOT);
            lines.add(hob.isEmpty() ? Component.translatable(KEY + "hob_none")
                : Component.translatable(KEY + "hob", hob.getHoverName(), hob.getMaxDamage() - hob.getDamageValue(), hob.getMaxDamage()));
            FluidStack coolant = machine.inputTank == null ? FluidStack.EMPTY : machine.inputTank.getFluid();
            lines.add(coolant.isEmpty() ? Component.translatable(KEY + "coolant_none")
                : Component.translatable(KEY + "coolant", FluidFormatter.asString(coolant.getAmount(), false)));
            inputSlots = GearHobberBlockEntity.MATERIAL_SLOTS;
            filter = hobber.filter();
        } else if (machine instanceof DieCasterBlockEntity caster) {
            lines.add(heat(caster.heat()));
            FluidStack metal = machine.inputTank == null ? FluidStack.EMPTY : machine.inputTank.getFluid();
            lines.add(metal.isEmpty() ? Component.translatable(KEY + "metal_none")
                : Component.translatable(KEY + "metal", metal.getHoverName(), FluidFormatter.asString(metal.getAmount(), false)));
            filter = caster.filter();
        } else if (machine instanceof SandCasterBlockEntity sandCaster) {
            lines.add(heat(sandCaster.heat()));
            FluidStack metal = machine.inputTank == null ? FluidStack.EMPTY : machine.inputTank.getFluid();
            lines.add(metal.isEmpty() ? Component.translatable(KEY + "metal_none")
                : Component.translatable(KEY + "metal", metal.getHoverName(), FluidFormatter.asString(metal.getAmount(), false)));
            lines.add(Component.translatable(KEY + "sand", sandCaster.sandCount()));
            inputSlots = SandCasterBlockEntity.MATERIAL_SLOTS;
            filter = sandCaster.filter();
        }
        lines.add(inputs(machine, inputSlots));
        lines.add(filter.isEmpty() ? Component.translatable(KEY + "filter_none")
            : Component.translatable(KEY + "filter", filter.getHoverName()));
    }

    private static MutableComponent heat(AutoclaveHeat heat) {
        return Component.translatable(KEY + "heat", Component.translatable("createevenmorerecipes.crucible.heat." + heat.key()));
    }

    /** The first stack of the first {@code slots} input slots (with the other kinds counted), or "empty". */
    private static MutableComponent inputs(WorkshopMachineBlockEntity<?> machine, int slots) {
        MutableComponent line = Component.translatable(KEY + "input").append(" ");
        ItemStack first = ItemStack.EMPTY;
        int kinds = 0;
        for (int slot = 0; slot < slots; slot++) {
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
